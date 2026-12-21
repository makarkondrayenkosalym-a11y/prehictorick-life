package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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
    private static final String DEFENSE_TICKS = "prehistoric_survival_family_defense_ticks";
    private static final String DEFENSE_THREAT_X = "prehistoric_survival_family_threat_x";
    private static final String DEFENSE_THREAT_Y = "prehistoric_survival_family_threat_y";
    private static final String DEFENSE_THREAT_Z = "prehistoric_survival_family_threat_z";
    private static final String DEFENSE_CHILD_X = "prehistoric_survival_family_child_x";
    private static final String DEFENSE_CHILD_Y = "prehistoric_survival_family_child_y";
    private static final String DEFENSE_CHILD_Z = "prehistoric_survival_family_child_z";
    private static final String DEFENSE_ATTACKER_UUID = "prehistoric_survival_family_attacker_uuid";
    private static final String DEFENSE_COUNTERATTACK = "prehistoric_survival_family_counterattack";
    private static final String NEXT_HERD_ALARM = "prehistoric_survival_next_herd_alarm";
    private static final String MIGRATION_SEASON = "prehistoric_survival_migration_season";
    private static final String MIGRATION_RETRY_AT = "prehistoric_survival_migration_retry_at";
    private static final String MIGRATION_ACTIVE = "prehistoric_survival_migration_active";
    private static final String MIGRATION_X = "prehistoric_survival_migration_x";
    private static final String MIGRATION_Y = "prehistoric_survival_migration_y";
    private static final String MIGRATION_Z = "prehistoric_survival_migration_z";

    private static final int ALARM_RADIUS = 26;
    private static final int ALARM_DURATION_TICKS = 120;
    private static final int MAX_ALARMED_MEMBERS = 10;
    private static final double COHESION_RADIUS = 22.0D;
    private static final double COHESION_DISTANCE = 9.0D;
    private static final int MAX_SPATIAL_SEARCHES_PER_LEVEL_TICK = 4;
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
            "prehistoricfauna:stegosaurus",
            "prehistoricfauna:thescelosaurus",
            "prehistoricfauna:pachycephalosaurus",
            "prehistoricfauna:ornithomimus",
            "prehistoricfauna:anzu",
            "prehistoricfauna:pinacosaurus",
            "prehistoricfauna:udanoceratops",
            "prehistoricfauna:telmasaurus",
            "prehistoricfauna:beipiaosaurus",
            "prehistoricfauna:incisivosaurus",
            "prehistoricfauna:eilenodon",
            "prehistoricfauna:gargoyleosaurus",
            "prehistoricfauna:scelidosaurus",
            "prehistoricfauna:scutellosaurus",
            "prehistoricfauna:sarahsaurus",
            "prehistoricfauna:brachiosaurus",
            "prehistoricfauna:brontosaurus",
            "prehistoricfauna:camarasaurus",
            "prehistoricfauna:diplodocus",
            "prehistoricfauna:suuwassea",
            "prehistoricfauna:abrosaurus",
            "prehistoricfauna:agilisaurus",
            "prehistoricfauna:bashanosaurus",
            "prehistoricfauna:gigantspinosaurus",
            "prehistoricfauna:huayangosaurus",
            "prehistoricfauna:mamenchisaurus",
            "prehistoricfauna:omeisaurus",
            "prehistoricfauna:shunosaurus",
            "prehistoricfauna:tuojiangosaurus",
            "prehistoricfauna:yandusaurus",
            "prehistoricfauna:ruixinia",
            "prehistoricfauna:dongbeititan",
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
            "prehistoricfauna:byronosaurus",
            "prehistoricfauna:dilong",
            "prehistoricfauna:halszkaraptor",
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "unearthed_journey:megalodon",
            "unearthed_journey:livyatan"
    );

    private static final Set<String> DEFENSIVE_HERBIVORES = Set.of(
            "prehistoricfauna:triceratops",
            "prehistoricfauna:ankylosaurus",
            "prehistoricfauna:stegosaurus",
            "prehistoricfauna:pachycephalosaurus",
            "prehistoricfauna:pinacosaurus",
            "prehistoricfauna:udanoceratops",
            "prehistoricfauna:gargoyleosaurus",
            "prehistoricfauna:scelidosaurus",
            "prehistoricfauna:scutellosaurus",
            "alexsmobs:bison"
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
        mob.goalSelector.addGoal(1, new HerdWildfireEscapeGoal(mob));
        if (PrehistoricSurvival.isHerdFamiliesEnabled() && mob instanceof AgeableMob ageable) {
            // Both goals are installed for the full lifetime: babies can grow into guardians.
            mob.goalSelector.addGoal(1, new HerdParentDefenseGoal(ageable));
            mob.goalSelector.addGoal(4, new HerdJuvenileFollowGoal(ageable));
        }
        mob.goalSelector.addGoal(5, new HerdWaterSeekGoal(mob));
        if (PrehistoricSurvival.isSeasonalHerdMigrationEnabled()) {
            mob.goalSelector.addGoal(6, new SeasonalHerdMigrationGoal(mob));
        }
        mob.goalSelector.addGoal(7, new HerdCohesionGoal(mob));
        mob.goalSelector.addGoal(8, new HerdGrazingGoal(mob));
    }

    private static boolean isDefensiveHerbivore(Mob mob) {
        return DEFENSIVE_HERBIVORES.contains(registryId(mob));
    }

    private static boolean isThreateningPredator(Mob mob) {
        String id = registryId(mob);
        if (PREDATOR_SPECIES.contains(id)) return true;
        JournalData.Species species = JournalData.species(id);
        return species != null && species.threat() >= 5
                && species.group().toLowerCase(Locale.ROOT).contains("хищ");
    }

    @SubscribeEvent
    public static void onHerdThreatTargeted(LivingChangeTargetEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob hunter)
                || !(event.getNewTarget() instanceof Mob prey)
                || !isThreateningPredator(hunter)
                || !HERD_SPECIES.contains(registryId(prey))) return;

        raiseHerdAlarm(prey, hunter);
    }

    @SubscribeEvent
    public static void onHerdMemberHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob injured)
                || event.getAmount() <= 0.0F
                || !HERD_SPECIES.contains(registryId(injured))) return;

        Entity attackerEntity = event.getSource().getEntity();
        if (!(attackerEntity instanceof LivingEntity attacker) || attacker == injured) return;
        raiseHerdAlarm(injured, attacker);
    }

    private static void raiseHerdAlarm(Mob injured, LivingEntity attacker) {
        if (!attacker.isAlive() || attacker.level() != injured.level()
                || !(injured.level() instanceof ServerLevel level)) return;

        long now = level.getGameTime();
        CompoundTag injuredData = injured.getPersistentData();
        if (now < injuredData.getLong(NEXT_HERD_ALARM)) return;
        // A predator that repeatedly changes targets must not trigger an expensive
        // full herd scan every few ticks.
        injuredData.putLong(NEXT_HERD_ALARM, now + 80L);

        AABB area = injured.getBoundingBox().inflate(ALARM_RADIUS, 8.0D, ALARM_RADIUS);
        List<Mob> members = level.getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && candidate.getType() == injured.getType()
                        && !candidate.isNoAi());
        members.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(injured)));

        boolean juvenileUnderAttack = PrehistoricSurvival.isHerdFamiliesEnabled()
                && injured instanceof AgeableMob ageable && ageable.isBaby();
        boolean defensiveSpecies = isDefensiveHerbivore(injured);
        int alerted = 0;
        int guardians = 0;
        int counterattackers = 0;

        for (Mob member : members) {
            if (alerted >= MAX_ALARMED_MEMBERS) break;

            if (juvenileUnderAttack && member instanceof AgeableMob adult && !adult.isBaby()
                    && guardians < 2) {
                setDefense(adult, injured, attacker, defensiveSpecies);
                guardians++;
            } else if (!juvenileUnderAttack && defensiveSpecies
                    && member instanceof AgeableMob adult && !adult.isBaby()
                    && counterattackers < 2 && member.getTarget() == null) {
                // Only robust adults stand their ground. Calves and non-defensive
                // herd species keep the panic response.
                member.setTarget(attacker);
                counterattackers++;
            } else {
                setPanic(member, attacker);
            }
            alerted++;
        }
    }

    private static void setDefense(AgeableMob guardian, Mob juvenile,
                                   LivingEntity attacker, boolean canCounterattack) {
        CompoundTag tag = guardian.getPersistentData();
        tag.putInt(DEFENSE_TICKS, Math.max(tag.getInt(DEFENSE_TICKS), 180));
        tag.putDouble(DEFENSE_THREAT_X, attacker.getX());
        tag.putDouble(DEFENSE_THREAT_Y, attacker.getY());
        tag.putDouble(DEFENSE_THREAT_Z, attacker.getZ());
        tag.putDouble(DEFENSE_CHILD_X, juvenile.getX());
        tag.putDouble(DEFENSE_CHILD_Y, juvenile.getY());
        tag.putDouble(DEFENSE_CHILD_Z, juvenile.getZ());
        tag.putUUID(DEFENSE_ATTACKER_UUID, attacker.getUUID());
        tag.putBoolean(DEFENSE_COUNTERATTACK, canCounterattack);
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

    private static final class HerdWildfireEscapeGoal extends Goal {
        private final Mob mob;
        private int repathDelay;

        private HerdWildfireEscapeGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return mob.level() instanceof ServerLevel && mob.isAlive() && !mob.isNoAi()
                    && !mob.isPassenger() && mob.getTarget() == null
                    && mob.getPersistentData().getInt(PANIC_TICKS) <= 0
                    && WildfireEcology.isBurningNear(mob.level(), mob.blockPosition());
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            repathDelay = 0;
            moveAwayFromFire();
        }

        @Override
        public void tick() {
            if (--repathDelay <= 0) {
                moveAwayFromFire();
                repathDelay = 14;
            }
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
        }

        private void moveAwayFromFire() {
            BlockPos destination = WildfireEcology.escapeDestination(mob);
            if (destination != null) {
                mob.getNavigation().moveTo(destination.getX() + 0.5D, destination.getY(),
                        destination.getZ() + 0.5D, 1.18D);
            }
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
                long baseDelay = 500L + mob.getRandom().nextInt(700);
                data.putLong(NEXT_WATER_CHECK,
                        now + Math.max(120L, Math.round(baseDelay * ClimateEcology.waterSeekingMultiplier(mob))));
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
                delay = Math.max(100L, Math.round(delay * ClimateEcology.waterSeekingMultiplier(mob)));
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
        private int bites;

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
            double forageQuality = ClimateEcology.forageQuality(mob.level(), mob.blockPosition());
            if (forageQuality < 0.22D) {
                data.putLong(NEXT_GRAZE_CHECK, now + 220L + mob.getRandom().nextInt(220));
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
            bites = 0;
            double forageQuality = ClimateEcology.forageQuality(mob.level(), mob.blockPosition());
            int baseDuration = 45 + mob.getRandom().nextInt(76);
            duration = Math.max(25, (int) Math.round(baseDuration * (0.55D + forageQuality * 0.65D)));
            mob.getNavigation().stop();
            scheduleNext();
        }

        @Override
        public void tick() {
            elapsed++;
            if (elapsed % 30 != 0 || bites >= 2
                    || !(mob.level() instanceof ServerLevel level)
                    || ClimateEcology.forageQuality(level, mob.blockPosition()) < 0.55D) return;

            if (nibbleNaturalVegetation(level)) {
                bites++;
                level.sendParticles(ParticleTypes.COMPOSTER,
                        mob.getX(), mob.getY() + 0.25D, mob.getZ(),
                        2, 0.18D, 0.06D, 0.18D, 0.01D);
            }
        }

        private boolean nibbleNaturalVegetation(ServerLevel level) {
            if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
            BlockPos origin = mob.blockPosition();
            for (int attempt = 0; attempt < 9; attempt++) {
                int dx = mob.getRandom().nextInt(5) - 2;
                int dz = mob.getRandom().nextInt(5) - 2;
                BlockPos plant = origin.offset(dx, 0, dz);
                if (!level.hasChunkAt(plant)) continue;
                var state = level.getBlockState(plant);
                // Only consume wild short grass / fern. Crops, flowers, saplings,
                // leaves, logs and player-built blocks are intentionally untouched.
                if (!state.is(Blocks.SHORT_GRASS) && !state.is(Blocks.FERN)) continue;
                if (level.destroyBlock(plant, false)) return true;
            }
            return false;
        }

        private void scheduleNext() {
            long next = mob.level().getGameTime() + 650L + mob.getRandom().nextInt(850);
            mob.getPersistentData().putLong(NEXT_GRAZE_CHECK, next);
        }
    }
    private static final class HerdParentDefenseGoal extends Goal {
        private final AgeableMob guardian;
        private int repathDelay;

        private HerdParentDefenseGoal(AgeableMob guardian) {
            this.guardian = guardian;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return PrehistoricSurvival.isHerdFamiliesEnabled()
                    && guardian.isAlive() && !guardian.isBaby() && !guardian.isNoAi()
                    && !guardian.isPassenger() && guardian.getTarget() == null
                    && guardian.getPersistentData().getInt(DEFENSE_TICKS) > 0;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            repathDelay = 0;
            moveBetweenThreatAndJuvenile();
        }

        @Override
        public void tick() {
            CompoundTag tag = guardian.getPersistentData();
            int remaining = Math.max(0, tag.getInt(DEFENSE_TICKS) - 1);
            tag.putInt(DEFENSE_TICKS, remaining);
            if (remaining <= 0) {
                guardian.getNavigation().stop();
                return;
            }
            if (--repathDelay <= 0) {
                moveBetweenThreatAndJuvenile();
                repathDelay = 12;
            }
            if (guardian.getPersistentData().getBoolean(DEFENSE_COUNTERATTACK)
                    && guardian.getPersistentData().hasUUID(DEFENSE_ATTACKER_UUID)
                    && guardian.level() instanceof ServerLevel level) {
                Entity attacker = level.getEntity(guardian.getPersistentData().getUUID(DEFENSE_ATTACKER_UUID));
                if (attacker instanceof LivingEntity livingAttacker && livingAttacker.isAlive()
                        && guardian.distanceToSqr(livingAttacker) <= 30.25D) {
                    // The adult first puts itself between the young animal and the
                    // threat; only when the hunter closes in does it commit to combat.
                    guardian.getNavigation().stop();
                    guardian.setTarget(livingAttacker);
                    guardian.getPersistentData().putInt(DEFENSE_TICKS, 0);
                    guardian.getPersistentData().putBoolean(DEFENSE_COUNTERATTACK, false);
                }
            }
        }

        private void moveBetweenThreatAndJuvenile() {
            CompoundTag tag = guardian.getPersistentData();
            Vec3 juvenile = new Vec3(tag.getDouble(DEFENSE_CHILD_X),
                    tag.getDouble(DEFENSE_CHILD_Y), tag.getDouble(DEFENSE_CHILD_Z));
            Vec3 threat = new Vec3(tag.getDouble(DEFENSE_THREAT_X),
                    tag.getDouble(DEFENSE_THREAT_Y), tag.getDouble(DEFENSE_THREAT_Z));
            Vec3 direction = threat.subtract(juvenile);
            if (direction.horizontalDistanceSqr() < 0.01D) {
                direction = guardian.position().subtract(juvenile);
            }
            if (direction.horizontalDistanceSqr() < 0.01D) return;
            direction = direction.normalize();
            // The adult moves to the threat-facing side of the young animal.
            Vec3 guardPoint = juvenile.add(direction.scale(2.6D));
            BlockPos destination = BlockPos.containing(guardPoint.x, guardPoint.y, guardPoint.z);
            if (!guardian.level().hasChunkAt(destination)
                    || !guardian.level().getBlockState(destination.below()).blocksMotion()) {
                destination = BlockPos.containing(juvenile.x, juvenile.y, juvenile.z);
            }
            if (guardian.position().distanceToSqr(destination.getX() + 0.5D,
                    destination.getY(), destination.getZ() + 0.5D) > 4.0D) {
                guardian.getNavigation().moveTo(destination.getX() + 0.5D,
                        destination.getY(), destination.getZ() + 0.5D, 1.08D);
            }
        }

        @Override
        public void stop() {
            guardian.getPersistentData().putInt(DEFENSE_TICKS, 0);
            guardian.getPersistentData().putBoolean(DEFENSE_COUNTERATTACK, false);
            guardian.getPersistentData().remove(DEFENSE_ATTACKER_UUID);
        }
    }

    private static final class HerdJuvenileFollowGoal extends Goal {
        private final AgeableMob juvenile;
        private AgeableMob guardian;
        private int activeTicks;
        private int repathDelay;

        private HerdJuvenileFollowGoal(AgeableMob juvenile) {
            this.juvenile = juvenile;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!PrehistoricSurvival.isHerdFamiliesEnabled()
                    || !juvenile.isAlive() || !juvenile.isBaby() || juvenile.isNoAi()
                    || juvenile.isPassenger() || juvenile.isInWaterOrBubble()
                    || juvenile.getTarget() != null
                    || juvenile.getPersistentData().getInt(PANIC_TICKS) > 0
                    || juvenile.tickCount % 40 != Math.floorMod(juvenile.getId(), 40)
                    || !(juvenile.level() instanceof ServerLevel level)
                    || !consumeSpatialBudget(level)) return false;

            AABB area = juvenile.getBoundingBox().inflate(26.0D, 10.0D, 26.0D);
            List<AgeableMob> adults = juvenile.level().getEntitiesOfClass(AgeableMob.class, area,
                    candidate -> candidate != juvenile && candidate.isAlive()
                            && !candidate.isBaby() && candidate.getType() == juvenile.getType());
            adults.sort(Comparator.comparingDouble(juvenile::distanceToSqr));
            guardian = adults.isEmpty() ? null : adults.get(0);
            return guardian != null && juvenile.distanceToSqr(guardian) > 25.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return PrehistoricSurvival.isHerdFamiliesEnabled()
                    && juvenile.isAlive() && juvenile.isBaby() && !juvenile.isNoAi()
                    && !juvenile.isPassenger() && juvenile.getTarget() == null
                    && juvenile.getPersistentData().getInt(PANIC_TICKS) <= 0
                    && guardian != null && guardian.isAlive() && guardian.level() == juvenile.level()
                    && juvenile.distanceToSqr(guardian) > 16.0D && activeTicks < 240;
        }

        @Override
        public void start() {
            activeTicks = 0;
            repathDelay = 0;
            followGuardian();
        }

        @Override
        public void tick() {
            activeTicks++;
            if (--repathDelay <= 0) {
                followGuardian();
                repathDelay = 20;
            }
        }

        private void followGuardian() {
            if (guardian != null && guardian.isAlive()) {
                juvenile.getNavigation().moveTo(guardian, 0.92D);
            }
        }

        @Override
        public void stop() {
            guardian = null;
        }
    }

    private static final class SeasonalHerdMigrationGoal extends Goal {
        private final Mob mob;
        private int season = -1;
        private int activeTicks;
        private int repathDelay;
        private BlockPos destination;
        private Path migrationPath;

        private SeasonalHerdMigrationGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!PrehistoricSurvival.isSeasonalHerdMigrationEnabled()
                    || !(mob.level() instanceof ServerLevel level)
                    || level.dimension() != Level.OVERWORLD
                    || !mob.isAlive() || mob.isNoAi() || mob.isPassenger()
                    || mob.getTarget() != null
                    || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob instanceof AgeableMob ageable && ageable.isBaby()
                    || mob.tickCount % 80 != Math.floorMod(mob.getId(), 80)) return false;

            CompoundTag data = mob.getPersistentData();
            if (level.getGameTime() < data.getLong(MIGRATION_RETRY_AT)) return false;

            // Resume an interrupted route after an entity/chunk reload without force-loading its target.
            if (data.getBoolean(MIGRATION_ACTIVE)) {
                destination = new BlockPos(data.getInt(MIGRATION_X),
                        data.getInt(MIGRATION_Y), data.getInt(MIGRATION_Z));
                season = data.getInt(MIGRATION_SEASON);
                if (!level.hasChunkAt(destination)) return false;
                migrationPath = mob.getNavigation().createPath(destination, 0);
                if (migrationPath != null && migrationPath.canReach()) return true;
                destination = null;
                migrationPath = null;
                data.putBoolean(MIGRATION_ACTIVE, false);
                data.putLong(MIGRATION_RETRY_AT, level.getGameTime() + 1200L);
                return false;
            }

            season = ClimateEcology.season(level);
            if (data.getInt(MIGRATION_SEASON) == season || !consumeSpatialBudget(level)
                    || hasNearbyPredator(mob, 18.0D)) return false;

            List<Mob> herd = level.getEntitiesOfClass(Mob.class,
                    mob.getBoundingBox().inflate(32.0D, 10.0D, 32.0D),
                    candidate -> candidate.isAlive() && candidate.getType() == mob.getType());
            if (herd.size() < 2) {
                data.putLong(MIGRATION_RETRY_AT, level.getGameTime() + 1200L);
                return false;
            }

            Vec3 center = herdCenter(herd);
            migrationPath = chooseSeasonalWaypoint(mob, level, center, season);
            if (migrationPath == null || !migrationPath.canReach()) {
                destination = null;
                migrationPath = null;
                data.putLong(MIGRATION_RETRY_AT, level.getGameTime() + 1200L);
                return false;
            }
            destination = migrationPath.getTarget();
            return destination != null;
        }

        @Override
        public boolean canContinueToUse() {
            return PrehistoricSurvival.isSeasonalHerdMigrationEnabled()
                    && mob.isAlive() && !mob.isNoAi() && !mob.isPassenger()
                    && mob.getTarget() == null && mob.getPersistentData().getInt(PANIC_TICKS) <= 0
                    && destination != null && activeTicks < 1600
                    && mob.position().distanceToSqr(destination.getX() + 0.5D,
                    destination.getY(), destination.getZ() + 0.5D) > 64.0D
                    && mob.level().hasChunkAt(destination);
        }

        @Override
        public void start() {
            activeTicks = 0;
            repathDelay = 0;
            CompoundTag data = mob.getPersistentData();
            data.putInt(MIGRATION_SEASON, season);
            data.putLong(MIGRATION_RETRY_AT, 0L);
            data.putBoolean(MIGRATION_ACTIVE, true);
            data.putInt(MIGRATION_X, destination.getX());
            data.putInt(MIGRATION_Y, destination.getY());
            data.putInt(MIGRATION_Z, destination.getZ());
            if (migrationPath != null) mob.getNavigation().moveTo(migrationPath, 0.86D);
        }

        @Override
        public void tick() {
            activeTicks++;
            if (--repathDelay <= 0 && destination != null) {
                if (mob.position().distanceToSqr(destination.getX() + 0.5D,
                        destination.getY(), destination.getZ() + 0.5D) > 64.0D) {
                    Path refreshed = mob.getNavigation().createPath(destination, 0);
                    if (refreshed != null && refreshed.canReach()) {
                        mob.getNavigation().moveTo(refreshed, 0.86D);
                    }
                }
                repathDelay = 40;
            }
        }

        @Override
        public void stop() {
            if (destination != null && mob.isAlive()) {
                CompoundTag data = mob.getPersistentData();
                boolean arrived = mob.position().distanceToSqr(destination.getX() + 0.5D,
                        destination.getY(), destination.getZ() + 0.5D) <= 64.0D;
                if (arrived) {
                    data.putBoolean(MIGRATION_ACTIVE, false);
                } else if (activeTicks >= 1600) {
                    data.putBoolean(MIGRATION_ACTIVE, false);
                    data.putLong(MIGRATION_RETRY_AT, mob.level().getGameTime() + 1200L);
                }
                // Threat interruption / temporary chunk unload preserves the route in entity NBT.
            }
            destination = null;
            migrationPath = null;
        }

        private static Vec3 herdCenter(List<Mob> herd) {
            double x = 0.0D;
            double y = 0.0D;
            double z = 0.0D;
            for (Mob member : herd) {
                x += member.getX();
                y += member.getY();
                z += member.getZ();
            }
            return new Vec3(x / herd.size(), y / herd.size(), z / herd.size());
        }

        private static Path chooseSeasonalWaypoint(Mob mob, ServerLevel level,
                                                        Vec3 center, int season) {
            int speciesOffset = Math.floorMod(registryId(mob).hashCode(), 4);
            double angle = (season + speciesOffset) * (Math.PI / 2.0D);
            Vec3 direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            Vec3 sideways = new Vec3(-direction.z, 0.0D, direction.x);
            int distance = PrehistoricSurvival.getHerdMigrationDistance();
            int[] distances = {distance, distance + 8, Math.max(20, distance - 8)};
            int[] lateralOffsets = {-8, 0, 8};
            int checkedPaths = 0;

            Path bestPath = null;
            double bestScore = -Double.MAX_VALUE;
            for (int travel : distances) {
                for (int lateral : lateralOffsets) {
                    int x = (int) Math.round(center.x + direction.x * travel + sideways.x * lateral);
                    int z = (int) Math.round(center.z + direction.z * travel + sideways.z * lateral);
                    BlockPos candidate = findSafeSurface(mob, level, x, z, BlockPos.containing(center).getY());
                    if (candidate == null) continue;
                    if (++checkedPaths > 5) return bestPath;
                    Path path = mob.getNavigation().createPath(candidate, 0);
                    if (path == null || !path.canReach()) continue;
                    double forage = ClimateEcology.forageQuality(level, candidate);
                    double travelPenalty = Math.abs(travel - distance) * 0.004D
                            + Math.abs(lateral) * 0.002D;
                    double score = forage - travelPenalty;
                    if (score > bestScore) {
                        bestScore = score;
                        bestPath = path;
                    }
                }
            }
            return bestPath;
        }

        private static BlockPos findSafeSurface(Mob mob, ServerLevel level,
                                                int x, int z, int centerY) {
            int clearance = Math.max(2, Math.min(4, (int) Math.ceil(mob.getBbHeight())));
            for (int y = centerY + 6; y >= Math.max(level.getMinBuildHeight() + 1, centerY - 12); y--) {
                BlockPos feet = new BlockPos(x, y, z);
                if (!level.hasChunkAt(feet) || !level.hasChunkAt(feet.below())) continue;
                if (!level.getFluidState(feet).isEmpty()) continue;
                if (!level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;

                boolean clear = true;
                for (int offset = 0; offset < clearance; offset++) {
                    BlockPos head = feet.above(offset);
                    if (!level.hasChunkAt(head) || !level.getFluidState(head).isEmpty()
                            || !level.getBlockState(head).getCollisionShape(level, head).isEmpty()) {
                        clear = false;
                        break;
                    }
                }
                if (clear) return feet;
            }
            return null;
        }
    }

}
