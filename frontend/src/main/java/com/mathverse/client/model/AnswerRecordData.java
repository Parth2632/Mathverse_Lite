package com.mathverse.client.model;

/**
 * One answer sent with the round result (topic + correct?), so the server can update BKT mastery.
 * Concept: simple data class.
 */
public class AnswerRecordData {

    private String topic;
    private boolean correct;

    public AnswerRecordData() {
    }

    public AnswerRecordData(String topic, boolean correct) {
        this.topic = topic;
        this.correct = correct;
    }

    public String getTopic() { return topic; }
    public boolean isCorrect() { return correct; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
