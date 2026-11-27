package com.mathverse.client.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Client copy of a session result. Sent to POST /api/sessions and shown in the dashboard table.
 * Concepts: encapsulation; the TableView reads the getters by name (e.g. "score" -> getScore()).
 */
public class SessionResultData {

    private Long studentId;
    private String date;            // the server sends an ISO date string, e.g. "2026-11-27T19:55:52"
    private int score;
    private int total;
    private double accuracy;
    private double avgResponseTime;
    private int idleEvents;
    private int rushedAnswers;
    private int finalLevel;

    public SessionResultData() {
    }

    // Nicer date for the table: "2026-11-27 19:55". @JsonIgnore = do not send this to the server.
    @JsonIgnore
    public String getShortDate() {
        if (date == null || date.length() < 16) {
            return date;
        }
        return date.substring(0, 16).replace('T', ' ');
    }

    // Accuracy as a whole number, e.g. 87.5 -> "88%".
    @JsonIgnore
    public String getAccuracyText() {
        return Math.round(accuracy) + "%";
    }

    // Average response time in seconds, e.g. 3100 ms -> "3.1 s".
    @JsonIgnore
    public String getAvgTimeText() {
        return Math.round(avgResponseTime / 100.0) / 10.0 + " s";
    }

    public Long getStudentId() { return studentId; }
    public String getDate() { return date; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public double getAccuracy() { return accuracy; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public int getIdleEvents() { return idleEvents; }
    public int getRushedAnswers() { return rushedAnswers; }
    public int getFinalLevel() { return finalLevel; }

    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setDate(String date) { this.date = date; }
    public void setScore(int score) { this.score = score; }
    public void setTotal(int total) { this.total = total; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
    public void setAvgResponseTime(double avgResponseTime) { this.avgResponseTime = avgResponseTime; }
    public void setIdleEvents(int idleEvents) { this.idleEvents = idleEvents; }
    public void setRushedAnswers(int rushedAnswers) { this.rushedAnswers = rushedAnswers; }
    public void setFinalLevel(int finalLevel) { this.finalLevel = finalLevel; }
}
