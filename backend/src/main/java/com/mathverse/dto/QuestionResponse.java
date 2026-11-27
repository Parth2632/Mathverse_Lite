package com.mathverse.dto;

import com.mathverse.model.Question;

import java.util.List;

/**
 * JSON sent for GET /api/questions/next, e.g.
 * {"topic":"Fractions","text":"1/3 + 1/4 = ?","options":["7/12","2/7","1/2","8/12"],"correctIndex":0,...}
 * The correct index is sent so the client can give instant feedback without waiting for the server.
 * (A real exam app would check answers on the server instead.)
 * Concepts: DTO, collections.
 */
public class QuestionResponse {

    private final String topic;
    private final String text;
    private final List<String> options;
    private final int correctIndex;
    private final String hint;
    private final int level;

    public QuestionResponse(Question question, int level) {
        this.topic = question.getTopic();
        this.text = question.getText();
        this.options = question.getOptions();
        this.correctIndex = options.indexOf(question.getCorrectAnswer());
        this.hint = question.getHint();
        this.level = level;
    }

    public String getTopic() { return topic; }
    public String getText() { return text; }
    public List<String> getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public String getHint() { return hint; }
    public int getLevel() { return level; }
}
