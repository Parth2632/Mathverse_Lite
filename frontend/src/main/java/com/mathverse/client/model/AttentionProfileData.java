package com.mathverse.client.model;

/**
 * The attention profile from the server: scores from 0 to 100 (higher = better).
 * The webcam values are null when no recent round used the webcam helper.
 * Concept: simple data class.
 */
public class AttentionProfileData {

    private int focus;
    private int sustainedAttention;
    private int impulseControl;
    private int consistency;
    private int engagement;
    private Integer screenAttention;
    private Integer alertness;
    private Integer calmness;
    private Double tooCloseAverage;

    public AttentionProfileData() {
    }

    public int getFocus() { return focus; }
    public int getSustainedAttention() { return sustainedAttention; }
    public int getImpulseControl() { return impulseControl; }
    public int getConsistency() { return consistency; }
    public int getEngagement() { return engagement; }
    public Integer getScreenAttention() { return screenAttention; }
    public Integer getAlertness() { return alertness; }
    public Integer getCalmness() { return calmness; }
    public Double getTooCloseAverage() { return tooCloseAverage; }

    public void setFocus(int focus) { this.focus = focus; }
    public void setSustainedAttention(int sustainedAttention) { this.sustainedAttention = sustainedAttention; }
    public void setImpulseControl(int impulseControl) { this.impulseControl = impulseControl; }
    public void setConsistency(int consistency) { this.consistency = consistency; }
    public void setEngagement(int engagement) { this.engagement = engagement; }
    public void setScreenAttention(Integer screenAttention) { this.screenAttention = screenAttention; }
    public void setAlertness(Integer alertness) { this.alertness = alertness; }
    public void setCalmness(Integer calmness) { this.calmness = calmness; }
    public void setTooCloseAverage(Double tooCloseAverage) { this.tooCloseAverage = tooCloseAverage; }
}
