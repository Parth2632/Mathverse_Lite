package com.mathverse.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the BKT formula. updateKnowledge() needs no database, so we pass null
 * for the repository and test the maths directly.
 * Concepts: JUnit 5 (@Test, assertions), testing a "pure" function.
 */
class BktServiceTest {

    private final BktService bkt = new BktService(null);

    // @Test = JUnit runs this method as one test.
    @Test
    void correctAnswerFromStartGivesWorkedExampleValue() {
        // VIVA worked example: 0.20 -> 0.18 / 0.38 = 0.474 -> + learning = 0.526
        assertEquals(0.526, bkt.updateKnowledge(0.20, true), 0.001);
    }

    @Test
    void wrongAnswerLowersKnowledge() {
        // VIVA worked example: from 0.53 a wrong answer gives about 0.22
        assertEquals(0.218, bkt.updateKnowledge(0.53, false), 0.002);
    }

    @Test
    void correctAnswersRaiseKnowledgeTowardsMastery() {
        double knowledge = BktService.P_INIT;
        for (int i = 0; i < 6; i++) {
            double next = bkt.updateKnowledge(knowledge, true);
            assertTrue(next > knowledge, "each correct answer should raise knowledge");
            knowledge = next;
        }
        assertTrue(knowledge >= BktService.MASTERED, "6 correct answers in a row should reach mastery");
    }

    @Test
    void knowledgeAlwaysStaysAProbability() {
        double[] starts = {0.0, 0.01, 0.2, 0.5, 0.99, 1.0};
        for (double start : starts) {
            for (boolean correct : new boolean[]{true, false}) {
                double value = bkt.updateKnowledge(start, correct);
                assertTrue(value >= 0 && value <= 1, "must stay between 0 and 1 but was " + value);
            }
        }
    }
}
