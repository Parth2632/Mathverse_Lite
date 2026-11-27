package com.mathverse.service;

import com.mathverse.entity.SessionResult;
import com.mathverse.repository.SessionResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Saves session results and builds a short, friendly note for the parent dashboard.
 * Concepts: service layer, dependency injection, collections, simple rule-based logic (not ML).
 */
@Service
public class SessionService {

    private final SessionResultRepository sessionResultRepository;

    public SessionService(SessionResultRepository sessionResultRepository) {
        this.sessionResultRepository = sessionResultRepository;
    }

    public SessionResult saveSession(SessionResult result) {
        if (result.getStudentId() == null || result.getTotal() <= 0) {
            throw new IllegalArgumentException("studentId and total (> 0) are required");
        }
        result.setId(null);                   // always create a new row
        result.setDate(LocalDateTime.now());  // the server decides the date
        result.setAccuracy(result.getScore() * 100.0 / result.getTotal());
        return sessionResultRepository.save(result);
    }

    public List<SessionResult> getSessionsForStudent(Long studentId) {
        return sessionResultRepository.findByStudentIdOrderByDateDesc(studentId);
    }

    /**
     * Looks at the sessions and returns simple advice. These are fixed rules (if/else),
     * based on behaviour signals. They suggest "possible distraction", they do NOT diagnose anything.
     */
    public String buildDashboardNote(List<SessionResult> sessions) {
        if (sessions.isEmpty()) {
            return "No sessions yet. Ask your child to play a round!";
        }

        // Add up the values from every session with a simple for-each loop.
        double totalAccuracy = 0;
        int totalIdle = 0;
        int totalRushed = 0;
        for (SessionResult s : sessions) {
            totalAccuracy += s.getAccuracy();
            totalIdle += s.getIdleEvents();
            totalRushed += s.getRushedAnswers();
        }
        int count = sessions.size();
        double avgAccuracy = totalAccuracy / count;
        double avgIdle = (double) totalIdle / count;
        double avgRushed = (double) totalRushed / count;

        StringBuilder note = new StringBuilder();
        if (avgIdle > 1) {
            note.append("Frequent idle events: consider shorter sessions. ");
        }
        if (avgRushed > 1) {
            note.append("Several rushed answers: encourage slowing down and checking. ");
        }
        if (avgAccuracy >= 80) {
            note.append("Great accuracy! Ready for harder questions. ");
        } else if (avgAccuracy < 50) {
            note.append("Accuracy is low: practising at an easier level may help. ");
        }
        if (note.length() == 0) {
            note.append("Steady progress. Keep going!");
        }
        return note.toString().trim();
    }
}
