package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Bounded, loaded-chunk-only camp scans and raid warnings for prepared outposts. */
public final class ExpeditionCamp {
    private static final String NEXT_RAID_ALERT = "prehistoric_survival_next_camp_raid_alert";

    private ExpeditionCamp() {}

    public static CampState scan(ServerPlayer player) {
        return scan(player.serverLevel(), player.blockPosition());
    }

    public static CampState scan(Level level, BlockPos center) {
        boolean roofed = !level.canSeeSky(center);
        boolean nearFire = false;
        boolean nearDryingRack = false;
        boolean anchor = false;
        int workstations = 0;
        int defenses = 0;
        int storageCount = 0;

        CampCore core = findNearestCore(level, center, 6);
        int campLevel = core == null ? -1 : core.level();

        // The small workstation scan remains local. The wider six-block scan above
        // is bounded and only looks for the single camp-upgrade anchor.
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-4, -2, -4), center.offset(4, 3, 4))) {
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);

            if (level instanceof ServerLevel serverLevel
                    && state.getBlock() instanceof CampfireBlock
                    && state.hasProperty(CampfireBlock.LIT)
                    && state.getValue(CampfireBlock.LIT)
                    && CampfireFuelSystem.isBurning(serverLevel, pos, state)) {
                nearFire = true;
            }
            if (state.is(PrimitiveForaging.DRYING_RACK.get())) {
                nearDryingRack = true;
                workstations++;
            }
            if (state.is(CampExpansion.TANNING_RACK.get())
                    || state.is(CampExpansion.BONE_WORKBENCH.get())
                    || state.is(CampExpansion.FIELD_CLINIC.get())
                    || state.is(CampExpansion.FLETCHING_RACK.get())
                    || state.is(PrimitiveForaging.SAWHORSE.get())
                    || state.is(PrimitiveForaging.RAIN_COLLECTOR.get())) {
                workstations++;
            }
            if (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)
                    || state.is(Blocks.BARREL)
                    || level.getBlockEntity(pos) instanceof CampCacheBlockEntity) {
                anchor = true;
                storageCount++;
            }
            if (state.getBlock() instanceof BedBlock
                    || state.is(CampExpansion.CAMP_HEARTH.get())) anchor = true;

            if (state.is(CampExpansion.ALARM_POST.get())
                    || state.is(CampExpansion.SPIKED_BARRICADE.get())
                    || state.is(CampExpansion.REINFORCED_PALISADE.get())
                    || state.is(CampExpansion.REINFORCED_GATE.get())
                    || state.is(PrimitiveForaging.SCARECROW.get())
                    || state.is(CampExpansion.WATCHTOWER.get())) {
                defenses++;
            }
        }

        return new CampState(roofed, nearFire, anchor, nearDryingRack,
                roofed && nearFire && anchor, campLevel, workstations, defenses, storageCount);
    }

    /** Finds the nearest camp hearth in a small loaded-only cube around a position. */
    public static CampCore findNearestCore(Level level, BlockPos center, int radius) {
        CampCore best = null;
        double bestDistance = Double.MAX_VALUE;
        int boundedRadius = Math.max(0, Math.min(20, radius));
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-boundedRadius, -4, -boundedRadius),
                center.offset(boundedRadius, 4, boundedRadius))) {
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!state.is(CampExpansion.CAMP_HEARTH.get())) continue;
            double distance = center.distSqr(pos);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = new CampCore(pos.immutable(), state.getValue(CampHearthBlock.LEVEL), distance);
            }
        }
        return best;
    }

    public static int nearbyCoreLevel(Level level, BlockPos center, int radius) {
        CampCore core = findNearestCore(level, center, radius);
        return core == null ? -1 : core.level();
    }

    private static boolean hasBlockNear(Level level, BlockPos center, Block block, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -3, -radius), center.offset(radius, 3, radius))) {
            if (!level.hasChunkAt(pos)) continue;
            if (level.getBlockState(pos).is(block)) return true;
        }
        return false;
    }

    /**
     * A successful night-hunt response near an upgraded camp is treated as an
     * actual camp raid. Watchtowers and alarm posts provide a warning; the
     * existing scarecrow / spiked-barricade systems remain the physical defenses.
     */
    public static boolean raiseRaidAlert(ServerLevel level, ServerPlayer player,
                                         int threat, int groupSize) {
        CampCore core = findNearestCore(level, player.blockPosition(), 16);
        if (core == null || core.level() < 1) return false;

        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_RAID_ALERT)) return true;
        player.getPersistentData().putLong(NEXT_RAID_ALERT, now + 240L);

        boolean alarmPost = hasBlockNear(level, core.position(), CampExpansion.ALARM_POST.get(), 8);
        boolean watchtower = hasBlockNear(level, core.position(), CampExpansion.WATCHTOWER.get(), 10);
        if (alarmPost) {
            level.playSound(null, core.position(), SoundEvents.BELL_RESONATE,
                    SoundSource.BLOCKS, 1.15F, 0.78F);
        }

        String key = watchtower
                ? "message.prehistoric_survival.camp_raid.watchtower"
                : alarmPost ? "message.prehistoric_survival.camp_raid.alarm"
                : "message.prehistoric_survival.camp_raid.warning";
        Component alert = Component.translatable(key, groupSize, threat)
                .withStyle(net.minecraft.ChatFormatting.DARK_RED);
        double alertRange = 48.0D * 48.0D;
        for (ServerPlayer nearby : level.players()) {
            if (nearby.distanceToSqr(core.position().getX() + 0.5D,
                    core.position().getY() + 0.5D, core.position().getZ() + 0.5D) <= alertRange) {
                nearby.displayClientMessage(alert, true);
            }
        }
        return true;
    }

    public record CampCore(BlockPos position, int level, double distanceSquared) {}

    public record CampState(boolean roofed, boolean nearFire, boolean hasAnchor,
                            boolean nearDryingRack, boolean comfortable,
                            int campLevel, int workstations, int defenses, int storageCount) {}
}
