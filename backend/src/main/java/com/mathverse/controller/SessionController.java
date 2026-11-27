package com.mathverse.controller;

import com.mathverse.dto.DashboardResponse;
import com.mathverse.entity.SessionResult;
import com.mathverse.service.SessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for session results:
 *   POST /api/sessions                 -> save one result
 *   GET  /api/students/{id}/sessions   -> list of results + a note for the parent
 * Concepts: controller layer, path variables, JSON request/response bodies.
 */
@RestController
@RequestMapping("/api")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/sessions")
    public SessionResult save(@RequestBody SessionResult result) {
        return sessionService.saveSession(result);
    }

    // @PathVariable = take the {id} part of the URL and put it in the "id" parameter.
    @GetMapping("/students/{id}/sessions")
    public DashboardResponse getSessions(@PathVariable Long id) {
        List<SessionResult> sessions = sessionService.getSessionsForStudent(id);
        String note = sessionService.buildDashboardNote(sessions);
        return new DashboardResponse(sessions, note);
    }
}
