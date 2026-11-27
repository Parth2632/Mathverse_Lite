package com.mathverse.model;

import java.util.List;

/**
 * Percentages.
 * Level 1: 25% of 120   Level 2: 35% of 80   Level 3: discount word problem
 * The numbers are chosen so that every answer is a whole number.
 * Concepts: inheritance, super(), overriding.
 */
public class PercentageQuestion extends Question {

    private static final int[] EASY_PERCENTS = {10, 25, 50};
    private static final int[] DISCOUNTS = {10, 20, 25, 30, 40, 50};

    private final int percent;
    private final int base;
    private final int answer;

    public PercentageQuestion(int level) {
        super(level);
        if (level == 1) {
            percent = EASY_PERCENTS[RANDOM.nextInt(EASY_PERCENTS.length)];
            base = 40 * randomInt(1, 6);
            answer = base * percent / 100;
        } else if (level == 2) {
            percent = 5 * randomInt(1, 19);   // 5%, 10%, ... 95%
            base = 20 * randomInt(1, 10);     // multiples of 20 keep the answer whole
            answer = base * percent / 100;
        } else {
            percent = DISCOUNTS[RANDOM.nextInt(DISCOUNTS.length)];
            base = 100 * randomInt(2, 12);
            answer = base - base * percent / 100; // price after the discount
        }
    }

    @Override
    public String getTopic() {
        return "Percentages";
    }

    @Override
    public String getText() {
        if (level == 3) {
            return "A game costs Rs. " + base + ". It has a " + percent + "% discount.\nWhat is the new price?";
        }
        return "What is " + percent + "% of " + base + "?";
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf(answer);
    }

    @Override
    public String getHint() {
        if (level == 1) {
            return "10% means divide by 10. 50% means half. 25% means a quarter.";
        } else if (level == 2) {
            return "Find 5% or 10% first, then build up to the percentage you need.";
        }
        return "Find the discount first, then subtract it from the price.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        if (level == 3) {
            int discount = base * percent / 100;
            return numberIdeas(answer, discount, base + discount, base - percent);
        }
        return numberIdeas(answer, answer * 10, base - answer, base + percent);
    }
}
