package com.cassetteecraft.cassetteecraft.block.entity;

import com.cassetteecraft.cassetteecraft.item.CassetteTapeItem;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import com.cassetteecraft.cassetteecraft.sound.DynamicSoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CassettePlayerBlockEntity extends BlockEntity {

    private ItemStack insertedCassette = ItemStack.EMPTY;
    private boolean isPlaying = false;

    public CassettePlayerBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CASSETTE_PLAYER.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CassettePlayerBlockEntity be) {
        if (level.isClientSide() && be.isPlaying) {
            DynamicSoundManager.tickBlockPlayer(level, pos, be);
        }
    }

    public boolean insertCassette(ItemStack tape, Player player) {
        if (!insertedCassette.isEmpty()) return false;
        if (!(tape.getItem() instanceof CassetteTapeItem)) return false;
        insertedCassette = tape.copyWithCount(1);
        isPlaying = true;
        setChanged();
        if (level != null && level.isClientSide()) startClientPlayback();
        return true;
    }

    public ItemStack ejectCassette() {
        if (insertedCassette.isEmpty()) return ItemStack.EMPTY;
        stopPlayback();
        ItemStack ejected = insertedCassette.copy();
        insertedCassette = ItemStack.EMPTY;
        setChanged();
        return ejected;
    }

    public void togglePlayback() {
        if (insertedCassette.isEmpty()) return;
        isPlaying = !isPlaying;
        setChanged();
        if (level != null && level.isClientSide()) {
            if (isPlaying) startClientPlayback(); else stopClientPlayback();
        }
    }

    public void stopPlayback() {
        if (!isPlaying) return;
        isPlaying = false;
        setChanged();
        if (level != null && level.isClientSide()) stopClientPlayback();
    }

    private void startClientPlayback() {
        if (insertedCassette.isEmpty()) return;
        byte[] audioData = insertedCassette.hasTag()
                ? insertedCassette.getTag().getByteArray(CassetteTapeItem.NBT_AUDIO)
                : new byte[0];
        if (audioData.length > 0) DynamicSoundManager.playAtBlock(audioData, worldPosition);
    }

    private void stopClientPlayback() {
        DynamicSoundManager.stopAtBlock(worldPosition);
    }

    public ItemStack getInsertedCassette() { return insertedCassette; }
    public boolean isPlaying() { return isPlaying; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("IsPlaying", isPlaying);
        if (!insertedCassette.isEmpty()) {
            tag.put("InsertedCassette", insertedCassette.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        isPlaying = tag.getBoolean("IsPlaying");
        if (tag.contains("InsertedCassette")) {
            insertedCassette = ItemStack.parseOptional(registries, tag.getCompound("InsertedCassette"));
        }
    }
}
