package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A bounded low-intensity brushfire event. It removes only small surface plants,
 * never places vanilla fire, never touches logs or block entities, and never
 * force-loads terrain.
 */
public final class WildfireEcology {
    private static final String DATA_ID = "prehistoric_survival_wildfire";
    private static final int IDLE = 0;
    private static final int WARNING = 1;
    private static final int BURNING = 2;
    private static final int RECOVERY = 3;
    private static final int SAMPLES_PER_RING = 24;

    private WildfireEcology() {
    }

    private static FireData data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FireData::load, FireData::new, DATA_ID);
    }

    /** Called from the server level END tick; all work is limited to the Overworld. */
    public static void tick(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD) || level.getGameTime() % 10L != 0L) return;

        FireData data = data(level);
        long now = level.getGameTime();

        if (!PrehistoricSurvival.isWildfireEventsEnabled()) {
            if (data.stage != IDLE) {
                notifyNearby(level, data, Component.translatable("message.prehistoric_survival.wildfire.disabled"));
                data.reset();
                data.nextAllowedAt = now + 24000L;
                data.setDirty();
            }
            return;
        }

        if (data.stage == WARNING && now >= data.warningEndsAt) {
            BlockPos center = new BlockPos(data.centerX, data.centerY, data.centerZ);
            if (!ClimateEcology.isDroughtAt(level, center)) {
                notifyNearby(level, data,
                        Component.translatable("message.prehistoric_survival.wildfire.cancelled"));
                data.stage = IDLE;
                data.setDirty();
            } else {
                data.stage = BURNING;
                data.nextStepAt = now;
                notifyNearby(level, data,
                        Component.translatable("message.prehistoric_survival.wildfire.started"));
                data.setDirty();
            }
        }

        if (data.stage == BURNING && now >= data.nextStepAt) {
            advanceFireFront(level, data, now);
            data.nextStepAt = now + 10L;
            data.setDirty();
        } else if (data.stage == RECOVERY && now >= data.recoveryEndsAt) {
            notifyNearby(level, data,
                    Component.translatable("message.prehistoric_survival.wildfire.recovered"));
            data.reset();
            data.nextAllowedAt = now + PrehistoricSurvival.getWildfireCooldownDays() * 24000L;
            data.setDirty();
        }

        if (now % 24000L != 0L || data.lastDailyCheck == now) return;
        data.lastDailyCheck = now;
        if (data.stage != IDLE || now < data.nextAllowedAt) {
            data.setDirty();
            return;
        }
        if (level.random.nextInt(100) >= PrehistoricSurvival.getWildfireChancePercent()) {
            data.setDirty();
            return;
        }

        BlockPos ignition = findIgnitionPoint(level);
        if (ignition == null) {
            data.setDirty();
            return;
        }

        data.stage = WARNING;
        data.centerX = ignition.getX();
        data.centerY = ignition.getY();
        data.centerZ = ignition.getZ();
        data.radius = PrehistoricSurvival.getWildfireRadius();
        data.ring = 0;
        data.cursor = 0;
        data.burnedBlocks = 0;
        data.warningEndsAt = now + PrehistoricSurvival.getWildfireWarningTicks();
        data.recoveryEndsAt = 0L;
        data.nextStepAt = 0L;
        notifyNearby(level, data,
                Component.translatable("message.prehistoric_survival.wildfire.warning"));
        data.setDirty();
    }

    private static BlockPos findIgnitionPoint(ServerLevel level) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return null;

        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
            BlockPos playerPos = player.blockPosition();
            if (level.isRainingAt(playerPos) || !ClimateEcology.isDroughtAt(level, playerPos)
                    || !isDryFireBiome(level, playerPos)) continue;

            for (int attempt = 0; attempt < 20; attempt++) {
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                int distance = 12 + level.random.nextInt(17);
                int x = playerPos.getX() + (int) Math.round(Math.cos(angle) * distance);
                int z = playerPos.getZ() + (int) Math.round(Math.sin(angle) * distance);
                BlockPos probe = new BlockPos(x, playerPos.getY(), z);
                if (!level.hasChunkAt(probe) || level.isRainingAt(probe)
                        || !ClimateEcology.isDroughtAt(level, probe)
                        || !isDryFireBiome(level, probe)) continue;

                BlockPos cover = findGroundCover(level, x, z);
                if (cover != null && cover.distSqr(playerPos) >= 100.0D) return cover;
            }
        }
        return null;
    }

    private static boolean isDryFireBiome(ServerLevel level, BlockPos pos) {
        var biome = level.getBiome(pos).value();
        if (biome.getBaseTemperature() < 0.60F) return false;
        var key = ForgeRegistries.BIOMES.getKey(biome);
        if (key == null) return false;
        String path = key.getPath().toLowerCase(java.util.Locale.ROOT);
        if (path.contains("swamp") || path.contains("mangrove") || path.contains("marsh")
                || path.contains("bog") || path.contains("fen") || path.contains("jungle")
                || path.contains("rainforest") || path.contains("frozen") || path.contains("snow")) {
            return false;
        }
        return path.contains("forest") || path.contains("woodland") || path.contains("taiga")
                || path.contains("savanna") || path.contains("steppe") || path.contains("grassland");
    }

    private static BlockPos findGroundCover(ServerLevel level, int x, int z) {
        int heightY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos height = new BlockPos(x, heightY, z);
        for (int offset = 0; offset <= 1; offset++) {
            BlockPos candidate = height.above(offset);
            if (!level.hasChunkAt(candidate)) continue;
            BlockState state = level.getBlockState(candidate);
            if (isBurnableGroundCover(state) && level.getBlockEntity(candidate) == null
                    && level.getFluidState(candidate).isEmpty()) {
                return candidate.immutable();
            }
        }
        return null;
    }

    private static boolean isBurnableGroundCover(BlockState state) {
        return state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.VINE)
                || state.is(net.minecraft.tags.BlockTags.FLOWERS);
    }

    private static void advanceFireFront(ServerLevel level, FireData data, long now) {
        int work = PrehistoricSurvival.getWildfireBlocksPerStep();
        int maxBurned = PrehistoricSurvival.getWildfireMaxBurnedBlocks();
        int maxRadius = Math.max(1, data.radius);

        for (int i = 0; i < work; i++) {
            if (data.burnedBlocks >= maxBurned || data.ring > maxRadius) {
                beginRecovery(level, data, now);
                return;
            }

            double angle = (Math.PI * 2.0D * data.cursor) / SAMPLES_PER_RING;
            int x = data.centerX + (int) Math.round(Math.cos(angle) * data.ring);
            int z = data.centerZ + (int) Math.round(Math.sin(angle) * data.ring);
            data.cursor++;
            if (data.cursor >= SAMPLES_PER_RING) {
                data.cursor = 0;
                data.ring++;
            }

            BlockPos probe = new BlockPos(x, level.getMinBuildHeight(), z);
            if (!level.hasChunkAt(probe)) continue;
            BlockPos cover = findGroundCover(level, x, z);
            if (cover == null) continue;

            BlockState original = level.getBlockState(cover);
            if (!isBurnableGroundCover(original) || level.getBlockEntity(cover) != null) continue;

            // This event never places fire: only the selected surface plant is removed.
            if (level.setBlock(cover, Blocks.AIR.defaultBlockState(), 3)) {
                data.burnedBlocks++;
                level.sendParticles(ParticleTypes.FLAME,
                        cover.getX() + 0.5D, cover.getY() + 0.15D, cover.getZ() + 0.5D,
                        2, 0.22D, 0.08D, 0.22D, 0.008D);
                level.sendParticles(ParticleTypes.LARGE_SMOKE,
                        cover.getX() + 0.5D, cover.getY() + 0.45D, cover.getZ() + 0.5D,
                        1, 0.18D, 0.12D, 0.18D, 0.006D);
            }
        }

        if (data.burnedBlocks >= maxBurned || data.ring > maxRadius) {
            beginRecovery(level, data, now);
        }
    }

    private static void beginRecovery(ServerLevel level, FireData data, long now) {
        if (data.stage != BURNING) return;
        data.stage = RECOVERY;
        data.recoveryEndsAt = now + PrehistoricSurvival.getWildfireRecoveryDays() * 24000L;
        notifyNearby(level, data,
                Component.translatable("message.prehistoric_survival.wildfire.contained"));
        data.setDirty();
    }

    private static void notifyNearby(ServerLevel level, FireData data, Component message) {
        int radius = Math.max(48, data.radius + 48);
        long radiusSqr = (long) radius * radius;
        for (Player player : level.players()) {
            long dx = (long) player.blockPosition().getX() - data.centerX;
            long dz = (long) player.blockPosition().getZ() - data.centerZ;
            if (dx * dx + dz * dz <= radiusSqr) {
                player.displayClientMessage(message, false);
            }
        }
    }

    /** True when a controlled fire is close enough for a herd animal to flee. */
    public static boolean isBurningNear(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)
                || !serverLevel.dimension().equals(Level.OVERWORLD)) return false;
        FireData data = data(serverLevel);
        if (data.stage != BURNING) return false;
        int radius = data.radius + PrehistoricSurvival.getWildfireHerdFleeRadius();
        long dx = (long) pos.getX() - data.centerX;
        long dz = (long) pos.getZ() - data.centerZ;
        return dx * dx + dz * dz <= (long) radius * radius;
    }

    /** A local navigation point away from the ignition center; never loads a chunk. */
    public static BlockPos escapeDestination(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)
                || !level.dimension().equals(Level.OVERWORLD)) return null;
        FireData data = data(level);
        if (data.stage != BURNING) return null;

        double dx = mob.getX() - (data.centerX + 0.5D);
        double dz = mob.getZ() - (data.centerZ + 0.5D);
        double distanceSqr = dx * dx + dz * dz;
        if (distanceSqr < 0.01D) {
            dx = mob.getRandom().nextDouble() - 0.5D;
            dz = mob.getRandom().nextDouble() - 0.5D;
            distanceSqr = dx * dx + dz * dz;
        }
        double length = Math.sqrt(distanceSqr);
        dx /= length;
        dz /= length;
        double targetDistance = Math.max(data.radius + 16.0D, length + 14.0D);
        targetDistance = Math.min(targetDistance,
                data.radius + PrehistoricSurvival.getWildfireHerdFleeRadius() + 14.0D);
        double baseAngle = Math.atan2(dz, dx);

        for (int offset = -1; offset <= 1; offset++) {
            double angle = baseAngle + offset * 0.48D;
            int x = (int) Math.floor(data.centerX + 0.5D + Math.cos(angle) * targetDistance);
            int z = (int) Math.floor(data.centerZ + 0.5D + Math.sin(angle) * targetDistance);
            BlockPos probe = new BlockPos(x, mob.blockPosition().getY(), z);
            if (!level.hasChunkAt(probe)) continue;
            int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos ground = new BlockPos(x, groundY, z);
            if (!level.hasChunkAt(ground) || !level.hasChunkAt(ground.below())) continue;
            if (!level.getBlockState(ground).getCollisionShape(level, ground).isEmpty()) continue;
            if (!level.getBlockState(ground.below()).blocksMotion()) continue;
            return ground.immutable();
        }
        return null;
    }

    /** Local forage penalty while the brush is burning and during soil recovery. */
    public static double foragePenalty(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)
                || !serverLevel.dimension().equals(Level.OVERWORLD)) return 0.0D;
        FireData data = data(serverLevel);
        if (data.stage != BURNING && data.stage != RECOVERY) return 0.0D;
        long dx = (long) pos.getX() - data.centerX;
        long dz = (long) pos.getZ() - data.centerZ;
        if (dx * dx + dz * dz > (long) data.radius * data.radius) return 0.0D;
        return data.stage == BURNING ? 0.28D : 0.16D;
    }

    private static final class FireData extends SavedData {
        private int stage = IDLE;
        private int centerX;
        private int centerY;
        private int centerZ;
        private int radius;
        private int ring;
        private int cursor;
        private int burnedBlocks;
        private long warningEndsAt;
        private long nextStepAt;
        private long recoveryEndsAt;
        private long nextAllowedAt;
        private long lastDailyCheck = Long.MIN_VALUE;

        private static FireData load(CompoundTag tag) {
            FireData data = new FireData();
            data.stage = Math.max(IDLE, Math.min(RECOVERY, tag.getInt("Stage")));
            data.centerX = tag.getInt("CenterX");
            data.centerY = tag.getInt("CenterY");
            data.centerZ = tag.getInt("CenterZ");
            data.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
            data.ring = Math.max(0, Math.min(32, tag.getInt("Ring")));
            data.cursor = Math.max(0, Math.min(SAMPLES_PER_RING - 1, tag.getInt("Cursor")));
            data.burnedBlocks = Math.max(0, Math.min(300, tag.getInt("BurnedBlocks")));
            data.warningEndsAt = Math.max(0L, tag.getLong("WarningEndsAt"));
            data.nextStepAt = Math.max(0L, tag.getLong("NextStepAt"));
            data.recoveryEndsAt = Math.max(0L, tag.getLong("RecoveryEndsAt"));
            data.nextAllowedAt = Math.max(0L, tag.getLong("NextAllowedAt"));
            data.lastDailyCheck = tag.getLong("LastDailyCheck");
            return data;
        }

        private void reset() {
            stage = IDLE;
            centerX = 0;
            centerY = 0;
            centerZ = 0;
            radius = 0;
            ring = 0;
            cursor = 0;
            burnedBlocks = 0;
            warningEndsAt = 0L;
            nextStepAt = 0L;
            recoveryEndsAt = 0L;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putInt("Stage", stage);
            tag.putInt("CenterX", centerX);
            tag.putInt("CenterY", centerY);
            tag.putInt("CenterZ", centerZ);
            tag.putInt("Radius", radius);
            tag.putInt("Ring", ring);
            tag.putInt("Cursor", cursor);
            tag.putInt("BurnedBlocks", burnedBlocks);
            tag.putLong("WarningEndsAt", warningEndsAt);
            tag.putLong("NextStepAt", nextStepAt);
            tag.putLong("RecoveryEndsAt", recoveryEndsAt);
            tag.putLong("NextAllowedAt", nextAllowedAt);
            tag.putLong("LastDailyCheck", lastDailyCheck);
            return tag;
        }
    }
}
