package com.mathverse.client.logic;

import com.mathverse.client.model.AnswerRecordData;
import com.mathverse.client.model.SessionResultData;

import java.util.ArrayList;
import java.util.List;

/**
 * The rules of one round. Contains NO user-interface code, so it is easy to read and test.
 * Concepts: encapsulation, collections (ArrayList of Attempt), custom checked exception,
 * simple RULE-BASED logic (not machine learning).
 *
 * Game rules:
 *   - 5, 10 or 15 questions (parent setting), 3 lives (a wrong answer or time-out costs a life)
 *   - 3 correct in a row -> level up (max 3);  2 wrong in a row -> level down (min 1)
 *   - XP = 10 / 15 / 20 for level 1 / 2 / 3, times the streak multiplier (x2 from 3, x3 from 6),
 *     +5 for answering in under 10 s, halved if a hint was used
 *   - power-ups: one 50-50 and two hints per round
 *
 * Attention signals it measures (sent to the server, which calculates the focus score):
 *   impulsive answers, slow answers ("possible distraction"), time-outs, idle events,
 *   window switches, webcam look-aways, answer-speed variability, and accuracy in the
 *   first vs second half. Each answer's topic is also sent so the server can update BKT mastery.
 */
public class QuizSession {

    public static final int DEFAULT_QUESTIONS = 10;
    public static final int START_LIVES = 3;

    private final int questionsPerRound; // 5, 10 or 15 (parent setting)

    private final List<Attempt> attempts = new ArrayList<>();
    private int level = 1;
    private int lives = START_LIVES;
    private int streak = 0;
    private int bestStreak = 0;
    private int wrongInARow = 0;
    private int xp = 0;
    private int lastXpGained = 0;
    private int lastLevelChange = 0;   // +1 level up, -1 level down, 0 no change
    private boolean lastWasSlow = false;

    private int fiftyFiftyLeft = 1;
    private int hintsLeft = 2;
    private boolean hintUsedThisQuestion = false;

    private int idleEvents = 0;
    private int focusLostEvents = 0;
    private int slowAnswers = 0;
    private int lookAwayEvents = 0;
    private boolean cameraUsed = false;
    private final long startedAt = System.currentTimeMillis();

    // Webcam results for the whole round (filled in at the end by setWebcamResults)
    private int tooCloseEvents = 0;
    private double lookingPercent = 0;
    private double blinkRate = 0;   // blinks per minute
    private int yawns = 0;
    private int drowsyEvents = 0;
    private int restlessness = 0;   // 0-100

    public QuizSession() {
        this(DEFAULT_QUESTIONS);
    }

    public QuizSession(int questionsPerRound) {
        this.questionsPerRound = questionsPerRound;
    }

    public Attempt recordAnswer(String topic, boolean correct, long responseTimeMs, Double lookingPercent) {
        return record(topic, correct, responseTimeMs, false, lookingPercent);
    }

    public Attempt recordTimeout(String topic, long responseTimeMs, Double lookingPercent) {
        return record(topic, false, responseTimeMs, true, lookingPercent);
    }

    private Attempt record(String topic, boolean correct, long responseTimeMs, boolean timedOut,
                           Double lookingPercent) {
        // "Possible distraction" = much slower than usual. Checked BEFORE adding this answer.
        lastWasSlow = !timedOut && isMuchSlowerThanUsual(responseTimeMs);
        if (lastWasSlow) {
            slowAnswers++;
        }

        Attempt attempt = new Attempt(topic, correct, responseTimeMs, timedOut, hintUsedThisQuestion,
                lookingPercent);
        attempts.add(attempt);

        int levelBefore = level;
        lastXpGained = 0;
        if (correct) {
            streak++;
            bestStreak = Math.max(bestStreak, streak);
            wrongInARow = 0;
            lastXpGained = calculateXp(responseTimeMs);
            xp += lastXpGained;
            if (streak % 3 == 0 && level < 3) {
                level++;
            }
        } else {
            streak = 0;
            lives--;
            wrongInARow++;
            if (wrongInARow == 2) {
                if (level > 1) {
                    level--;
                }
                wrongInARow = 0;
            }
        }
        lastLevelChange = level - levelBefore;
        hintUsedThisQuestion = false; // the next question starts without a hint
        return attempt;
    }

    private int calculateXp(long responseTimeMs) {
        int points = (10 + 5 * (level - 1)) * getMultiplier();
        if (responseTimeMs < 10000) {
            points += 5; // speed bonus
        }
        if (hintUsedThisQuestion) {
            points = points / 2;
        }
        return points;
    }

    private boolean isMuchSlowerThanUsual(long responseTimeMs) {
        int count = 0;
        long sum = 0;
        for (Attempt a : attempts) {
            if (!a.isTimedOut()) {
                sum += a.getResponseTimeMs();
                count++;
            }
        }
        return count >= 2 && responseTimeMs > 2 * (sum / count);
    }

    // ----- power-ups -----

    public void useFiftyFifty() throws PowerUpUnavailableException {
        if (fiftyFiftyLeft == 0) {
            throw new PowerUpUnavailableException("No 50-50 left this round!");
        }
        fiftyFiftyLeft--;
    }

    public void useHint() throws PowerUpUnavailableException {
        if (hintUsedThisQuestion) {
            throw new PowerUpUnavailableException("You already have a hint for this question.");
        }
        if (hintsLeft == 0) {
            throw new PowerUpUnavailableException("No hints left this round!");
        }
        hintsLeft--;
        hintUsedThisQuestion = true;
    }

    // ----- attention events reported by the screen -----

    public void addIdleEvent() {
        idleEvents++;
    }

