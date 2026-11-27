package com.mathverse.controller;

import com.mathverse.dto.QuestionResponse;
import com.mathverse.model.Question;
import com.mathverse.service.QuestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint that gives the next question: GET /api/questions/next?level=2&studentId=1
 * (studentId is optional; with it, BKT picks a topic the student needs to practise.)
 * Concepts: controller layer, query parameters, polymorphism (works with any Question subclass).
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // @GetMapping = handle HTTP GET. @RequestParam = read "?level=N" from the URL.
    @GetMapping("/next")
    public QuestionResponse next(@RequestParam(defaultValue = "1") int level,
                                 @RequestParam(required = false) Long studentId) {
        Question question = questionService.generateQuestion(level, studentId);
        // getText(), getOptions() etc. run the subclass's own version (polymorphism).
        return new QuestionResponse(question, Math.max(1, Math.min(3, level)));
    }
}
