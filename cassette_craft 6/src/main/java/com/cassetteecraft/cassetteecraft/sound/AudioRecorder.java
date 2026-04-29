package com.cassetteecraft.cassetteecraft.sound;

import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * AudioRecorder — client-side microphone capture utility.
 *
 * Used by the Recording Studio screen to record audio directly in-game.
 * Records at 44100 Hz, 16-bit, mono (good balance of quality and file size).
 *
 * The raw PCM is captured and then passed to AudioConverter.pcmToOgg() to produce
 * the OGG Vorbis bytes that get stored in the Music Disk's NBT.
 *
 * Usage:
 *   AudioRecorder recorder = new AudioRecorder();
 *   recorder.startRecording();
 *   // ... user records ...
 *   byte[] pcmBytes = recorder.stopRecording();
 *   byte[] oggBytes = AudioConverter.pcmToOgg(pcmBytes, 44100, 1);
 */
public class AudioRecorder {

    private static final AudioFormat RECORD_FORMAT = new AudioFormat(
            44100.0f,   // sample rate
            16,          // sample size in bits
            1,           // channels (mono)
            true,        // signed
            false        // big-endian
    );

    private static final int MAX_RECORD_SECONDS = 300; // 5 minutes hard cap
    private static final int BUFFER_SIZE = 4096;

    private final AtomicBoolean recording = new AtomicBoolean(false);
    private Thread captureThread = null;
    private ByteArrayOutputStream capturedPCM = null;
    private TargetDataLine microphone = null;
    private long startTimeMs = 0;

    public static boolean isMicAvailable() {
        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, RECORD_FORMAT);
            return AudioSystem.isLineSupported(info);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Starts recording from the default microphone asynchronously.
     * @throws LineUnavailableException if no microphone is available
     */
    public void startRecording() throws LineUnavailableException {
        if (recording.get()) return;

        DataLine.Info info = new DataLine.Info(TargetDataLine.class, RECORD_FORMAT);
        microphone = (TargetDataLine) AudioSystem.getLine(info);
        microphone.open(RECORD_FORMAT, BUFFER_SIZE);
        microphone.start();

        capturedPCM = new ByteArrayOutputStream();
        recording.set(true);
        startTimeMs = System.currentTimeMillis();

        captureThread = new Thread(() -> {
            byte[] buffer = new byte[BUFFER_SIZE];
            try {
                while (recording.get()) {
                    // Hard cap: stop after MAX_RECORD_SECONDS
                    long elapsed = (System.currentTimeMillis() - startTimeMs) / 1000;
                    if (elapsed >= MAX_RECORD_SECONDS) {
                        recording.set(false);
                        break;
                    }
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    if (bytesRead > 0) {
                        capturedPCM.write(buffer, 0, bytesRead);
                    }
                }
            } catch (Exception e) {
                System.err.println("[CassetteCraft] Recording error: " + e.getMessage());
            }
        }, "CassetteCraft-Recorder");
        captureThread.setDaemon(true);
        captureThread.start();
    }

    /**
     * Stops recording and returns the raw PCM bytes.
     */
    public byte[] stopRecording() {
        recording.set(false);
        if (microphone != null) {
            microphone.stop();
            microphone.close();
        }
        if (captureThread != null) {
            try {
                captureThread.join(2000);
            } catch (InterruptedException ignored) {}
        }
        return capturedPCM != null ? capturedPCM.toByteArray() : new byte[0];
    }

    public boolean isRecording() {
        return recording.get();
    }

    /**
     * Returns elapsed recording time in seconds.
     */
    public int getElapsedSeconds() {
        if (!recording.get()) return 0;
        return (int) ((System.currentTimeMillis() - startTimeMs) / 1000);
    }

    /**
     * Returns current amplitude for a VU meter display (0.0 to 1.0).
     */
    public float getCurrentAmplitude() {
        if (!recording.get() || capturedPCM == null) return 0f;
        byte[] data = capturedPCM.toByteArray();
        if (data.length < 2) return 0f;

        // Sample the last 4096 bytes
        int start = Math.max(0, data.length - 4096);
        long sum = 0;
        int count = 0;
        for (int i = start; i < data.length - 1; i += 2) {
            short sample = (short) ((data[i + 1] << 8) | (data[i] & 0xFF));
            sum += Math.abs(sample);
            count++;
        }
        return count > 0 ? Math.min(1.0f, (float) sum / count / 32767.0f * 10f) : 0f;
    }
}
