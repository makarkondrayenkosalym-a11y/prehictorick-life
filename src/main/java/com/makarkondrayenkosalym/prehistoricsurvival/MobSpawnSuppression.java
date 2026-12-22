package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Blocks vanilla and hostile modded spider spawns, while retaining the existing creeper filter. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSpawnSuppression {
    private MobSpawnSuppression() {}

    private static boolean isSuppressed(EntityType<?> type) {
        if (type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER || type == EntityType.CREEPER) {
            return true;
        }

        // Some creature packs register their spiders under their own namespaces.
        // Match only hostile mobs so harmless spider-like animals are not removed.
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        return type.getCategory() == MobCategory.MONSTER
                && id != null
                && id.getPath().contains("spider");
    }

    @SubscribeEvent
    public static void onSpawnPlacement(MobSpawnEvent.SpawnPlacementCheck event) {
        if (isSuppressed(event.getEntityType())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (isSuppressed(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }
}
