package com.mathverse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Decimals. All numbers are stored as whole HUNDREDTHS (2.5 is stored as 250) so there are
 * no rounding errors from double.
 * Level 1: 2.4 + 3.7   Level 2: 2.5 + 1.25   Level 3: 0.6 × 7  or  0.3 × 0.4
 * Concepts: inheritance, super(), overriding.
 */
public class DecimalQuestion extends Question {

    private int a;          // in hundredths
    private int b;          // in hundredths (or a whole number when multiplying)
    private String text;
    private int answer;     // in hundredths
    private int mistake;    // in hundredths

    public DecimalQuestion(int level) {
        super(level);
        if (level == 1) {
            a = randomInt(11, 99) * 10;  // 1.1 .. 9.9
            b = randomInt(11, 99) * 10;
            answer = a + b;
            mistake = answer + 100;      // carried wrongly
            text = format(a) + " + " + format(b) + " = ?";
        } else if (level == 2) {
            a = randomInt(11, 99) * 10;  // one decimal place, e.g. 2.5
            b = randomInt(101, 999);     // two decimal places, e.g. 1.25
            if (b % 10 == 0) {
                b = b + 1;
            }
            answer = a + b;
            mistake = a / 10 + b;        // did not line up the decimal points
            text = format(a) + " + " + format(b) + " = ?";
        } else if (RANDOM.nextBoolean()) {
            a = randomInt(2, 9) * 10;    // 0.2 .. 0.9
            b = randomInt(3, 9);         // whole number
            answer = a * b;
            mistake = answer * 10;       // decimal point in the wrong place
            text = format(a) + " × " + b + " = ?";
        } else {
            a = randomInt(2, 9);         // tenths: 0.2 .. 0.9
            b = randomInt(2, 9);
            answer = a * b;              // tenths × tenths = hundredths
            mistake = answer * 10;       // forgot that 0.3 × 0.4 has TWO decimal places
            text = format(a * 10) + " × " + format(b * 10) + " = ?";
        }
    }

    /** Turns hundredths into text: 375 -> "3.75", 250 -> "2.5", 300 -> "3". */
    private static String format(int hundredths) {
        int whole = hundredths / 100;
        int part = hundredths % 100;
        if (part == 0) {
            return String.valueOf(whole);
        }
        if (part % 10 == 0) {
            return whole + "." + (part / 10);
        }
        return whole + "." + (part < 10 ? "0" : "") + part;
    }

    @Override
    public String getTopic() {
        return "Decimals";
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getCorrectAnswer() {
        return format(answer);
    }

    @Override
    public String getHint() {
        if (level == 1) {
            return "Line up the decimal points, then add like normal numbers.";
        } else if (level == 2) {
            return "Write 2.5 as 2.50 so both numbers have two decimal places.";
        }
        return "Multiply without the decimal points, then count the decimal places in the question.";
    }

    @Override
    protected List<String> getWrongAnswerIdeas() {
        List<String> ideas = new ArrayList<>();
        ideas.add(format(mistake));
        ideas.add(format(answer + 10));
        ideas.add(format(answer * 10));
        ideas.add(format(answer + 100));
        ideas.add(format(answer + 20));
        return ideas;
    }
}
