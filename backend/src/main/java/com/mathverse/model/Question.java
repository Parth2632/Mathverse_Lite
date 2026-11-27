package com.mathverse.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Base class for every multiple-choice question. NOT stored in the database.
 * Concepts: abstract class, abstract methods, inheritance, polymorphism, collections, varargs.
 *
 * Each subclass (FractionQuestion, IntegerQuestion, ...) creates its own random numbers in its
 * constructor and must say: the topic, the question text, the correct answer, a hint, and
 * some "wrong answer ideas" (usually the mistakes students really make).
 */
public abstract class Question {

    // static = one Random shared by all questions
    protected static final Random RANDOM = new Random();

    protected final int level; // difficulty 1-3

    public Question(int level) {
        this.level = level;
    }

    // ----- every subclass MUST override these -----
    public abstract String getTopic();

    public abstract String getText();

    public abstract String getCorrectAnswer();

    public abstract String getHint();

    /** Wrong answers to show as options. The first ones are common student mistakes. */
    protected abstract List<String> getWrongAnswerIdeas();

    /**
     * Builds the 4 options: the correct answer + 3 different wrong answers, in random order.
     * This method is the same for all subclasses, but it calls their overridden methods.
     */
    public List<String> getOptions() {
        String correct = getCorrectAnswer();
        List<String> options = new ArrayList<>();
        options.add(correct);
        for (String idea : getWrongAnswerIdeas()) {
            if (options.size() == 4) {
                break;
            }
            if (!options.contains(idea)) { // no duplicates, and never the correct answer twice
                options.add(idea);
            }
        }
        Collections.shuffle(options, RANDOM);
        return options;
    }

    // ----- small helpers the subclasses can use -----

    /** Random whole number between min and max (both included). */
    protected static int randomInt(int min, int max) {
        return min + RANDOM.nextInt(max - min + 1);
    }

    /** Greatest common divisor (HCF) using Euclid's algorithm. */
    protected static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    protected static int lcm(int a, int b) {
        return a / gcd(a, b) * b;
    }

    /** A fraction in its simplest form as text, e.g. fraction(4, 8) -> "1/2", fraction(6, 3) -> "2". */
    protected static String fraction(int numerator, int denominator) {
        int divisor = gcd(numerator, denominator);
        numerator = numerator / divisor;
        denominator = denominator / divisor;
        if (denominator == 1) {
            return String.valueOf(numerator);
        }
        return numerator + "/" + denominator;
    }

    /**
     * Wrong answers for whole-number questions: the given mistakes first, then nearby numbers.
     * "int... mistakes" is VARARGS: the caller can pass any number of ints.
     * correct+1, correct+2 and correct+3 make sure there are always at least 3 different wrong answers.
     */
    protected static List<String> numberIdeas(int correct, int... mistakes) {
        List<String> ideas = new ArrayList<>();
        for (int mistake : mistakes) {
            ideas.add(String.valueOf(mistake));
        }
        if (correct > 1) {
            ideas.add(String.valueOf(correct - 1));
        }
        ideas.add(String.valueOf(correct + 1));
        ideas.add(String.valueOf(correct + 2));
        ideas.add(String.valueOf(correct + 3));
        return ideas;
    }
}
