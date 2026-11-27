package com.mathverse.entity;

import com.mathverse.dto.AnswerRecord;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The result of one round (up to 10 questions) played by a student, including the
 * attention signals measured during the round.
 * Concepts: ORM with JPA (one object = one table row), encapsulation.
 * Spring's Jackson library also converts this object to/from JSON automatically.
 */
@Entity
public class SessionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private LocalDateTime date;        // set by the server when the result is saved

    // ----- performance -----
    private int score;                 // correct answers
    private int total;                 // questions answered
    private double accuracy;           // percentage 0-100, calculated by the server
    private int bestStreak;            // most correct answers in a row
    private int xpEarned;
    private int finalLevel;            // difficulty level (1-3) at the end
    private Boolean completed;         // false = the player left early (Save & quit, Log out, closed the window)

    // ----- attention signals (measured by the client) -----
    private double avgResponseTime;    // milliseconds
    private double responseVariability; // how much answer speed changes (coefficient of variation, %)
    private int idleEvents;            // no mouse/keyboard input for 12 s
    private int focusLostEvents;       // the student switched to another window
    private int impulsiveAnswers;      // wrong AND answered in under 2 s
    private int slowAnswers;           // took more than 2x the usual time ("possible distraction")
    private int timeouts;              // the timer ran out
    private double earlyAccuracy;      // accuracy in the first half of the round
    private double lateAccuracy;       // accuracy in the second half of the round

    // ----- optional webcam tracker (MediaPipe helper) -----
    private boolean cameraUsed;        // false if the tracker was not running
    private int lookAwayEvents;        // eyes away / head turned / left for 2+ seconds
    private double lookingPercent;     // % of the time looking at the screen
    private double blinkRate;          // blinks per minute
    private int yawns;
    private int drowsyEvents;          // eyes closed for 1.5+ seconds
    private int restlessness;          // head movement score 0-100 (fidgeting)
    private int tooCloseEvents;        // sat too close to the screen for 3+ seconds

    // ----- calculated by the server (AttentionService) -----
    private int focusScore;            // 0-100
    // The five parts the focus score is built from (so it can be explained), and how sure we are.
    // Integer (not int): rounds saved before these columns existed have NULL here.
    private Integer focusOnTask;
    private Integer focusConsistency;
    private Integer focusCareful;
    private Integer focusStamina;
    private Integer focusAlertness;    // null when the webcam was not used
    private String focusConfidence;    // "Low", "Medium" or "High"

    // @Transient = NOT saved as a column. The client sends each answer's topic so BKT can update mastery.
    @Transient
    private List<AnswerRecord> answers = new ArrayList<>();

    public SessionResult() {
    }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    /** Old rounds (saved before this column existed) have null: they were always finished rounds. */
    public boolean isFinishedRound() { return !Boolean.FALSE.equals(completed); }

    public Integer getFocusOnTask() { return focusOnTask; }
    public Integer getFocusConsistency() { return focusConsistency; }
    public Integer getFocusCareful() { return focusCareful; }
    public Integer getFocusStamina() { return focusStamina; }
    public Integer getFocusAlertness() { return focusAlertness; }
    public String getFocusConfidence() { return focusConfidence; }
    public void setFocusOnTask(Integer focusOnTask) { this.focusOnTask = focusOnTask; }
    public void setFocusConsistency(Integer focusConsistency) { this.focusConsistency = focusConsistency; }
    public void setFocusCareful(Integer focusCareful) { this.focusCareful = focusCareful; }
    public void setFocusStamina(Integer focusStamina) { this.focusStamina = focusStamina; }
    public void setFocusAlertness(Integer focusAlertness) { this.focusAlertness = focusAlertness; }
    public void setFocusConfidence(String focusConfidence) { this.focusConfidence = focusConfidence; }

    public double getLookingPercent() { return lookingPercent; }
    public double getBlinkRate() { return blinkRate; }
    public int getYawns() { return yawns; }
    public int getDrowsyEvents() { return drowsyEvents; }
    public int getRestlessness() { return restlessness; }
    public int getTooCloseEvents() { return tooCloseEvents; }
    public void setLookingPercent(double lookingPercent) { this.lookingPercent = lookingPercent; }
    public void setBlinkRate(double blinkRate) { this.blinkRate = blinkRate; }
    public void setYawns(int yawns) { this.yawns = yawns; }
    public void setDrowsyEvents(int drowsyEvents) { this.drowsyEvents = drowsyEvents; }
    public void setRestlessness(int restlessness) { this.restlessness = restlessness; }
    public void setTooCloseEvents(int tooCloseEvents) { this.tooCloseEvents = tooCloseEvents; }

    public boolean isCameraUsed() { return cameraUsed; }
    public int getLookAwayEvents() { return lookAwayEvents; }
    public List<AnswerRecord> getAnswers() { return answers; }
    public void setCameraUsed(boolean cameraUsed) { this.cameraUsed = cameraUsed; }
    public void setLookAwayEvents(int lookAwayEvents) { this.lookAwayEvents = lookAwayEvents; }
    public void setAnswers(List<AnswerRecord> answers) { this.answers = answers; }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public LocalDateTime getDate() { return date; }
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

    public void setId(Long id) { this.id = id; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setDate(LocalDateTime date) { this.date = date; }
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
