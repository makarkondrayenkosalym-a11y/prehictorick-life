package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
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
import java.util.concurrent.ConcurrentHashMap;

/**
 * Low-cost, species-matched herd routines layered over native creature AI.
 *
 * The system adds proactive predator awareness, alarm propagation, adult
 * protection of nearby juveniles, threat-scaled escape, cohesion, seasonal
 * migration, grazing and safe-bank water seeking. Spatial searches are capped
 * per dimension and never force-load chunks.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HerdEcology {
    private static final String PANIC_TICKS = "prehistoric_survival_herd_panic_ticks";
    private static final String PANIC_STRENGTH = "prehistoric_survival_herd_panic_strength";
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
    private static final String DEFENSE_FORMATION_SLOT = "prehistoric_survival_family_formation_slot";
    private static final String DEFENSE_FORMATION_COUNT = "prehistoric_survival_family_formation_count";
    private static final String MIGRATION_SEASON = "prehistoric_survival_migration_season";
    private static final String MIGRATION_RETRY_AT = "prehistoric_survival_migration_retry_at";
    private static final String MIGRATION_ACTIVE = "prehistoric_survival_migration_active";
    private static final String MIGRATION_X = "prehistoric_survival_migration_x";
    private static final String MIGRATION_Y = "prehistoric_survival_migration_y";
    private static final String MIGRATION_Z = "prehistoric_survival_migration_z";
    private static final String NEXT_THREAT_SCAN = "prehistoric_survival_next_threat_scan";

    private static final int ALARM_RADIUS = 26;
    private static final int ALARM_DURATION_TICKS = 120;
    private static final int MAX_ALARMED_MEMBERS = 10;
    private static final double COHESION_RADIUS = 22.0D;
    private static final double COHESION_DISTANCE = 9.0D;
    private static final int MAX_SPATIAL_SEARCHES_PER_LEVEL_TICK = 4;
    private static final int MAX_THREAT_SCANS_PER_LEVEL_TICK = 2;
    private static final int WATER_SEARCH_RADIUS = 10;
    private static final int THREAT_DETECTION_RADIUS = 17;
    private static final int MAX_FAMILY_GUARDIANS = 2;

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
            "shineals_prehistoric_expansion:amargasaurus",
            "shineals_prehistoric_expansion:mammoth",
            "shineals_prehistoric_expansion:triceratops",
            "unusualprehistory:mammoth",
            "unusualprehistory:megatherium",
            "unusualprehistory:paraceratherium",
            "unusualprehistory:gigantopithicus",
            "unusualprehistory:trike",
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
            "unearthed_journey:livyatan",
            "shineals_prehistoric_expansion:utahraptor",
            "shineals_prehistoric_expansion:carnotaurus",
            "shineals_prehistoric_expansion:spinosaurus",
            "shineals_prehistoric_expansion:phorusrhacidae",
            "shineals_prehistoric_expansion:serpopard",
            "shineals_prehistoric_expansion:harpy",
            "shineals_prehistoric_expansion:ammit",
            "unusualprehistory:veloci",
            "unusualprehistory:austroraptor",
            "unusualprehistory:barinasuchus",
            "unusualprehistory:kaprosuchus",
            "unusualprehistory:smilodon",
            "unusualprehistory:megalania",
            "unusualprehistory:ulughbegsaurus",
            "unusualprehistory:hwachavenator",
            "unusualprehistory:majunga",
            "unusualprehistory:beelz",
            "alexsmobs:caiman"
    );

    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ServerLevel, TickBudget> SPATIAL_BUDGETS = new WeakHashMap<>();
    private static final Map<ServerLevel, TickBudget> THREAT_SCAN_BUDGETS = new WeakHashMap<>();
    private static final Map<String, Boolean> HERD_CLASSIFICATION = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> PREDATOR_CLASSIFICATION = new ConcurrentHashMap<>();

    private HerdEcology() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    /**
     * Keep the curated herd roster, but also recognise additional low-threat
     * herbivores discovered by the Field Journal in supported prehistoric mods.
     * The classification is cached by registry ID; optional mods remain optional.
     */
    static boolean isHerdSpecies(Mob mob) {
        String id = registryId(mob);
        if (HERD_SPECIES.contains(id)) return true;
        if (id.isEmpty() || mob.getType().getCategory() != MobCategory.CREATURE) return false;
        return HERD_CLASSIFICATION.computeIfAbsent(id, key -> {
            boolean prehistoricNamespace = key.startsWith("prehistoricfauna:")
                    || key.startsWith("unearthed_journey:")
                    || key.startsWith("unusualprehistory:")
                    || key.startsWith("shineals_prehistoric_expansion:");
            if (!prehistoricNamespace) return false;
            JournalData.Species species = JournalData.species(key);
            if (species == null || species.threat() > 3) return false;
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            if (group.contains("хищ") || group.contains("опасн")
                    || group.contains("водн") || group.contains("морск")
                    || group.contains("рыб") || group.contains("летающ")
                    || group.contains("predator") || group.contains("carnivore")
                    || group.contains("aquatic") || group.contains("marine")
                    || group.contains("fish") || group.contains("flying")) return false;
            return group.contains("травояд") || group.contains("стад")
                    || group.contains("животное") || group.contains("птица")
                    || group.contains("herbivore") || group.contains("herd")
                    || group.contains("animal") || group.contains("bird");
        });
    }

    /** Cached recognition for the curated predator roster and journal-labelled hunters. */
    private static boolean isPredatorSpecies(Mob mob) {
        String id = registryId(mob);
        if (PREDATOR_SPECIES.contains(id)) return true;
        if (id.isEmpty()) return false;
        return PREDATOR_CLASSIFICATION.computeIfAbsent(id, key -> {
            JournalData.Species species = JournalData.species(key);
            if (species == null || species.threat() < 5) return false;
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            return group.contains("хищ") || group.contains("опасн")
                    || group.contains("агрессив") || group.contains("predator")
                    || group.contains("carnivore") || group.contains("dangerous")
                    || group.contains("aggressive");
        });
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

    /** Awareness has its own small budget so it cannot starve migration, grazing or water seeking. */
    private static boolean consumeThreatScanBudget(ServerLevel level) {
        long now = level.getGameTime();
        TickBudget budget = THREAT_SCAN_BUDGETS.computeIfAbsent(level, ignored -> new TickBudget());
        if (budget.tick != now) {
            budget.tick = now;
            budget.used = 0;
        }
        if (budget.used >= MAX_THREAT_SCANS_PER_LEVEL_TICK) return false;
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
        if (!isHerdSpecies(mob) || !GOALS_INSTALLED.add(mob)) return;

        // This goal has no movement flags: it only senses nearby hunters and
        // broadcasts an alarm. HerdPanicGoal then owns the actual escape path.
        mob.goalSelector.addGoal(0, new HerdThreatAwarenessGoal(mob));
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

    @SubscribeEvent
    public static void onHerdMemberHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob injured)
                || event.getAmount() <= 0.0F) return;

        if (!isHerdSpecies(injured)) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker == injured) return;

        AABB area = injured.getBoundingBox().inflate(ALARM_RADIUS, 8.0D, ALARM_RADIUS);
        List<Mob> members = injured.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && candidate.getType() == injured.getType());
        members.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(injured)));

        boolean juvenileUnderAttack = PrehistoricSurvival.isHerdFamiliesEnabled()
                && injured instanceof AgeableMob ageable && ageable.isBaby();
        int alerted = 0;
        int guardians = 0;
        int totalGuardians = juvenileUnderAttack
                ? Math.min(MAX_FAMILY_GUARDIANS, (int) members.stream()
                    .filter(AgeableMob.class::isInstance)
                    .map(AgeableMob.class::cast)
                    .filter(candidate -> !candidate.isBaby() && candidate.isAlive()).count())
                : 1;
        for (Mob member : members) {
            if (alerted >= MAX_ALARMED_MEMBERS) break;
            if (juvenileUnderAttack && member != injured
                    && member instanceof AgeableMob adult && !adult.isBaby()
                    && guardians < MAX_FAMILY_GUARDIANS) {
                setDefense(adult, injured, attacker, guardians, Math.max(1, totalGuardians));
                guardians++;
            } else {
                setPanic(member, attacker);
            }
            alerted++;
        }
    }

    /**
     * A predator feeding on a visible carcass gives nearby same-species herds
     * an early warning. Only a couple of distinct herds are alerted per visit;
     * existing panic / family-guardian goals decide how each group reacts.
     */
    public static void notifyCarcassDanger(ServerLevel level, BlockPos position, Mob scavenger) {
        if (!scavenger.isAlive() || !isPredatorSpecies(scavenger)) return;
        CompoundTag tag = scavenger.getPersistentData();
        long now = level.getGameTime();
        if (now < tag.getLong("prehistoric_survival_next_carcass_herd_alarm")) return;
        tag.putLong("prehistoric_survival_next_carcass_herd_alarm", now + 240L);

        AABB area = new AABB(position).inflate(16.0D, 8.0D, 16.0D);
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, area,
                candidate -> candidate != scavenger && candidate.isAlive()
                        && isHerdSpecies(candidate)
                        && candidate.distanceToSqr(position.getX() + 0.5D,
                        position.getY() + 0.5D, position.getZ() + 0.5D) <= 256.0D
                        && candidate.hasLineOfSight(scavenger));
        nearby.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(position.getX() + 0.5D,
                position.getY() + 0.5D, position.getZ() + 0.5D)));

        Set<net.minecraft.world.entity.EntityType<?>> alertedSpecies = new HashSet<>();
        int alertedHerds = 0;
        for (Mob member : nearby) {
            if (!alertedSpecies.add(member.getType())) continue;
            broadcastHerdAlarm(member, scavenger);
            if (++alertedHerds >= 2) break;
        }
    }

    private static void setDefense(AgeableMob guardian, Mob juvenile, Entity attacker,
                                   int formationSlot, int formationCount) {
        CompoundTag tag = guardian.getPersistentData();
        JournalData.Species predator = attacker instanceof Mob hunter
                ? JournalData.species(registryId(hunter)) : null;
        int threat = predator == null ? 2 : Math.max(2, predator.threat());
        int defenseDuration = Math.min(210, 140 + threat * 6);
        tag.putInt(DEFENSE_TICKS, Math.max(tag.getInt(DEFENSE_TICKS), defenseDuration));
        tag.putDouble(DEFENSE_THREAT_X, attacker.getX());
        tag.putDouble(DEFENSE_THREAT_Y, attacker.getY());
        tag.putDouble(DEFENSE_THREAT_Z, attacker.getZ());
        tag.putDouble(DEFENSE_CHILD_X, juvenile.getX());
        tag.putDouble(DEFENSE_CHILD_Y, juvenile.getY());
        tag.putDouble(DEFENSE_CHILD_Z, juvenile.getZ());
        tag.putInt(DEFENSE_FORMATION_SLOT, Math.max(0, formationSlot));
        tag.putInt(DEFENSE_FORMATION_COUNT, Math.max(1, formationCount));
    }

    private static void setPanic(Mob member, Entity attacker) {
        CompoundTag tag = member.getPersistentData();
        JournalData.Species predator = attacker instanceof Mob hunter
                ? JournalData.species(registryId(hunter)) : null;
        int threat = predator == null ? 2 : Math.max(2, predator.threat());
        int duration = Math.min(200, ALARM_DURATION_TICKS + threat * 10);
        tag.putInt(PANIC_TICKS, Math.max(tag.getInt(PANIC_TICKS), duration));
        tag.putInt(PANIC_STRENGTH, Math.max(tag.getInt(PANIC_STRENGTH), threat));
        tag.putDouble(THREAT_X, attacker.getX());
        tag.putDouble(THREAT_Y, attacker.getY());
        tag.putDouble(THREAT_Z, attacker.getZ());
    }

    /**
     * Raise one alarm for the nearby same-species group. If young are present,
     * up to two adults move to the threat-facing side of the nearest juvenile;
     * the remaining group members flee and later regroup through cohesion AI.
     */
    private static void broadcastHerdAlarm(Mob signal, Mob attacker) {
        AABB area = signal.getBoundingBox().inflate(ALARM_RADIUS, 8.0D, ALARM_RADIUS);
        List<Mob> members = signal.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && candidate.getType() == signal.getType());
        if (members.isEmpty()) return;
        members.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(signal)));

        AgeableMob threatenedJuvenile = null;
        if (PrehistoricSurvival.isHerdFamiliesEnabled()) {
            threatenedJuvenile = members.stream()
                    .filter(AgeableMob.class::isInstance)
                    .map(AgeableMob.class::cast)
                    .filter(candidate -> candidate.isBaby())
                    .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(attacker)))
                    .orElse(null);
        }

        int guardians = 0;
        int totalGuardians = threatenedJuvenile == null ? 1
                : Math.min(MAX_FAMILY_GUARDIANS, (int) members.stream()
                    .filter(AgeableMob.class::isInstance)
                    .map(AgeableMob.class::cast)
                    .filter(candidate -> !candidate.isBaby() && candidate.isAlive()).count());
        int alerted = 0;
        for (Mob member : members) {
            if (alerted >= MAX_ALARMED_MEMBERS) break;
            if (threatenedJuvenile != null && member != threatenedJuvenile
                    && member instanceof AgeableMob adult && !adult.isBaby()
                    && guardians < MAX_FAMILY_GUARDIANS) {
                setDefense(adult, threatenedJuvenile, attacker, guardians, Math.max(1, totalGuardians));
                guardians++;
            } else {
                setPanic(member, attacker);
            }
            alerted++;
        }
    }

    private static boolean hasNearbyPredator(Mob mob, double radius) {
        AABB area = mob.getBoundingBox().inflate(radius);
        return !mob.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && isPredatorSpecies(candidate)
                        && candidate != mob).isEmpty();
    }

    /**
     * Senses a predator before it lands the first hit. Per-entity cooldowns,
     * staggered tick phases and a separate per-level scan budget keep this
     * from turning into one full-radius search per herd animal every tick.
     */
    private static final class HerdThreatAwarenessGoal extends Goal {
        private final Mob mob;
        private Mob detectedThreat;

        private HerdThreatAwarenessGoal(Mob mob) {
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive()
                    || mob.isNoAi() || mob.isPassenger() || mob.getTarget() != null
                    || mob.getPersistentData().getInt(PANIC_TICKS) > 0
                    || mob.getPersistentData().getInt(DEFENSE_TICKS) > 0
                    || mob.tickCount % 60 != Math.floorMod(mob.getId(), 60)) return false;

            CompoundTag data = mob.getPersistentData();
            long now = level.getGameTime();
            if (now < data.getLong(NEXT_THREAT_SCAN) || !consumeThreatScanBudget(level)) return false;
            data.putLong(NEXT_THREAT_SCAN, now + 90L + mob.getRandom().nextInt(71));

            AABB area = mob.getBoundingBox().inflate(THREAT_DETECTION_RADIUS, 9.0D,
                    THREAT_DETECTION_RADIUS);
            double maxDistance = THREAT_DETECTION_RADIUS * (double) THREAT_DETECTION_RADIUS;
            detectedThreat = level.getEntitiesOfClass(Mob.class, area,
                    candidate -> candidate != mob && candidate.isAlive()
                            && isPredatorSpecies(candidate)
                            && candidate.distanceToSqr(mob) <= maxDistance
                            && mob.hasLineOfSight(candidate))
                    .stream()
                    .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(mob)))
                    .orElse(null);
            return detectedThreat != null;
        }

        @Override
        public void start() {
            if (detectedThreat != null) broadcastHerdAlarm(mob, detectedThreat);
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void stop() {
            detectedThreat = null;
        }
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
            int remainingPanic = Math.max(0, tag.getInt(PANIC_TICKS) - 1);
            tag.putInt(PANIC_TICKS, remainingPanic);
            if (remainingPanic == 0) tag.remove(PANIC_STRENGTH);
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
            int threatStrength = Math.max(1, Math.min(10,
                    mob.getPersistentData().getInt(PANIC_STRENGTH)));
            double fleeSpeed = 1.12D + threatStrength * 0.018D;
            mob.getNavigation().moveTo(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D, fleeSpeed);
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
                if (!state.is(Blocks.GRASS) && !state.is(Blocks.FERN)) continue;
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
            // Adults form a short defensive arc between the threat and the young.
            // A single guardian holds the centre; two guardians take separate flanks.
            Vec3 side = new Vec3(-direction.z, 0.0D, direction.x);
            int formationCount = Math.max(1, Math.min(2, tag.getInt(DEFENSE_FORMATION_COUNT)));
            int slot = Math.max(0, Math.min(1, tag.getInt(DEFENSE_FORMATION_SLOT)));
            double lateral = formationCount <= 1 ? 0.0D : (slot == 0 ? -1.55D : 1.55D);
            Vec3 guardPoint = juvenile.add(direction.scale(2.8D)).add(side.scale(lateral));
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
