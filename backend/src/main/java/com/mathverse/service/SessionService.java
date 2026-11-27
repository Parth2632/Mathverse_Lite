package com.mathverse.service;

import com.mathverse.dto.AnswerRecord;
import com.mathverse.dto.AttentionProfile;
import com.mathverse.dto.TopicMasteryResponse;
import com.mathverse.dto.DashboardResponse;
import com.mathverse.dto.SessionSaveResponse;
import com.mathverse.dto.UserResponse;
import com.mathverse.entity.Role;
import com.mathverse.entity.SessionResult;
import com.mathverse.entity.User;
import com.mathverse.model.Badge;
import com.mathverse.model.Rank;
import com.mathverse.repository.SessionResultRepository;
import com.mathverse.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves round results (with rewards) and builds the parent dashboard.
 * Concepts: service layer, constructor dependency injection of several beans, validation with exceptions.
 */
@Service
public class SessionService {

    private final SessionResultRepository sessionResultRepository;
    private final UserRepository userRepository;
    private final AttentionService attentionService;
    private final ProgressService progressService;
    private final BktService bktService;

    // Spring injects all five dependencies through this one constructor.
    public SessionService(SessionResultRepository sessionResultRepository, UserRepository userRepository,
                          AttentionService attentionService, ProgressService progressService,
                          BktService bktService) {
        this.sessionResultRepository = sessionResultRepository;
        this.userRepository = userRepository;
        this.attentionService = attentionService;
        this.progressService = progressService;
        this.bktService = bktService;
    }

    public SessionSaveResponse saveSession(SessionResult result) {
        User student = findStudent(result.getStudentId());
        if (result.getTotal() <= 0 || result.getScore() < 0 || result.getScore() > result.getTotal()) {
            throw new IllegalArgumentException("score and total are not valid");
        }
        // XP is calculated by the client, so we at least check it is a sensible number.
        if (result.getXpEarned() < 0 || result.getXpEarned() > result.getTotal() * 100) {
            throw new IllegalArgumentException("xpEarned is not valid");
        }

        result.setId(null);                   // always create a new row
        result.setDate(LocalDateTime.now());  // the server decides the date
        result.setAccuracy(result.getScore() * 100.0 / result.getTotal());
        result.setFocusScore(attentionService.calculateFocusScore(result));
        sessionResultRepository.save(result);

        // Update BKT topic mastery, one answer at a time, in the order they were given.
        if (result.getAnswers() != null) {
            for (AnswerRecord answer : result.getAnswers()) {
                if (QuestionService.TOPICS.contains(answer.getTopic())) {
                    bktService.recordAnswer(student.getId(), answer.getTopic(), answer.isCorrect());
                }
            }
        }

        Rank rankBefore = Rank.fromXp(student.getXp());
        long roundsPlayed = sessionResultRepository.countByStudentId(student.getId());
        List<Badge> unlocked = progressService.applyRewards(student, result, roundsPlayed);
        boolean rankedUp = Rank.fromXp(student.getXp()) != rankBefore;

        List<String> badgeTitles = new ArrayList<>();
        for (Badge badge : unlocked) {
            badgeTitles.add(badge.getTitle());
        }
        return new SessionSaveResponse(result.getXpEarned(), result.getFocusScore(), rankedUp,
                badgeTitles, new UserResponse(student));
    }

    public DashboardResponse getDashboard(Long studentId) {
        User student = findStudent(studentId);
        List<SessionResult> sessions = sessionResultRepository.findByStudentIdOrderByDateDesc(studentId);
        AttentionProfile profile = attentionService.buildProfile(sessions);
        List<String> insights = attentionService.buildInsights(profile, sessions);
        List<TopicMasteryResponse> mastery = bktService.getMastery(studentId);

        // Suggest the weakest topic that has been practised (BKT knowledge is lowest).
        TopicMasteryResponse weakest = null;
        for (TopicMasteryResponse topic : mastery) {
            if (topic.getAttempts() > 0 && (weakest == null || topic.getPercent() < weakest.getPercent())) {
                weakest = topic;
            }
        }
        if (weakest != null && weakest.getPercent() < 60) {
            insights.add(0, "Maths focus: " + weakest.getTopic() + " is the weakest topic ("
                    + weakest.getPercent() + "% mastery). The game will show it more often.");
        }
        return new DashboardResponse(new UserResponse(student), sessions, profile, insights, mastery);
    }

    public List<TopicMasteryResponse> getMastery(Long studentId) {
        findStudent(studentId);
        return bktService.getMastery(studentId);
    }

    private User findStudent(Long studentId) {
        User student = null;
        if (studentId != null) {
            student = userRepository.findById(studentId).orElse(null); // orElse(null): null if no row
        }
        if (student == null || student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Unknown student id: " + studentId);
        }
        return student;
    }
}
