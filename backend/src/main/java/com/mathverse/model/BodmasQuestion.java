package com.mathverse.model;

import java.util.List;

/**
 * Order of operations (BODMAS).
 * Level 1: 6 + 4 × 3   Level 2: 30 - 4 × 5   Level 3: (3 + 5) × 4 - 12 ÷ 3
 * The main wrong answer is what you get by working simply from left to right.
 * Concepts: inheritance, super(), overriding.
 */
public class BodmasQuestion extends Question {

    private final String text;
    private final int answer;
    private final int leftToRightMistake;

    public BodmasQuestion(int level) {
        super(level);
        if (level == 1) {
            int a = randomInt(2, 20);
            int b = randomInt(2, 9);
            int c = randomInt(2, 9);
            text = a + " + " + b + " × " + c + " = ?";
            answer = a + b * c;
            leftToRightMistake = (a + b) * c;
        } else if (level == 2) {
            int b = randomInt(2, 9);
            int c = randomInt(2, 9);
            int a = b * c + randomInt(1, 20);  // keeps the answer positive
            text = a + " - " + b + " × " + c + " = ?";
            answer = a - b * c;
            leftToRightMistake = (a - b) * c;
        } else {
            int a = randomInt(2, 9);
            int b = randomInt(2, 9);
            int c = randomInt(2, 5);
            int e = randomInt(2, 5);
            int d = e * randomInt(2, 6);       // d is divisible by e
            text = "(" + a + " + " + b + ") × " + c + " - " + d + " ÷ " + e + " = ?";
            answer = (a + b) * c - d / e;
            leftToRightMistake = ((a + b) * c - d) / e;
        }
    }

    @Override
    public String getTopic() {
        return "BODMAS";
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(answer);
    }

    @Override
    public String getHint() {
        if (level == 3) {
            return "Brackets first, then ÷ and ×, then + and -.";
        }
        return "BODMAS: do the × before the + or -.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        return numberIdeas(answer, leftToRightMistake, answer + 10);
    }
}
