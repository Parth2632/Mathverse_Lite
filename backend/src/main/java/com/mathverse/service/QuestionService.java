package com.mathverse.service;

import com.mathverse.model.AdditionQuestion;
import com.mathverse.model.MultiplicationQuestion;
import com.mathverse.model.Question;
import com.mathverse.model.SubtractionQuestion;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * Creates a random question for a difficulty level.
 * Concept: POLYMORPHISM - the method returns the parent type "Question", but the real
 * object can be an Addition, Subtraction or Multiplication question.
 *
 * Level 1: addition with numbers 1-10
 * Level 2: addition or subtraction with numbers 1-20
 * Level 3: addition, subtraction or multiplication (times tables 2-10)
 */
@Service
public class QuestionService {

    private final Random random = new Random();

    public Question generateQuestion(int level) {
        // Keep level inside the allowed range 1..3
        if (level < 1) {
            level = 1;
        }
        if (level > 3) {
            level = 3;
        }

        if (level == 1) {
            return new AdditionQuestion(randomNumber(1, 10), randomNumber(1, 10));
        }

        if (level == 2) {
            if (random.nextBoolean()) {
                return new AdditionQuestion(randomNumber(1, 20), randomNumber(1, 20));
            }
            return new SubtractionQuestion(randomNumber(1, 20), randomNumber(1, 20));
        }

        // level 3: pick one of three question types
        int type = random.nextInt(3); // 0, 1 or 2
        if (type == 0) {
            return new AdditionQuestion(randomNumber(10, 50), randomNumber(10, 50));
        } else if (type == 1) {
            return new SubtractionQuestion(randomNumber(10, 50), randomNumber(1, 30));
        } else {
            return new MultiplicationQuestion(randomNumber(2, 10), randomNumber(2, 10));
        }
    }

    // Random whole number between min and max (both included).
    private int randomNumber(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
