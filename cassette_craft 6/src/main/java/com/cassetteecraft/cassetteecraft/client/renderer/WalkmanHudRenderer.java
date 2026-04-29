package com.cassetteecraft.cassetteecraft.client.renderer;

import com.cassetteecraft.cassetteecraft.item.WalkmanItem;
import com.cassetteecraft.cassetteecraft.sound.DynamicSoundManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "cassetteecraft", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class WalkmanHudRenderer {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        ItemStack walkman = findWalkman(mc);
        if (walkman.isEmpty() || !WalkmanItem.isPlaying(walkman)) return;

        String title = WalkmanItem.getLoadedTitle(walkman);
        if (title.isEmpty()) return;

        var graphics = event.getGuiGraphics();
        var font = mc.font;
        int screenH = mc.getWindow().getGuiScaledHeight();

        int x = 10;
        int y = screenH - 80;

        int panelW = Math.max(140, font.width(title) + 24);
        graphics.fill(x - 4, y - 4, x + panelW, y + 36, 0x99000000);
        graphics.drawString(font, "§7Now Playing", x, y, 0xAAAAAA);
        String displayTitle = title.length() > 24 ? title.substring(0, 22) + "…" : title;
        graphics.drawString(font, "§f" + displayTitle, x, y + 11, 0xFFFFFF);

        boolean playing = DynamicSoundManager.isPersonalPlaying();
        graphics.drawString(font, playing ? "§a▶" : "§7⏸", x, y + 22, 0xFFFFFF);

        if (playing) {
            long t = System.currentTimeMillis();
            for (int i = 0; i < 5; i++) {
                int barH = (int) (8 * (0.4 + 0.6 * Math.abs(Math.sin((t / 200.0) + i * 0.7))));
                graphics.fill(x + 16 + i * 5, y + 22 + (8 - barH), x + 19 + i * 5, y + 30, 0xFF44FF44);
            }
        }
    }

    private static ItemStack findWalkman(Minecraft mc) {
        if (mc.player == null) return ItemStack.EMPTY;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() instanceof WalkmanItem) return stack;
        }
        return ItemStack.EMPTY;
    }
}
