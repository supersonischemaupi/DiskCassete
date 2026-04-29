package com.cassetteecraft.cassetteecraft.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.cassetteecraft.cassetteecraft.block.entity.CassettePlayerBlockEntity;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DynamicSoundManager — client-side only.
 *
 * This manager handles runtime playback of OGG Vorbis audio stored as byte arrays in NBT.
 * It uses javax.sound.sampled (bundled in the JDK) rather than a third-party library
 * to keep the mod self-contained.
 *
 * IMPORTANT: OGG Vorbis is NOT natively supported by javax.sound.sampled — you need the
 * JOrbis / TritonjusOGG codec on the classpath, or you can re-encode to WAV/PCM before
 * storing. The recommended approach for this mod is:
 *
 *   Option A) Include the 'jorbis' and 'tritonus-share' libraries as mod dependencies (add
 *             to your build.gradle as compileOnly/runtimeOnly from maven central):
 *               implementation 'com.github.tritonus:tritonus-share:0.3.7.4'
 *               implementation 'com.googlecode.soundlibs:jorbis:0.0.17.4'
 *               implementation 'com.googlecode.soundlibs:tritonus-share:0.3.7.4'
 *
 *   Option B) Convert the user's MP3/recording to 16-bit 44.1 kHz stereo PCM WAV before
 *             storing, using the mp3spi library. This has a larger storage footprint but
 *             zero codec dependency at playback time.
 *
 * This implementation uses Option A patterns. The actual SPI service loading will kick in
 * automatically once the tritonus JARs are on the classpath.
 *
 * For positional audio (Cassette Player block), we calculate a simple linear distance
 * attenuation from the player to the block. We do NOT use OpenAL directly here — we rely
 * on javax volume controls, which is sufficient for a 65-block jukebox-style radius.
 */
public class DynamicSoundManager {

    // Active block players: BlockPos → AudioThread
    private static final Map<BlockPos, AudioThread> blockPlayers = new ConcurrentHashMap<>();

    // Personal (Walkman) player — only one at a time
    private static AudioThread personalPlayer = null;

    private static final ExecutorService audioExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "CassetteCraft-Audio");
        t.setDaemon(true);
        return t;
    });

    // -------------------------------------------------------------------------
    // Block playback (Cassette Player)
    // -------------------------------------------------------------------------

    public static void playAtBlock(byte[] oggBytes, BlockPos pos) {
        stopAtBlock(pos); // Stop any existing playback at this position first

        AudioThread thread = new AudioThread(oggBytes, pos, false, 0);
        blockPlayers.put(pos, thread);
        audioExecutor.submit(thread);
    }

    public static void stopAtBlock(BlockPos pos) {
        AudioThread t = blockPlayers.remove(pos);
        if (t != null) t.stop();
    }

    /**
     * Called each tick from the Cassette Player block entity on the client.
     * Adjusts volume based on player distance.
     */
    public static void tickBlockPlayer(Level level, BlockPos pos, CassettePlayerBlockEntity be) {
        AudioThread t = blockPlayers.get(pos);
        if (t == null) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        double dist = mc.player.position().distanceTo(
                new net.minecraft.world.phys.Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
        float volume = (float) Math.max(0.0, 1.0 - (dist / 65.0)); // Linear falloff at 65 blocks
        t.setVolume(volume);
    }

    // -------------------------------------------------------------------------
    // Personal playback (Walkman)
    // -------------------------------------------------------------------------

    public static void playPersonal(byte[] oggBytes) {
        playPersonal(oggBytes, 0);
    }

    public static void playPersonal(byte[] oggBytes, int resumeSeconds) {
        stopPersonal();
        personalPlayer = new AudioThread(oggBytes, null, true, resumeSeconds);
        audioExecutor.submit(personalPlayer);
    }

    /**
     * Stops personal playback and returns the current position in seconds.
     */
    public static int stopPersonal() {
        if (personalPlayer == null) return 0;
        int pos = personalPlayer.getPositionSeconds();
        personalPlayer.stop();
        personalPlayer = null;
        return pos;
    }

    public static boolean isPersonalPlaying() {
        return personalPlayer != null && personalPlayer.isRunning();
    }

    // -------------------------------------------------------------------------
    // Audio playback thread
    // -------------------------------------------------------------------------

    private static class AudioThread implements Runnable {
        private final byte[] audioData;
        private final BlockPos blockPos; // null for personal
        private final boolean personal;
        private final int resumeSeconds;

        private volatile boolean running = false;
        private volatile float volume = 1.0f;
        private volatile int positionSeconds = 0;

        private SourceDataLine line = null;

        AudioThread(byte[] audioData, BlockPos blockPos, boolean personal, int resumeSeconds) {
            this.audioData = audioData;
            this.blockPos = blockPos;
            this.personal = personal;
            this.resumeSeconds = resumeSeconds;
        }

        @Override
        public void run() {
            running = true;
            try {
                AudioInputStream rawStream = AudioSystem.getAudioInputStream(
                        new ByteArrayInputStream(audioData));

                // Convert to PCM for playback
                AudioFormat baseFormat = rawStream.getFormat();
                AudioFormat pcmFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );

                AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pcmFormat, rawStream);

                DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcmFormat);
                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(pcmFormat, 4096);
                line.start();

                // Apply resume offset
                if (resumeSeconds > 0) {
                    long bytesToSkip = (long) resumeSeconds
                            * pcmFormat.getChannels() * 2
                            * (long) pcmFormat.getSampleRate();
                    pcmStream.skip(bytesToSkip);
                }

                // Apply volume control
                applyVolume();

                byte[] buffer = new byte[4096];
                int bytesRead;
                int frameSize = pcmFormat.getChannels() * 2;
                long framesWritten = 0;

                while (running && (bytesRead = pcmStream.read(buffer)) != -1) {
                    line.write(buffer, 0, bytesRead);
                    framesWritten += bytesRead / frameSize;
                    positionSeconds = resumeSeconds + (int) (framesWritten / pcmFormat.getSampleRate());
                    applyVolume();
                }

                line.drain();
                line.close();
                pcmStream.close();
                rawStream.close();
            } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
                // Log instead of crash
                System.err.println("[CassetteCraft] Audio playback error: " + e.getMessage());
            } finally {
                running = false;
                if (line != null && line.isOpen()) {
                    line.close();
                }
            }
        }

        private void applyVolume() {
            if (line == null || !line.isOpen()) return;
            if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
                // Convert linear [0,1] to dB
                float dB = volume <= 0 ? gainControl.getMinimum()
                        : (float) (20.0 * Math.log10(volume));
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            }
        }

        public void setVolume(float v) {
            this.volume = Math.max(0f, Math.min(1f, v));
        }

        public void stop() {
            running = false;
            if (line != null) line.stop();
        }

        public boolean isRunning() { return running; }
        public int getPositionSeconds() { return positionSeconds; }
    }
}
