package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Gives the optional prehistoric ecosystem mods safe natural placement rules.
 * The biome and mob-cap checks are still performed by Minecraft's natural spawner.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class OptionalPrehistoricSpawnCompatibility {
    private static final String UNUSUAL = "unusualprehistory";
    private static final String SHINEAL = "shineals_prehistoric_expansion";

    private OptionalPrehistoricSpawnCompatibility() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerOptionalPlacements(SpawnPlacementRegisterEvent event) {
        for (EntityType<?> rawType : ForgeRegistries.ENTITY_TYPES.getValues()) {
            var id = ForgeRegistries.ENTITY_TYPES.getKey(rawType);
            if (id == null || rawType.getCategory() == MobCategory.MISC) continue;
            if (!id.getNamespace().equals(UNUSUAL) && !id.getNamespace().equals(SHINEAL)) continue;
            String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
            if (path.contains("slime") || path.contains("sludge") || path.equals("encrusted")) continue;
            if (id.toString().equals("unusualprehistory:iceberg_mammoth")
                    || id.toString().equals("unusualprehistory:iceberg_smilodon")) continue;

            @SuppressWarnings("unchecked")
            EntityType<Entity> entityType = (EntityType<Entity>) rawType;
            MobCategory category = rawType.getCategory();
            boolean aquatic = category == MobCategory.WATER_CREATURE
                    || category == MobCategory.WATER_AMBIENT
                    || category == MobCategory.UNDERGROUND_WATER_CREATURE
                    || category == MobCategory.AXOLOTLS;

            if (aquatic) {
                event.register(entityType, SpawnPlacements.Type.IN_WATER,
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        OptionalPrehistoricSpawnCompatibility::canSpawnInNaturalWater,
                        SpawnPlacementRegisterEvent.Operation.REPLACE);
            } else {
                event.register(entityType, SpawnPlacements.Type.ON_GROUND,
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        OptionalPrehistoricSpawnCompatibility::canSpawnOnNaturalGround,
                        SpawnPlacementRegisterEvent.Operation.REPLACE);
            }
        }
    }

    private static boolean naturalReason(MobSpawnType reason) {
        return reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION;
    }

    private static boolean canSpawnOnNaturalGround(EntityType<Entity> type,
                                                    ServerLevelAccessor level,
                                                    MobSpawnType reason,
                                                    BlockPos pos,
                                                    RandomSource random) {
        if (!naturalReason(reason)) return false;
        BlockPos groundPos = pos.below();
        BlockPos headPos = pos.above();
        if (!level.hasChunkAt(groundPos) || !level.hasChunkAt(pos) || !level.hasChunkAt(headPos)) return false;

        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(headPos);
        BlockState ground = level.getBlockState(groundPos);
        if (!level.getFluidState(pos).isEmpty()
                || !level.getFluidState(headPos).isEmpty()
                || !feet.getCollisionShape(level, pos).isEmpty()
                || !head.getCollisionShape(level, headPos).isEmpty()
                || !ground.isFaceSturdy(level, groundPos, Direction.UP)) return false;

        boolean naturalSurface = ground.is(BlockTags.DIRT)
                || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                || ground.is(BlockTags.SAND)
                || ground.is(Blocks.GRAVEL)
                || ground.is(Blocks.MUD)
                || ground.is(Blocks.PACKED_MUD)
                || ground.is(Blocks.CLAY)
                || ground.is(Blocks.SNOW_BLOCK)
                || ground.is(Blocks.MOSS_BLOCK);
        return naturalSurface && level.getMaxLocalRawBrightness(pos) > 7;
    }

    private static boolean canSpawnInNaturalWater(EntityType<Entity> type,
                                                  ServerLevelAccessor level,
                                                  MobSpawnType reason,
                                                  BlockPos pos,
                                                  RandomSource random) {
        if (!naturalReason(reason)) return false;
        if (!level.hasChunkAt(pos) || !level.hasChunkAt(pos.below())) return false;
        return level.getFluidState(pos).is(FluidTags.WATER)
                && level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
