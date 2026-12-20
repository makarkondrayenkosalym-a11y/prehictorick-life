package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Local-only atmospheric rendering. It does not alter server world state and
 * avoids water, lava and powder-snow fog so it can coexist with vanilla
 * submersion effects.
 */
@Mod.EventBusSubscriber(
        modid = PrehistoricSurvival.MOD_ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class ClientAtmosphereEvents {
    private ClientAtmosphereEvents() {
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float strength = atmosphereStrength();
        if (strength <= 0.01F) return;

        float tint = Math.min(0.88F, strength * 0.84F);
        event.setRed(lerp(event.getRed(), 0.13F, tint));
        event.setGreen(lerp(event.getGreen(), 0.18F, tint));
        event.setBlue(lerp(event.getBlue(), 0.21F, tint));
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.isCanceled()
                || event.getType() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }

        float strength = atmosphereStrength();
        if (strength <= 0.01F) return;

        // Only shorten terrain visibility. Vanilla underwater/lava/powder-snow
        // fog and other mods' already-cancelled fog events remain untouched.
        float distanceFactor = Math.max(0.18F, 1.0F - strength * 0.82F);
        event.scaleFarPlaneDistance(distanceFactor);
        event.setCanceled(true);
    }

    private static float atmosphereStrength() {
        if (!PrehistoricSurvival.isAtmosphereEnabled()) return 0.0F;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null
                || !minecraft.level.dimension().equals(Level.OVERWORLD)) {
            return 0.0F;
        }

        long time = Math.floorMod(minecraft.level.getDayTime(), 24000L);
        boolean night = time >= 13000L && time < 23000L;
        boolean rain = minecraft.level.isRaining();
        boolean thunder = minecraft.level.isThundering();
        if (!night && !rain) return 0.0F;

        String biomePath = minecraft.level.getBiome(minecraft.player.blockPosition())
                .unwrapKey().map(key -> key.location().getPath()).orElse("");
        boolean denseBiome = biomePath.contains("forest")
                || biomePath.contains("jungle")
                || biomePath.contains("swamp")
                || biomePath.contains("mangrove")
                || biomePath.contains("marsh")
                || biomePath.contains("bog")
                || biomePath.contains("fen")
                || biomePath.contains("pebas")
                || biomePath.contains("taiga");

        float strength = 0.0F;
        if (night) strength += denseBiome ? 0.48F : 0.30F;
        if (rain) strength += denseBiome ? 0.34F : 0.20F;
        if (thunder) strength += 0.18F;
        if (denseBiome) strength += 0.10F;
        strength *= (float) PrehistoricSurvival.getAtmosphereFogStrength();
        return Math.min(1.0F, strength);
    }

    private static float lerp(float start, float end, float amount) {
        return start + (end - start) * amount;
    }
}
