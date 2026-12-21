package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * One or two loud actions after dark can attract a hunting predator.
 *
 * Candidate species come from the live, registry-backed journal roster, so the
 * system covers the installed prehistoric creature mods without hard-coded ID
 * lists. Small hunters are common; apex predators remain possible but extremely
 * unlikely. Spawns are bounded by a per-player cooldown, a local predator cap,
 * and loaded, dark, collision-free ground positions. No chunks are force-loaded.
 */
public final class NightHuntManager {
    private static final String WINDOW_START = "prehistoric_survival_hunt_noise_window";
    private static final String WINDOW_COUNT = "prehistoric_survival_hunt_noise_count";
    private static final String NEXT_HUNT = "prehistoric_survival_next_hunt_tick";
    private static final Set<String> AQUATIC_NAMES = Set.of(
            "caiman", "alligator", "purussaurus", "brachychampsa", "calsoyasuchus",
            "megalodon", "livyatan", "dunkleosteus", "spinosaurus", "palaeophis",
            "hyneria", "ophiodon", "stethacanthus", "leedsichthys", "jaekelopterus");

    private NightHuntManager() {}

    public static void recordNoise(net.minecraft.world.entity.player.Player source, String cause) {
        if (!PrehistoricSurvival.areNightHuntResponsesEnabled()
                || !(source instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)
                || !player.isAlive() || player.isCreative() || player.isSpectator()
                || player.isSleeping() || player.isInWaterOrBubble()) {
            return;
        }

        long time = Math.floorMod(level.getDayTime(), 24000L);
        if (time < 13000L || time >= 23000L) return;

        CompoundTag data = player.getPersistentData();
        long now = level.getGameTime();
        if (now < data.getLong(NEXT_HUNT)) return;

        long started = data.getLong(WINDOW_START);
        int count = data.getInt(WINDOW_COUNT);
        if (started <= 0L || now - started > PrehistoricSurvival.getNightHuntNoiseWindowTicks()) {
            started = now;
            count = 0;
        }

        boolean loudAction = cause != null && (cause.contains("combat")
                || cause.contains("mining_noise") || cause.contains("build_noise"));
        count += loudAction ? 2 : 1;
        data.putLong(WINDOW_START, started);
        data.putInt(WINDOW_COUNT, count);

        // A single block break/place or combat event is loud enough. Older config
        // files may still contain the former threshold of four, so cap the live
        // threshold at two while still allowing players to lower it to one.
        int requiredEvents = Math.min(2, Math.max(1,
                PrehistoricSurvival.getNightHuntNoiseThreshold()));
        if (count < requiredEvents) return;

        data.putInt(WINDOW_COUNT, 0);
        data.putLong(WINDOW_START, now);

        // A failed roll does not consume the full cooldown: another noisy action
        // can attract a hunter. The full cooldown starts only after a real spawn.
        if (level.random.nextInt(100) >= PrehistoricSurvival.getNightHuntSpawnChance()) return;

        int existing = countNearbyPredators(level, player);
        if (existing >= PrehistoricSurvival.getNightHuntMaxNearbyPredators()) return;

        List<PredatorCandidate> candidates = candidateTypes();
        if (candidates.isEmpty()) return;

        PredatorCandidate selected = chooseCandidate(level, candidates);
        if (selected == null) return;

        int requestedGroupSize = groupSizeForThreat(selected.threat());
        int groupSize = Math.min(requestedGroupSize,
                PrehistoricSurvival.getNightHuntMaxNearbyPredators() - existing);
        int spawned = spawnGroup(level, player, selected.type(), groupSize);

        if (spawned > 0) {
            data.putLong(NEXT_HUNT, now + PrehistoricSurvival.getNightHuntCooldownTicks());
            int tracking = JournalData.skillLevel(player, "TrackingExperience");
            if (tracking >= 4) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "Ты замечаешь свежие следы. Хищники идут на шум.")
                                .withStyle(ChatFormatting.GOLD), true);
            } else {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "В темноте раздаётся ответный рёв. Кто-то услышал тебя.")
                                .withStyle(ChatFormatting.DARK_RED), true);
            }
        }
    }

    private static int countNearbyPredators(ServerLevel level, ServerPlayer player) {
        return level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(56.0D),
                NightHuntManager::isLandHunter).size();
    }

    private static boolean isLandHunter(Mob mob) {
        if (!mob.isAlive()) return false;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null) return false;
        JournalData.Species species = JournalData.species(id.toString());
        return species != null && species.threat() >= 2
                && isLandPredatorSpecies(species)
                && !isAquatic(id.getPath());
    }

    private static boolean isLandPredatorSpecies(JournalData.Species species) {
        String group = species.group().toLowerCase(Locale.ROOT);
        return group.contains("хищ") && !group.contains("вод");
    }

    private record PredatorCandidate(EntityType<?> type, int threat) {}

    private static List<PredatorCandidate> candidateTypes() {
        Set<String> unique = new HashSet<>();
        List<PredatorCandidate> available = new ArrayList<>();

        // JournalData.species() includes the curated roster and dynamically
        // discovered entities from the installed supported creature mods.
        for (JournalData.Species species : JournalData.species()) {
            String value = species.id();
            if (!unique.add(value) || species.threat() < 2 || species.threat() > 10
                    || !isLandPredatorSpecies(species)) {
                continue;
            }

            ResourceLocation id = ResourceLocation.tryParse(value);
            if (id == null || isAquatic(id.getPath())) continue;

            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (type == null || type.getCategory() == MobCategory.MISC
                    || type.getCategory() == MobCategory.WATER_CREATURE
                    || type.getCategory() == MobCategory.WATER_AMBIENT
                    || type.getCategory() == MobCategory.UNDERGROUND_WATER_CREATURE
                    || type.getCategory() == MobCategory.AXOLOTLS) {
                continue;
            }

            available.add(new PredatorCandidate(type, species.threat()));
        }
        return available;
    }

    private static PredatorCandidate chooseCandidate(ServerLevel level,
                                                       List<PredatorCandidate> candidates) {
        int totalWeight = 0;
        for (PredatorCandidate candidate : candidates) {
            totalWeight += selectionWeight(candidate.threat());
        }
        if (totalWeight <= 0) return null;

        int roll = level.random.nextInt(totalWeight);
        for (PredatorCandidate candidate : candidates) {
            roll -= selectionWeight(candidate.threat());
            if (roll < 0) return candidate;
        }
        return candidates.get(candidates.size() - 1);
    }

    private static int selectionWeight(int threat) {
        // The small hunters dominate random rolls; apex threats stay in the
        // pool from day one but are weighted much less often.
        if (threat <= 3) return 16;
        if (threat <= 5) return 10;
        if (threat <= 7) return 5;
        if (threat <= 8) return 2;
        return 1;
    }

    private static int groupSizeForThreat(int threat) {
        int configured = Math.max(1, Math.min(4, PrehistoricSurvival.getNightHuntGroupSize()));
        if (threat >= 8) return 1;
        if (threat >= 6) return Math.min(2, configured);
        return configured;
    }

    private static boolean isAquatic(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        for (String fragment : AQUATIC_NAMES) {
            if (normalized.contains(fragment)) return true;
        }
        return false;
    }

    private static int spawnGroup(ServerLevel level, ServerPlayer player,
                                  EntityType<?> type, int groupSize) {
        int spawned = 0;
        List<BlockPos> used = new ArrayList<>();
        for (int i = 0; i < groupSize; i++) {
            BlockPos pos = findSafePosition(level, player, used);
            if (pos == null) break;

            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) continue;
            mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                    MobSpawnType.EVENT, null, null);
            if (!level.noCollision(mob) || !level.addFreshEntity(mob)) continue;

            mob.setTarget(player);
            mob.getNavigation().moveTo(player, 1.05D);
            used.add(pos);
            spawned++;
        }
        return spawned;
    }

    private static BlockPos findSafePosition(ServerLevel level, ServerPlayer player,
                                             List<BlockPos> used) {
        Vec3 look = player.getLookAngle();
        Vec3 horizontalLook = new Vec3(look.x, 0.0D, look.z);
        if (horizontalLook.lengthSqr() > 1.0E-5D) horizontalLook = horizontalLook.normalize();

        for (int attempt = 0; attempt < 36; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = 23.0D + level.random.nextDouble() * 13.0D;
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * radius);
            BlockPos query = new BlockPos(x, player.blockPosition().getY(), z);
            if (!level.hasChunkAt(query)) continue;

            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, query);
            if (pos.getY() <= level.getMinBuildHeight() + 1
                    || pos.getY() >= level.getMaxBuildHeight() - 4
                    || Math.abs(pos.getY() - player.getY()) > 14.0D) continue;
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) < 20.0D * 20.0D
                    || player.distanceToSqr(Vec3.atCenterOf(pos)) > 40.0D * 40.0D) continue;

            Vec3 toward = new Vec3(pos.getX() + 0.5D - player.getX(), 0.0D,
                    pos.getZ() + 0.5D - player.getZ());
            if (toward.lengthSqr() < 1.0E-5D) continue;
            if (horizontalLook.lengthSqr() > 1.0E-5D
                    && horizontalLook.dot(toward.normalize()) > 0.45D) continue;

            boolean tooCloseToGroup = false;
            for (BlockPos previous : used) {
                if (previous.distSqr(pos) < 16.0D) {
                    tooCloseToGroup = true;
                    break;
                }
            }
            if (tooCloseToGroup) continue;

            BlockPos groundPos = pos.below();
            if (!level.hasChunkAt(groundPos)) continue;
            BlockState ground = level.getBlockState(groundPos);
            if (!ground.isFaceSturdy(level, groundPos, Direction.UP)
                    || !(ground.is(BlockTags.DIRT) || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                    || ground.is(BlockTags.SAND) || ground.is(Blocks.GRAVEL)
                    || ground.is(Blocks.MUD) || ground.is(Blocks.PACKED_MUD))) continue;

            boolean clear = true;
            for (int y = 0; y < 3; y++) {
                BlockPos check = pos.above(y);
                if (!level.hasChunkAt(check)
                        || !level.getFluidState(check).isEmpty()
                        || !level.getBlockState(check).getCollisionShape(level, check).isEmpty()) {
                    clear = false;
                    break;
                }
            }
            if (!clear || level.getMaxLocalRawBrightness(pos) > 10) continue;
            return pos.immutable();
        }
        return null;
    }
}
