package com.cassetteecraft.cassetteecraft.item;

import com.cassetteecraft.cassetteecraft.registry.ModItems;
import com.cassetteecraft.cassetteecraft.sound.DynamicSoundManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WalkmanItem extends Item {

    public static final String NBT_LOADED_TAPE = "LoadedTape";
    public static final String NBT_IS_PLAYING = "IsPlaying";
    public static final String NBT_PLAYBACK_SECONDS = "PlaybackSeconds";

    public WalkmanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack walkman = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();

        if (player.isShiftKeyDown()) {
            ItemStack ejected = ejectTape(walkman);
            if (!ejected.isEmpty()) {
                player.getInventory().add(ejected);
                if (level.isClientSide()) DynamicSoundManager.stopPersonal();
                return InteractionResultHolder.success(walkman);
            }
        } else if (!offhand.isEmpty() && offhand.getItem() instanceof CassetteTapeItem
                && CassetteTapeItem.hasAudio(offhand)) {
            loadTape(walkman, offhand);
            if (!player.isCreative()) offhand.shrink(1);
            if (level.isClientSide()) DynamicSoundManager.playPersonal(getLoadedAudio(walkman));
            return InteractionResultHolder.success(walkman);
        } else {
            togglePlayback(walkman, level, player);
            return InteractionResultHolder.success(walkman);
        }
        return InteractionResultHolder.pass(walkman);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                 List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        CompoundTag tapeTag = stack.getTagElement(NBT_LOADED_TAPE);
        if (tapeTag != null) {
            String title = tapeTag.getString(CassetteTapeItem.NBT_TITLE);
            boolean playing = stack.hasTag() && stack.getTag().getBoolean(NBT_IS_PLAYING);
            tooltipComponents.add(Component.literal((playing ? "§a▶ " : "§7⏸ ") + (title.isBlank() ? "Unknown Track" : title)));
        } else {
            tooltipComponents.add(Component.literal("§7No tape loaded"));
        }
        tooltipComponents.add(Component.literal("§8Right-click to play/pause"));
        tooltipComponents.add(Component.literal("§8Off-hand tape + right-click to load"));
        tooltipComponents.add(Component.literal("§8Shift + right-click to eject"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    private void loadTape(ItemStack walkman, ItemStack tape) {
        CompoundTag tag = walkman.getOrCreateTag();
        CompoundTag tapeNbt = new CompoundTag();
        tapeNbt.putString(CassetteTapeItem.NBT_TITLE, CassetteTapeItem.getTitle(tape));
        tapeNbt.putByteArray(CassetteTapeItem.NBT_AUDIO, CassetteTapeItem.getAudio(tape));
        tag.put(NBT_LOADED_TAPE, tapeNbt);
        tag.putBoolean(NBT_IS_PLAYING, true);
        tag.putInt(NBT_PLAYBACK_SECONDS, 0);
    }

    private ItemStack ejectTape(ItemStack walkman) {
        if (!walkman.hasTag() || !walkman.getTag().contains(NBT_LOADED_TAPE)) return ItemStack.EMPTY;
        CompoundTag tag = walkman.getTag();
        CompoundTag tapeNbt = tag.getCompound(NBT_LOADED_TAPE);
        ItemStack tape = new ItemStack(ModItems.CASSETTE_TAPE.get());
        tape.getOrCreateTag().merge(tapeNbt);
        tag.remove(NBT_LOADED_TAPE);
        tag.putBoolean(NBT_IS_PLAYING, false);
        return tape;
    }

    private void togglePlayback(ItemStack walkman, Level level, Player player) {
        if (!walkman.hasTag() || !walkman.getTag().contains(NBT_LOADED_TAPE)) return;
        CompoundTag tag = walkman.getTag();
        boolean playing = !tag.getBoolean(NBT_IS_PLAYING);
        tag.putBoolean(NBT_IS_PLAYING, playing);
        if (level.isClientSide()) {
            if (playing) {
                byte[] audio = tag.getCompound(NBT_LOADED_TAPE).getByteArray(CassetteTapeItem.NBT_AUDIO);
                DynamicSoundManager.playPersonal(audio, tag.getInt(NBT_PLAYBACK_SECONDS));
            } else {
                tag.putInt(NBT_PLAYBACK_SECONDS, DynamicSoundManager.stopPersonal());
            }
        }
    }

    public static byte[] getLoadedAudio(ItemStack walkman) {
        CompoundTag tag = walkman.getTagElement(NBT_LOADED_TAPE);
        return tag != null ? tag.getByteArray(CassetteTapeItem.NBT_AUDIO) : new byte[0];
    }

    public static boolean isPlaying(ItemStack walkman) {
        return walkman.hasTag() && walkman.getTag().getBoolean(NBT_IS_PLAYING);
    }

    public static String getLoadedTitle(ItemStack walkman) {
        CompoundTag tag = walkman.getTagElement(NBT_LOADED_TAPE);
        return tag != null ? tag.getString(CassetteTapeItem.NBT_TITLE) : "";
    }
}
