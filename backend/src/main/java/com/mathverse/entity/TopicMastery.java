package com.mathverse.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * How well one student knows one topic, according to the BKT model (see BktService).
 * One row per (student, topic).
 * Concepts: ORM with JPA, encapsulation.
 */
@Entity
public class TopicMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private String topic;
    private double knowledge;  // P(L): probability (0..1) that the student has learned this topic
    private int attempts;
    private int correct;

    public TopicMastery() {
    }

    public TopicMastery(Long studentId, String topic, double knowledge) {
        this.studentId = studentId;
        this.topic = topic;
        this.knowledge = knowledge;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public String getTopic() { return topic; }
    public double getKnowledge() { return knowledge; }
    public int getAttempts() { return attempts; }
    public int getCorrect() { return correct; }

    public void setId(Long id) { this.id = id; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setKnowledge(double knowledge) { this.knowledge = knowledge; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public void setCorrect(int correct) { this.correct = correct; }
}
