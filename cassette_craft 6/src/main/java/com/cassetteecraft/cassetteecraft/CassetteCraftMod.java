package com.cassetteecraft.cassetteecraft;

import com.cassetteecraft.cassetteecraft.registry.ModBlocks;
import com.cassetteecraft.cassetteecraft.registry.ModBlockEntities;
import com.cassetteecraft.cassetteecraft.registry.ModItems;
import com.cassetteecraft.cassetteecraft.registry.ModCreativeTabs;
import com.cassetteecraft.cassetteecraft.network.ModPackets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(CassetteCraftMod.MOD_ID)
public class CassetteCraftMod {
    public static final String MOD_ID = "cassetteecraft";

    public CassetteCraftMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        ModPackets.register();
    }
}
