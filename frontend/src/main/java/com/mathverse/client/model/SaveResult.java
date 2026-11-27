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
    // what the focus score is made of (0-100 each), and how sure we are
    private Integer focusOnTask;
    private Integer focusConsistency;
    private Integer focusCareful;
    private Integer focusStamina;
    private Integer focusAlertness;   // null without webcam
    private String focusConfidence;   // Low / Medium / High

    public SaveResult() {
    }

    public int getXpEarned() { return xpEarned; }
    public int getFocusScore() { return focusScore; }
    public boolean isRankedUp() { return rankedUp; }
    public List<String> getNewBadges() { return newBadges; }
    public UserInfo getUser() { return user; }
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

    public void setXpEarned(int xpEarned) { this.xpEarned = xpEarned; }
    public void setFocusScore(int focusScore) { this.focusScore = focusScore; }
    public void setRankedUp(boolean rankedUp) { this.rankedUp = rankedUp; }
    public void setNewBadges(List<String> newBadges) { this.newBadges = newBadges; }
    public void setUser(UserInfo user) { this.user = user; }
}
