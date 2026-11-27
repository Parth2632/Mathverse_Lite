package com.mathverse.dto;

import com.mathverse.entity.SessionResult;

import java.util.List;

/**
 * JSON sent for GET /api/students/{id}/sessions: the list of sessions + a short note for the parent.
 * Concepts: DTO, collections (List).
 */
public class DashboardResponse {

    private final List<SessionResult> sessions;
    private final String note;

    public DashboardResponse(List<SessionResult> sessions, String note) {
        this.sessions = sessions;
        this.note = note;
    }

    public List<SessionResult> getSessions() { return sessions; }
    public String getNote() { return note; }
}
