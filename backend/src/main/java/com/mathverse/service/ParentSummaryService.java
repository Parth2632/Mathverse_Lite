package com.mathverse.service;

import com.mathverse.dto.AttentionProfile;
import com.mathverse.dto.TopicMasteryResponse;
import com.mathverse.entity.QuestionResult;
import com.mathverse.entity.SessionResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Writes ONE plain-language summary for the parent by combining everything we measure:
 *   - behaviour in the game (focus profile: impulse control, consistency, ...)
 *   - the webcam (MediaPipe: eyes on screen, alertness, calmness)
 *   - maths knowledge (BKT mastery per topic)
 *   - the newest round question by question
 * The key idea: when attention dips on a question, BKT tells us if the topic is still hard for the
 * child (then the dip is probably difficulty) or already well known (then it looks more like a focus lapse).
 * Concepts: service layer, collections, StringBuilder, simple explainable rules (not machine learning).
 */
@Service
public class ParentSummaryService {

    /** One overall attention score 0-100: the average of all profile scores we have. null if no rounds. */
    public Integer overallAttentionScore(AttentionProfile p) {
        if (p == null) {
            return null;
        }
        double sum = p.getFocus() + p.getSustainedAttention() + p.getImpulseControl()
                + p.getConsistency() + p.getEngagement();
        int count = 5;
        if (p.getScreenAttention() != null) {  // webcam scores only count when the camera was used
            sum += p.getScreenAttention() + p.getAlertness() + p.getCalmness();
            count += 3;
        }
        return (int) Math.round(sum / count);
    }

    public String buildSummary(String username, List<SessionResult> sessions, AttentionProfile p,
                               List<TopicMasteryResponse> mastery, List<QuestionResult> latestQuestions) {
        String name = Character.toUpperCase(username.charAt(0)) + username.substring(1);
        if (p == null || sessions.isEmpty()) {
            return "No rounds yet. Once " + name + " plays a round, a summary will appear here.";
        }
        StringBuilder text = new StringBuilder();

        // ----- 1. overall score and trend -----
        int score = overallAttentionScore(p);
        int rounds = Math.min(5, sessions.size());
        text.append(name).append("'s overall attention score is ").append(score).append("/100 (")
                .append(label(score)).append(") over the last ").append(rounds)
                .append(rounds == 1 ? " round." : " rounds.");
        SessionResult latest = sessions.get(0);
        if (!latest.isFinishedRound()) {
            text.append(" The latest round was left early after ").append(latest.getTotal())
                    .append(latest.getTotal() == 1 ? " question" : " questions")
                    .append(", so it counts as less evidence.");
        }
        if (sessions.size() >= 4) {
            double recent = (sessions.get(0).getFocusScore() + sessions.get(1).getFocusScore()) / 2.0;
            double before = (sessions.get(2).getFocusScore() + sessions.get(3).getFocusScore()) / 2.0;
            if (recent - before >= 8) {
                text.append(" Focus has been improving recently.");
            } else if (before - recent >= 8) {
                text.append(" Focus has dropped a little recently.");
            } else {
                text.append(" Focus has been fairly steady.");
            }
        }

        // ----- 2. behaviour: strongest and weakest area -----
        String[] areas = {"impulse control", "consistency of speed", "sustained attention", "staying engaged"};
        int[] values = {p.getImpulseControl(), p.getConsistency(), p.getSustainedAttention(), p.getEngagement()};
        int best = 0;
        int worst = 0;
        for (int i = 1; i < values.length; i++) {
            if (values[i] > values[best]) {
                best = i;
            }
            if (values[i] < values[worst]) {
                worst = i;
            }
        }
        text.append("\n\nIn the game, the strongest area is ").append(areas[best]).append(" (")
                .append(values[best]).append(")");
        if (values[worst] < 75) {
            text.append(" and the one to work on is ").append(areas[worst]).append(" (").append(values[worst])
                    .append("): ").append(explain(worst)).append(".");
        } else {
            text.append(", and every area is in the strong range.");
        }

        // ----- 3. webcam (MediaPipe) -----
        if (p.getScreenAttention() != null) {
            text.append("\n\nWebcam: eyes were on the screen about ").append(p.getScreenAttention())
                    .append("% of the time");
            if (p.getAlertness() < 75) {
                text.append(", with some signs of tiredness (eyes closing or yawning)");
            }
            if (p.getCalmness() < 60) {
                text.append(", and there was a lot of movement while playing");
            } else {
                text.append(", and they sat fairly still");
            }
            text.append(".");
        } else {
            text.append("\n\nThe webcam tracker was not used, so this summary is based on answers and timing only.");
        }

        // ----- 4. maths knowledge (BKT) -----
        TopicMasteryResponse strongest = null;
        TopicMasteryResponse weakest = null;
        for (TopicMasteryResponse t : mastery) {
            if (t.getAttempts() == 0) {
                continue;
            }
            if (strongest == null || t.getPercent() > strongest.getPercent()) {
                strongest = t;
            }
            if (weakest == null || t.getPercent() < weakest.getPercent()) {
                weakest = t;
            }
        }
        if (strongest != null) {
            text.append("\n\nMaths (BKT): strongest topic is ").append(strongest.getTopic()).append(" (")
                    .append(strongest.getPercent()).append("% mastery)");
            if (weakest != strongest) {
                text.append(", weakest is ").append(weakest.getTopic()).append(" (").append(weakest.getPercent())
                        .append("%)");
            }
            text.append(".");
        }

        // ----- 5. newest round, question by question: difficulty or lost focus? -----
        text.append("\n\n").append(describeDips(name, latestQuestions));

        text.append("\n\nThis is a summary of patterns during practice, not a medical assessment.");
        return text.toString();
    }

