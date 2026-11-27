package com.mathverse.client.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The server's answer after saving a round: XP earned, focus score, new badges and the updated player.
 * Concept: simple data class.
 */
public class SaveResult {

    private int xpEarned;
    private int focusScore;
    private boolean rankedUp;
    private List<String> newBadges = new ArrayList<>();
    private UserInfo user;

    public SaveResult() {
    }

    public int getXpEarned() { return xpEarned; }
    public int getFocusScore() { return focusScore; }
    public boolean isRankedUp() { return rankedUp; }
    public List<String> getNewBadges() { return newBadges; }
    public UserInfo getUser() { return user; }

    public void setXpEarned(int xpEarned) { this.xpEarned = xpEarned; }
    public void setFocusScore(int focusScore) { this.focusScore = focusScore; }
    public void setRankedUp(boolean rankedUp) { this.rankedUp = rankedUp; }
    public void setNewBadges(List<String> newBadges) { this.newBadges = newBadges; }
    public void setUser(UserInfo user) { this.user = user; }
}
