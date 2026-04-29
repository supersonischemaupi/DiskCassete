package com.cassetteecraft.cassetteecraft.block.entity;

import com.cassetteecraft.cassetteecraft.item.CustomMusicDiskItem;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import com.cassetteecraft.cassetteecraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RecordingStudioBlockEntity extends BlockEntity {

    public static final int MAX_AUDIO_BYTES = 10 * 1024 * 1024;

    private String pendingTitle = "";
    private byte[] pendingAudioData = null;
    private boolean diskReady = false;
    public int encodeProgress = 0;
    public int encodeDuration = 0;
    private boolean isEncoding = false;

    public RecordingStudioBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.RECORDING_STUDIO.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RecordingStudioBlockEntity be) {
        if (!level.isClientSide() && be.isEncoding) {
            be.encodeProgress++;
            if (be.encodeProgress >= be.encodeDuration) {
                be.isEncoding = false;
                be.diskReady = true;
                be.encodeProgress = 0;
                be.setChanged();
            }
        }
    }

    public void receiveAudioData(String title, byte[] oggBytes) {
        this.pendingTitle = title;
        this.pendingAudioData = oggBytes;
        this.diskReady = false;
        this.isEncoding = true;
        this.encodeDuration = Math.max(40, oggBytes.length / 51200);
        this.encodeProgress = 0;
        setChanged();
    }

    public ItemStack collectDisk() {
        if (!diskReady || pendingAudioData == null) return ItemStack.EMPTY;
        ItemStack disk = new ItemStack(ModItems.CUSTOM_MUSIC_DISK.get());
        CompoundTag tag = disk.getOrCreateTag();
        tag.putString(CustomMusicDiskItem.NBT_TITLE, pendingTitle);
        tag.putByteArray(CustomMusicDiskItem.NBT_AUDIO, pendingAudioData);
        tag.putLong(CustomMusicDiskItem.NBT_CREATED, System.currentTimeMillis());
        pendingTitle = "";
        pendingAudioData = null;
        diskReady = false;
        setChanged();
        return disk;
    }

    public boolean isDiskReady() { return diskReady; }
    public boolean isEncoding() { return isEncoding; }
    public String getPendingTitle() { return pendingTitle; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("PendingTitle", pendingTitle);
        tag.putBoolean("DiskReady", diskReady);
        tag.putBoolean("IsEncoding", isEncoding);
        tag.putInt("EncodeProgress", encodeProgress);
        tag.putInt("EncodeDuration", encodeDuration);
        if (pendingAudioData != null) tag.putByteArray("PendingAudio", pendingAudioData);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        pendingTitle = tag.getString("PendingTitle");
        diskReady = tag.getBoolean("DiskReady");
        isEncoding = tag.getBoolean("IsEncoding");
        encodeProgress = tag.getInt("EncodeProgress");
        encodeDuration = tag.getInt("EncodeDuration");
        if (tag.contains("PendingAudio")) pendingAudioData = tag.getByteArray("PendingAudio");
    }
}
