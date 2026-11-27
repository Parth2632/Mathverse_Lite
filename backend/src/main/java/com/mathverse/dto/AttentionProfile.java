package com.mathverse.dto;

/**
 * The attention profile shown to parents. Every value is 0-100 (higher = better),
 * averaged over the most recent rounds. These are behaviour patterns, NOT a diagnosis.
 * The webcam values are null when no recent round used the webcam helper.
 * Concept: DTO with a constructor; Integer (not int) so a value can be "missing" (null).
 */
public class AttentionProfile {

    private final int focus;              // average focus score
    private final int sustainedAttention; // keeps accuracy up until the end of a round
    private final int impulseControl;     // avoids fast, careless answers
    private final int consistency;        // steady answer speed
    private final int engagement;         // stays in the game (not idle, no window switching)

    // ----- webcam (MediaPipe) -----
    private Integer screenAttention;      // % of time looking at the screen
    private Integer alertness;            // fewer drowsy moments and yawns = higher
    private Integer calmness;             // less head movement (fidgeting) = higher
    private Double tooCloseAverage;       // too-close warnings per round

    public AttentionProfile(int focus, int sustainedAttention, int impulseControl,
                            int consistency, int engagement) {
        this.focus = focus;
        this.sustainedAttention = sustainedAttention;
        this.impulseControl = impulseControl;
        this.consistency = consistency;
        this.engagement = engagement;
    }

    public void setWebcam(int screenAttention, int alertness, int calmness, double tooCloseAverage) {
        this.screenAttention = screenAttention;
        this.alertness = alertness;
        this.calmness = calmness;
        this.tooCloseAverage = tooCloseAverage;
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
}
