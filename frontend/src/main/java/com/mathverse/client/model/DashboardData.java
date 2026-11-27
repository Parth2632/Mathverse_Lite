package com.mathverse.client.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Response of GET /api/students/{id}/sessions: a list of sessions + a note for the parent.
 * Concepts: collections (List), encapsulation.
 */
public class DashboardData {

    private List<SessionResultData> sessions = new ArrayList<>();
    private String note;

    public DashboardData() {
    }

    public List<SessionResultData> getSessions() { return sessions; }
    public String getNote() { return note; }
    public void setSessions(List<SessionResultData> sessions) { this.sessions = sessions; }
    public void setNote(String note) { this.note = note; }
}
