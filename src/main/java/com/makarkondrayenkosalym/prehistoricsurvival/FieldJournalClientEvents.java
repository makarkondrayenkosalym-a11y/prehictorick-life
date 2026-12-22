package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client event listener kept separate from common/server classes. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FieldJournalClientEvents {
    private FieldJournalClientEvents() {
    }

    @SubscribeEvent
    public static void onGuiRender(RenderGuiEvent.Post event) {
        if (Minecraft.getInstance().player == null) return;
        FieldJournalClient.renderStudyProgress(event.getGuiGraphics());
        FieldJournalClient.renderDiscoveryToast(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;
        if (FieldJournalClient.OPEN_JOURNAL.consumeClick()) {
            JournalNetwork.requestJournal();
        }
        if (FieldJournalClient.TOGGLE_SURVIVAL_HUD.consumeClick()) {
            boolean visible = SurvivalHud.toggleVisibility();
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(Component.translatable(
                        visible ? "message.prehistoric_survival.hud.enabled"
                                : "message.prehistoric_survival.hud.disabled"), true);
            }
        }
    }
}
