package com.cassetteecraft.cassetteecraft.block;

import com.cassetteecraft.cassetteecraft.block.entity.CassetteDuplicatorBlockEntity;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CassetteDuplicatorBlock extends BaseEntityBlock {

    public CassetteDuplicatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CassetteDuplicatorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hitResult) {
        // Duplicator works automatically - just show status message
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CassetteDuplicatorBlockEntity duplicator) {
                player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                        duplicator.isWorking()
                            ? "§eEncoding... " + (duplicator.progress * 100 / CassetteDuplicatorBlockEntity.DUPLICATION_TICKS) + "%"
                            : "§7Insert a Music Disk + Blank Cassette to begin."
                    ), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                    BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.CASSETTE_DUPLICATOR.get(),
                CassetteDuplicatorBlockEntity::tick);
    }
}
