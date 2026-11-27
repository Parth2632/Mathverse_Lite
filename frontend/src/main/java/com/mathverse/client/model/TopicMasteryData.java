package com.mathverse.client.model;

/**
 * BKT mastery of one topic, e.g. {"topic":"Fractions","percent":49,"attempts":7,"status":"Learning"}.
 * Concept: simple data class.
 */
public class TopicMasteryData {

    private String topic;
    private int percent;
    private int attempts;
    private String status;

    public TopicMasteryData() {
    }

    public String getTopic() { return topic; }
    public int getPercent() { return percent; }
    public int getAttempts() { return attempts; }
    public String getStatus() { return status; }

    public void setTopic(String topic) { this.topic = topic; }
    public void setPercent(int percent) { this.percent = percent; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public void setStatus(String status) { this.status = status; }
}
