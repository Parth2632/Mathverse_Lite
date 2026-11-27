package com.mathverse.client.logic;

/**
 * One answer given by the student.
 * Concepts: encapsulation (private final fields, only getters), constructor logic.
 */
public class Attempt {

    // Wrong AND faster than 2 seconds = probably clicked without reading all the options.
    public static final long IMPULSIVE_LIMIT_MS = 2000;

    private final boolean correct;
    private final long responseTimeMs;
    private final boolean timedOut;
    private final boolean usedHint;
    private final boolean impulsive;
    private final String topic;
    private final Double lookingPercent; // webcam: % looking at the screen during this question (null = no camera)

    public Attempt(String topic, boolean correct, long responseTimeMs, boolean timedOut, boolean usedHint,
                   Double lookingPercent) {
        this.topic = topic;
        this.lookingPercent = lookingPercent;
        this.correct = correct;
        this.responseTimeMs = responseTimeMs;
        this.timedOut = timedOut;
        this.usedHint = usedHint;
        this.impulsive = !correct && !timedOut && responseTimeMs < IMPULSIVE_LIMIT_MS;
    }

    public String getTopic() { return topic; }
    public Double getLookingPercent() { return lookingPercent; }
    public boolean isCorrect() { return correct; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isTimedOut() { return timedOut; }
    public boolean isUsedHint() { return usedHint; }
    public boolean isImpulsive() { return impulsive; }
}
