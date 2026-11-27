package com.mathverse.dto;

import com.mathverse.entity.SessionResult;

import java.util.List;

/**
 * JSON sent back after POST /api/sessions: the rewards for the round and the updated player.
 * Concept: DTO.
 */
public class SessionSaveResponse {

    private final int xpEarned;
    private final int focusScore;
    private final boolean rankedUp;
    private final List<String> newBadges; // titles of badges unlocked in this round
    private final UserResponse user;      // updated XP, rank and badges

    // What the focus score is made of (see AttentionService.calculateFocusScore)
    private final Integer focusOnTask;
    private final Integer focusConsistency;
    private final Integer focusCareful;
    private final Integer focusStamina;
    private final Integer focusAlertness;  // null without webcam
    private final String focusConfidence;

    public SessionSaveResponse(SessionResult round, boolean rankedUp, List<String> newBadges, UserResponse user) {
        this.xpEarned = round.getXpEarned();
        this.focusScore = round.getFocusScore();
        this.rankedUp = rankedUp;
        this.newBadges = newBadges;
        this.user = user;
        this.focusOnTask = round.getFocusOnTask();
        this.focusConsistency = round.getFocusConsistency();
        this.focusCareful = round.getFocusCareful();
        this.focusStamina = round.getFocusStamina();
        this.focusAlertness = round.getFocusAlertness();
        this.focusConfidence = round.getFocusConfidence();
    }

    public Integer getFocusOnTask() { return focusOnTask; }
    public Integer getFocusConsistency() { return focusConsistency; }
    public Integer getFocusCareful() { return focusCareful; }
    public Integer getFocusStamina() { return focusStamina; }
    public Integer getFocusAlertness() { return focusAlertness; }
    public String getFocusConfidence() { return focusConfidence; }

    public int getXpEarned() { return xpEarned; }
    public int getFocusScore() { return focusScore; }
    public boolean isRankedUp() { return rankedUp; }
    public List<String> getNewBadges() { return newBadges; }
    public UserResponse getUser() { return user; }
}
