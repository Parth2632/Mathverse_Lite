package com.mathverse.dto;

import com.mathverse.entity.QuestionResult;
import com.mathverse.entity.SessionResult;

import java.util.List;

/**
 * JSON sent for GET /api/students/{id}/dashboard: the child's progress, every round,
 * the attention profile, plain-language insights and BKT topic mastery.
 * Concepts: DTO, collections (List).
 */
public class DashboardResponse {

    private final UserResponse student;
    private final List<SessionResult> sessions;
    private final AttentionProfile profile; // null when there are no rounds yet
    private final List<String> insights;
    private final List<TopicMasteryResponse> mastery;
    private Integer attentionScore;                 // one overall number 0-100 (null = no rounds yet)
    private String summary;                         // plain-language summary for the parent
    private List<QuestionResult> latestQuestions;   // the newest round, question by question

    public DashboardResponse(UserResponse student, List<SessionResult> sessions, AttentionProfile profile,
                             List<String> insights, List<TopicMasteryResponse> mastery) {
        this.student = student;
        this.sessions = sessions;
        this.profile = profile;
        this.insights = insights;
        this.mastery = mastery;
    }

    public UserResponse getStudent() { return student; }
    public List<SessionResult> getSessions() { return sessions; }
    public AttentionProfile getProfile() { return profile; }
    public List<String> getInsights() { return insights; }
    public List<TopicMasteryResponse> getMastery() { return mastery; }
    public Integer getAttentionScore() { return attentionScore; }
    public String getSummary() { return summary; }
    public List<QuestionResult> getLatestQuestions() { return latestQuestions; }

    public void setAttentionScore(Integer attentionScore) { this.attentionScore = attentionScore; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setLatestQuestions(List<QuestionResult> latestQuestions) { this.latestQuestions = latestQuestions; }
}
