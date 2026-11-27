package com.mathverse.client.model;

/**
 * One question received from GET /api/questions/next, e.g. {"text":"3 + 4 = ?","answer":7}.
 * Concept: simple data class (encapsulation).
 */
public class QuestionData {

    private String text;
    private int answer;

    public QuestionData() {
    }

    public String getText() { return text; }
    public int getAnswer() { return answer; }
    public void setText(String text) { this.text = text; }
    public void setAnswer(int answer) { this.answer = answer; }
}