    public void addFocusLostEvent() {
        focusLostEvents++;
    }

    public void addLookAwayEvent() {
        lookAwayEvents++;
    }

    /** Called at the end of the round with what the webcam helper measured. */
    public void setWebcamResults(int tooCloseEvents, double lookingPercent, int blinks, int yawns,
                                 int drowsyEvents, int restlessness) {
        this.cameraUsed = true;
        this.tooCloseEvents = tooCloseEvents;
        this.lookingPercent = lookingPercent;
        double minutes = Math.max(0.5, (System.currentTimeMillis() - startedAt) / 60000.0);
        this.blinkRate = blinks / minutes;
        this.yawns = yawns;
        this.drowsyEvents = drowsyEvents;
        this.restlessness = restlessness;
    }

    // ----- results -----

    public boolean isFinished() {
        return attempts.size() >= questionsPerRound || lives <= 0;
    }

    public int getScore() {
        int score = 0;
        for (Attempt a : attempts) {
            if (a.isCorrect()) {
                score++;
            }
        }
        return score;
    }

    public int getAccuracyPercent() {
        if (attempts.isEmpty()) {
            return 0;
        }
        return getScore() * 100 / attempts.size();
    }

    /** Accuracy (%) of the attempts from index "from" (included) to "to" (excluded). */
    private double accuracyBetween(int from, int to) {
        if (to <= from) {
            return 0;
        }
        int correct = 0;
        for (int i = from; i < to; i++) {
            if (attempts.get(i).isCorrect()) {
                correct++;
            }
        }
        return correct * 100.0 / (to - from);
    }

    /** Average response time of answered (not timed-out) questions. */
    public double getAverageResponseTime() {
        int count = 0;
        long sum = 0;
        for (Attempt a : attempts) {
            if (!a.isTimedOut()) {
                sum += a.getResponseTimeMs();
                count++;
            }
        }
        return count == 0 ? 0 : (double) sum / count;
    }

    /**
     * How much the answer speed changes: standard deviation / average x 100 (coefficient of variation).
     * Big swings between fast and very slow answers can mean attention comes and goes.
     */
    public double getResponseVariability() {
        double average = getAverageResponseTime();
        int count = 0;
        double squares = 0;
        for (Attempt a : attempts) {
            if (!a.isTimedOut()) {
                double difference = a.getResponseTimeMs() - average;
                squares += difference * difference;
                count++;
            }
        }
        if (count < 3 || average == 0) {
            return 0;
        }
        return Math.sqrt(squares / count) / average * 100;
    }

    public int getImpulsiveCount() {
        int count = 0;
        for (Attempt a : attempts) {
            if (a.isImpulsive()) {
                count++;
            }
        }
        return count;
    }

    public int getTimeoutCount() {
        int count = 0;
        for (Attempt a : attempts) {
            if (a.isTimedOut()) {
                count++;
            }
        }
        return count;
    }

    /** Packs the round into the object we send to POST /api/sessions. */
    public SessionResultData toResult(Long studentId) {
        int total = attempts.size();
        int half = total / 2;

        SessionResultData result = new SessionResultData();
        result.setStudentId(studentId);
        result.setScore(getScore());
        result.setTotal(total);
        result.setBestStreak(bestStreak);
        result.setXpEarned(xp);
        result.setFinalLevel(level);
        result.setAvgResponseTime(getAverageResponseTime());
        result.setResponseVariability(getResponseVariability());
        result.setIdleEvents(idleEvents);
        result.setFocusLostEvents(focusLostEvents);
        result.setImpulsiveAnswers(getImpulsiveCount());
        result.setSlowAnswers(slowAnswers);
        result.setTimeouts(getTimeoutCount());
        result.setCompleted(isFinished()); // false = the player left before the end
        result.setCameraUsed(cameraUsed);
        result.setLookAwayEvents(lookAwayEvents);
        result.setTooCloseEvents(tooCloseEvents);
        result.setLookingPercent(lookingPercent);
        result.setBlinkRate(blinkRate);
        result.setYawns(yawns);
        result.setDrowsyEvents(drowsyEvents);
        result.setRestlessness(restlessness);
        // Every answer, in order: used for BKT and for the parent's question-by-question chart.
        for (int i = 0; i < attempts.size(); i++) {
            Attempt a = attempts.get(i);
            result.getAnswers().add(new AnswerRecordData(i + 1, a.getTopic(), a.isCorrect(),
                    a.getResponseTimeMs(), a.isTimedOut(), a.getLookingPercent()));
        }
        if (total >= 4) {
            result.setEarlyAccuracy(accuracyBetween(0, half));
            result.setLateAccuracy(accuracyBetween(half, total));
        } else {
            result.setEarlyAccuracy(getAccuracyPercent());
            result.setLateAccuracy(getAccuracyPercent());
        }
        return result; // accuracy, date and focus score are calculated by the server
    }

    public int getMultiplier() {
        if (streak >= 6) {
            return 3;
        }
        if (streak >= 3) {
            return 2;
        }
        return 1;
    }

    public int getQuestionsPerRound() { return questionsPerRound; }
    public int getLevel() { return level; }
    public int getLives() { return lives; }
    public int getStreak() { return streak; }
    public int getXp() { return xp; }
    public int getLastXpGained() { return lastXpGained; }
    public int getLastLevelChange() { return lastLevelChange; }
    public boolean wasLastSlow() { return lastWasSlow; }
    public int getFiftyFiftyLeft() { return fiftyFiftyLeft; }
    public int getHintsLeft() { return hintsLeft; }
    public int getAnsweredCount() { return attempts.size(); }
}
