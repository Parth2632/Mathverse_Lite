package com.mathverse.client.model;

/**
 * The settings a parent chooses for their child: webcam allowed?, questions per round, timer.
 * Concept: simple data class (also sent back to the server with PUT).
 */
public class SettingsData {

    private boolean cameraAllowed = true;   // on by default, the parent can switch it off
    private int questionsPerRound = 10;
    private int timerSeconds = 30;   // 0 = no timer

    public SettingsData() {
    }

    public boolean isCameraAllowed() { return cameraAllowed; }
    public int getQuestionsPerRound() { return questionsPerRound; }
    public int getTimerSeconds() { return timerSeconds; }

    public void setCameraAllowed(boolean cameraAllowed) { this.cameraAllowed = cameraAllowed; }
    public void setQuestionsPerRound(int questionsPerRound) { this.questionsPerRound = questionsPerRound; }
    public void setTimerSeconds(int timerSeconds) { this.timerSeconds = timerSeconds; }
}
