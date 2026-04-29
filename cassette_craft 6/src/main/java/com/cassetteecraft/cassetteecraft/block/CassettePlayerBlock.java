package com.cassetteecraft.cassetteecraft.block;

import com.cassetteecraft.cassetteecraft.block.entity.CassettePlayerBlockEntity;
import com.cassetteecraft.cassetteecraft.item.CassetteTapeItem;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CassettePlayerBlock extends BaseEntityBlock {

    public CassettePlayerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CassettePlayerBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
                                               BlockPos pos, Player player, InteractionHand hand,
                                               BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CassettePlayerBlockEntity playerBe) {
                if (stack.getItem() instanceof CassetteTapeItem) {
                    // Insert cassette
                    if (playerBe.insertCassette(stack, player)) {
                        if (!player.isCreative()) {
                            stack.shrink(1);
                        }
                        return ItemInteractionResult.SUCCESS;
                    }
                } else if (stack.isEmpty()) {
                    // Eject cassette
                    ItemStack ejected = playerBe.ejectCassette();
                    if (!ejected.isEmpty()) {
                        player.getInventory().add(ejected);
                        return ItemInteractionResult.SUCCESS;
                    }
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CassettePlayerBlockEntity playerBe) {
                // Toggle play/pause
                playerBe.togglePlayback();
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CassettePlayerBlockEntity playerBe) {
                playerBe.stopPlayback();
                // Drop cassette if inserted
                ItemStack tape = playerBe.ejectCassette();
                if (!tape.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), tape);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                    BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.CASSETTE_PLAYER.get(),
                CassettePlayerBlockEntity::tick);
    }
}
