package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Low-cost, species-matched herd routines layered over native creature AI.
 *
 * The system adds cohesion, short alarm responses, occasional grazing/rest pauses
 * and infrequent safe-bank water seeking. Expensive spatial searches share a
 * per-dimension tick budget and never force-load chunks.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HerdEcology {
    private static final String PANIC_TICKS = "prehistoric_survival_herd_panic_ticks";
    private static final String THREAT_X = "prehistoric_survival_herd_threat_x";
    private static final String THREAT_Y = "prehistoric_survival_herd_threat_y";
    private static final String THREAT_Z = "prehistoric_survival_herd_threat_z";
    private static final String NEXT_WATER_CHECK = "prehistoric_survival_next_water_check";
    private static final String NEXT_GRAZE_CHECK = "prehistoric_survival_next_graze_check";

    private static final int ALARM_RADIUS = 26;
    private static final int ALARM_DURATION_TICKS = 120;
    private static final int MAX_ALARMED_MEMBERS = 10;
    private static final double COHESION_RADIUS = 22.0D;
    private static final double COHESION_DISTANCE = 9.0D;
    private static final int MAX_SPATIAL_SEARCHES_PER_LEVEL_TICK = 3;
    private static final int WATER_SEARCH_RADIUS = 10;

    private static final Direction[] HORIZONTAL_DIRECTIONS = {
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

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

    private static final Set<String> PREDATOR_SPECIES = Set.of(
            "prehistoricfauna:coelophysis",
            "prehistoricfauna:megapnosaurus",
            "prehistoricfauna:kayentavenator",
            "prehistoricfauna:hesperornithoides",
            "prehistoricfauna:tanycolagreus",
            "prehistoricfauna:macelognathus",
            "prehistoricfauna:dilophosaurus",
            "prehistoricfauna:allosaurus",
            "prehistoricfauna:ceratosaurus",
            "prehistoricfauna:torvosaurus",
            "prehistoricfauna:sinraptor",
            "prehistoricfauna:yangchuanosaurus",
            "prehistoricfauna:herrerasaurus",
            "prehistoricfauna:postosuchus",
            "prehistoricfauna:saurosuchus",
            "prehistoricfauna:poposaurus",
            "prehistoricfauna:dakotaraptor",
            "prehistoricfauna:velociraptor",
            "prehistoricfauna:tyrannosaurus",
            "prehistoricfauna:yutyrannus",
            "prehistoricfauna:brachychampsa",
            "prehistoricfauna:calsoyasuchus",
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "unearthed_journey:megalodon",
            "unearthed_journey:livyatan"
    );

    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ServerLevel, TickBudget> SPATIAL_BUDGETS = new WeakHashMap<>();

    private HerdEcology() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    private static boolean consumeSpatialBudget(ServerLevel level) {
        long now = level.getGameTime();
        TickBudget budget = SPATIAL_BUDGETS.computeIfAbsent(level, ignored -> new TickBudget());
        if (budget.tick != now) {
            budget.tick = now;
            budget.used = 0;
        }
        if (budget.used >= MAX_SPATIAL_SEARCHES_PER_LEVEL_TICK) return false;
        budget.used++;
        return true;
    }

    private static final class TickBudget {
        private long tick = Long.MIN_VALUE;
        private int used;
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        if (!HERD_SPECIES.contains(registryId(mob)) || !GOALS_INSTALLED.add(mob)) return;

        mob.goalSelector.addGoal(0, new HerdPanicGoal(mob));
        mob.goalSelector.addGoal(5, new HerdWaterSeekGoal(mob));
        mob.goalSelector.addGoal(7, new HerdCohesionGoal(mob));
        mob.goalSelector.addGoal(8, new HerdGrazingGoal(mob));
    }

    @SubscribeEvent
    public static void onHerdMemberHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob injured)
                || event.getAmount() <= 0.0F) return;

        if (!HERD_SPECIES.contains(registryId(injured))) return;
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
        CompoundTag tag = member.getPersistentData();
        tag.putInt(PANIC_TICKS, Math.max(tag.getInt(PANIC_TICKS), ALARM_DURATION_TICKS));
        tag.putDouble(THREAT_X, attacker.getX());
        tag.putDouble(THREAT_Y, attacker.getY());
        tag.putDouble(THREAT_Z, attacker.getZ());
    }

    private static boolean hasNearbyPredator(Mob mob, double radius) {
        AABB area = mob.getBoundingBox().inflate(radius);
        return !mob.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && PREDATOR_SPECIES.contains(registryId(candidate))
                        && candidate != mob).isEmpty();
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
                    && !mob.isPassenger();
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
            CompoundTag tag = mob.getPersistentData();
            tag.putInt(PANIC_TICKS, Math.max(0, tag.getInt(PANIC_TICKS) - 1));
            if (--repathDelay <= 0) {
                moveAwayFromThreat();
                repathDelay = 12;
            }
        }

        private void moveAwayFromThreat() {
            CompoundTag tag = mob.getPersistentData();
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

    private static final class HerdWaterSeekGoal extends Goal {
        private final Mob mob;
        private Path path;
        private BlockPos waterBank;
        private int activeTicks;

        private HerdWaterSeekGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive() || mob.isNoAi()
                    || mob.isPassenger() || mob.isInWaterOrBubble() || mob.getTarget() != null
                    || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob.tickCount % 40 != Math.floorMod(mob.getId(), 40)) return false;

            CompoundTag data = mob.getPersistentData();
            long now = level.getGameTime();
            if (!data.contains(NEXT_WATER_CHECK)) {
                data.putLong(NEXT_WATER_CHECK, now + 500L + mob.getRandom().nextInt(700));
                return false;
            }
            if (now < data.getLong(NEXT_WATER_CHECK)) return false;
            if (!consumeSpatialBudget(level)) return false;

            if (hasNearbyPredator(mob, 16.0D)) {
                data.putLong(NEXT_WATER_CHECK, now + 160L + mob.getRandom().nextInt(120));
                return false;
            }

            path = findNearestWaterBank(mob, level);
            if (path == null || !path.canReach()) {
                data.putLong(NEXT_WATER_CHECK, now + 360L + mob.getRandom().nextInt(360));
                return false;
            }
            waterBank = path.getTarget();
            return waterBank != null;
        }

        @Override
        public boolean canContinueToUse() {
            return mob.isAlive() && !mob.isNoAi() && !mob.isPassenger()
                    && mob.getTarget() == null && mob.getPersistentData().getInt(PANIC_TICKS) <= 0
                    && path != null && !mob.getNavigation().isDone() && activeTicks < 240
                    && waterBank != null && mob.blockPosition().distSqr(waterBank) > 9.0D;
        }

        @Override
        public void start() {
            activeTicks = 0;
            if (path != null) mob.getNavigation().moveTo(path, 0.88D);
        }

        @Override
        public void tick() {
            activeTicks++;
        }

        @Override
        public void stop() {
            if (mob.level() instanceof ServerLevel level) {
                boolean arrived = waterBank != null && mob.blockPosition().distSqr(waterBank) <= 16.0D;
                long delay = arrived
                        ? 900L + mob.getRandom().nextInt(700)
                        : 280L + mob.getRandom().nextInt(220);
                mob.getPersistentData().putLong(NEXT_WATER_CHECK, level.getGameTime() + delay);
            }
            path = null;
            waterBank = null;
        }

        private static Path findNearestWaterBank(Mob mob, ServerLevel level) {
            BlockPos origin = mob.blockPosition();
            Set<BlockPos> candidates = new HashSet<>();

            for (int y = -2; y <= 2; y += 2) {
                for (int x = -WATER_SEARCH_RADIUS; x <= WATER_SEARCH_RADIUS; x += 2) {
                    for (int z = -WATER_SEARCH_RADIUS; z <= WATER_SEARCH_RADIUS; z += 2) {
                        if (x * x + z * z > WATER_SEARCH_RADIUS * WATER_SEARCH_RADIUS) continue;
                        BlockPos waterPos = origin.offset(x, y, z);
                        if (!level.hasChunkAt(waterPos)) continue;
                        if (!level.getFluidState(waterPos).is(FluidTags.WATER)
                                || !level.getFluidState(waterPos).isSource()) continue;

                        for (Direction direction : HORIZONTAL_DIRECTIONS) {
                            BlockPos feet = waterPos.relative(direction).above();
                            BlockPos ground = feet.below();
                            if (!level.hasChunkAt(feet) || !level.hasChunkAt(ground)) continue;
                            if (!level.getFluidState(feet).isEmpty()) continue;
                            BlockState feetState = level.getBlockState(feet);
                            if (!feetState.getCollisionShape(level, feet).isEmpty()) continue;
                            if (!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) continue;
                            if (origin.distSqr(feet) < 9.0D) continue;
                            candidates.add(feet.immutable());
                        }
                    }
                }
            }

            if (candidates.isEmpty()) return null;
            List<BlockPos> ordered = new ArrayList<>(candidates);
            ordered.sort(Comparator.comparingDouble(origin::distSqr));
            int checked = 0;
            for (BlockPos candidate : ordered) {
                if (checked++ >= 6) break;
                Path candidatePath = mob.getNavigation().createPath(candidate, 0);
                if (candidatePath != null && candidatePath.canReach()) return candidatePath;
            }
            return null;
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
            if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive() || mob.isNoAi()
                    || mob.isPassenger() || mob.isInWaterOrBubble() || mob.getTarget() != null
                    || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob.tickCount % 40 != Math.floorMod(mob.getId(), 40)
                    || !consumeSpatialBudget(level)) return false;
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
                if (mob.level() instanceof ServerLevel level && consumeSpatialBudget(level)) {
                    refreshHerdCenter();
                    moveTowardHerd();
                }
                repathDelay = 20;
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

    private static final class HerdGrazingGoal extends Goal {
        private final Mob mob;
        private int duration;
        private int elapsed;

        private HerdGrazingGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel) || !mob.isAlive() || mob.isNoAi()
                    || mob.isPassenger() || !mob.onGround() || mob.getTarget() != null
                    || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob.tickCount % 40 != Math.floorMod(mob.getId() + 13, 40)) return false;

            CompoundTag data = mob.getPersistentData();
            long now = mob.level().getGameTime();
            if (!data.contains(NEXT_GRAZE_CHECK)) {
                data.putLong(NEXT_GRAZE_CHECK, now + 180L + mob.getRandom().nextInt(260));
                return false;
            }
            if (now < data.getLong(NEXT_GRAZE_CHECK)) return false;
            if (!mob.level().getBlockState(mob.blockPosition().below()).is(BlockTags.DIRT)) {
                data.putLong(NEXT_GRAZE_CHECK, now + 100L + mob.getRandom().nextInt(160));
                return false;
            }
            if (hasNearbyPredator(mob, 14.0D)) {
                data.putLong(NEXT_GRAZE_CHECK, now + 120L + mob.getRandom().nextInt(120));
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return elapsed < duration && mob.isAlive() && mob.onGround()
                    && mob.getTarget() == null && mob.getPersistentData().getInt(PANIC_TICKS) <= 0;
        }

        @Override
        public void start() {
            elapsed = 0;
            duration = 45 + mob.getRandom().nextInt(76);
            mob.getNavigation().stop();
            scheduleNext();
        }

        @Override
        public void tick() {
            elapsed++;
            if (elapsed % 30 == 0 && mob.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.COMPOSTER,
                        mob.getX(), mob.getY() + 0.25D, mob.getZ(),
                        1, 0.18D, 0.06D, 0.18D, 0.01D);
            }
        }

        private void scheduleNext() {
            long next = mob.level().getGameTime() + 650L + mob.getRandom().nextInt(850);
            mob.getPersistentData().putLong(NEXT_GRAZE_CHECK, next);
        }
    }
}
