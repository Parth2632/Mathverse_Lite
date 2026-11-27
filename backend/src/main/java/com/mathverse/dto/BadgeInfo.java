package com.mathverse.dto;

/**
 * One badge as shown on the student's home screen: its name, how to earn it, and if it is unlocked.
 * Concept: DTO.
 */
public class BadgeInfo {

    private final String title;
    private final String description;
    private final boolean unlocked;

    public BadgeInfo(String title, String description, boolean unlocked) {
        this.title = title;
        this.description = description;
        this.unlocked = unlocked;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isUnlocked() { return unlocked; }
}
