package com.mathverse.model;

/**
 * Base class for every kind of math question. NOT stored in the database.
 * Concepts: abstract class, abstract methods, encapsulation, constructor.
 * Subclasses must say how to compute the answer and which symbol to show.
 */
public abstract class Question {

    // protected = visible to subclasses (they need the numbers to compute the answer)
    protected int firstNumber;
    protected int secondNumber;

    public Question(int firstNumber, int secondNumber) {
        this.firstNumber = firstNumber;
        this.secondNumber = secondNumber;
    }

    // Every subclass MUST override these two methods.
    public abstract int getAnswer();

    public abstract String getSymbol();

    // A normal (concrete) method shared by all subclasses. It calls getSymbol(),
    // and Java picks the right subclass version at runtime (polymorphism).
    public String getText() {
        return firstNumber + " " + getSymbol() + " " + secondNumber + " = ?";
    }
}
