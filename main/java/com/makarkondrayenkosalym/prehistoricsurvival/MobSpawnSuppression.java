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

/**
 * Prevents unwanted automatic spawns without disabling spawn eggs, commands or spawners.
 * The spider/creeper rule stays limited to ordinary natural population.
 * Selected stone-throwing brute mobs are excluded from all normal world-spawn routes.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSpawnSuppression {
    private MobSpawnSuppression() {}

    private static boolean isSuppressed(EntityType<?> type) {
        if (type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER || type == EntityType.CREEPER) {
            return true;
        }

        // Some creature packs register their spiders under their own namespaces.
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        return type.getCategory() == MobCategory.MONSTER
                && id != null
                && id.getPath().contains("spider");
    }

    /**
     * Lycanites Mobs' Troll is the stone-skinned, boulder-throwing brute;
     * its Lobber is the ranged lava brute. Also match explicit Bulwark/Bullark
     * Brute/Lobber registry paths from compatible packs without touching other mobs.
     */
    private static boolean isExcludedBrute(EntityType<?> type) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null) return false;

        String namespace = id.getNamespace();
        String path = id.getPath();
        if ("lycanitesmobs".equals(namespace)
                && ("troll".equals(path) || "lobber".equals(path))) {
            return true;
        }

        boolean bulwark = path.contains("bulwark") || path.contains("bullark");
        boolean bruteOrLobber = path.contains("brute") || path.contains("lobber");
        return bulwark && bruteOrLobber;
    }

    private static boolean isNaturalSpawn(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL
                || spawnType == MobSpawnType.CHUNK_GENERATION;
    }

    private static boolean isAutomaticBruteSpawn(MobSpawnType spawnType) {
        return isNaturalSpawn(spawnType)
                || spawnType == MobSpawnType.STRUCTURE
                || spawnType == MobSpawnType.PATROL
                || spawnType == MobSpawnType.REINFORCEMENT;
    }

    @SubscribeEvent
    public static void onSpawnPlacement(MobSpawnEvent.SpawnPlacementCheck event) {
        if (isNaturalSpawn(event.getSpawnType()) && isSuppressed(event.getEntityType())) {
            event.setResult(Event.Result.DENY);
            return;
        }
        if (isAutomaticBruteSpawn(event.getSpawnType()) && isExcludedBrute(event.getEntityType())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType spawnType = event.getSpawnType();
        if (isNaturalSpawn(spawnType) && isSuppressed(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
            return;
        }
        if (isAutomaticBruteSpawn(spawnType) && isExcludedBrute(event.getEntity().getType())) {
            event.setSpawnCancelled(true);
        }
    }
}
