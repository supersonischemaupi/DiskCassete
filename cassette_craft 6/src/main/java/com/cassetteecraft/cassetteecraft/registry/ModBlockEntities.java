package com.cassetteecraft.cassetteecraft.registry;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.block.entity.RecordingStudioBlockEntity;
import com.cassetteecraft.cassetteecraft.block.entity.CassetteDuplicatorBlockEntity;
import com.cassetteecraft.cassetteecraft.block.entity.CassettePlayerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CassetteCraftMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecordingStudioBlockEntity>>
            RECORDING_STUDIO = BLOCK_ENTITIES.register("recording_studio",
            () -> BlockEntityType.Builder.of(RecordingStudioBlockEntity::new,
                    ModBlocks.RECORDING_STUDIO.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CassetteDuplicatorBlockEntity>>
            CASSETTE_DUPLICATOR = BLOCK_ENTITIES.register("cassette_duplicator",
            () -> BlockEntityType.Builder.of(CassetteDuplicatorBlockEntity::new,
                    ModBlocks.CASSETTE_DUPLICATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CassettePlayerBlockEntity>>
            CASSETTE_PLAYER = BLOCK_ENTITIES.register("cassette_player",
            () -> BlockEntityType.Builder.of(CassettePlayerBlockEntity::new,
                    ModBlocks.CASSETTE_PLAYER.get()).build(null));
}
