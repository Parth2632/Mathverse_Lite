package com.mathverse.model;

/**
 * A subtraction question, e.g. "9 - 4 = ?". Never gives a negative answer.
 * Concepts: inheritance, super(), overriding.
 */
public class SubtractionQuestion extends Question {

    public SubtractionQuestion(int firstNumber, int secondNumber) {
        // Put the bigger number first so the answer is never negative.
        super(Math.max(firstNumber, secondNumber), Math.min(firstNumber, secondNumber));
    }

    @Override
    public int getAnswer() {
        return firstNumber - secondNumber;
    }

    @Override
    public String getSymbol() {
        return "-";
    }
}
