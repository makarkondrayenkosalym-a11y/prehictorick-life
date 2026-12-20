package com.makarkondrayenkosalym.prehistoricsurvival.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * Compatibility guard for two third-party entities that register their spawn
 * placement more than once in the user's 1.20.1 modpack.
 *
 * The first registration is left untouched. Only a second registration for
 * the exact affected entity IDs is skipped, so the existing placement rule
 * remains active and all other entity registrations keep vanilla behaviour.
 */
@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Set<String> DUPLICATE_REGISTRATION_IDS = Set.of(
            "unusualprehistory:stethacanthus",
            "shineals_prehistoric_expansion:mammoth"
    );

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static <T extends Mob> void prehistoricSurvival$skipKnownDuplicate(
            EntityType<T> entityType,
            SpawnPlacements.Type placementType,
            Heightmap.Types heightmapType,
            SpawnPlacements.SpawnPredicate<T> predicate,
            CallbackInfo callbackInfo
    ) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        if (id == null || !DUPLICATE_REGISTRATION_IDS.contains(id.toString())) {
            return;
        }

        // getPlacementType returns null until the first rule has been installed.
        // On a duplicate call, preserve that first rule and ignore only the repeat.
        if (SpawnPlacements.getPlacementType(entityType) != null) {
            LOGGER.warn("[Prehistoric Survival] Ignored duplicate spawn-placement registration for {}. "
                    + "The first registered placement remains active.", id);
            callbackInfo.cancel();
        }
    }
}
