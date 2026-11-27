package com.mathverse.dto;

/**
 * Mastery of one topic as shown in the "skill map": percent known + a friendly status.
 * Concept: DTO.
 */
public class TopicMasteryResponse {

    private final String topic;
    private final int percent;    // BKT knowledge probability as 0-100
    private final int attempts;
    private final String status;  // "Not started", "Learning", "Getting there", "Mastered"

    public TopicMasteryResponse(String topic, int percent, int attempts, String status) {
        this.topic = topic;
        this.percent = percent;
        this.attempts = attempts;
        this.status = status;
    }

    public String getTopic() { return topic; }
    public int getPercent() { return percent; }
    public int getAttempts() { return attempts; }
    public String getStatus() { return status; }
}
