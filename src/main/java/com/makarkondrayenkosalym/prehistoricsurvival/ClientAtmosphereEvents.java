package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Local-only fog rendering, preserving vanilla underwater, lava and powder-snow fog. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientAtmosphereEvents {
    private ClientAtmosphereEvents() {
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        FogProfile profile = currentProfile();
        if (profile == null) return;
        event.setRed(lerp(event.getRed(), 0.004F, profile.darkness));
        event.setGreen(lerp(event.getGreen(), 0.008F, profile.darkness));
        event.setBlue(lerp(event.getBlue(), 0.014F, profile.darkness));
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.isCanceled() || event.getType() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        FogProfile profile = currentProfile();
        if (profile == null || profile.farDistance >= event.getFarPlaneDistance()) return;
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(profile.farDistance);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    private static FogProfile currentProfile() {
        if (!PrehistoricSurvival.isAtmosphereEnabled()) return null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null
                || !minecraft.level.dimension().equals(Level.OVERWORLD)) return null;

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

        float farDistance = night ? (denseBiome ? 10.0F : 19.0F) : 38.0F;
        if (rain) farDistance *= denseBiome ? 0.72F : 0.82F;
        if (thunder) farDistance *= 0.82F;
        farDistance /= (float) Math.max(0.75D, PrehistoricSurvival.getAtmosphereFogStrength());

        double nearestThreat = PrehistoricAtmosphereClient.getNearestThreatDistanceSqr();
        if (nearestThreat < 40.0D * 40.0D)
            farDistance = Math.min(farDistance, denseBiome ? 7.0F : 11.0F);
        farDistance = Math.max(6.0F, farDistance);

        float darkness = night ? (denseBiome ? 0.94F : 0.84F) : 0.48F;
        if (rain) darkness = Math.min(0.98F, darkness + 0.04F);
        if (thunder) darkness = Math.min(0.99F, darkness + 0.04F);
        if (nearestThreat < 35.0D * 35.0D) darkness = Math.min(0.99F, darkness + 0.04F);
        return new FogProfile(farDistance, darkness);
    }

    private static float lerp(float start, float end, float amount) {
        return start + (end - start) * amount;
    }

    private record FogProfile(float farDistance, float darkness) {
    }
}
