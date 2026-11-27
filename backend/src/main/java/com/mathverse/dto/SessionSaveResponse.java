package com.mathverse.dto;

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

    public SessionSaveResponse(int xpEarned, int focusScore, boolean rankedUp,
                               List<String> newBadges, UserResponse user) {
        this.xpEarned = xpEarned;
        this.focusScore = focusScore;
        this.rankedUp = rankedUp;
        this.newBadges = newBadges;
        this.user = user;
    }

    public int getXpEarned() { return xpEarned; }
    public int getFocusScore() { return focusScore; }
    public boolean isRankedUp() { return rankedUp; }
    public List<String> getNewBadges() { return newBadges; }
    public UserResponse getUser() { return user; }
}
