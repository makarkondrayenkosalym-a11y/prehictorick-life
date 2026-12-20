package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Subtle red edge flash on any client-visible damage hit. No texture or packet required. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DamageScreenOverlay {
    private DamageScreenOverlay() {
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || player.isCreative() || player.isSpectator() || player.hurtTime <= 0) return;

        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int alpha = Math.min(86, player.hurtTime * 9);
        if (alpha <= 0) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int edge = (alpha << 24) | 0x790D12;
        int innerAlpha = Math.max(0, alpha / 2);
        int inner = (innerAlpha << 24) | 0xA51A20;

        // A brief vignette at the screen edges keeps the crosshair and world readable.
        graphics.fill(0, 0, width, 7, edge);
        graphics.fill(0, height - 7, width, height, edge);
        graphics.fill(0, 0, 7, height, edge);
        graphics.fill(width - 7, 0, width, height, edge);
        graphics.fill(0, 7, width, 10, inner);
        graphics.fill(0, height - 10, width, height - 7, inner);
        graphics.fill(7, 0, 10, height, inner);
        graphics.fill(width - 10, 0, width - 7, height, inner);
    }
}
