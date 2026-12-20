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
 * Compatibility guard for duplicate spawn-placement registrations from
 * optional creature mods. Minecraft only supports one placement definition
 * per EntityType, so a second registration is invalid regardless of namespace.
 * The first registered predicate is preserved; only the duplicate call is skipped.
 * This mixin deliberately declares no static fields because SpawnPlacements
 * may invoke register during its own early class initialization.
 */
@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static <T extends Mob> void prehistoricSurvival$skipDuplicatePlacement(
            EntityType<T> entityType,
            SpawnPlacements.Type placementType,
            Heightmap.Types heightmapType,
            SpawnPlacements.SpawnPredicate<T> predicate,
            CallbackInfo callbackInfo
    ) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        if (id == null) return;

        // getPlacementType returns null for an unregistered type. If a value
        // already exists, vanilla would throw IllegalStateException on register.
        if (SpawnPlacements.getPlacementType(entityType) != null) {
            LogUtils.getLogger().warn(
                    "[Prehistoric Survival] Skipped duplicate spawn-placement registration for {}. "
                            + "The first registered placement remains active.", id);
            callbackInfo.cancel();
        }
    }
}
