package com.mathverse.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

/**
 * The result of one practice session (8 questions) played by a student.
 * Concepts: ORM with JPA (one object = one table row), encapsulation.
 * Spring's Jackson library also converts this object to/from JSON automatically.
 */
@Entity
public class SessionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private LocalDateTime date;     // set by the server when the result is saved
    private int score;              // number of correct answers
    private int total;              // number of questions
    private double accuracy;        // percentage 0-100, calculated by the server
    private double avgResponseTime; // milliseconds
    private int idleEvents;         // how many times "Still with me?" was shown
    private int rushedAnswers;      // answered in under 1.5 s AND wrong
    private int finalLevel;         // difficulty level (1-3) at the end

    public SessionResult() {
    }

    public SessionResult(Long studentId, int score, int total, double avgResponseTime,
                         int idleEvents, int rushedAnswers, int finalLevel) {
        this.studentId = studentId;
        this.score = score;
        this.total = total;
        this.avgResponseTime = avgResponseTime;
        this.idleEvents = idleEvents;
        this.rushedAnswers = rushedAnswers;
        this.finalLevel = finalLevel;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public LocalDateTime getDate() { return date; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public double getAccuracy() { return accuracy; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public int getIdleEvents() { return idleEvents; }
    public int getRushedAnswers() { return rushedAnswers; }
    public int getFinalLevel() { return finalLevel; }

    public void setId(Long id) { this.id = id; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public void setScore(int score) { this.score = score; }
    public void setTotal(int total) { this.total = total; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
    public void setAvgResponseTime(double avgResponseTime) { this.avgResponseTime = avgResponseTime; }
    public void setIdleEvents(int idleEvents) { this.idleEvents = idleEvents; }
    public void setRushedAnswers(int rushedAnswers) { this.rushedAnswers = rushedAnswers; }
    public void setFinalLevel(int finalLevel) { this.finalLevel = finalLevel; }
}
