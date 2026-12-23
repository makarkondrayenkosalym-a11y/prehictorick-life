package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Periodically scares small hunters and selected medium predators away from players near the camp. */
public final class ScarecrowBlockEntity extends BlockEntity {
    public static final int RADIUS = 10;
    private static final int RETARGET_DELAY = 100;
    private static final String REPEL_UNTIL = "prehistoric_survival_scarecrow_repel_until";
    private int cachedCampLevel = -1;
    private long nextCampTierScan;

    public ScarecrowBlockEntity(BlockPos pos, BlockState state) {
        super(PrimitiveForaging.SCARECROW_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ScarecrowBlockEntity scarecrow) {
        if (level.isClientSide || level.getGameTime() % 20L != 0L) return;
        long now = level.getGameTime();
        if (now >= scarecrow.nextCampTierScan) {
            scarecrow.cachedCampLevel = ExpeditionCamp.nearbyCoreLevel(level, pos, 8);
            scarecrow.nextCampTierScan = now + 100L;
        }
        int effectiveRadius = RADIUS + Math.max(0, scarecrow.cachedCampLevel) * 2
                + CampBlockUpgrades.level(level, pos) * 2;
        AABB ward = new AABB(pos).inflate(effectiveRadius, 4.0D, effectiveRadius);
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, ward, Mob::isAlive);

        for (Mob mob : nearby) {
            if (!ScarecrowProtection.isWardPredator(mob)) continue;
            if (!(mob.getTarget() instanceof Player target) || !target.isAlive()) continue;
            double wardX = pos.getX() + 0.5D;
            double wardY = pos.getY() + 0.5D;
            double wardZ = pos.getZ() + 0.5D;
            // A scarecrow protects a nearby player, not every player the predator
            // happens to be targeting from somewhere else in the surrounding area.
            if (mob.distanceToSqr(wardX, wardY, wardZ) > effectiveRadius * effectiveRadius
                    || target.distanceToSqr(wardX, wardY, wardZ) > effectiveRadius * effectiveRadius) continue;

            mob.setTarget(null);
            mob.getNavigation().stop();
            CompoundTag data = mob.getPersistentData();
            data.putLong(REPEL_UNTIL, now + RETARGET_DELAY);
        }
    }

    static boolean isRepelled(Mob mob) {
        return mob.getPersistentData().getLong(REPEL_UNTIL) > mob.level().getGameTime();
    }
}
