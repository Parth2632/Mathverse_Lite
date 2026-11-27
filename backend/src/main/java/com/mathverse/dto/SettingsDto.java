package com.mathverse.dto;

import com.mathverse.entity.User;

/**
 * The settings a parent chooses for their child, e.g. {"cameraAllowed":true,"questionsPerRound":5,"timerSeconds":0}.
 * Used both for sending (GET) and receiving (PUT) settings.
 * Concept: DTO with two constructors (empty one for Jackson, one that copies from a User).
 */
public class SettingsDto {

    private boolean cameraAllowed;
    private int questionsPerRound;
    private int timerSeconds;      // 0 = no timer

    public SettingsDto() {
    }

    public SettingsDto(User user) {
        this.cameraAllowed = user.isCameraAllowed();
        this.questionsPerRound = user.getQuestionsPerRound();
        this.timerSeconds = user.getTimerSeconds();
    }

    public boolean isCameraAllowed() { return cameraAllowed; }
    public int getQuestionsPerRound() { return questionsPerRound; }
    public int getTimerSeconds() { return timerSeconds; }

    public void setCameraAllowed(boolean cameraAllowed) { this.cameraAllowed = cameraAllowed; }
    public void setQuestionsPerRound(int questionsPerRound) { this.questionsPerRound = questionsPerRound; }
    public void setTimerSeconds(int timerSeconds) { this.timerSeconds = timerSeconds; }
}
