package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Blocks only natural and chunk-generation spawns of vanilla and hostile modded spiders. */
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

    private static boolean isNaturalSpawn(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL
                || spawnType == MobSpawnType.CHUNK_GENERATION;
    }

    @SubscribeEvent
    public static void onSpawnPlacement(MobSpawnEvent.SpawnPlacementCheck event) {
        if (isNaturalSpawn(event.getSpawnType()) && isSuppressed(event.getEntityType())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (isNaturalSpawn(event.getSpawnType()) && isSuppressed(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }
}
