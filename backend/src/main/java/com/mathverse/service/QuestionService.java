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

import java.util.Random;

/**
 * Creates a random grade 6-7 question for a difficulty level (1-3).
 * Concept: POLYMORPHISM - the method returns the parent type "Question", but the real
 * object is one of 7 subclasses. The caller never needs to know which one.
 */
@Service
public class QuestionService {

    private static final int NUMBER_OF_TOPICS = 7;

    private final Random random = new Random();

    public Question generateQuestion(int level) {
        // Keep level inside the allowed range 1..3
        if (level < 1) {
            level = 1;
        }
        if (level > 3) {
            level = 3;
        }

        int topic = random.nextInt(NUMBER_OF_TOPICS); // 0..6
        switch (topic) {
            case 0:
                return new IntegerQuestion(level);
            case 1:
                return new FractionQuestion(level);
            case 2:
                return new DecimalQuestion(level);
            case 3:
                return new PercentageQuestion(level);
            case 4:
                return new BodmasQuestion(level);
            case 5:
                return new EquationQuestion(level);
            default:
                return new LcmHcfQuestion(level);
        }
    }
}
