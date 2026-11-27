package com.mathverse.dto;

/**
 * One answer inside a saved round: which topic, and was it correct? Used to update BKT mastery.
 * Concept: DTO.
 */
public class AnswerRecord {

    private String topic;
    private boolean correct;

    public AnswerRecord() {
    }

    public AnswerRecord(String topic, boolean correct) {
        this.topic = topic;
        this.correct = correct;
    }

    public String getTopic() { return topic; }
    public boolean isCorrect() { return correct; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