    /**
     * A question is an "attention dip" if: the timer ran out, OR the webcam saw the eyes on the screen
     * less than 60% of the time, OR the answer took more than twice the child's usual (median) time.
     */
    private String describeDips(String name, List<QuestionResult> questions) {
        if (questions.isEmpty()) {
            return "Question-by-question data will appear after the next round.";
        }
        // median response time of the answered questions
        List<Long> times = new ArrayList<>();
        for (QuestionResult q : questions) {
            if (!q.isTimedOut()) {
                times.add(q.getResponseTimeMs());
            }
        }
        Collections.sort(times);
        long median = times.isEmpty() ? 0 : times.get(times.size() / 2);

        List<QuestionResult> dips = new ArrayList<>();
        for (QuestionResult q : questions) {
            boolean lookedAway = q.getLookingPercent() != null && q.getLookingPercent() < 60;
            boolean verySlow = median > 0 && q.getResponseTimeMs() > 2 * median;
            if (q.isTimedOut() || lookedAway || verySlow) {
                dips.add(q);
            }
        }
        if (dips.isEmpty()) {
            return "In the latest round there were no clear attention dips: " + name + " stayed with every question.";
        }

        StringBuilder text = new StringBuilder("In the latest round, attention dipped on ")
                .append(dips.size()).append(dips.size() == 1 ? " question:" : " questions:");

        // Use BKT to explain each dip (at most 4): a topic still being learned, or one they already know?
        for (int i = 0; i < dips.size() && i < 4; i++) {
            QuestionResult q = dips.get(i);
            text.append("\n•  Q").append(q.getQuestionNumber()).append(" (").append(q.getTopic()).append(", ")
                    .append(reason(q)).append("): ");
            if (q.getMasteryAfter() < 60) {
                text.append("this topic is still being learned (").append(q.getMasteryAfter())
                        .append("% mastery), so the question was probably just hard.");
            } else {
                text.append(name).append(" knows this topic well (").append(q.getMasteryAfter())
                        .append("% mastery), so this looks more like a moment of lost focus.");
            }
        }
        return text.toString();
    }

    /** What made this question a dip, in a few words. */
    private String reason(QuestionResult q) {
        if (q.isTimedOut()) {
            return "ran out of time";
        }
        if (q.getLookingPercent() != null && q.getLookingPercent() < 60) {
            return "eyes on screen only " + Math.round(q.getLookingPercent()) + "% of the time";
        }
        return "took " + Math.round(q.getResponseTimeMs() / 1000.0) + " s";
    }

    private String label(int score) {
        if (score >= 75) {
            return "strong";
        } else if (score >= 50) {
            return "developing";
        }
        return "needs support";
    }

    private String explain(int area) {
        switch (area) {
            case 0:
                return "some answers were fast and wrong, so encourage reading all four options";
            case 1:
                return "answer speed changes a lot, which can mean attention comes and goes";
            case 2:
                return "accuracy drops later in a round, so shorter sessions may help";
            default:
                return "there were idle moments, window switches or looking away";
        }
    }
}
