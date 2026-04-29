package com.cassetteecraft.cassetteecraft.client;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = CassetteCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Client-side initialization
        // WalkmanHudRenderer is registered via @EventBusSubscriber(BUS.GAME)
        // so it auto-registers when the class is loaded.
    }
}
