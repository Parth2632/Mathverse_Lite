package com.mathverse.client.model;

/**
 * The attention profile from the server: five scores from 0 to 100 (higher = better).
 * Concept: simple data class.
 */
public class AttentionProfileData {

    private int focus;
    private int sustainedAttention;
    private int impulseControl;
    private int consistency;
    private int engagement;

    public AttentionProfileData() {
    }

    public int getFocus() { return focus; }
    public int getSustainedAttention() { return sustainedAttention; }
    public int getImpulseControl() { return impulseControl; }
    public int getConsistency() { return consistency; }
    public int getEngagement() { return engagement; }

    public void setFocus(int focus) { this.focus = focus; }
    public void setSustainedAttention(int sustainedAttention) { this.sustainedAttention = sustainedAttention; }
    public void setImpulseControl(int impulseControl) { this.impulseControl = impulseControl; }
    public void setConsistency(int consistency) { this.consistency = consistency; }
    public void setEngagement(int engagement) { this.engagement = engagement; }
}
