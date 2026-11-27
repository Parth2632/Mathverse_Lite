package com.mathverse.client.ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Simple sound effects made from beeps (sine waves) - no sound files needed.
 * Concepts: static methods, threads (sound plays in the background so the UI never waits),
 * try-with-resources (the audio line is closed automatically).
 */
public final class SoundPlayer {

    private static final float SAMPLE_RATE = 22050;
    private static boolean enabled = true;

    private SoundPlayer() {
        // only static methods, so nobody needs to create a SoundPlayer object
    }

    public static void correct()   { play(80, 660, 880); }
    public static void wrong()     { play(140, 220, 165); }
    public static void levelUp()   { play(90, 523, 659, 784, 1047); }
    public static void badge()     { play(110, 784, 988, 1175, 1568); }
    public static void powerUp()   { play(70, 440, 660, 880); }
    public static void nudge()     { play(120, 523, 523); }

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; }

    /** Plays the notes one after another. "int... notes" is varargs: any number of frequencies. */
    private static void play(int noteMs, int... notes) {
        if (!enabled) {
            return;
        }
        Thread thread = new Thread(() -> {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
            // try-with-resources: line.close() is called automatically, even if there is an error
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                for (int note : notes) {
                    byte[] tone = makeTone(note, noteMs);
                    line.write(tone, 0, tone.length);
                }
                line.drain();
            } catch (Exception e) {
                // No sound device (e.g. in a lab PC without speakers): just stay silent.
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    /** A sine wave with a short fade-in and fade-out so it does not click. */
    private static byte[] makeTone(int frequency, int ms) {
        int samples = (int) (SAMPLE_RATE * ms / 1000);
        byte[] data = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double fade = Math.min(1.0, Math.min(i, samples - i) / (SAMPLE_RATE * 0.01));
            double angle = 2 * Math.PI * frequency * i / SAMPLE_RATE;
            data[i] = (byte) (Math.sin(angle) * 50 * fade);
        }
        return data;
    }
}
