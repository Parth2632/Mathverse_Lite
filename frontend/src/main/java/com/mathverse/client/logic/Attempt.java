package com.mathverse.client.logic;

/**
 * One answer given by the student: was it correct, how long did it take, was it rushed?
 * Concepts: encapsulation (private final fields, only getters), constructor logic.
 */
public class Attempt {

    // Under 1.5 seconds AND wrong = probably answered without really reading the question.
    public static final long RUSHED_LIMIT_MS = 1500;

    private final boolean correct;
    private final long responseTimeMs;
    private final boolean rushed;

    public Attempt(boolean correct, long responseTimeMs) {
        this.correct = correct;
        this.responseTimeMs = responseTimeMs;
        this.rushed = responseTimeMs < RUSHED_LIMIT_MS && !correct;
    }

    public boolean isCorrect() { return correct; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isRushed() { return rushed; }
}
