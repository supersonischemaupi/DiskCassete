package com.cassetteecraft.cassetteecraft.registry;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CassetteCraftMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CASSETTEECRAFT_TAB =
            CREATIVE_TABS.register("cassetteecraft_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cassetteecraft"))
                    .icon(() -> ModItems.WALKMAN.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.RECORDING_STUDIO.get());
                        output.accept(ModItems.CASSETTE_DUPLICATOR.get());
                        output.accept(ModItems.CASSETTE_PLAYER.get());
                        output.accept(ModItems.BLANK_CASSETTE.get());
                        output.accept(ModItems.CUSTOM_MUSIC_DISK.get());
                        output.accept(ModItems.CASSETTE_TAPE.get());
                        output.accept(ModItems.WALKMAN.get());
                    })
                    .build());
}
