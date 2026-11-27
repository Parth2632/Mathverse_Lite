package com.mathverse.client.logic;

import com.mathverse.client.model.SessionResultData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the game rules in QuizSession and Attempt (no JavaFX or server needed).
 * Concepts: JUnit 5, assertThrows for a CHECKED custom exception.
 */
class QuizSessionTest {

    private static final String T = "Fractions";

    @Test
    void threeCorrectInARowLevelsUp() {
        QuizSession s = new QuizSession();
        s.recordAnswer(T, true, 5000, null);
        s.recordAnswer(T, true, 5000, null);
        assertEquals(1, s.getLevel());
        s.recordAnswer(T, true, 5000, null);
        assertEquals(2, s.getLevel());
        assertEquals(1, s.getLastLevelChange());
    }

    @Test
    void twoWrongInARowLevelsDownButNeverBelowOne() {
        QuizSession s = new QuizSession();
        for (int i = 0; i < 3; i++) {
            s.recordAnswer(T, true, 5000, null); // up to level 2
        }
        s.recordAnswer(T, false, 5000, null);
        s.recordAnswer(T, false, 5000, null);
        assertEquals(1, s.getLevel());
    }

    @Test
    void wrongAnswersCostLivesAndThreeEndTheRound() {
        QuizSession s = new QuizSession();
        s.recordAnswer(T, false, 5000, null);
        s.recordAnswer(T, false, 5000, null);
        assertEquals(1, s.getLives());
        assertFalse(s.isFinished());
        s.recordTimeout(T, 30000, null);       // a time-out also costs a life
        assertEquals(0, s.getLives());
        assertTrue(s.isFinished());
    }

    @Test
    void roundLengthComesFromTheParentSetting() {
        QuizSession s = new QuizSession(5);
        for (int i = 0; i < 5; i++) {
            s.recordAnswer(T, true, 5000, null);
        }
        assertTrue(s.isFinished());
    }

    @Test
    void xpUsesLevelStreakMultiplierAndSpeedBonus() {
        QuizSession s = new QuizSession();
        s.recordAnswer(T, true, 5000, null);   // 10 x1 + 5 speed bonus = 15
        assertEquals(15, s.getLastXpGained());
        s.recordAnswer(T, true, 12000, null);  // slow: no speed bonus = 10
        assertEquals(10, s.getLastXpGained());
        s.recordAnswer(T, true, 5000, null);   // streak 3 -> x2: 20 + 5 = 25
        assertEquals(25, s.getLastXpGained());
        assertEquals(50, s.getXp());
    }

    @Test
    void fastWrongAnswerIsImpulsive() {
        Attempt fastWrong = new Attempt(T, false, 1200, false, false, null);
        Attempt fastRight = new Attempt(T, true, 1200, false, false, null);
        assertTrue(fastWrong.isImpulsive());
        assertFalse(fastRight.isImpulsive());
    }

    @Test
    void muchSlowerThanUsualIsPossibleDistraction() {
        QuizSession s = new QuizSession();
        s.recordAnswer(T, true, 4000, null);
        s.recordAnswer(T, true, 4000, null);
        s.recordAnswer(T, true, 9000, null);   // more than 2 x the 4 s average
        assertTrue(s.wasLastSlow());
    }

    @Test
    void powerUpsRunOutWithACheckedException() throws PowerUpUnavailableException {
        QuizSession s = new QuizSession();
        s.useFiftyFifty();
        assertThrows(PowerUpUnavailableException.class, s::useFiftyFifty);  // only 1 per round
        s.useHint();
        assertThrows(PowerUpUnavailableException.class, s::useHint);       // already used on this question
    }

    @Test
    void leavingEarlyIsMarkedAsNotCompleted() {
        QuizSession s = new QuizSession(5);
        s.recordAnswer(T, true, 5000, null);
        s.recordAnswer(T, true, 5000, null);
        assertEquals(Boolean.FALSE, s.toResult(1L).getCompleted(), "2 of 5 answered = left early");
        for (int i = 0; i < 3; i++) {
            s.recordAnswer(T, true, 5000, null);
        }
        assertEquals(Boolean.TRUE, s.toResult(1L).getCompleted());
    }

    @Test
    void resultContainsEveryAnswerInOrder() {
        QuizSession s = new QuizSession();
        s.recordAnswer("Fractions", true, 5000, 90.0);
        s.recordAnswer("Decimals", false, 7000, null);
        SessionResultData result = s.toResult(42L);
        assertEquals(2, result.getTotal());
        assertEquals(1, result.getScore());
        assertEquals(2, result.getAnswers().size());
        assertEquals(1, result.getAnswers().get(0).getQuestionNumber());
        assertEquals("Decimals", result.getAnswers().get(1).getTopic());
        assertEquals(90.0, result.getAnswers().get(0).getLookingPercent());
        assertNull(result.getAnswers().get(1).getLookingPercent());
    }
}
