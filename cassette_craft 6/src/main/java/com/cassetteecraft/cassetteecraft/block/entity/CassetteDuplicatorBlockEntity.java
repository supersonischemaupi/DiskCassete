package com.cassetteecraft.cassetteecraft.block.entity;

import com.cassetteecraft.cassetteecraft.item.CassetteTapeItem;
import com.cassetteecraft.cassetteecraft.item.CustomMusicDiskItem;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import com.cassetteecraft.cassetteecraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CassetteDuplicatorBlockEntity extends BlockEntity implements MenuProvider {

    public static final int SLOT_DISK = 0;
    public static final int SLOT_BLANK = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int DUPLICATION_TICKS = 100;

    private final SimpleContainer inventory = new SimpleContainer(3);
    public int progress = 0;
    private boolean isWorking = false;

    public CassetteDuplicatorBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CASSETTE_DUPLICATOR.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CassetteDuplicatorBlockEntity be) {
        if (level.isClientSide()) return;
        if (be.canProcess()) {
            be.isWorking = true;
            be.progress++;
            if (be.progress >= DUPLICATION_TICKS) {
                be.processResult();
                be.progress = 0;
                be.isWorking = false;
            }
            be.setChanged();
        } else if (be.progress > 0) {
            be.progress = 0;
            be.isWorking = false;
            be.setChanged();
        }
    }

    private boolean canProcess() {
        ItemStack diskStack = inventory.getItem(SLOT_DISK);
        ItemStack blankStack = inventory.getItem(SLOT_BLANK);
        ItemStack outputStack = inventory.getItem(SLOT_OUTPUT);
        return !diskStack.isEmpty() && !blankStack.isEmpty()
                && diskStack.getItem() instanceof CustomMusicDiskItem
                && blankStack.is(ModItems.BLANK_CASSETTE.get())
                && diskStack.hasTag()
                && outputStack.isEmpty();
    }

    private void processResult() {
        if (!canProcess()) return;
        ItemStack diskStack = inventory.getItem(SLOT_DISK);
        ItemStack blankStack = inventory.getItem(SLOT_BLANK);
        ItemStack cassette = new ItemStack(ModItems.CASSETTE_TAPE.get());
        CompoundTag sourceTag = diskStack.getTag();
        if (sourceTag != null) {
            CompoundTag tapeTag = cassette.getOrCreateTag();
            tapeTag.putString(CassetteTapeItem.NBT_TITLE, sourceTag.getString(CustomMusicDiskItem.NBT_TITLE));
            tapeTag.putByteArray(CassetteTapeItem.NBT_AUDIO, sourceTag.getByteArray(CustomMusicDiskItem.NBT_AUDIO));
        }
        inventory.setItem(SLOT_OUTPUT, cassette);
        blankStack.shrink(1);
    }

    public SimpleContainer getInventory() { return inventory; }
    public int getProgress() { return progress; }
    public boolean isWorking() { return isWorking; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putBoolean("IsWorking", isWorking);
        CompoundTag inv = new CompoundTag();
        for (int i = 0; i < 3; i++) {
            if (!inventory.getItem(i).isEmpty()) {
                inv.put("Slot" + i, inventory.getItem(i).save(registries));
            }
        }
        tag.put("Inventory", inv);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        isWorking = tag.getBoolean("IsWorking");
        if (tag.contains("Inventory")) {
            CompoundTag inv = tag.getCompound("Inventory");
            for (int i = 0; i < 3; i++) {
                if (inv.contains("Slot" + i)) {
                    inventory.setItem(i, ItemStack.parseOptional(registries, inv.getCompound("Slot" + i)));
                }
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.cassetteecraft.cassette_duplicator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return null;
    }
}
