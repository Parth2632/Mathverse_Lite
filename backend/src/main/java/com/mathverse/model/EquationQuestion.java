package com.mathverse.model;

import java.util.List;

/**
 * Simple linear equations.
 * Level 1: x + 7 = 15   Level 2: 4x = 28   Level 3: 3x + 5 = 26
 * We first pick the answer x, then build the equation from it, so x is always a whole number.
 * Concepts: inheritance, super(), overriding.
 */
public class EquationQuestion extends Question {

    private final int x;
    private final String text;
    private final int mistake;

    public EquationQuestion(int level) {
        super(level);
        if (level == 1) {
            x = randomInt(2, 20);
            int a = randomInt(2, 20);
            text = "Solve for x:   x + " + a + " = " + (x + a);
            mistake = x + 2 * a;           // added instead of subtracting
        } else if (level == 2) {
            x = randomInt(2, 12);
            int a = randomInt(2, 9);
            text = "Solve for x:   " + a + "x = " + (a * x);
            mistake = a * x - a;           // subtracted instead of dividing
        } else {
            x = randomInt(2, 10);
            int a = randomInt(2, 9);
            int b = randomInt(1, 15);
            text = "Solve for x:   " + a + "x + " + b + " = " + (a * x + b);
            mistake = a * x;               // forgot to divide by a
        }
    }

    @Override
    public String getTopic() {
        return "Equations";
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(x);
    }

    @Override
    public String getHint() {
        if (level == 1) {
            return "Do the opposite: subtract the number from both sides.";
        } else if (level == 2) {
            return "Divide both sides by the number in front of x.";
        }
        return "First subtract the number from both sides, then divide by the number in front of x.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        return numberIdeas(x, mistake);
    }
}
