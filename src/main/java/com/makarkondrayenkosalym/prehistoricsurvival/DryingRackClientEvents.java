package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only renderer registration, kept out of the dedicated-server class loading path. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DryingRackClientEvents {
    private DryingRackClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PrimitiveForaging.DRYING_RACK_BLOCK_ENTITY.get(),
                DryingRackBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(PrimitiveForaging.SAWHORSE_BLOCK_ENTITY.get(),
                SawhorseBlockEntityRenderer::new);
    }
}
