package com.cassetteecraft.cassetteecraft.client.screen;

import com.cassetteecraft.cassetteecraft.block.entity.RecordingStudioBlockEntity;
import com.cassetteecraft.cassetteecraft.network.CollectDiskPacket;
import com.cassetteecraft.cassetteecraft.network.UploadAudioPacket;
import com.cassetteecraft.cassetteecraft.sound.AudioConverter;
import com.cassetteecraft.cassetteecraft.sound.AudioRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.File;
import java.nio.file.Files;

public class RecordingStudioScreen extends Screen {

    private static final int BG_WIDTH = 280;
    private static final int BG_HEIGHT = 220;

    private final BlockPos blockPos;
    private EditBox titleBox;
    private Button loadMp3Button;
    private Button startRecordButton;
    private Button stopRecordButton;
    private Button encodeButton;
    private Button collectButton;

    private final AudioRecorder recorder = new AudioRecorder();
    private byte[] loadedAudioBytes = null;
    private String statusMessage = "§7Ready. Load an MP3 or record audio.";
    private boolean hasMic = false;

    private boolean serverEncoding = false;
    private boolean serverDiskReady = false;
    private int serverProgress = 0;
    private int serverDuration = 0;

    public RecordingStudioScreen(BlockPos blockPos) {
        super(Component.translatable("screen.cassetteecraft.recording_studio"));
        this.blockPos = blockPos;
    }

    @Override
    protected void init() {
        int left = (width - BG_WIDTH) / 2;
        int top = (height - BG_HEIGHT) / 2;

        hasMic = AudioRecorder.isMicAvailable();

        titleBox = new EditBox(font, left + 80, top + 40, 160, 18, Component.literal("Track Title"));
        titleBox.setMaxLength(64);
        titleBox.setHint(Component.literal("Track title..."));
        addRenderableWidget(titleBox);

        loadMp3Button = Button.builder(Component.literal("Load MP3 from Import Folder"), b -> onLoadMp3())
                .pos(left + 20, top + 70).size(240, 20).build();
        addRenderableWidget(loadMp3Button);

        startRecordButton = Button.builder(Component.literal("Start Recording"), b -> onStartRecord())
                .pos(left + 20, top + 98).size(115, 20).build();
        startRecordButton.active = hasMic;
        addRenderableWidget(startRecordButton);

        stopRecordButton = Button.builder(Component.literal("Stop Recording"), b -> onStopRecord())
                .pos(left + 145, top + 98).size(115, 20).build();
        stopRecordButton.active = false;
        addRenderableWidget(stopRecordButton);

        encodeButton = Button.builder(Component.literal("Encode and Press Disk"), b -> onEncode())
                .pos(left + 20, top + 155).size(240, 20).build();
        encodeButton.active = false;
        addRenderableWidget(encodeButton);

        collectButton = Button.builder(Component.literal("Collect Disk"), b -> onCollect())
                .pos(left + 20, top + 182).size(240, 20).build();
        collectButton.active = false;
        addRenderableWidget(collectButton);
    }

    private void onLoadMp3() {
        File importDir = new File(Minecraft.getInstance().gameDirectory, "cassette_import");
        if (!importDir.exists()) {
            importDir.mkdirs();
            statusMessage = "§eCreated 'cassette_import' folder. Drop MP3s there and reopen.";
            return;
        }
        File[] files = importDir.listFiles(f -> {
            String n = f.getName().toLowerCase();
            return n.endsWith(".mp3") || n.endsWith(".ogg") || n.endsWith(".wav");
        });
        if (files == null || files.length == 0) {
            statusMessage = "§cNo audio files found in cassette_import/";
            return;
        }
        Minecraft.getInstance().setScreen(new ImportFileListScreen(this, files));
    }

    public void onFileSelected(File file) {
        Minecraft.getInstance().setScreen(this);
        statusMessage = "§eConverting audio...";
        new Thread(() -> {
            try {
                byte[] rawBytes = Files.readAllBytes(file.toPath());
                String name = file.getName().toLowerCase();
                byte[] oggBytes = name.endsWith(".ogg") ? rawBytes
                        : name.endsWith(".wav") ? AudioConverter.pcmToOgg(rawBytes)
                        : AudioConverter.mp3ToOgg(rawBytes);
                if (oggBytes.length == 0) {
                    statusMessage = "§cConversion failed. Check console for errors.";
                    return;
                }
                loadedAudioBytes = oggBytes;
                int secs = AudioConverter.estimateDurationSeconds(oggBytes);
                String autoTitle = file.getName().replaceAll("\\.(mp3|ogg|wav)$", "");
                Minecraft.getInstance().execute(() -> {
                    if (titleBox.getValue().isBlank()) titleBox.setValue(autoTitle);
                    statusMessage = String.format("§aLoaded! ~%d:%02d | %d KB",
                            secs / 60, secs % 60, oggBytes.length / 1024);
                    encodeButton.active = true;
                });
            } catch (Exception e) {
                statusMessage = "§cError: " + e.getMessage();
            }
        }, "CassetteCraft-FileLoad").start();
    }

