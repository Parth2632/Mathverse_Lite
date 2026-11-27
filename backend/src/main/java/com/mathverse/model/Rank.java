package com.mathverse.model;

/**
 * Player ranks, unlocked by total XP.
 * Concept: enum with fields, a constructor and methods (enums are full classes in Java).
 */
public enum Rank {
    ROOKIE("Rookie", 0),
    EXPLORER("Explorer", 150),
    PROBLEM_SOLVER("Problem Solver", 500),
    MATH_NINJA("Math Ninja", 1200),
    MATH_WIZARD("Math Wizard", 2500);

    private final String title;
    private final int minXp;

    Rank(String title, int minXp) {
        this.title = title;
        this.minXp = minXp;
    }

    public String getTitle() { return title; }
    public int getMinXp() { return minXp; }

    /** The highest rank whose minimum XP has been reached. */
    public static Rank fromXp(int xp) {
        Rank result = ROOKIE;
        for (Rank rank : values()) {
            if (xp >= rank.minXp) {
                result = rank;
            }
        }
        return result;
    }

    /** The next rank, or null if this is already the top rank. */
    public Rank next() {
        int nextIndex = ordinal() + 1;
        if (nextIndex < values().length) {
            return values()[nextIndex];
        }
        return null;
    }
}
