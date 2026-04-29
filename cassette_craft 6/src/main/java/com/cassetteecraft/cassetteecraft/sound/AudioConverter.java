package com.cassetteecraft.cassetteecraft.sound;

import javax.sound.sampled.*;
import java.io.*;

/**
 * AudioConverter — converts various audio formats to OGG Vorbis for NBT storage.
 *
 * This uses the SPI (Service Provider Interface) mechanism of javax.sound.sampled.
 * The actual OGG encoding requires the following dependencies in your build.gradle:
 *
 *   // OGG Vorbis codec (SPI-based, auto-registered):
 *   implementation 'com.github.tritonus:tritonus-share:0.3.7.4'
 *   implementation 'com.googlecode.soundlibs:jorbis:0.0.17.4'
 *   implementation 'com.googlecode.soundlibs:tritonus-jorbis:0.3.7.4'
 *
 *   // MP3 decoding (SPI-based):
 *   implementation 'com.googlecode.soundlibs:mp3spi:1.9.5.4'
 *
 * Both of these register themselves automatically via META-INF/services, so no
 * manual registration is needed — AudioSystem.getAudioInputStream() will handle it.
 *
 * If you don't want external deps, you can store PCM WAV instead (larger but no codec needed).
 * Set USE_WAV_FALLBACK = true to enable that mode.
 */
public class AudioConverter {

    // Set this to true to skip OGG encoding and store PCM WAV instead.
    // WAV is ~10x larger than OGG for the same content but requires no extra codec.
    public static final boolean USE_WAV_FALLBACK = false;

    private static final AudioFormat TARGET_FORMAT = new AudioFormat(
            44100.0f, 16, 1, true, false); // 44.1kHz, 16-bit, mono, signed, little-endian

    /**
     * Converts an MP3 file (as bytes) to OGG Vorbis bytes ready for NBT storage.
     * Returns empty array on failure.
     */
    public static byte[] mp3ToOgg(byte[] mp3Bytes) {
        try {
            AudioInputStream mp3Stream = AudioSystem.getAudioInputStream(
                    new ByteArrayInputStream(mp3Bytes));

            AudioInputStream pcmStream = AudioSystem.getAudioInputStream(TARGET_FORMAT, mp3Stream);

            if (USE_WAV_FALLBACK) {
                return pcmToWav(pcmStream);
            }
            return pcmToOgg(pcmStream);
        } catch (Exception e) {
            System.err.println("[CassetteCraft] MP3→OGG conversion failed: " + e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Converts raw PCM bytes (from AudioRecorder) to OGG Vorbis.
     * PCM is assumed to be 44100 Hz, 16-bit, mono, little-endian signed.
     */
    public static byte[] pcmToOgg(byte[] rawPcm) {
        try {
            AudioFormat pcmFormat = new AudioFormat(44100f, 16, 1, true, false);
            long frameLength = rawPcm.length / 2L; // 16-bit = 2 bytes per frame
            AudioInputStream pcmStream = new AudioInputStream(
                    new ByteArrayInputStream(rawPcm), pcmFormat, frameLength);

            if (USE_WAV_FALLBACK) {
                return pcmToWav(pcmStream);
            }
            return pcmToOgg(pcmStream);
        } catch (Exception e) {
            System.err.println("[CassetteCraft] PCM→OGG conversion failed: " + e.getMessage());
            return new byte[0];
        }
    }

    private static byte[] pcmToOgg(AudioInputStream pcmStream) throws Exception {
        // Find the OGG Vorbis format via SPI
        AudioFormat oggFormat = new AudioFormat(
                new AudioFormat.Encoding("VORBIS"),
                44100f, -1, 1, -1, -1, false);

        AudioInputStream oggStream = AudioSystem.getAudioInputStream(oggFormat, pcmStream);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        byte[] buf = new byte[4096];
        int bytesRead;
        while ((bytesRead = oggStream.read(buf)) != -1) {
            out.write(buf, 0, bytesRead);
        }
        oggStream.close();
        return out.toByteArray();
    }

    /**
     * Fallback: writes PCM stream to WAV format.
     */
    private static byte[] pcmToWav(AudioInputStream pcmStream) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        AudioSystem.write(pcmStream, AudioFileFormat.Type.WAVE, out);
        return out.toByteArray();
    }

    /**
     * Quick validity check — attempts to open the audio stream.
     * Returns true if the bytes represent a valid audio file we can decode.
     */
    public static boolean isValidAudio(byte[] bytes) {
        try {
            AudioInputStream s = AudioSystem.getAudioInputStream(new ByteArrayInputStream(bytes));
            s.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Estimates audio duration in seconds from OGG/WAV bytes.
     */
    public static int estimateDurationSeconds(byte[] bytes) {
        try {
            AudioInputStream s = AudioSystem.getAudioInputStream(new ByteArrayInputStream(bytes));
            AudioFormat fmt = s.getFormat();
            long frames = s.getFrameLength();
            s.close();
            if (frames > 0 && fmt.getFrameRate() > 0) {
                return (int) (frames / fmt.getFrameRate());
            }
        } catch (Exception ignored) {}
        // Rough fallback: OGG at 128kbps ≈ 16 KB/s
        return bytes.length / 16000;
    }
}
