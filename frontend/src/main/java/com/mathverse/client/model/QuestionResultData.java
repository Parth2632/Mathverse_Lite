package com.mathverse.client.model;

/**
 * One question of a round, from GET /api/sessions/{id}/questions:
 * topic, right or wrong, time taken, webcam share and BKT mastery right after the answer.
 * Concept: simple data class.
 */
public class QuestionResultData {

    private int questionNumber;
    private String topic;
    private boolean correct;
    private long responseTimeMs;
    private boolean timedOut;
    private Double lookingPercent;  // null when the webcam was off
    private int masteryAfter;

    public QuestionResultData() {
    }

    public int getQuestionNumber() { return questionNumber; }
    public String getTopic() { return topic; }
    public boolean isCorrect() { return correct; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isTimedOut() { return timedOut; }
    public Double getLookingPercent() { return lookingPercent; }
    public int getMasteryAfter() { return masteryAfter; }

    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setCorrect(boolean correct) { this.correct = correct; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    public void setTimedOut(boolean timedOut) { this.timedOut = timedOut; }
    public void setLookingPercent(Double lookingPercent) { this.lookingPercent = lookingPercent; }
    public void setMasteryAfter(int masteryAfter) { this.masteryAfter = masteryAfter; }
}
