package com.mathverse.model;

/**
 * Achievements a student can unlock. The rules are checked in ProgressService.
 * Concept: enum with fields and a constructor.
 */
public enum Badge {
    FIRST_STEPS("First Steps", "Finish your first round"),
    PERFECT_ROUND("Perfect Round", "Get every answer right in a full round"),
    HOT_STREAK("Hot Streak", "Get 5 answers right in a row"),
    QUICK_THINKER("Quick Thinker", "Average under 8 s with 80%+ correct"),
    LASER_FOCUS("Laser Focus", "Score 90+ focus power in a round"),
    LEVEL_MASTER("Level Master", "Reach level 3"),
    DEDICATED("Dedicated", "Play 5 rounds"),
    XP_HUNTER("XP Hunter", "Earn 1000 XP in total");

    private final String title;
    private final String description;

    Badge(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
