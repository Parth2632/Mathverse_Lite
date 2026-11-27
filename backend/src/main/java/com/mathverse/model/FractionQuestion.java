package com.mathverse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fractions.
 * Level 1: 3/8 + 1/8 (same denominator)   Level 2: 1/3 + 1/4   Level 3: 2/3 × 3/5
 * Concepts: inheritance, super(), overriding.
 */
public class FractionQuestion extends Question {

    private int n1;
    private int d1;
    private int n2;
    private int d2;
    private String symbol;
    private int answerNum;   // the answer in simplest form = answerNum / answerDen
    private int answerDen;
    private String mistake;  // the most common wrong answer

    public FractionQuestion(int level) {
        super(level);
        if (level == 1) {
            d1 = randomInt(4, 12);
            d2 = d1;
            n1 = randomInt(1, d1 - 2);
            n2 = randomInt(1, d1 - 1 - n1);
            symbol = "+";
            setAnswer(n1 + n2, d1);
            mistake = fraction(n1 + n2, d1 + d2); // added the denominators too
        } else if (level == 2) {
            d1 = randomInt(2, 6);
            do {
                d2 = randomInt(2, 7);
            } while (d2 == d1);
            n1 = randomInt(1, d1 - 1);
            n2 = randomInt(1, d2 - 1);
            symbol = "+";
            setAnswer(n1 * d2 + n2 * d1, d1 * d2);
            mistake = fraction(n1 + n2, d1 + d2); // added tops and bottoms
        } else {
            d1 = randomInt(2, 9);
            d2 = randomInt(2, 9);
            n1 = randomInt(1, d1 - 1);
            n2 = randomInt(1, d2 - 1);
            symbol = "×";
            setAnswer(n1 * n2, d1 * d2);
            mistake = fraction(n1 * d2, d1 * n2); // cross-multiplied (that is division!)
        }
    }

    private void setAnswer(int numerator, int denominator) {
        int divisor = gcd(numerator, denominator);
        answerNum = numerator / divisor;
        answerDen = denominator / divisor;
    }

    @Override
    public String getTopic() {
        return "Fractions";
    }

    @Override
    public String getText() {
        return n1 + "/" + d1 + "  " + symbol + "  " + n2 + "/" + d2 + "  = ?";
    }

    @Override
    public String getCorrectAnswer() {
        return fraction(answerNum, answerDen);
    }

    @Override
    public String getHint() {
        if (level == 1) {
            return "Same denominator: add the numerators and keep the denominator.";
        } else if (level == 2) {
            return "Make the denominators the same first (use the LCM), then add the numerators.";
        }
        return "Multiply top × top and bottom × bottom, then simplify.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        List<String> ideas = new ArrayList<>();
        ideas.add(mistake);
        ideas.add(fraction(answerNum + 1, answerDen));
        ideas.add(fraction(answerNum, answerDen + 1));
        ideas.add(fraction(answerNum + 2, answerDen));
        ideas.add(fraction(answerNum + 3, answerDen));
        return ideas;
    }
}
