package com.cassetteecraft.cassetteecraft.registry;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.item.CustomMusicDiskItem;
import com.cassetteecraft.cassetteecraft.item.CassetteTapeItem;
import com.cassetteecraft.cassetteecraft.item.WalkmanItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CassetteCraftMod.MOD_ID);

    // Block items
    public static final DeferredItem<BlockItem> RECORDING_STUDIO =
            ITEMS.registerSimpleBlockItem("recording_studio", ModBlocks.RECORDING_STUDIO);

    public static final DeferredItem<BlockItem> CASSETTE_DUPLICATOR =
            ITEMS.registerSimpleBlockItem("cassette_duplicator", ModBlocks.CASSETTE_DUPLICATOR);

    public static final DeferredItem<BlockItem> CASSETTE_PLAYER =
            ITEMS.registerSimpleBlockItem("cassette_player", ModBlocks.CASSETTE_PLAYER);

    // Custom Music Disk - stores encoded audio data in NBT
    public static final DeferredItem<CustomMusicDiskItem> CUSTOM_MUSIC_DISK =
            ITEMS.register("custom_music_disk", () -> new CustomMusicDiskItem(
                    new Item.Properties().stacksTo(1)
            ));

    // Cassette Tape - created from a Music Disk in the Duplicator
    public static final DeferredItem<CassetteTapeItem> CASSETTE_TAPE =
            ITEMS.register("cassette_tape", () -> new CassetteTapeItem(
                    new Item.Properties().stacksTo(1)
            ));

    // Blank Cassette - crafted, used in Duplicator
    public static final DeferredItem<Item> BLANK_CASSETTE =
            ITEMS.registerSimpleItem("blank_cassette",
                    new Item.Properties().stacksTo(16));

    // Walkman - held item that plays cassettes
    public static final DeferredItem<WalkmanItem> WALKMAN =
            ITEMS.register("walkman", () -> new WalkmanItem(
                    new Item.Properties().stacksTo(1).durability(200)
            ));
}
