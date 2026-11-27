package com.mathverse.client.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The logged-in user and their game progress, filled from the server's JSON.
 * Concepts: encapsulation; Jackson uses the empty constructor + setters to fill it.
 */
public class UserInfo {

    private Long id;
    private String username;
    private String role;            // "STUDENT" or "PARENT"
    private Long linkedStudentId;   // only for parents
    private int xp;
    private String rank;
    private int rankMinXp;
    private Integer nextRankXp;     // null when the top rank is reached
    private List<BadgeInfo> badges = new ArrayList<>();
    private SettingsData settings = new SettingsData();   // chosen by the parent

    public UserInfo() {
    }

    public boolean isParent() {
        return "PARENT".equals(role);
    }

    /** How far the student is towards the next rank, from 0.0 to 1.0. */
    public double getRankProgress() {
        if (nextRankXp == null) {
            return 1.0;
        }
        return (double) (xp - rankMinXp) / (nextRankXp - rankMinXp);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getLinkedStudentId() { return linkedStudentId; }
    public int getXp() { return xp; }
    public String getRank() { return rank; }
    public int getRankMinXp() { return rankMinXp; }
    public Integer getNextRankXp() { return nextRankXp; }
    public List<BadgeInfo> getBadges() { return badges; }
    public SettingsData getSettings() { return settings; }
    public void setSettings(SettingsData settings) { this.settings = settings; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }
    public void setLinkedStudentId(Long linkedStudentId) { this.linkedStudentId = linkedStudentId; }
    public void setXp(int xp) { this.xp = xp; }
    public void setRank(String rank) { this.rank = rank; }
    public void setRankMinXp(int rankMinXp) { this.rankMinXp = rankMinXp; }
    public void setNextRankXp(Integer nextRankXp) { this.nextRankXp = nextRankXp; }
    public void setBadges(List<BadgeInfo> badges) { this.badges = badges; }
}
