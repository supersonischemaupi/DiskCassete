package com.cassetteecraft.cassetteecraft.registry;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.block.RecordingStudioBlock;
import com.cassetteecraft.cassetteecraft.block.CassetteDuplicatorBlock;
import com.cassetteecraft.cassetteecraft.block.CassettePlayerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(CassetteCraftMod.MOD_ID);

    // Recording Studio - where you encode MP3s or record audio into a custom Music Disk
    public static final DeferredBlock<RecordingStudioBlock> RECORDING_STUDIO =
            BLOCKS.register("recording_studio", () -> new RecordingStudioBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .strength(2.5f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            ));

    // Cassette Duplicator - converts a Music Disk into a Cassette Tape
    public static final DeferredBlock<CassetteDuplicatorBlock> CASSETTE_DUPLICATOR =
            BLOCKS.register("cassette_duplicator", () -> new CassetteDuplicatorBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.0f)
                            .sound(SoundType.METAL)
                            .noOcclusion()
            ));

    // Cassette Player - plays cassettes in-world
    public static final DeferredBlock<CassettePlayerBlock> CASSETTE_PLAYER =
            BLOCKS.register("cassette_player", () -> new CassettePlayerBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .strength(2.0f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
            ));
}
