package com.mathverse.client.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One multiple-choice question received from GET /api/questions/next.
 * Concepts: simple data class (encapsulation), collections.
 */
public class QuestionData {

    private String topic;
    private String text;
    private List<String> options = new ArrayList<>();
    private int correctIndex;
    private String hint;
    private int level;

    public QuestionData() {
    }

    public String getCorrectAnswer() {
        return options.get(correctIndex);
    }

    public String getTopic() { return topic; }
    public String getText() { return text; }
    public List<String> getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public String getHint() { return hint; }
    public int getLevel() { return level; }

    public void setTopic(String topic) { this.topic = topic; }
    public void setText(String text) { this.text = text; }
    public void setOptions(List<String> options) { this.options = options; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }
    public void setHint(String hint) { this.hint = hint; }
    public void setLevel(int level) { this.level = level; }
}
