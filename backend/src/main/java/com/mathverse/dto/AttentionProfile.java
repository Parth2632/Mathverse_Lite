package com.mathverse.dto;

/**
 * The attention profile shown to parents. Every value is 0-100 (higher = better),
 * averaged over the most recent rounds. These are behaviour patterns, NOT a diagnosis.
 * Concept: DTO with a constructor.
 */
public class AttentionProfile {

    private final int focus;              // average focus score
    private final int sustainedAttention; // keeps accuracy up until the end of a round
    private final int impulseControl;     // avoids fast, careless answers
    private final int consistency;        // steady answer speed
    private final int engagement;         // stays in the game (not idle, no window switching)

    public AttentionProfile(int focus, int sustainedAttention, int impulseControl,
                            int consistency, int engagement) {
        this.focus = focus;
        this.sustainedAttention = sustainedAttention;
        this.impulseControl = impulseControl;
        this.consistency = consistency;
        this.engagement = engagement;
    }

    public int getFocus() { return focus; }
    public int getSustainedAttention() { return sustainedAttention; }
    public int getImpulseControl() { return impulseControl; }
    public int getConsistency() { return consistency; }
    public int getEngagement() { return engagement; }
}
