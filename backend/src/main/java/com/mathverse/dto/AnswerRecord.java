package com.mathverse.dto;

/**
 * One answer inside a saved round, sent by the client. Used to update BKT mastery and
 * stored as a QuestionResult for the parent's question-by-question chart.
 * Concept: DTO.
 */
public class AnswerRecord {

    private int questionNumber;      // 1, 2, 3 ...
    private String topic;
    private boolean correct;
    private long responseTimeMs;
    private boolean timedOut;
    private Double lookingPercent;   // webcam: % of this question spent looking at the screen (null = no camera)

    public AnswerRecord() {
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
