package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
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
 * Repeated loud actions after dark can attract new, biome-appropriate hunters.
 *
 * The response is deliberately bounded: a per-player noise window and cooldown,
 * a configurable response roll, a local predator cap, natural loaded-ground-only
 * spawn positions, and no apex species. It never loads chunks or changes mob caps.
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

        int weight = cause.contains("combat") ? 2 : 1;
        count += weight;
        data.putLong(WINDOW_START, started);
        data.putInt(WINDOW_COUNT, count);
        if (count < PrehistoricSurvival.getNightHuntNoiseThreshold()) return;

        // One response roll per cooldown, even when the local area is already crowded.
        data.putInt(WINDOW_COUNT, 0);
        data.putLong(WINDOW_START, now);
        data.putLong(NEXT_HUNT, now + PrehistoricSurvival.getNightHuntCooldownTicks());
        if (level.random.nextInt(100) >= PrehistoricSurvival.getNightHuntSpawnChance()) return;

        int existing = countNearbyPredators(level, player);
        if (existing >= PrehistoricSurvival.getNightHuntMaxNearbyPredators()) return;

        List<EntityType<?>> candidates = candidateTypes(level, player);
        if (candidates.isEmpty()) return;

        int groupSize = Math.min(PrehistoricSurvival.getNightHuntGroupSize(),
                PrehistoricSurvival.getNightHuntMaxNearbyPredators() - existing);
        EntityType<?> selected = candidates.get(level.random.nextInt(candidates.size()));
        int spawned = spawnGroup(level, player, selected, groupSize);

        if (spawned > 0) {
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

    private static List<EntityType<?>> candidateTypes(ServerLevel level, ServerPlayer player) {
        long day = Math.max(0L, level.getDayTime() / 24000L);
        // Keep the first days readable: small threat-2/3 hunters first,
        // threat-4+ packs after day 5, and threat-5+ hunters after day 15.
        int minimumThreat = day < 5L ? 2 : day < 15L ? 4 : 5;
        int maximumThreat = 8;
        String biomePath = level.getBiome(player.blockPosition()).unwrapKey()
                .map(key -> key.location().getPath().toLowerCase(Locale.ROOT)).orElse("");
        boolean forest = level.getBiome(player.blockPosition()).is(BiomeTags.IS_FOREST)
                || biomePath.contains("forest") || biomePath.contains("woodland");
        boolean savanna = level.getBiome(player.blockPosition()).is(BiomeTags.IS_SAVANNA)
                || biomePath.contains("savanna");
        boolean desert = biomePath.contains("desert") || biomePath.contains("badlands");
        boolean cold = biomePath.contains("snow") || biomePath.contains("ice")
                || biomePath.contains("frozen") || biomePath.contains("taiga");

        List<String> ids = new ArrayList<>();
        if (day < 5L) {
            ids.addAll(List.of(
                    "prehistoricfauna:coelophysis",
                    "prehistoricfauna:megapnosaurus",
                    "prehistoricfauna:kayentavenator",
                    "prehistoricfauna:dilophosaurus"));
        } else if (forest) {
            ids.addAll(List.of(
                    "prehistoricfauna:allosaurus", "prehistoricfauna:ceratosaurus",
                    "prehistoricfauna:sinraptor", "prehistoricfauna:dakotaraptor",
                    "prehistoricfauna:velociraptor", "prehistoricfauna:coelophysis",
                    "unusualprehistory:austroraptor", "unusualprehistory:majunga",
                    "shineals_prehistoric_expansion:utahraptor"));
        } else if (savanna) {
            ids.addAll(List.of(
                    "shineals_prehistoric_expansion:carnotaurus",
                    "prehistoricfauna:allosaurus", "prehistoricfauna:dakotaraptor",
                    "prehistoricfauna:torvosaurus", "prehistoricfauna:ceratosaurus",
                    "shineals_prehistoric_expansion:utahraptor"));
        } else if (desert) {
            ids.addAll(List.of(
                    "prehistoricfauna:megalania", "prehistoricfauna:dakotaraptor",
                    "prehistoricfauna:ceratosaurus", "shineals_prehistoric_expansion:carnotaurus",
                    "unusualprehistory:majunga"));
        } else if (cold) {
            ids.addAll(List.of(
                    "unusualprehistory:smilodon", "prehistoricfauna:dakotaraptor",
                    "prehistoricfauna:coelophysis", "prehistoricfauna:megapnosaurus"));
        } else {
            ids.addAll(List.of(
                    "prehistoricfauna:dakotaraptor", "prehistoricfauna:velociraptor",
                    "prehistoricfauna:coelophysis", "prehistoricfauna:allosaurus",
                    "prehistoricfauna:torvosaurus", "shineals_prehistoric_expansion:utahraptor",
                    "shineals_prehistoric_expansion:carnotaurus"));
        }

        if (day >= 15L) {
            ids.addAll(List.of(
                    "prehistoricfauna:allosaurus",
                    "unusualprehistory:hwachavenator"));
        }

        Set<String> unique = new HashSet<>();
        List<EntityType<?>> available = new ArrayList<>();
        for (String value : ids) {
            if (!unique.add(value)) continue;
            ResourceLocation id = ResourceLocation.tryParse(value);
            if (id == null) continue;
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (type == null || type.getCategory() == MobCategory.MISC
                    || type.getCategory() == MobCategory.WATER_CREATURE
                    || type.getCategory() == MobCategory.WATER_AMBIENT
                    || type.getCategory() == MobCategory.UNDERGROUND_WATER_CREATURE
                    || type.getCategory() == MobCategory.AXOLOTLS
                    || isApex(id.getPath()) || isAquatic(id.getPath())) {
                continue;
            }
            JournalData.Species species = JournalData.species(value);
            if (species == null || species.threat() < minimumThreat
                    || species.threat() > maximumThreat
                    || !isLandPredatorSpecies(species)) continue;
            available.add(type);
        }
        return available;
    }

    private static boolean isAquatic(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        for (String fragment : AQUATIC_NAMES) {
            if (normalized.contains(fragment)) return true;
        }
        return false;
    }

    private static boolean isApex(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        return normalized.contains("tyrannosaurus") || normalized.equals("rex")
                || normalized.contains("ammit") || normalized.contains("yutyrannus");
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
