package com.mathverse.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * One answered question inside a round: what happened and what the models said at that moment.
 * Many QuestionResult rows belong to one SessionResult (linked by sessionId).
 * Concepts: ORM with JPA, a "one-to-many" relationship kept simple with a foreign-key column.
 */
@Entity
public class QuestionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;          // which round this question belongs to
    private int questionNumber;
    private String topic;
    private boolean correct;
    private long responseTimeMs;
    private boolean timedOut;
    private Double lookingPercent;   // webcam: % looking at the screen during this question (null = no camera)
    private int masteryAfter;        // BKT: mastery % of this topic right after this answer

    public QuestionResult() {
    }

    public Long getId() { return id; }
    public Long getSessionId() { return sessionId; }
    public int getQuestionNumber() { return questionNumber; }
    public String getTopic() { return topic; }
    public boolean isCorrect() { return correct; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public boolean isTimedOut() { return timedOut; }
    public Double getLookingPercent() { return lookingPercent; }
    public int getMasteryAfter() { return masteryAfter; }

    public void setId(Long id) { this.id = id; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setCorrect(boolean correct) { this.correct = correct; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    public void setTimedOut(boolean timedOut) { this.timedOut = timedOut; }
    public void setLookingPercent(Double lookingPercent) { this.lookingPercent = lookingPercent; }
    public void setMasteryAfter(int masteryAfter) { this.masteryAfter = masteryAfter; }
}
