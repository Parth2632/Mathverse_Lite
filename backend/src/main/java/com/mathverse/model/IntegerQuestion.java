package com.mathverse.model;

import java.util.List;

/**
 * Integers (negative numbers).
 * Level 1: (-7) + 4    Level 2: 5 - (-3)    Level 3: (-6) x 4
 * Concepts: inheritance, super(), overriding.
 */
public class IntegerQuestion extends Question {

    private final int a;
    private final int b;
    private final String symbol;
    private final int answer;

    public IntegerQuestion(int level) {
        super(level);
        if (level == 1) {
            a = randomInt(-15, -2);
            b = randomInt(2, 15);
            symbol = "+";
            answer = a + b;
        } else if (level == 2) {
            a = randomInt(-12, 12);
            b = randomInt(-12, -2);
            symbol = "-";
            answer = a - b;
        } else {
            a = randomInt(-9, -2);
            b = randomInt(2, 9) * (RANDOM.nextBoolean() ? 1 : -1);
            symbol = "×";
            answer = a * b;
        }
    }

    // Negative numbers are shown in brackets, e.g. (-5)
    private String show(int n) {
        return n < 0 ? "(" + n + ")" : String.valueOf(n);
    }

    @Override
    public String getTopic() {
        return "Integers";
    }

    @Override
    public String getText() {
        return show(a) + " " + symbol + " " + show(b) + " = ?";
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(answer);
    }

    @Override
    public String getHint() {
        if (symbol.equals("+")) {
            return "Different signs? Find the difference and keep the sign of the bigger number.";
        } else if (symbol.equals("-")) {
            return "Subtracting a negative is the same as adding: a - (-b) = a + b.";
        }
        return "Negative × positive = negative. Negative × negative = positive.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        if (symbol.equals("-")) {
            return numberIdeas(answer, a + b, -answer); // a + b: forgot that minus a negative is plus
        }
        return numberIdeas(answer, -answer, Math.abs(a) + Math.abs(b)); // sign mistakes
    }
}
