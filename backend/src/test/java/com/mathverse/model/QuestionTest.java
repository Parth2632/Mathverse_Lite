package com.mathverse.model;

import com.mathverse.dto.QuestionResponse;
import com.mathverse.service.QuestionService;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the question generators: every topic and level must always give
 * 4 DIFFERENT options that include the correct answer. Also tests the maths helpers.
 * Concepts: JUnit 5, loops in tests (many random questions), polymorphism.
 */
class QuestionTest {

    // createQuestion() does not use BKT, so the BktService can be null here.
    private final QuestionService questionService = new QuestionService(null);

    @Test
    void everyTopicAndLevelGivesFourDifferentOptionsWithTheAnswer() {
        for (String topic : QuestionService.TOPICS) {
            for (int level = 1; level <= 3; level++) {
                for (int i = 0; i < 200; i++) {   // the numbers are random, so try many
                    Question question = questionService.createQuestion(topic, level);
                    assertEquals(topic, question.getTopic());
                    assertNotNull(question.getText());

                    QuestionResponse response = new QuestionResponse(question, level);
                    List<String> options = response.getOptions();
                    assertEquals(4, options.size(), topic + " level " + level + " needs 4 options");
                    assertEquals(4, new HashSet<>(options).size(), "options must be different: " + options);
                    assertTrue(response.getCorrectIndex() >= 0, "the correct answer must be one of the options");
                    assertEquals(question.getCorrectAnswer(), options.get(response.getCorrectIndex()));
                }
            }
        }
    }

    @Test
    void equationAnswerReallySolvesTheEquation() {
        for (int i = 0; i < 200; i++) {
            EquationQuestion q = new EquationQuestion(3);   // "Solve for x:   ax + b = c"
            int x = Integer.parseInt(q.getCorrectAnswer());
            String[] parts = q.getText().replace("Solve for x:", "").replace(" ", "").split("[x+=]+");
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            int c = Integer.parseInt(parts[2]);
            assertEquals(c, a * x + b, q.getText());
        }
    }

    @Test
    void mathsHelpersWork() {
        // gcd/lcm/fraction are protected static: tests in the same package may use them
        assertEquals(6, Question.gcd(12, 18));
        assertEquals(12, Question.lcm(4, 6));
        assertEquals("1/2", Question.fraction(4, 8));
        assertEquals("2", Question.fraction(6, 3));
        assertEquals("7/12", Question.fraction(7, 12));
    }
}
