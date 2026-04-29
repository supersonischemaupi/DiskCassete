package com.cassetteecraft.cassetteecraft.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Simple file picker sub-screen for the Recording Studio.
 * Lists all audio files in the cassette_import/ folder.
 */
public class ImportFileListScreen extends Screen {

    private final RecordingStudioScreen parent;
    private final List<File> files;
    private int scrollOffset = 0;
    private static final int ITEMS_PER_PAGE = 8;

    public ImportFileListScreen(RecordingStudioScreen parent, File[] files) {
        super(Component.literal("Select Audio File"));
        this.parent = parent;
        this.files = Arrays.asList(files);
    }

    @Override
    protected void init() {
        int left = (width - 260) / 2;
        int top = (height - 200) / 2;

        int y = top + 30;
        int count = 0;
        for (int i = scrollOffset; i < files.size() && count < ITEMS_PER_PAGE; i++, count++) {
            final File f = files.get(i);
            String label = f.getName();
            if (label.length() > 35) label = label.substring(0, 32) + "...";
            final String displayLabel = label;

            Button fileBtn = Button.builder(Component.literal(displayLabel), b -> {
                parent.onFileSelected(f);
            }).pos(left, y + count * 22).size(260, 20).build();
            addRenderableWidget(fileBtn);
        }

        // Scroll buttons
        if (scrollOffset > 0) {
            addRenderableWidget(Button.builder(Component.literal("▲ Up"), b -> {
                scrollOffset = Math.max(0, scrollOffset - ITEMS_PER_PAGE);
                rebuildWidgets();
            }).pos(left, top + 170).size(60, 20).build());
        }

        if (scrollOffset + ITEMS_PER_PAGE < files.size()) {
            addRenderableWidget(Button.builder(Component.literal("▼ Down"), b -> {
                scrollOffset += ITEMS_PER_PAGE;
                rebuildWidgets();
            }).pos(left + 200, top + 170).size(60, 20).build());
        }

        // Cancel
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> {
            Minecraft.getInstance().setScreen(parent);
        }).pos(left + 80, top + 170).size(100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = (width - 260) / 2;
        int top = (height - 200) / 2;

        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left - 10, top - 5, left + 270, top + 195, 0xCC1A1A1A);
        graphics.drawCenteredString(font, "§eSelect Audio File", left + 130, top + 8, 0xFFFFFF);
        graphics.drawString(font, "§7Files in cassette_import/:", left, top + 20, 0xAAAAAA);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
