package com.mathverse.dto;

/**
 * JSON sent for GET /api/questions/next, e.g. {"text":"3 + 4 = ?","answer":7}.
 * The answer is sent so the client can give instant feedback.
 * (A real exam app would check answers on the server instead.)
 * Concept: DTO.
 */
public class QuestionResponse {

    private final String text;
    private final int answer;

    public QuestionResponse(String text, int answer) {
        this.text = text;
        this.answer = answer;
    }

    public String getText() { return text; }
    public int getAnswer() { return answer; }
}
