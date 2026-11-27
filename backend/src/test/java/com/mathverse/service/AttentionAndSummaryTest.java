package com.mathverse.service;

import com.mathverse.dto.AttentionProfile;
import com.mathverse.dto.TopicMasteryResponse;
import com.mathverse.entity.QuestionResult;
import com.mathverse.entity.SessionResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the focus score rules and the parent summary (no database needed).
 * Concepts: JUnit 5, building test objects with helper methods.
 */
class AttentionAndSummaryTest {

    private final AttentionService attention = new AttentionService();
    private final ParentSummaryService summary = new ParentSummaryService();

    private SessionResult perfectRound() {
        SessionResult r = new SessionResult();
        r.setScore(10);
        r.setTotal(10);
        r.setAccuracy(100);
        r.setResponseVariability(30);
        r.setEarlyAccuracy(100);
        r.setLateAccuracy(100);
        return r;
    }

    @Test
    void perfectFocusedRoundScores100() {
        assertEquals(100, attention.calculateFocusScore(perfectRound()));
    }

    @Test
    void warningSignsLowerTheFocusScore() {
        SessionResult r = perfectRound();
        r.setIdleEvents(2);        // -12
        r.setImpulsiveAnswers(1);  // -6
        assertEquals(82, attention.calculateFocusScore(r));
    }

    @Test
    void webcamValuesOnlyCountWhenTheCameraWasUsed() {
        SessionResult r = perfectRound();
        r.setDrowsyEvents(2);      // would be -10
        assertEquals(100, attention.calculateFocusScore(r), "camera not used: ignore webcam values");
        r.setCameraUsed(true);
        r.setLookingPercent(100);
        assertEquals(90, attention.calculateFocusScore(r));
    }

    @Test
    void overallScoreIsTheAverageOfTheProfile() {
        AttentionProfile p = new AttentionProfile(80, 70, 90, 60, 100);
        assertEquals(80, summary.overallAttentionScore(p));
    }

    @Test
    void bktExplainsAttentionDips() {
        List<QuestionResult> questions = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            QuestionResult q = new QuestionResult();
            q.setQuestionNumber(i);
            q.setTopic(i == 2 ? "Fractions" : "Equations");
            q.setCorrect(true);
            q.setResponseTimeMs(5000);
            q.setLookingPercent(95.0);
            q.setMasteryAfter(90);
            questions.add(q);
        }
        questions.get(1).setLookingPercent(30.0);  // Q2 Fractions: dip on a topic still being learned
        questions.get(1).setMasteryAfter(35);
        questions.get(4).setLookingPercent(30.0);  // Q5 Equations: dip on a well-known topic

        SessionResult round = perfectRound();
        List<SessionResult> sessions = List.of(round);
        AttentionProfile profile = attention.buildProfile(sessions);
        List<TopicMasteryResponse> mastery = List.of(new TopicMasteryResponse("Equations", 90, 5, "Getting there"));
        String text = summary.buildSummary("riya", sessions, profile, mastery, questions);

        assertTrue(text.contains("Q2 (Fractions"), text);
        assertTrue(text.contains("probably just hard"), "low mastery dip = difficulty");
        assertTrue(text.contains("Q5 (Equations"), text);
        assertTrue(text.contains("lost focus"), "high mastery dip = lost focus");
    }
}
