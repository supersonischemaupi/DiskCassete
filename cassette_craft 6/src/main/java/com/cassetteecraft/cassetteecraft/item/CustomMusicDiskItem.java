package com.cassetteecraft.cassetteecraft.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Custom Music Disk Item.
 *
 * This item stores the full OGG audio data in its NBT tag. It can be placed into
 * the Recording Studio output slot or fed into the Cassette Duplicator.
 *
 * NBT layout:
 *   - "Title" (String): song title set by the player
 *   - "Audio" (byte[]): OGG Vorbis encoded audio data
 *   - "Created" (long): Unix timestamp of creation
 *
 * Audio storage design note:
 *   Minecraft NBT supports byte arrays up to ~2 GB theoretically, but items with
 *   large NBT may cause lag in certain contexts. We cap audio at 10 MB (≈ 10 min OGG).
 *   The audio is NOT streamed from disk — it is loaded fully into memory on demand
 *   by DynamicSoundManager when playback is requested.
 */
public class CustomMusicDiskItem extends Item {

    public static final String NBT_TITLE = "Title";
    public static final String NBT_AUDIO = "Audio";
    public static final String NBT_CREATED = "Created";

    public CustomMusicDiskItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(NBT_TITLE)) {
            String title = tag.getString(NBT_TITLE);
            if (!title.isBlank()) {
                return Component.literal("♪ " + title);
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
                int kb = bytes / 1024;
                tooltipComponents.add(Component.literal("§7Audio: " + kb + " KB"));
            } else {
                tooltipComponents.add(Component.literal("§cNo audio encoded"));
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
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
