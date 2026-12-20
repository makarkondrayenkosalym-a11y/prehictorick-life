package com.makarkondrayenkosalym.prehistoricsurvival.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Compatibility guard for the two duplicate placement registrations found
 * in the user's 1.20.1 modpack. This mixin deliberately declares no static
 * fields: SpawnPlacements invokes register from its own class initializer,
 * so injected static fields are unsafe during that early phase.
 */
@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static <T extends Mob> void prehistoricSurvival$skipKnownDuplicate(
            EntityType<T> entityType,
            SpawnPlacements.Type placementType,
            Heightmap.Types heightmapType,
            SpawnPlacements.SpawnPredicate<T> predicate,
            CallbackInfo callbackInfo
    ) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        if (id == null) return;

        boolean affected = (id.getNamespace().equals("unusualprehistory")
                && id.getPath().equals("stethacanthus"))
                || (id.getNamespace().equals("shineals_prehistoric_expansion")
                && id.getPath().equals("mammoth"));
        if (!affected) return;

        if (SpawnPlacements.getPlacementType(entityType) != null) {
            LogUtils.getLogger().warn(
                    "[Prehistoric Survival] Ignored duplicate spawn-placement registration for {}. "
                            + "The first registered placement remains active.", id);
            callbackInfo.cancel();
        }
    }
}
