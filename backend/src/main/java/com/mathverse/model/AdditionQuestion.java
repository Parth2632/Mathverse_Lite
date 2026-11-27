package com.mathverse.model;

/**
 * An addition question, e.g. "3 + 4 = ?".
 * Concepts: inheritance (extends), super() constructor call, method overriding.
 */
public class AdditionQuestion extends Question {

    public AdditionQuestion(int firstNumber, int secondNumber) {
        super(firstNumber, secondNumber); // run the parent (Question) constructor
    }

    @Override
    public int getAnswer() {
        return firstNumber + secondNumber;
    }

    @Override
    public String getSymbol() {
        return "+";
    }
}
