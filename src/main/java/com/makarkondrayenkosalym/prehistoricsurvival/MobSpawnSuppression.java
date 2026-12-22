package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Removes unwanted vanilla ambush mobs from natural spawn attempts. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobSpawnSuppression {
    private MobSpawnSuppression() {}

    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        EntityType<?> type = event.getEntity().getType();
        if (type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER
                || type == EntityType.CREEPER) event.setResult(Event.Result.DENY);
    }
}
