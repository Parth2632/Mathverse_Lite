package com.mathverse.client.logic;

import com.mathverse.client.model.SessionResultData;

import java.util.ArrayList;
import java.util.List;

/**
 * The rules of one practice session (8 questions). Contains NO user-interface code.
 * Concepts: encapsulation, collections (ArrayList of Attempt), simple rule-based adaptivity.
 *
 * Adaptive difficulty is a fixed RULE, not machine learning:
 *   - 3 correct in a row -> level up   (max 3)
 *   - 2 wrong in a row   -> level down (min 1)
 */
public class QuizSession {

    public static final int QUESTIONS_PER_SESSION = 8;

    private final List<Attempt> attempts = new ArrayList<>();
    private int level = 1;
    private int streak = 0;         // correct answers in a row (shown on screen)
    private int wrongInARow = 0;
    private int idleEvents = 0;
    private int possibleDistractions = 0;
    private boolean lastWasPossibleDistraction = false;

    /** Turns the typed text into a number, or throws InvalidAnswerException. */
    public static int parseAnswer(String text) throws InvalidAnswerException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidAnswerException("Please type an answer first.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidAnswerException("Please type numbers only.");
        }
    }

    /** Records one answer, updates the streak and the difficulty level. */
    public Attempt recordAnswer(boolean correct, long responseTimeMs) {
        // "Possible distraction" = much slower than usual (more than 2x the average so far).
        // We check BEFORE adding the new attempt, so it is compared with earlier answers.
        lastWasPossibleDistraction = !attempts.isEmpty() && responseTimeMs > 2 * getAverageResponseTime();
        if (lastWasPossibleDistraction) {
            possibleDistractions++;
        }

        Attempt attempt = new Attempt(correct, responseTimeMs);
        attempts.add(attempt);

        if (correct) {
            streak++;
            wrongInARow = 0;
            if (streak % 3 == 0 && level < 3) {
                level++; // 3, 6, 9... correct in a row -> level up
            }
        } else {
            streak = 0;
            wrongInARow++;
            if (wrongInARow == 2) {
                if (level > 1) {
                    level--;
                }
                wrongInARow = 0;
            }
        }
        return attempt;
    }

    public void addIdleEvent() {
        idleEvents++;
    }

    public boolean isFinished() {
        return attempts.size() >= QUESTIONS_PER_SESSION;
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

    public int getRushedCount() {
        int count = 0;
        for (Attempt a : attempts) {
            if (a.isRushed()) {
                count++;
            }
        }
        return count;
    }

    public double getAverageResponseTime() {
        if (attempts.isEmpty()) {
            return 0;
        }
        long sum = 0;
        for (Attempt a : attempts) {
            sum += a.getResponseTimeMs();
        }
        return (double) sum / attempts.size();
    }

    /** Packs the session into the object we send to POST /api/sessions. */
    public SessionResultData toResult(Long studentId) {
        SessionResultData result = new SessionResultData();
        result.setStudentId(studentId);
        result.setScore(getScore());
        result.setTotal(attempts.size());
        result.setAvgResponseTime(getAverageResponseTime());
        result.setIdleEvents(idleEvents);
        result.setRushedAnswers(getRushedCount());
        result.setFinalLevel(level);
        return result; // accuracy and date are calculated by the server
    }

    public int getLevel() { return level; }
    public int getStreak() { return streak; }
    public int getQuestionNumber() { return attempts.size() + 1; }
    public int getIdleEvents() { return idleEvents; }
    public int getPossibleDistractions() { return possibleDistractions; }
    public boolean wasLastPossibleDistraction() { return lastWasPossibleDistraction; }
}
