package com.mathverse.service;

import com.mathverse.dto.AttentionProfile;
import com.mathverse.entity.SessionResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the attention signals measured during a round into a focus score, a profile and insights.
 * Concepts: service layer, collections, simple RULE-BASED logic (fixed formulas, not machine learning).
 *
 * The signals follow ideas used in real attention tests (continuous performance tests):
 *   - impulsive answers   (answering too fast and wrong)          -> impulse control
 *   - accuracy dropping in the second half of a round              -> sustained attention
 *   - answer speed changing a lot from question to question        -> consistency
 *   - idle time, switching windows, looking away (webcam)          -> engagement
 * They can show PATTERNS worth talking about. They can NOT diagnose ADHD - only a professional can.
 */
@Service
public class AttentionService {

    private static final int ROUNDS_IN_PROFILE = 5; // the profile uses the 5 most recent rounds

    /** Focus score for one round: start at 100 and take points off for each warning sign. */
    public int calculateFocusScore(SessionResult r) {
        double score = 100;
        score -= r.getIdleEvents() * 6;
        score -= r.getFocusLostEvents() * 6;
        score -= r.getImpulsiveAnswers() * 6;
        score -= r.getTimeouts() * 5;
        score -= r.getSlowAnswers() * 4;
        score -= r.getLookAwayEvents() * 4;   // 0 when the webcam tracker is not used
        if (r.getResponseVariability() > 50) {
            score -= (r.getResponseVariability() - 50) / 2;
        }
        double accuracyDrop = r.getEarlyAccuracy() - r.getLateAccuracy();
        if (accuracyDrop > 0) {
            score -= accuracyDrop / 4;
        }
        if (r.isCameraUsed()) {
            // Extra webcam signals (only when the MediaPipe helper was running)
            score -= r.getDrowsyEvents() * 5;
            score -= r.getYawns() * 3;
            score -= r.getTooCloseEvents() * 2;
            if (r.getRestlessness() > 50) {
                score -= (r.getRestlessness() - 50) / 5.0;
            }
            if (r.getLookingPercent() < 85) {
                score -= (85 - r.getLookingPercent()) / 3;
            }
        }
        return clamp(score);
    }

    /** Averages the recent rounds into 5 scores. Sessions must be newest first. Returns null if empty. */
    public AttentionProfile buildProfile(List<SessionResult> sessions) {
        if (sessions.isEmpty()) {
            return null;
        }
        int count = Math.min(ROUNDS_IN_PROFILE, sessions.size());
        double focus = 0;
        double impulsiveRate = 0;
        double variability = 0;
        double accuracyDrop = 0;
        double slowAndTimeouts = 0;
        double idleAndSwitches = 0;
        int cameraRounds = 0;
        double looking = 0;
        double tiredness = 0;
        double restless = 0;
        double tooClose = 0;

        for (int i = 0; i < count; i++) {
            SessionResult r = sessions.get(i);
            if (r.isCameraUsed()) {
                cameraRounds++;
                looking += r.getLookingPercent();
                tiredness += r.getDrowsyEvents() * 15 + r.getYawns() * 10;
                restless += r.getRestlessness();
                tooClose += r.getTooCloseEvents();
            }
            focus += r.getFocusScore();
            impulsiveRate += (double) r.getImpulsiveAnswers() / Math.max(1, r.getTotal());
            variability += r.getResponseVariability();
            accuracyDrop += Math.max(0, r.getEarlyAccuracy() - r.getLateAccuracy());
            slowAndTimeouts += r.getSlowAnswers() + r.getTimeouts();
            idleAndSwitches += r.getIdleEvents() + r.getFocusLostEvents() + r.getLookAwayEvents();
        }

        // Turn each average into a 0-100 score (higher = better).
        int focusScore = clamp(focus / count);
        int sustained = clamp(100 - (accuracyDrop / count) * 1.2 - (slowAndTimeouts / count) * 5);
        int impulse = clamp(100 - (impulsiveRate / count) * 250);
        int consistency = clamp(100 - Math.max(0, variability / count - 35) * 1.2);
        int engagement = clamp(100 - (idleAndSwitches / count) * 12);
        AttentionProfile profile = new AttentionProfile(focusScore, sustained, impulse, consistency, engagement);

        // Webcam part of the profile, only if some recent rounds used the camera
        if (cameraRounds > 0) {
            profile.setWebcam(clamp(looking / cameraRounds), clamp(100 - tiredness / cameraRounds),
                    clamp(100 - restless / cameraRounds), tooClose / cameraRounds);
        }
        return profile;
    }

    /** Plain-language observations for the parent, based on fixed thresholds. */
    public List<String> buildInsights(AttentionProfile profile, List<SessionResult> sessions) {
        List<String> insights = new ArrayList<>();
        if (profile == null) {
            insights.add("No rounds played yet. Ask your child to play a round!");
            return insights;
        }

        if (profile.getEngagement() < 60) {
            insights.add("Often went idle, looked away or switched windows. Try shorter rounds in a quiet place.");
        }
        if (profile.getImpulseControl() < 60) {
            insights.add("Several fast, incorrect answers. Encourage reading all four options before choosing.");
        }
        if (profile.getConsistency() < 60) {
            insights.add("Answer speed changes a lot between questions - attention may come and go. Short breaks can help.");
        }
        if (profile.getSustainedAttention() < 60) {
            insights.add("Accuracy tends to drop later in a round. Shorter practice sessions may work better.");
        }
        if (profile.getScreenAttention() != null) {
            if (profile.getScreenAttention() < 70) {
                insights.add("Webcam: eyes were often away from the screen. A tidy desk with fewer distractions may help.");
            }
            if (profile.getAlertness() < 60) {
                insights.add("Webcam: signs of tiredness (eyes closing, yawning). Try practising when rested.");
            }
            if (profile.getCalmness() < 60) {
                insights.add("Webcam: lots of movement while playing. A short movement break before practice can help.");
            }
            if (profile.getTooCloseAverage() >= 1) {
                insights.add("Webcam: often sat very close to the screen. Remind them to sit back an arm's length.");
            }
        }

        // Trend: compare the 2 newest rounds with the 2 before them.
        if (sessions.size() >= 4) {
            double recent = (sessions.get(0).getFocusScore() + sessions.get(1).getFocusScore()) / 2.0;
            double before = (sessions.get(2).getFocusScore() + sessions.get(3).getFocusScore()) / 2.0;
            if (recent - before >= 8) {
                insights.add("Focus score is improving compared to earlier rounds - great progress!");
            } else if (before - recent >= 8) {
                insights.add("Focus score has dropped recently. Check for tiredness or distractions at practice time.");
            }
        }

        if (insights.isEmpty()) {
            insights.add("Attention patterns look steady. Keep up the regular practice!");
        }
        insights.add("If you have ongoing concerns about attention, please talk to a doctor or school counsellor.");
        return insights;
    }

    /** Keeps a score inside 0..100 and rounds it to a whole number. */
    private int clamp(double value) {
        if (value < 0) {
            return 0;
        }
        if (value > 100) {
            return 100;
        }
        return (int) Math.round(value);
    }
}