    private void onStartRecord() {
        try {
            recorder.startRecording();
            startRecordButton.active = false;
            stopRecordButton.active = true;
            loadMp3Button.active = false;
            statusMessage = "§cRecording... speak into your microphone";
        } catch (Exception e) {
            statusMessage = "§cMic error: " + e.getMessage();
        }
    }

    private void onStopRecord() {
        statusMessage = "§eProcessing...";
        new Thread(() -> {
            byte[] pcm = recorder.stopRecording();
            if (pcm.length == 0) { statusMessage = "§cRecording was empty."; return; }
            byte[] ogg = AudioConverter.pcmToOgg(pcm);
            if (ogg.length == 0) { statusMessage = "§cEncoding failed."; return; }
            loadedAudioBytes = ogg;
            int secs = pcm.length / (44100 * 2);
            Minecraft.getInstance().execute(() -> {
                startRecordButton.active = hasMic;
                stopRecordButton.active = false;
                loadMp3Button.active = true;
                encodeButton.active = true;
                statusMessage = String.format("§aRecorded %d:%02d | %d KB", secs / 60, secs % 60, ogg.length / 1024);
            });
        }, "CassetteCraft-RecordStop").start();
    }

    private void onEncode() {
        if (loadedAudioBytes == null || loadedAudioBytes.length == 0) return;
        String title = titleBox.getValue().trim();
        if (title.isEmpty()) title = "Unnamed Track";
        PacketDistributor.sendToServer(new UploadAudioPacket(blockPos, title, loadedAudioBytes));
        statusMessage = "§eSending to server...";
        encodeButton.active = false;
    }

    private void onCollect() {
        PacketDistributor.sendToServer(new CollectDiskPacket(blockPos));
        collectButton.active = false;
        statusMessage = "§7Disk collected!";
    }

    @Override
    public void tick() {
        super.tick();
        var level = Minecraft.getInstance().level;
        if (level != null && level.getBlockEntity(blockPos) instanceof RecordingStudioBlockEntity studio) {
            serverEncoding = studio.isEncoding();
            serverDiskReady = studio.isDiskReady();
            serverProgress = studio.encodeProgress;
            serverDuration = studio.encodeDuration;
            if (serverEncoding) {
                statusMessage = "§eEncoding... " + (serverDuration > 0 ? serverProgress * 100 / serverDuration : 0) + "%";
                encodeButton.active = false;
                collectButton.active = false;
            } else if (serverDiskReady) {
                statusMessage = "§aDisk ready! Click Collect.";
                collectButton.active = true;
            }
        }
        if (recorder.isRecording()) {
            int e = recorder.getElapsedSeconds();
            statusMessage = String.format("§cRecording %d:%02d / 5:00", e / 60, e % 60);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = (width - BG_WIDTH) / 2;
        int top = (height - BG_HEIGHT) / 2;

        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left, top, left + BG_WIDTH, top + BG_HEIGHT, 0xCC1A1A1A);
        graphics.fill(left, top, left + BG_WIDTH, top + 20, 0xFF2A2A3A);
        graphics.drawCenteredString(font, "Recording Studio", left + BG_WIDTH / 2, top + 6, 0xFFFFAA);
        graphics.drawString(font, "Track Title:", left + 20, top + 44, 0xCCCCCC);
        graphics.drawString(font, statusMessage, left + 20, top + 125, 0xFFFFFF);

        if (recorder.isRecording()) {
            float amp = recorder.getCurrentAmplitude();
            int meterW = (int) (200 * amp);
            graphics.fill(left + 20, top + 142, left + 220, top + 148, 0xFF333333);
            int color = amp > 0.8f ? 0xFFFF4444 : amp > 0.5f ? 0xFFFFAA00 : 0xFF44FF44;
            graphics.fill(left + 20, top + 142, left + 20 + meterW, top + 148, color);
        }
        if (serverEncoding && serverDuration > 0) {
            int barW = serverProgress * 200 / serverDuration;
            graphics.fill(left + 20, top + 142, left + 220, top + 148, 0xFF333333);
            graphics.fill(left + 20, top + 142, left + 20 + barW, top + 148, 0xFF5599FF);
        }
        if (!hasMic) graphics.drawString(font, "§7(No microphone)", left + 145, top + 102, 0x888888);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        if (recorder.isRecording()) recorder.stopRecording();
        super.onClose();
    }
}
