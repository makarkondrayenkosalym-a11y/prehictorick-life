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
 * Gives optional prehistoric and crocodilian creature packs safe natural placement rules.
 * The biome and mob-cap checks are still performed by Minecraft's natural spawner.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class OptionalPrehistoricSpawnCompatibility {
    private static final String UNUSUAL = "unusualprehistory";
    private static final String SHINEAL = "shineals_prehistoric_expansion";

    private OptionalPrehistoricSpawnCompatibility() {}

    private static boolean isFishOrSquidPath(String path) {
        // Keep ordinary small fish / cephalopods out, but allow sharks and
        // prehistoric marine megafauna to receive their required water placement.
        if (path.contains("giant_squid") || path.contains("giant_octopus")) return false;
        return path.contains("fish") || path.contains("squid") || path.contains("octopus")
                || path.contains("cod") || path.contains("salmon") || path.contains("puffer")
                || path.contains("carp") || path.contains("killifish") || path.contains("minnow")
                || path.contains("cyprin") || path.contains("piranha") || path.contains("garfish")
                || path.contains("pupfish") || path.contains("mudskipper") || path.contains("herring")
                || path.contains("trout") || path.contains("anchovy") || path.contains("bass");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerOptionalPlacements(SpawnPlacementRegisterEvent event) {
        for (EntityType<?> rawType : ForgeRegistries.ENTITY_TYPES.getValues()) {
            var id = ForgeRegistries.ENTITY_TYPES.getKey(rawType);
            if (id == null || rawType.getCategory() == MobCategory.MISC) continue;

            String namespace = id.getNamespace();
            String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
            boolean prehistoric = namespace.equals("prehistoricfauna")
                    || namespace.equals("unearthed_journey")
                    || namespace.equals(UNUSUAL) || namespace.equals(SHINEAL);
            // Optional crocodilian packs and Titanoboa do not share one stable
            // namespace. Resolve those by registry path instead of hard-binding
            // the addon to a specific creature mod.
            boolean integratedWildlife = isShorelineAmbusherPath(path)
                    || isKnownOptionalWildlifePath(path);
            if (!prehistoric && !integratedWildlife) continue;

            // Henos/Genos is a structure boss, never part of ordinary prehistoric populations.
            if (namespace.equals("prehistoricfauna")
                    && (path.equals("henos") || path.equals("genos"))) continue;

            if (isFishOrSquidPath(path)) continue;
            if (path.endsWith("_skeleton") || path.endsWith("_skull")
                    || path.contains("sentinel")
                    || path.contains("slime") || path.contains("sludge")
                    || path.equals("encrusted")) continue;
            if (id.toString().equals("unusualprehistory:iceberg_mammoth")
                    || id.toString().equals("unusualprehistory:iceberg_smilodon")) continue;

            @SuppressWarnings("unchecked")
            EntityType<Entity> entityType = (EntityType<Entity>) rawType;
            MobCategory category = rawType.getCategory();
            boolean waterCategory = isAquaticCategory(category);
            boolean shorelineLandPredator = !waterCategory && isShorelineAmbusherPath(path);
            boolean aquatic = waterCategory || (isAquaticPath(path) && !shorelineLandPredator);

            // Fish-like species registered as CREATURE (e.g. killifish) must
            // use water placement too. Do this for every prehistoric namespace,
            // not only the two optional expansion mods.
            if (aquatic) {
                SpawnPlacements.SpawnPredicate<Entity> predicate = isDeepWaterPath(path)
                        ? OptionalPrehistoricSpawnCompatibility::canSpawnInDeepNaturalWater
                        : OptionalPrehistoricSpawnCompatibility::canSpawnInNaturalWater;
                event.register(entityType, SpawnPlacements.Type.IN_WATER,
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        predicate,
                        SpawnPlacementRegisterEvent.Operation.REPLACE);
                continue;
            }

            // Use one safe natural-ground rule for every supported prehistoric
            // land roster. Several source mods reject ordinary stone / gravel
            // terrain even when the entity is otherwise spawnable, shrinking
            // the effective biome pool to a handful of surfaces.
            event.register(entityType, SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    OptionalPrehistoricSpawnCompatibility::canSpawnOnNaturalGround,
                    SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    private static boolean isAquaticCategory(MobCategory category) {
        return category == MobCategory.WATER_CREATURE
                || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE
                || category == MobCategory.AXOLOTLS;
    }

    private static boolean isShorelineAmbusherPath(String path) {
        return path.contains("purussaurus") || path.contains("alligator")
                || path.contains("caiman") || path.contains("crocodile")
                || path.contains("gharial") || path.contains("gator")
                || path.contains("brachychampsa") || path.contains("calsoyasuchus")
                || path.contains("barinasuchus") || path.contains("kaprosuchus")
                || path.contains("beelz") || path.contains("spinosaurus")
                || path.contains("diplocaulus");
    }

    private static boolean isAquaticPath(String path) {
        return path.contains("fish") || path.contains("shark") || path.contains("whale")
                || path.contains("orca") || path.contains("cachalot") || path.contains("seal")
                || path.contains("squid") || path.contains("octopus")
                || path.contains("carp") || path.contains("killifish")
                || path.contains("minnow") || path.contains("cyprin") || path.contains("piranha")
                || path.contains("garfish") || path.contains("coelacanth")
                || path.contains("hyneria") || path.contains("ophiodon")
                || path.contains("palaeophis") || path.contains("dunk")
                || path.contains("megalodon") || path.contains("livyatan")
                || path.contains("leedsichthys") || path.contains("protosphyraena")
                || path.contains("jaekelopterus") || path.contains("opabinia")
                || path.contains("stethacanthus") || path.contains("tartuosteus")
                || path.contains("hippocampus") || path.contains("jawless_fish")
                || path.contains("panacanthocaris") || path.contains("ammon")
                || path.contains("anomalocaris") || path.contains("scau") || path.contains("eryon")
                || path.contains("purussaurus") || path.contains("alligator")
                || path.contains("caiman") || path.contains("crocodile")
                || path.contains("gharial") || path.contains("gator");
    }

    private static boolean isKnownOptionalWildlifePath(String path) {
        return path.contains("titanoboa") || path.contains("baryonyx")
                || path.contains("suchomimus") || path.contains("irritator")
                || path.contains("guanlong") || path.contains("monolophosaurus")
                || path.contains("acrocanthosaurus") || path.contains("concavenator")
                || path.contains("gorgosaurus") || path.contains("tyrannotitan")
                || path.contains("nigersaurus") || path.contains("edmontonia")
                || path.contains("ajnabia") || path.contains("dimetrodon")
                || path.contains("oviraptor") || path.contains("tapejara")
                || path.contains("protoceratops") || path.contains("shunosaurus")
                || path.contains("spinosaurus");
    }

    private static boolean isDeepWaterPath(String path) {
        return path.contains("megalodon") || path.contains("livyatan")
                || path.contains("dunkleosteus") || path.equals("dunk");
    }

    private static boolean naturalReason(MobSpawnType reason) {
        return reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION;
    }

    /**
     * Boss encounters from Prehistoric Fauna are not part of this survival
     * ecosystem. Block only natural/chunk-generation placement; spawn eggs,
     * commands and spawners retain their normal behavior.
     */
    private static boolean isExcludedBossNaturalSpawn(EntityType<?> type) {
        var id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null) return false;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("methuselah")
                || path.contains("corrupt") || path.equals("genas") || path.contains("genas_");
    }

    private static boolean canSpawnOnNaturalGround(EntityType<Entity> type,
                                                    ServerLevelAccessor level,
                                                    MobSpawnType reason,
                                                    BlockPos pos,
                                                    RandomSource random) {
        if (isExcludedBossNaturalSpawn(type) || !naturalReason(reason)) return false;
        BlockPos groundPos = pos.below();
        BlockPos headPos = pos.above();
        if (!level.hasChunkAt(groundPos) || !level.hasChunkAt(pos) || !level.hasChunkAt(headPos)) return false;

        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(headPos);
        BlockState ground = level.getBlockState(groundPos);
        if (!level.getFluidState(pos).isEmpty()
                || !level.getFluidState(headPos).isEmpty()
                || !feet.getCollisionShape(level, pos).isEmpty()
                || !head.getCollisionShape(level, headPos).isEmpty()) return false;

        // A thin snow layer is common in snowy biomes but is not a sturdy
        // support block. Validate the natural terrain directly beneath it.
        BlockPos supportPos = ground.is(Blocks.SNOW) ? groundPos.below() : groundPos;
        if (!level.hasChunkAt(supportPos)) return false;
        BlockState support = level.getBlockState(supportPos);
        if (!support.isFaceSturdy(level, supportPos, Direction.UP)) return false;

        boolean naturalSupport = support.is(BlockTags.DIRT)
                || support.is(BlockTags.BASE_STONE_OVERWORLD)
                || support.is(BlockTags.SAND)
                || support.is(Blocks.GRAVEL)
                || support.is(Blocks.MUD)
                || support.is(Blocks.PACKED_MUD)
                || support.is(Blocks.CLAY)
                || support.is(Blocks.SNOW_BLOCK)
                || support.is(Blocks.MOSS_BLOCK);
        int light = level.getMaxLocalRawBrightness(pos);
        boolean validLight = type.getCategory() == MobCategory.MONSTER
                ? light <= 7
                : light > 0;
        var id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        boolean shorelineSuitable = id == null
                || !isShorelineAmbusherPath(id.getPath())
                || hasNearbyWater(level, pos, 4);
        return naturalSupport && validLight && shorelineSuitable;
    }

    private static boolean hasNearbyWater(ServerLevelAccessor level, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos sample = center.offset(dx, dy, dz);
                    if (level.hasChunkAt(sample)
                            && level.getFluidState(sample).is(FluidTags.WATER)) return true;
                }
            }
        }
        return false;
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

    private static boolean canSpawnInDeepNaturalWater(EntityType<Entity> type,
                                                      ServerLevelAccessor level,
                                                      MobSpawnType reason,
                                                      BlockPos pos,
                                                      RandomSource random) {
        if (!canSpawnInNaturalWater(type, level, reason, pos, random)) return false;
        // Marine megafauna need an actual water column, not a shallow pond,
        // flooded cave or narrow river edge.
        for (int depth = 2; depth < 6; depth++) {
            BlockPos waterPos = pos.below(depth);
            if (!level.hasChunkAt(waterPos)
                    || !level.getFluidState(waterPos).is(FluidTags.WATER)) return false;
        }
        return true;
    }
}
