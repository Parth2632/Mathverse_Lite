package com.mathverse.model;

/**
 * A multiplication question, e.g. "6 x 7 = ?".
 * Concepts: inheritance, super(), overriding.
 */
public class MultiplicationQuestion extends Question {

    public MultiplicationQuestion(int firstNumber, int secondNumber) {
        super(firstNumber, secondNumber);
    }

    @Override
    public int getAnswer() {
        return firstNumber * secondNumber;
    }

    @Override
    public String getSymbol() {
        return "x";
    }
}
