package com.mathverse.service;

import com.mathverse.model.BodmasQuestion;
import com.mathverse.model.DecimalQuestion;
import com.mathverse.model.EquationQuestion;
import com.mathverse.model.FractionQuestion;
import com.mathverse.model.IntegerQuestion;
import com.mathverse.model.LcmHcfQuestion;
import com.mathverse.model.PercentageQuestion;
import com.mathverse.model.Question;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Creates a grade 6-7 question for a difficulty level (1-3).
 * If we know the student, BKT chooses the topic (weak topics come up more often).
 * Concept: POLYMORPHISM - createQuestion() returns the parent type "Question", but the real
 * object is one of 7 subclasses. The caller never needs to know which one.
 */
@Service
public class QuestionService {

    // The topic names must match what each Question subclass returns from getTopic().
    public static final List<String> TOPICS = List.of(
            "Integers", "Fractions", "Decimals", "Percentages", "BODMAS", "Equations", "HCF & LCM");

    private final BktService bktService;
    private final Random random = new Random();

    public QuestionService(BktService bktService) {
        this.bktService = bktService;
    }

    /** studentId may be null (then the topic is fully random). */
    public Question generateQuestion(int level, Long studentId) {
        String topic;
        if (studentId == null) {
            topic = TOPICS.get(random.nextInt(TOPICS.size()));
        } else {
            topic = bktService.chooseTopic(studentId);
        }
        return createQuestion(topic, Math.max(1, Math.min(3, level)));
    }

    public Question createQuestion(String topic, int level) {
        switch (topic) {
            case "Integers":
                return new IntegerQuestion(level);
            case "Fractions":
                return new FractionQuestion(level);
            case "Decimals":
                return new DecimalQuestion(level);
            case "Percentages":
                return new PercentageQuestion(level);
            case "BODMAS":
                return new BodmasQuestion(level);
            case "Equations":
                return new EquationQuestion(level);
            default:
                return new LcmHcfQuestion(level);
        }
    }
}
