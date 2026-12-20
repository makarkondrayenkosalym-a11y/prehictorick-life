package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Small client HUD for server-synchronised expedition survival values. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SurvivalHud {
    private static volatile int hydration = 100;
    private static volatile int stamina = 100;
    private static volatile int temperature = 50;

    private SurvivalHud() {}

    public static void update(int newHydration, int newStamina, int newTemperature) {
        hydration = clamp(newHydration);
        stamina = clamp(newStamina);
        temperature = clamp(newTemperature);
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isCreative() || minecraft.player.isSpectator()) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int x = 8, y = 8, width = 86;
        graphics.fill(x - 3, y - 3, x + 150, y + 48, 0x990B1112);
        drawBar(graphics, minecraft, x, y, width, "ВОДА", hydration,
                hydration > 30 ? 0xFF4A9BC5 : 0xFFC65D4D);
        drawBar(graphics, minecraft, x, y + 16, width, "СИЛЫ", stamina,
                stamina > 25 ? 0xFF78AD69 : 0xFFC69B4D);
        int tempColor = temperature < 20 || temperature > 82 ? 0xFFC65D4D : 0xFFB88C52;
        drawBar(graphics, minecraft, x, y + 32, width, "ТЕМП", temperature, tempColor);
    }

    private static void drawBar(GuiGraphics graphics, Minecraft minecraft, int x, int y, int width,
                                String label, int value, int fillColor) {
        graphics.drawString(minecraft.font, label, x, y, 0xFFE7E0CE, false);
        int barX = x + 42, barY = y + 2;
        graphics.fill(barX, barY, barX + width, barY + 8, 0xFF303A39);
        int filled = width * value / 100;
        if (filled > 0) graphics.fill(barX, barY, barX + filled, barY + 8, fillColor);
        graphics.drawString(minecraft.font, value + "%", barX + width + 5, y, 0xFFE7E0CE, false);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
