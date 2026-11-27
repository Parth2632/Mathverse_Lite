package com.mathverse.controller;

import com.mathverse.dto.DashboardResponse;
import com.mathverse.dto.SessionSaveResponse;
import com.mathverse.dto.TopicMasteryResponse;
import com.mathverse.entity.QuestionResult;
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
 * REST endpoints for rounds:
 *   POST /api/sessions                  -> save one round, returns XP / badges / focus score
 *   GET  /api/students/{id}/dashboard   -> everything the parent dashboard needs
 *   GET  /api/students/{id}/mastery     -> BKT mastery per topic
 *   GET  /api/sessions/{id}/questions   -> one round, question by question
 * Concepts: controller layer, path variables, JSON request/response bodies.
 * (A real app would also check that the logged-in parent is allowed to see this student.)
 */
@RestController
@RequestMapping("/api")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/sessions")
    public SessionSaveResponse save(@RequestBody SessionResult result) {
        return sessionService.saveSession(result);
    }

    // @PathVariable = take the {id} part of the URL and put it in the "id" parameter.
    @GetMapping("/students/{id}/dashboard")
    public DashboardResponse dashboard(@PathVariable Long id) {
        return sessionService.getDashboard(id);
    }

    // Every question of one round (for the question-by-question chart).
    @GetMapping("/sessions/{id}/questions")
    public List<QuestionResult> questions(@PathVariable Long id) {
        return sessionService.getQuestions(id);
    }

    // BKT mastery of every topic, used by the student's "skill map".
    @GetMapping("/students/{id}/mastery")
    public List<TopicMasteryResponse> mastery(@PathVariable Long id) {
        return sessionService.getMastery(id);
    }
}
