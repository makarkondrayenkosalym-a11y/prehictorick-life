package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Lightweight, species-matched herd behaviour layered over the creature mods' native AI.
 *
 * Herd members can regroup when separated. When one member is hurt by an entity, nearby
 * members of the same species receive a short-lived alarm and flee from the remembered
 * threat position. No chunks are force-loaded and only nearby, already-loaded entities
 * are considered.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HerdEcology {
    private static final String PANIC_TICKS = "prehistoric_survival_herd_panic_ticks";
    private static final String THREAT_X = "prehistoric_survival_herd_threat_x";
    private static final String THREAT_Y = "prehistoric_survival_herd_threat_y";
    private static final String THREAT_Z = "prehistoric_survival_herd_threat_z";

    private static final int ALARM_RADIUS = 26;
    private static final int ALARM_DURATION_TICKS = 120;
    private static final int MAX_ALARMED_MEMBERS = 10;
    private static final double COHESION_RADIUS = 22.0D;
    private static final double COHESION_DISTANCE = 9.0D;

    private static final Set<String> HERD_SPECIES = Set.of(
            "prehistoricfauna:edmontosaurus",
            "prehistoricfauna:triceratops",
            "prehistoricfauna:ankylosaurus",
            "prehistoricfauna:camptosaurus",
            "prehistoricfauna:dryosaurus",
            "prehistoricfauna:psittacosaurus",
            "prehistoricfauna:protoceratops",
            "prehistoricfauna:placerias",
            "prehistoricfauna:plesiohadros",
            "prehistoricfauna:ischigualastia",
            "alexsmobs:bison"
    );

    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private HerdEcology() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        if (!HERD_SPECIES.contains(registryId(mob)) || !GOALS_INSTALLED.add(mob)) return;

        // Highest priority: a shared alarm overrides wandering and regrouping,
        // but only while the animal has a live panic timer.
        mob.goalSelector.addGoal(0, new HerdPanicGoal(mob));
        // Low priority: regroup only when the animal is otherwise free to move.
        mob.goalSelector.addGoal(7, new HerdCohesionGoal(mob));
    }

    @SubscribeEvent
    public static void onHerdMemberHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob injured)
                || event.getAmount() <= 0.0F) return;

        String id = registryId(injured);
        if (!HERD_SPECIES.contains(id)) return;

        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker == injured) return;

        AABB area = injured.getBoundingBox().inflate(ALARM_RADIUS, 8.0D, ALARM_RADIUS);
        List<Mob> members = injured.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && candidate.getType() == injured.getType());
        members.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(injured)));

        int alerted = 0;
        for (Mob member : members) {
            if (alerted >= MAX_ALARMED_MEMBERS) break;
            setPanic(member, attacker);
            alerted++;
        }
    }

    private static void setPanic(Mob member, Entity attacker) {
        var tag = member.getPersistentData();
        tag.putInt(PANIC_TICKS, Math.max(tag.getInt(PANIC_TICKS), ALARM_DURATION_TICKS));
        tag.putDouble(THREAT_X, attacker.getX());
        tag.putDouble(THREAT_Y, attacker.getY());
        tag.putDouble(THREAT_Z, attacker.getZ());
    }

    private static final class HerdPanicGoal extends Goal {
        private final Mob mob;
        private int repathDelay;

        private HerdPanicGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return mob.isAlive() && mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    && !mob.isInWaterOrBubble() && !mob.isPassenger();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            repathDelay = 0;
            moveAwayFromThreat();
        }

        @Override
        public void tick() {
            var tag = mob.getPersistentData();
            int remaining = Math.max(0, tag.getInt(PANIC_TICKS) - 1);
            tag.putInt(PANIC_TICKS, remaining);
            if (--repathDelay <= 0) {
                moveAwayFromThreat();
                repathDelay = 12;
            }
        }

        @Override
        public void stop() {
            if (mob.getPersistentData().getInt(PANIC_TICKS) <= 0) {
                mob.getNavigation().stop();
            }
        }

        private void moveAwayFromThreat() {
            var tag = mob.getPersistentData();
            Vec3 threat = new Vec3(tag.getDouble(THREAT_X), tag.getDouble(THREAT_Y), tag.getDouble(THREAT_Z));
            Vec3 away = new Vec3(mob.getX() - threat.x, 0.0D, mob.getZ() - threat.z);
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(mob.getRandom().nextDouble() - 0.5D, 0.0D,
                        mob.getRandom().nextDouble() - 0.5D);
            }
            away = away.normalize();
            double distance = 12.0D + mob.getRandom().nextDouble() * 6.0D;
            BlockPos destination = BlockPos.containing(
                    mob.getX() + away.x * distance, mob.getY(), mob.getZ() + away.z * distance);
            if (!mob.level().hasChunkAt(destination) || !mob.level().hasChunkAt(destination.below())) return;
            if (!mob.level().getBlockState(destination.below()).blocksMotion()) return;
            mob.getNavigation().moveTo(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D, 1.20D);
        }
    }

    private static final class HerdCohesionGoal extends Goal {
        private final Mob mob;
        private Vec3 herdCenter;
        private int repathDelay;
        private int activeTicks;

        private HerdCohesionGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!mob.isAlive() || mob.isNoAi() || mob.isPassenger() || mob.isInWaterOrBubble()
                    || mob.getTarget() != null || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob.tickCount % 40 != 0) return false;
            refreshHerdCenter();
            return herdCenter != null && horizontalDistanceSqr(mob.position(), herdCenter)
                    > COHESION_DISTANCE * COHESION_DISTANCE;
        }

        @Override
        public boolean canContinueToUse() {
            return mob.isAlive() && !mob.isNoAi() && !mob.isPassenger()
                    && mob.getTarget() == null && mob.getPersistentData().getInt(PANIC_TICKS) <= 0
                    && herdCenter != null && activeTicks < 160
                    && horizontalDistanceSqr(mob.position(), herdCenter) > 36.0D;
        }

        @Override
        public void start() {
            activeTicks = 0;
            repathDelay = 0;
            moveTowardHerd();
        }

        @Override
        public void tick() {
            activeTicks++;
            if (--repathDelay <= 0) {
                refreshHerdCenter();
                moveTowardHerd();
                repathDelay = 20;
            }
        }

        @Override
        public void stop() {
            herdCenter = null;
            if (mob.getPersistentData().getInt(PANIC_TICKS) <= 0) {
                mob.getNavigation().stop();
            }
        }

        private void refreshHerdCenter() {
            AABB area = mob.getBoundingBox().inflate(COHESION_RADIUS, 8.0D, COHESION_RADIUS);
            List<Mob> herd = mob.level().getEntitiesOfClass(Mob.class, area,
                    candidate -> candidate.isAlive() && candidate.getType() == mob.getType());
            if (herd.size() < 2) {
                herdCenter = null;
                return;
            }
            double x = 0.0D, y = 0.0D, z = 0.0D;
            for (Mob member : herd) {
                x += member.getX();
                y += member.getY();
                z += member.getZ();
            }
            herdCenter = new Vec3(x / herd.size(), y / herd.size(), z / herd.size());
        }

        private void moveTowardHerd() {
            if (herdCenter != null) {
                mob.getNavigation().moveTo(herdCenter.x, herdCenter.y, herdCenter.z, 0.82D);
            }
        }

        private static double horizontalDistanceSqr(Vec3 first, Vec3 second) {
            double dx = first.x - second.x;
            double dz = first.z - second.z;
            return dx * dx + dz * dz;
        }
    }
}
