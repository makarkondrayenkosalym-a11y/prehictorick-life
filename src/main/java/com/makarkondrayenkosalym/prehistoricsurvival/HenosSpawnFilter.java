package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Prevents the Prehistoric Fauna Henos boss from appearing in ordinary world
 * populations. It is not added to expanded spawn lists, and any remaining
 * natural, structure or chunk-generation attempt is cancelled here as a final guard.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HenosSpawnFilter {
    private static final String NAMESPACE = "prehistoricfauna";
    private static final java.util.Set<String> PATHS = java.util.Set.of("henos", "genos");

    private HenosSpawnFilter() {}

    public static boolean isHenos(EntityType<?> type) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        return id != null && id.getNamespace().equals(NAMESPACE) && PATHS.contains(id.getPath().toLowerCase(java.util.Locale.ROOT));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        if (!isHenos(mob.getType())) return;

        MobSpawnType type = event.getSpawnType();
        boolean automaticSpawn = type == MobSpawnType.NATURAL
                || type == MobSpawnType.CHUNK_GENERATION
                || type == MobSpawnType.STRUCTURE
                || type == MobSpawnType.PATROL
                || type == MobSpawnType.REINFORCEMENT;

        if (automaticSpawn) event.setSpawnCancelled(true);
    }
}
