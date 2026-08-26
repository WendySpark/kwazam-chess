package com.kwazam.chess.view;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Singleton pattern: plays short synthesised tones for move/capture/win/
 * error events. Tones are generated on the fly as raw PCM samples rather
 * than loaded from bundled audio files, so the project has zero binary
 * assets and still works identically after being unzipped anywhere.
 */
public final class SoundPlayer {

    private static final SoundPlayer INSTANCE = new SoundPlayer();
    private static final float SAMPLE_RATE = 44100f;

    private boolean muted = false;

    private SoundPlayer() {
    }

    public static SoundPlayer getInstance() {
        return INSTANCE;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void playMove() {
        playTone(880, 60);
    }

    public void playError() {
        playTone(220, 120);
    }

    public void playWin() {
        new Thread(() -> {
            playToneBlocking(660, 120);
            playToneBlocking(880, 120);
            playToneBlocking(1100, 200);
        }).start();
    }

    private void playTone(int freqHz, int durationMs) {
        if (muted) {
            return;
        }
        new Thread(() -> playToneBlocking(freqHz, durationMs)).start();
    }

    private void playToneBlocking(int freqHz, int durationMs) {
        if (muted) {
            return;
        }
        try {
            int samples = (int) (SAMPLE_RATE * durationMs / 1000.0);
            byte[] buffer = new byte[samples];
            for (int i = 0; i < samples; i++) {
                double angle = 2.0 * Math.PI * i * freqHz / SAMPLE_RATE;
                double envelope = 1.0 - (double) i / samples; // simple fade-out to avoid clicks
                buffer[i] = (byte) (Math.sin(angle) * envelope * 90);
            }
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, true);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (Exception ex) {
            // Audio device unavailable (e.g. headless test environment) - fail silently.
        }
    }
}
