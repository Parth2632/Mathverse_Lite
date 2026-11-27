package com.mathverse.client.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Response of GET /api/students/{id}/dashboard.
 * Concepts: collections (List), encapsulation.
 */
public class DashboardData {

    private UserInfo student;
    private List<SessionResultData> sessions = new ArrayList<>(); // newest first
    private AttentionProfileData profile;                         // null if no rounds yet
    private List<String> insights = new ArrayList<>();
    private List<TopicMasteryData> mastery = new ArrayList<>();

    public DashboardData() {
    }

    public List<TopicMasteryData> getMastery() { return mastery; }
    public void setMastery(List<TopicMasteryData> mastery) { this.mastery = mastery; }

    public UserInfo getStudent() { return student; }
    public List<SessionResultData> getSessions() { return sessions; }
    public AttentionProfileData getProfile() { return profile; }
    public List<String> getInsights() { return insights; }

    public void setStudent(UserInfo student) { this.student = student; }
    public void setSessions(List<SessionResultData> sessions) { this.sessions = sessions; }
    public void setProfile(AttentionProfileData profile) { this.profile = profile; }
    public void setInsights(List<String> insights) { this.insights = insights; }
}
