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

    // ----- focus score settings -----
    /** What we assume before there is any evidence: a typical, average focus level. */
    public static final double PRIOR_SCORE = 70;
    /** How much that assumption counts, measured in "answers". */
    public static final int PRIOR_WEIGHT = 4;
    /** A part we cannot measure yet (e.g. too few answers) counts as this neutral value. */
    private static final int UNKNOWN = 70;

    /**
     * Focus score for one round, built from FIVE measured parts (each 0-100), not "100 minus problems":
     *   on task      (30%) webcam: % of time looking at the screen; no webcam: idle / window switches / time-outs per question
     *   consistency  (25%) how steady the answer speed is (coefficient of variation; ~25% is normal for people)
     *   careful      (20%) few impulsive (fast + wrong) and very slow answers per question
     *   stamina      (15%) accuracy does not drop in the second half of the round
     *   alertness    (10%) webcam only: drowsy moments, yawns, sitting too close, fidgeting
     * The weighted average is then pulled towards 70 depending on how much evidence there is
     * (score = (answers x measured + 4 x 70) / (answers + 4)). So a short round can never "prove" 100:
     * 10 flawless answers give about 90, and only long, consistent practice gets close to the top.
     * This method also stores the five parts and a confidence label in the result, so the score is explainable.
     */
    public int calculateFocusScore(SessionResult r) {
        int answers = Math.max(1, r.getTotal());
        boolean camera = r.isCameraUsed();

        // 1. On task
        int onTask;
        if (camera) {
            onTask = clamp(r.getLookingPercent() - r.getLookAwayEvents() * 3);
        } else {
            double interruptions = r.getIdleEvents() + r.getFocusLostEvents() + r.getTimeouts();
            onTask = clamp(100 - interruptions * 100.0 / answers);
        }
        // 2. Consistency (needs at least 3 timed answers, otherwise it is unknown)
        int consistency = r.getResponseVariability() <= 0 ? UNKNOWN
                : clamp(100 - Math.max(0, r.getResponseVariability() - 25) * 1.2);
        // 3. Careful answers
        double impulsiveRate = (double) r.getImpulsiveAnswers() / answers;
        double slowRate = (double) r.getSlowAnswers() / answers;
        int careful = clamp(100 - impulsiveRate * 300 - slowRate * 150);
        // 4. Stamina (needs at least 4 answers to compare the two halves)
        int stamina = answers < 4 ? UNKNOWN : clamp(100 - Math.max(0, r.getEarlyAccuracy() - r.getLateAccuracy()));
        // 5. Alertness (webcam only)
        Integer alertness = null;
        if (camera) {
            alertness = clamp(100 - r.getDrowsyEvents() * 15 - r.getYawns() * 8 - r.getTooCloseEvents() * 4
                    - Math.max(0, r.getRestlessness() - 50) / 2.0);
        }

        // Weighted average of the parts we have
        double sum = onTask * 0.30 + consistency * 0.25 + careful * 0.20 + stamina * 0.15;
        double weights = 0.90;
        if (alertness != null) {
            sum += alertness * 0.10;
            weights += 0.10;
        }
        double measured = sum / weights;

        // Evidence: with few answers, trust the measurement less and stay closer to the typical value.
        double score = (answers * measured + PRIOR_WEIGHT * PRIOR_SCORE) / (answers + PRIOR_WEIGHT);

        r.setFocusOnTask(onTask);
        r.setFocusConsistency(consistency);
        r.setFocusCareful(careful);
        r.setFocusStamina(stamina);
        r.setFocusAlertness(alertness);
        r.setFocusConfidence(confidence(answers, camera));
        return clamp(score);
    }

    /** How much the score can be trusted: more answers and the webcam = more evidence. */
    private String confidence(int answers, boolean camera) {
        if (answers < 5) {
            return "Low";
        }
        if (camera && answers >= 10) {
            return "High";
        }
        return "Medium";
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
        int timedRounds = 0;   // rounds with enough timed answers to measure variability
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
            if (r.getResponseVariability() > 0) {   // 0 = could not be measured (fewer than 3 answers)
                variability += r.getResponseVariability();
                timedRounds++;
            }
            accuracyDrop += Math.max(0, r.getEarlyAccuracy() - r.getLateAccuracy());
            slowAndTimeouts += r.getSlowAnswers() + r.getTimeouts();
            idleAndSwitches += r.getIdleEvents() + r.getFocusLostEvents() + r.getLookAwayEvents();
        }

        // Turn each average into a 0-100 score (higher = better).
        int focusScore = clamp(focus / count);
        int sustained = clamp(100 - (accuracyDrop / count) * 1.2 - (slowAndTimeouts / count) * 5);
        int impulse = clamp(100 - (impulsiveRate / count) * 250);
        int consistency = timedRounds == 0 ? UNKNOWN   // no evidence: neutral, never a free 100
                : clamp(100 - Math.max(0, variability / timedRounds - 35) * 1.2);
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
