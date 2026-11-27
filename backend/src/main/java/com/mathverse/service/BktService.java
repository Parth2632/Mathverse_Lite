package com.mathverse.service;

import com.mathverse.dto.TopicMasteryResponse;
import com.mathverse.entity.TopicMastery;
import com.mathverse.repository.TopicMasteryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Bayesian Knowledge Tracing (BKT): estimates the probability that a student has LEARNED each topic.
 * Concepts: a real probabilistic student model, service layer, dependency injection.
 *
 * BKT uses 4 numbers per skill:
 *   P_INIT  = chance the student already knows the topic before practising
 *   P_LEARN = chance of learning the topic after each practice opportunity
 *   P_SLIP  = chance of answering WRONG even though they know it (a careless mistake)
 *   P_GUESS = chance of answering RIGHT without knowing it (with 4 options, a random guess is 1/4)
 *
 * After every answer we use Bayes' rule to update P(known), then add the chance of learning.
 * It is still not machine learning: the 4 numbers are fixed here (a bigger system would fit them from data).
 */
@Service
public class BktService {

    public static final double P_INIT = 0.20;
    public static final double P_LEARN = 0.10;
    public static final double P_SLIP = 0.10;
    public static final double P_GUESS = 0.25;
    public static final double MASTERED = 0.95;

    private final TopicMasteryRepository masteryRepository;
    private final Random random = new Random();

    public BktService(TopicMasteryRepository masteryRepository) {
        this.masteryRepository = masteryRepository;
    }

    /**
     * The BKT update for one answer. A "pure" function (no database), so it is easy to test by hand.
     * Example: knowledge 0.20 and a correct answer -> 0.20*0.9 / (0.20*0.9 + 0.80*0.25) = 0.47,
     * then + learning: 0.47 + 0.53*0.10 = 0.53
     */
    public double updateKnowledge(double knowledge, boolean correct) {
        double posterior;
        if (correct) {
            // P(known | correct) = P(known)(1 - slip) / [P(known)(1 - slip) + P(not known) * guess]
            posterior = knowledge * (1 - P_SLIP) / (knowledge * (1 - P_SLIP) + (1 - knowledge) * P_GUESS);
        } else {
            // P(known | wrong) = P(known) * slip / [P(known) * slip + P(not known)(1 - guess)]
            posterior = knowledge * P_SLIP / (knowledge * P_SLIP + (1 - knowledge) * (1 - P_GUESS));
        }
        // The student may also have learned the topic from this practice opportunity.
        return posterior + (1 - posterior) * P_LEARN;
    }

    /** Updates and saves the mastery of one topic after one answer. Returns the new mastery as 0-100. */
    public int recordAnswer(Long studentId, String topic, boolean correct) {
        TopicMastery mastery = masteryRepository.findByStudentIdAndTopic(studentId, topic);
        if (mastery == null) {
            mastery = new TopicMastery(studentId, topic, P_INIT);
        }
        mastery.setKnowledge(updateKnowledge(mastery.getKnowledge(), correct));
        mastery.setAttempts(mastery.getAttempts() + 1);
        if (correct) {
            mastery.setCorrect(mastery.getCorrect() + 1);
        }
        masteryRepository.save(mastery);
        return (int) Math.round(mastery.getKnowledge() * 100);
    }

    /** The mastery of every topic (topics never practised show the starting value). */
    public List<TopicMasteryResponse> getMastery(Long studentId) {
        List<TopicMasteryResponse> list = new ArrayList<>();
        for (String topic : QuestionService.TOPICS) {
            TopicMastery mastery = masteryRepository.findByStudentIdAndTopic(studentId, topic);
            double knowledge = (mastery == null) ? P_INIT : mastery.getKnowledge();
            int attempts = (mastery == null) ? 0 : mastery.getAttempts();
            list.add(new TopicMasteryResponse(topic, (int) Math.round(knowledge * 100), attempts,
                    statusFor(knowledge, attempts)));
        }
        return list;
    }

    private String statusFor(double knowledge, int attempts) {
        if (attempts == 0) {
            return "Not started";
        } else if (knowledge >= MASTERED) {
            return "Mastered";
        } else if (knowledge >= 0.6) {
            return "Getting there";
        }
        return "Learning";
    }

    /**
     * Picks the topic for the next question. Weaker topics get a bigger chance ("weighted random"):
     * weight = (1 - knowledge) + 0.15, so even mastered topics still come up sometimes for review.
     */
    public String chooseTopic(Long studentId) {
        List<TopicMasteryResponse> mastery = getMastery(studentId);
        double[] weights = new double[mastery.size()];
        double total = 0;
        for (int i = 0; i < mastery.size(); i++) {
            weights[i] = (1 - mastery.get(i).getPercent() / 100.0) + 0.15;
            total += weights[i];
        }
        // Spin a "wheel" where each topic has a slice as big as its weight.
        double spin = random.nextDouble() * total;
        for (int i = 0; i < weights.length; i++) {
            spin -= weights[i];
            if (spin <= 0) {
                return mastery.get(i).getTopic();
            }
        }
        return mastery.get(mastery.size() - 1).getTopic();
    }
}
