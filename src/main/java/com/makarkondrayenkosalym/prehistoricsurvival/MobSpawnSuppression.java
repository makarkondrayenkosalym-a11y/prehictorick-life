package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Blocks vanilla spider and creeper spawns at both placement and finalization stages. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSpawnSuppression {
    private MobSpawnSuppression() {}

    private static boolean isSuppressed(EntityType<?> type) {
        return type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER
                || type == EntityType.CREEPER;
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
