package com.cassetteecraft.cassetteecraft.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Cassette Tape Item.
 *
 * Functionally very similar to CustomMusicDiskItem, but represents the physical cassette format.
 * Can be loaded into the Cassette Player block or the Walkman item.
 *
 * NBT is identical to CustomMusicDiskItem — the Duplicator simply copies the audio bytes.
 * This makes the two interchangeable at the data level; the distinction is purely presentational
 * and mechanical (different slots / devices accept different item types).
 */
public class CassetteTapeItem extends Item {

    public static final String NBT_TITLE = "Title";
    public static final String NBT_AUDIO = "Audio";

    public CassetteTapeItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_TITLE)) {
            String title = tag.getString(NBT_TITLE);
            if (!title.isBlank()) {
                return Component.literal("📼 " + title);
            }
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                 List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            if (tag.contains(NBT_AUDIO)) {
                int bytes = tag.getByteArray(NBT_AUDIO).length;
                int seconds = estimateDurationSeconds(bytes);
                tooltipComponents.add(Component.literal("§7Duration: ~" + formatDuration(seconds)));
                tooltipComponents.add(Component.literal("§7Size: " + (bytes / 1024) + " KB"));
            } else {
                tooltipComponents.add(Component.literal("§cBlank tape (no audio)"));
            }
        }
        tooltipComponents.add(Component.literal("§8Use in Cassette Player or Walkman"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    private int estimateDurationSeconds(int bytes) {
        // OGG Vorbis at 128kbps ≈ 16KB/s
        return bytes / 16000;
    }

    private String formatDuration(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public static boolean hasAudio(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(NBT_AUDIO) && tag.getByteArray(NBT_AUDIO).length > 0;
    }

    public static String getTitle(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_TITLE)) return tag.getString(NBT_TITLE);
        return "Unknown Track";
    }

    public static byte[] getAudio(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_AUDIO)) return tag.getByteArray(NBT_AUDIO);
        return new byte[0];
    }
}
