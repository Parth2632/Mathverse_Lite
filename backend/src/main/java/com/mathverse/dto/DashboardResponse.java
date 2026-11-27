package com.mathverse.dto;

import com.mathverse.entity.SessionResult;

import java.util.List;

/**
 * JSON sent for GET /api/students/{id}/dashboard: the child's progress, every round,
 * the attention profile and a list of plain-language insights for the parent.
 * Concepts: DTO, collections (List).
 */
public class DashboardResponse {

    private final UserResponse student;
    private final List<SessionResult> sessions;
    private final AttentionProfile profile; // null when there are no rounds yet
    private final List<String> insights;

    public DashboardResponse(UserResponse student, List<SessionResult> sessions,
                             AttentionProfile profile, List<String> insights) {
        this.student = student;
        this.sessions = sessions;
        this.profile = profile;
        this.insights = insights;
    }

    public UserResponse getStudent() { return student; }
    public List<SessionResult> getSessions() { return sessions; }
    public AttentionProfile getProfile() { return profile; }
    public List<String> getInsights() { return insights; }
}
