package com.mathverse.client.model;

/**
 * One answer sent with the round result. The server uses it to update BKT mastery
 * and to store the question-by-question data for the parent.
 * Concept: simple data class.
 */
public class AnswerRecordData {

    private int questionNumber;
    private String topic;
    private boolean correct;
    private long responseTimeMs;
    private boolean timedOut;
    private Double lookingPercent;   // webcam share for this question, null if no camera

    public AnswerRecordData() {
    }

    public AnswerRecordData(int questionNumber, String topic, boolean correct, long responseTimeMs,
                            boolean timedOut, Double lookingPercent) {
        this.questionNumber = questionNumber;
        this.topic = topic;
        this.correct = correct;
        this.responseTimeMs = responseTimeMs;
        this.timedOut = timedOut;
        this.lookingPercent = lookingPercent;
    }

    public int getQuestionNumber() { return questionNumber; }
    public String getTopic() { return topic; }
    public boolean isCorrect() { return correct; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isTimedOut() { return timedOut; }
    public Double getLookingPercent() { return lookingPercent; }

    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setCorrect(boolean correct) { this.correct = correct; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    public void setTimedOut(boolean timedOut) { this.timedOut = timedOut; }
    public void setLookingPercent(Double lookingPercent) { this.lookingPercent = lookingPercent; }
}
