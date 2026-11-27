package com.mathverse.client.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

/**
 * Client copy of one round's result. Sent to POST /api/sessions and shown in the parent's table.
 * Concepts: encapsulation; the TableView reads the getters by name (e.g. "focusScore" -> getFocusScore()).
 */
public class SessionResultData {

    private Long id;                   // the round's id (to load its questions)
    private Long studentId;
    private String date;               // ISO date string from the server, e.g. "2026-11-27T19:55:52"
    private int score;
    private int total;
    private double accuracy;
    private int bestStreak;
    private int xpEarned;
    private int finalLevel;
    private double avgResponseTime;
    private double responseVariability;
    private int idleEvents;
    private int focusLostEvents;
    private int impulsiveAnswers;
    private int slowAnswers;
    private int timeouts;
    private double earlyAccuracy;
    private double lateAccuracy;
    private int focusScore;
    private boolean cameraUsed;
    private int lookAwayEvents;
    private List<AnswerRecordData> answers = new ArrayList<>();
    private Boolean completed;         // false = left early (null for old rounds = finished)
    private int tooCloseEvents;
    private double lookingPercent;
    private double blinkRate;
    private int yawns;
    private int drowsyEvents;
    private int restlessness;

    public SessionResultData() {
    }

    // Webcam columns show "-" when the tracker was not running during that round.
    @JsonIgnore
    public String getLookingText() {
        return cameraUsed ? Math.round(lookingPercent) + "%" : "-";
    }

    @JsonIgnore
    public String getRestlessText() {
        return cameraUsed ? String.valueOf(restlessness) : "-";
    }

    @JsonIgnore
    public String getTiredText() {
        return cameraUsed ? (drowsyEvents + yawns) + "" : "-";
    }

    @JsonIgnore
    public String getStatusText() {
        return Boolean.FALSE.equals(completed) ? "Left early" : "Finished";
    }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public int getTooCloseEvents() { return tooCloseEvents; }
    public double getLookingPercent() { return lookingPercent; }
    public double getBlinkRate() { return blinkRate; }
    public int getYawns() { return yawns; }
    public int getDrowsyEvents() { return drowsyEvents; }
    public int getRestlessness() { return restlessness; }
    public void setTooCloseEvents(int tooCloseEvents) { this.tooCloseEvents = tooCloseEvents; }
    public void setLookingPercent(double lookingPercent) { this.lookingPercent = lookingPercent; }
    public void setBlinkRate(double blinkRate) { this.blinkRate = blinkRate; }
    public void setYawns(int yawns) { this.yawns = yawns; }
    public void setDrowsyEvents(int drowsyEvents) { this.drowsyEvents = drowsyEvents; }
    public void setRestlessness(int restlessness) { this.restlessness = restlessness; }

    // "-" when the webcam tracker was not running during that round.
    @JsonIgnore
    public String getLookAwayText() {
        return cameraUsed ? String.valueOf(lookAwayEvents) : "-";
    }

    public boolean isCameraUsed() { return cameraUsed; }
    public int getLookAwayEvents() { return lookAwayEvents; }
    public List<AnswerRecordData> getAnswers() { return answers; }
    public void setCameraUsed(boolean cameraUsed) { this.cameraUsed = cameraUsed; }
    public void setLookAwayEvents(int lookAwayEvents) { this.lookAwayEvents = lookAwayEvents; }
    public void setAnswers(List<AnswerRecordData> answers) { this.answers = answers; }

    // ----- nicer text for the table. @JsonIgnore = do not send these to the server. -----

    @JsonIgnore
    public String getShortDate() {
        if (date == null || date.length() < 16) {
            return date;
        }
        return date.substring(0, 16).replace('T', ' ');
    }

    @JsonIgnore
    public String getScoreText() {
        return score + "/" + total;
    }

    @JsonIgnore
    public String getAccuracyText() {
        return Math.round(accuracy) + "%";
    }

    @JsonIgnore
    public String getAvgTimeText() {
        return Math.round(avgResponseTime / 100.0) / 10.0 + " s";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public String getDate() { return date; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public double getAccuracy() { return accuracy; }
    public int getBestStreak() { return bestStreak; }
    public int getXpEarned() { return xpEarned; }
    public int getFinalLevel() { return finalLevel; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public double getResponseVariability() { return responseVariability; }
    public int getIdleEvents() { return idleEvents; }
    public int getFocusLostEvents() { return focusLostEvents; }
    public int getImpulsiveAnswers() { return impulsiveAnswers; }
    public int getSlowAnswers() { return slowAnswers; }
    public int getTimeouts() { return timeouts; }
    public double getEarlyAccuracy() { return earlyAccuracy; }
    public double getLateAccuracy() { return lateAccuracy; }
    public int getFocusScore() { return focusScore; }

    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setDate(String date) { this.date = date; }
    public void setScore(int score) { this.score = score; }
    public void setTotal(int total) { this.total = total; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }
    public void setXpEarned(int xpEarned) { this.xpEarned = xpEarned; }
    public void setFinalLevel(int finalLevel) { this.finalLevel = finalLevel; }
    public void setAvgResponseTime(double avgResponseTime) { this.avgResponseTime = avgResponseTime; }
    public void setResponseVariability(double responseVariability) { this.responseVariability = responseVariability; }
    public void setIdleEvents(int idleEvents) { this.idleEvents = idleEvents; }
    public void setFocusLostEvents(int focusLostEvents) { this.focusLostEvents = focusLostEvents; }
    public void setImpulsiveAnswers(int impulsiveAnswers) { this.impulsiveAnswers = impulsiveAnswers; }
    public void setSlowAnswers(int slowAnswers) { this.slowAnswers = slowAnswers; }
    public void setTimeouts(int timeouts) { this.timeouts = timeouts; }
    public void setEarlyAccuracy(double earlyAccuracy) { this.earlyAccuracy = earlyAccuracy; }
    public void setLateAccuracy(double lateAccuracy) { this.lateAccuracy = lateAccuracy; }
    public void setFocusScore(int focusScore) { this.focusScore = focusScore; }
}
