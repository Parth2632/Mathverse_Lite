package com.mathverse.client.model;

/**
 * One badge: its name, how to earn it, and whether the student has unlocked it.
 * Concept: simple data class (encapsulation).
 */
public class BadgeInfo {

    private String title;
    private String description;
    private boolean unlocked;

    public BadgeInfo() {
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isUnlocked() { return unlocked; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
}
