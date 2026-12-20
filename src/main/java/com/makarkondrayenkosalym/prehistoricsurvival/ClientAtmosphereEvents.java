package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Local-only color grading for a darker prehistoric atmosphere.
 * It intentionally does not change fog distance or the configured render distance.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientAtmosphereEvents {
    private ClientAtmosphereEvents() {
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        Float darkness = currentDarkness();
        if (darkness == null) return;
        event.setRed(lerp(event.getRed(), 0.004F, darkness));
        event.setGreen(lerp(event.getGreen(), 0.008F, darkness));
        event.setBlue(lerp(event.getBlue(), 0.014F, darkness));
    }

    private static Float currentDarkness() {
        if (!PrehistoricSurvival.isAtmosphereEnabled()) return null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null
                || !minecraft.level.dimensionType().hasSkyLight()) return null;

        long time = Math.floorMod(minecraft.level.getDayTime(), 24000L);
        boolean night = time >= 13000L && time < 23000L;
        boolean rain = minecraft.level.isRaining();
        boolean thunder = minecraft.level.isThundering();
        if (!night && !rain) return null;

        String biomePath = minecraft.level.getBiome(minecraft.player.blockPosition())
                .unwrapKey().map(key -> key.location().getPath()).orElse("");
        boolean denseBiome = biomePath.contains("forest") || biomePath.contains("jungle")
                || biomePath.contains("swamp") || biomePath.contains("mangrove")
                || biomePath.contains("marsh") || biomePath.contains("bog")
                || biomePath.contains("fen") || biomePath.contains("pebas")
                || biomePath.contains("taiga");

        float darkness = night ? (denseBiome ? 0.94F : 0.84F) : 0.48F;
        if (rain) darkness = Math.min(0.98F, darkness + 0.04F);
        if (thunder) darkness = Math.min(0.99F, darkness + 0.04F);
        if (PrehistoricAtmosphereClient.getNearestThreatDistanceSqr() < 35.0D * 35.0D) {
            darkness = Math.min(0.99F, darkness + 0.04F);
        }
        return darkness;
    }

    private static float lerp(float start, float end, float amount) {
        return start + (end - start) * amount;
    }
}
