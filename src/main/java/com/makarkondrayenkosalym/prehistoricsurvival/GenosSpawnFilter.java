package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Prevents the Genos entity from the One Punch Man add-on from joining naturally
 * generated prehistoric worlds. Explicit spawn eggs, commands and spawners remain usable.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GenosSpawnFilter {
    private GenosSpawnFilter() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null || !id.getPath().toLowerCase(java.util.Locale.ROOT).contains("genos")) {
            return;
        }

        MobSpawnType type = event.getSpawnType();
        boolean naturalWorldSpawn = type == MobSpawnType.NATURAL
                || type == MobSpawnType.CHUNK_GENERATION
                || type == MobSpawnType.STRUCTURE
                || type == MobSpawnType.PATROL
                || type == MobSpawnType.REINFORCEMENT;

        if (naturalWorldSpawn) {
            event.setSpawnCancelled(true);
        }
    }
}
