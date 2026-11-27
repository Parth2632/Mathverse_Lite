package com.mathverse.model;

import java.util.List;

/**
 * HCF and LCM.
 * Level 1: HCF of 12 and 18   Level 2: LCM of 6 and 8   Level 3: LCM of 4, 6 and 9
 * Concepts: inheritance, super(), overriding.
 */
public class LcmHcfQuestion extends Question {

    private final String text;
    private final int answer;
    private final int mistake1;
    private final int mistake2;

    public LcmHcfQuestion(int level) {
        super(level);
        if (level == 1) {
            int common = randomInt(2, 9);
            int a = common * randomInt(1, 5);
            int b = common * randomInt(2, 6);
            if (a == b) {
                b = b + common;
            }
            text = "What is the HCF of " + a + " and " + b + "?";
            answer = gcd(a, b);
            mistake1 = lcm(a, b);           // mixed up HCF and LCM
            mistake2 = Math.min(a, b);
        } else if (level == 2) {
            int a = randomInt(3, 12);
            int b = randomInt(3, 15);
            if (a == b) {
                b = b + 1;
            }
            text = "What is the LCM of " + a + " and " + b + "?";
            answer = lcm(a, b);
            mistake1 = a * b;               // just multiplied them
            mistake2 = gcd(a, b);           // mixed up LCM and HCF
        } else {
            int a = randomInt(2, 4);
            int b = randomInt(5, 7);
            int c = randomInt(8, 10);
            text = "What is the LCM of " + a + ", " + b + " and " + c + "?";
            answer = lcm(lcm(a, b), c);
            mistake1 = a * b * c;
            mistake2 = lcm(a, b);           // forgot the third number
        }
    }

    @Override
    public String getTopic() {
        return "HCF & LCM";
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
        if (level == 1) {
            return "HCF = the biggest number that divides into both numbers exactly.";
        } else if (level == 2) {
            return "LCM = the smallest number both divide into. List the multiples of the bigger number.";
        }
        return "Find the LCM of the first two numbers, then the LCM of that and the third.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        return numberIdeas(answer, mistake1, mistake2);
    }
}
