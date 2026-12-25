package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Adds prey selection and limited pack coordination to catalogued predators.
 * Native movement, attack goals, damage and animations remain owned by the
 * creature mods. Searches are local, loaded-only and performed infrequently.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PredatorHuntingAI {
    private static final String SHARED_TARGET = "prehistoric_survival_shared_prey_target";
    private static final String HUNT_REST_UNTIL = "prehistoric_survival_hunt_rest_until";
    private static final String HUNT_RETRY_AFTER = "prehistoric_survival_hunt_retry_after";
    private static final String HUNT_AVOID_PREY_UUID = "prehistoric_survival_hunt_avoid_prey_uuid";
    private static final String HUNT_AVOID_PREY_UNTIL = "prehistoric_survival_hunt_avoid_prey_until";
    private static final String PACK_HUNT_ROLE = "prehistoric_survival_pack_hunt_role";
    private static final String PACK_HUNT_TARGET_UUID = "prehistoric_survival_pack_hunt_target";
    private static final String PACK_HUNT_LEADER_UUID = "prehistoric_survival_pack_hunt_leader";
    private static final String PACK_HUNT_UNTIL = "prehistoric_survival_pack_hunt_until";
    private static final int MAX_PACK_FLANKERS = 2;
    private static final int MAX_PACK_SUPPORTERS = 4;
    private static final int PACK_HUNT_LEASE_TICKS = 600;
    private static final int PACK_FLANK_REPATH_TICKS = 10;
    private static final int UNSEEN_MEMORY_TICKS = 100;
    private static final int SUITABILITY_RECHECK_TICKS = 20;
    private static final int NO_PROGRESS_LIMIT_TICKS = 140;
    private static final int MAX_PURSUIT_TICKS = 1800;
    private static final int FAILED_HUNT_AVOID_TICKS = 300;
    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final Set<String> VANILLA_PREY = Set.of(
            "minecraft:cow", "minecraft:sheep", "minecraft:pig", "minecraft:chicken",
            "minecraft:rabbit", "minecraft:horse", "minecraft:donkey", "minecraft:mule",
            "minecraft:llama", "minecraft:goat", "minecraft:mooshroom", "minecraft:camel",
            "minecraft:turtle", "minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish",
            "minecraft:pufferfish", "minecraft:squid", "minecraft:glow_squid"
    );

    private static final Set<String> MARINE_HUNTERS = Set.of(
            "unearthed_journey:megalodon", "unearthed_journey:livyatan",
            "prehistoricfauna:dunkleosteus", "shineals_prehistoric_expansion:dunkleosteus",
            "unusualprehistory:dunk", "unusualprehistory:hyneria",
            "unusualprehistory:palaeophis", "unusualprehistory:ophiodon_ozymandias"
    );

    private PredatorHuntingAI() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    private static String speciesPath(Mob mob) {
        String id = registryId(mob);
        int separator = id.indexOf(':');
        return (separator >= 0 ? id.substring(separator + 1) : id)
                .toLowerCase(Locale.ROOT);
    }

    private static boolean pathContains(Mob mob, String... fragments) {
        String path = speciesPath(mob);
        for (String fragment : fragments) {
            if (path.contains(fragment)) return true;
        }
        return false;
    }

    private static int predatorThreat(Mob mob) {
        JournalData.Species entry = species(mob);
        if (entry != null && entry.threat() > 0) return entry.threat();
        if (pathContains(mob, "tyrannosaur", "rex", "allosaurus", "carnotaurus",
                "spinosaurus", "megalodon", "livyatan", "purussaurus", "ammit",
                "giganotosaurus", "mapusaurus", "carcharodontosaurus")) return 9;
        if (pathContains(mob, "ceratosaurus", "torvosaurus", "sinraptor",
                "yangchuanosaurus", "majunga", "ulughbegsaurus", "kaprosuchus",
                "barinasuchus", "saurosuchus", "postosuchus", "megalania",
                "smilodon", "harpy", "serpopard", "dilophosaurus")) return 8;
        if (pathContains(mob, "velociraptor", "veloci", "utahraptor", "austroraptor",
                "dakotaraptor", "phorusrhac", "pteranodon", "dunk", "hyneria")) return 7;
        return 5;
    }

    private static JournalData.Species species(Mob mob) {
        return JournalData.species(registryId(mob));
    }

    private static String group(JournalData.Species species) {
        return species == null ? "" : species.group().toLowerCase(Locale.ROOT);
    }

    static boolean isPredator(Mob mob) {
        JournalData.Species entry = species(mob);
        if (entry != null) {
            String group = group(entry);
            if (group.contains("хищ") || group.contains("опасн")
                    || group.contains("агрессив") || group.contains("predator")
                    || group.contains("carnivore") || group.contains("dangerous")
                    || group.contains("aggressive")) return true;
        }
        return pathContains(mob, "tyrannosaur", "rex", "allosaurus", "carnotaurus",
                "ceratosaurus", "torvosaurus", "spinosaurus", "megalania", "smilodon",
                "serpopard", "ammit", "harpy", "palaeosaniwa", "saurosuchus",
                "postosuchus", "poposaurus", "herrerasaurus", "pteranodon",
                "hwachavenator", "majunga", "yangchuanosaurus", "mapusaurus",
                "giganotosaurus", "carcharodontosaurus", "megaraptor",
                "ulughbegsaurus", "dilophosaurus", "barinasuchus", "kaprosuchus",
                "purussaurus", "megalodon", "livyatan", "dunkleosteus");
    }

    private static boolean isPackHunter(Mob mob) {
        JournalData.Species entry = species(mob);
        if (entry != null && (group(entry).contains("стай")
                || group(entry).contains("pack"))) return true;
        return pathContains(mob, "velociraptor", "veloci", "utahraptor", "austroraptor",
                "dakotaraptor", "phorusrhac", "coelophysis", "megapnosaurus",
                "sinraptor", "byronosaurus", "changyuraptor", "zhenyuanlong", "dilong");
    }

    private static boolean isAquaticHunter(Mob mob) {
        JournalData.Species entry = species(mob);
        String speciesGroup = group(entry);
        if (speciesGroup.contains("водн") || speciesGroup.contains("морск")
                || speciesGroup.contains("полувод") || speciesGroup.contains("болот")
                || speciesGroup.contains("aquatic") || speciesGroup.contains("marine")
                || speciesGroup.contains("semi-aquatic") || speciesGroup.contains("swamp")) return true;
        return pathContains(mob, "megalodon", "livyatan", "dunk", "hyneria",
                "palaeophis", "ophiodon", "purussaurus", "alligator", "caiman",
                "spinosaurus", "barinasuchus", "kaprosuchus");
    }

    private static boolean isMarineHunter(Mob mob) {
        return MARINE_HUNTERS.contains(registryId(mob))
                || pathContains(mob, "megalodon", "livyatan", "dunkleosteus", "jaekelopterus");
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !mob.isAlive() || !isPredator(mob) || !GOALS_INSTALLED.add(mob)) return;

        // Player-acquisition goals already have a higher priority in WildlifeTracking.
        // This goal fills the missing prey-selection layer without replacing native AI.
        mob.targetSelector.addGoal(4, new PreyTargetGoal(mob));
        // Land pack hunters receive a short-lived flank approach goal. It yields
        // movement as soon as the hunter is close enough for its native attack AI.
        if (isPackHunter(mob) && !isAquaticHunter(mob) && !isMarineHunter(mob)) {
            mob.goalSelector.addGoal(1, new PackFlankGoal(mob));
        }
    }

    @SubscribeEvent
    public static void onPredatorAttackPlayer(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()
                || !player.isAlive() || player.isCreative() || player.isSpectator()
                || !(event.getSource().getEntity() instanceof Mob hunter)
                || !hunter.isAlive() || !isPredator(hunter)) return;

        int threat = predatorThreat(hunter);
        float multiplier = threat >= 9 ? 1.85F : threat >= 7 ? 1.65F : 1.35F;
        event.setAmount(event.getAmount() * multiplier);
    }

    @SubscribeEvent
    public static void onPredatorKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Mob hunter)
                || hunter.level().isClientSide() || !isPredator(hunter)) return;

        JournalData.Species record = species(hunter);
        int threat = record == null ? 3 : record.threat();
        long restTicks = isMarineHunter(hunter) || threat >= 9 ? 1600L
                : threat >= 7 ? 1000L : 600L;
        hunter.getPersistentData().putLong(HUNT_REST_UNTIL,
                hunter.level().getGameTime() + restTicks);
    }

    @SubscribeEvent
    public static void onTargetChange(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob hunter) || hunter.level().isClientSide()
                || !isPredator(hunter)) return;

        // A successful kill pauses the whole target selector, including native
        // source-mod goals, not only this add-on's extra prey-scanning goal.
        if (hunter.getPersistentData().getLong(HUNT_REST_UNTIL) > hunter.level().getGameTime()
                && !(event.getNewTarget() instanceof Player)) {
            // Rest suppresses proactive hunting of wildlife, but never suppresses
            // self-defence against a player who has just attacked the sleeping predator.
            // Clearing a player attacker here can leave Prehistoric Fauna's native
            // HurtByTargetGoal with a null target during its start() method.
            event.setNewTarget(null);
            return;
        }

        // Predators must not hunt other catalogued predators, including through
        // the creature mods' native target goals.
        if (event.getNewTarget() instanceof Mob prey && isPredator(prey)) {
            event.setNewTarget(null);
            return;
        }
        if (!(event.getNewTarget() instanceof Mob prey) || !isPackHunter(hunter)) return;

        if (hunter.getPersistentData().getBoolean(SHARED_TARGET)) {
            hunter.getPersistentData().remove(SHARED_TARGET);
            return;
        }
        // Only the original hunter leads a pack assignment. A flanker must not
        // recursively recruit another group while it is still assigned to the same prey.
        // If its target changed or the assignment expired, clear the stale role first.
        if (hunter.getPersistentData().getInt(PACK_HUNT_ROLE) > 0) {
            var assignment = hunter.getPersistentData();
            boolean sameAssignedPrey = prey.getUUID().toString()
                    .equals(assignment.getString(PACK_HUNT_TARGET_UUID));
            if (sameAssignedPrey && assignment.getLong(PACK_HUNT_UNTIL)
                    > hunter.level().getGameTime()) return;
            clearPackRole(hunter);
        }
        if (!isSuitablePrey(hunter, prey, false)) return;

        String hunterId = registryId(hunter);
        AABB area = hunter.getBoundingBox().inflate(34.0D, 12.0D, 34.0D);
        List<Mob> pack = hunter.level().getEntitiesOfClass(Mob.class, area,
                member -> member != hunter && member.isAlive() && !member.isNoAi() && !member.isPassenger()
                        && (!(member instanceof AgeableMob ageable) || !ageable.isBaby())
                        && hunterId.equals(registryId(member))
                        && (member.getTarget() == null || !member.getTarget().isAlive())
                        && member.distanceToSqr(prey) <= 40.0D * 40.0D);
        pack.sort(Comparator.comparingDouble(member -> member.distanceToSqr(prey)));

        int alerted = 0;
        for (Mob member : pack) {
            if (alerted >= MAX_PACK_SUPPORTERS) break;
            var data = member.getPersistentData();
            // The first two supporters take opposite flanks; any remaining
            // supporters join the same target using their native direct approach.
            data.putInt(PACK_HUNT_ROLE, alerted + 1);
            data.putString(PACK_HUNT_TARGET_UUID, prey.getUUID().toString());
            data.putString(PACK_HUNT_LEADER_UUID, hunter.getUUID().toString());
            data.putLong(PACK_HUNT_UNTIL,
                    hunter.level().getGameTime() + PACK_HUNT_LEASE_TICKS);
            data.putBoolean(SHARED_TARGET, true);
            member.setTarget(prey);
            alerted++;
        }
    }

    private static boolean isSuitablePrey(Mob hunter, Mob prey, boolean checkSight) {
        int packCount = isPackHunter(hunter) ? nearbyPackCount(hunter) : 1;
        return isSuitablePrey(hunter, prey, checkSight, packCount);
    }

    private static boolean isSuitablePrey(Mob hunter, Mob prey, boolean checkSight, int packCount) {
        return isSuitablePrey(hunter, prey, checkSight, packCount, true);
    }

    private static boolean isSuitablePrey(Mob hunter, Mob prey, boolean checkSight,
                                            int packCount, boolean enforceDetectionRange) {
        if (prey == hunter || !prey.isAlive() || prey.isNoAi()
                || prey.level() != hunter.level() || prey.isPassenger()
                || prey.getType().getCategory() == MobCategory.MONSTER
                || isPredator(prey)) return false;

        JournalData.Species hunterSpecies = species(hunter);
        JournalData.Species preySpecies = species(prey);
        String preyId = registryId(prey);

        if (preySpecies == null && !VANILLA_PREY.contains(preyId)) return false;
        if (preySpecies != null) {
            String preyGroup = group(preySpecies);
            if (preyGroup.contains("хищ") || preyGroup.contains("опасн")
                    || preyGroup.contains("агрессив") || preyGroup.contains("predator")
                    || preyGroup.contains("carnivore") || preyGroup.contains("dangerous")
                    || preyGroup.contains("aggressive")) return false;
        }

        boolean aquaticHunter = isAquaticHunter(hunter);
        if (isMarineHunter(hunter) && !isAquaticPrey(prey, preySpecies)) return false;
        if (prey.isInWaterOrBubble() && !aquaticHunter) return false;

        double hunterThreat = predatorThreat(hunter);
        double preyThreat = preySpecies == null ? 1.0D : preySpecies.threat();
        boolean supported = packCount >= 2;

        // Apex predators can challenge large herbivores, while a pack can
        // overwhelm prey that a lone mid-sized hunter would avoid.
        double allowedThreat = Math.max(1.0D, hunterThreat - (supported ? 0.75D : 1.5D));
        if (hunterThreat >= 9.0D) allowedThreat = Math.max(allowedThreat, 8.0D);
        if (preyThreat > allowedThreat) return false;

        double sizeMultiplier = supported ? 2.75D : 2.1D;
        if (hunterThreat >= 9.0D) sizeMultiplier += 0.8D;
        double maxPreyWidth = Math.max(1.0D, hunter.getBbWidth() * sizeMultiplier + 0.55D);
        if (prey.getBbWidth() > maxPreyWidth) return false;

        // A wide animal is not always a heavy animal. Compare the same physical
        // size tiers used by carcasses and meat yields so solo hunters avoid
        // oversized targets while a nearby pack can tackle one tier above them.
        int hunterSizeTier = WildlifeBodyProfile.sizeTier(hunter);
        int preySizeTier = WildlifeBodyProfile.sizeTier(prey);
        int sizeAdvantage = hunterThreat >= 9.0D ? 2 : supported ? 1 : 0;
        int maximumPreyTier = Math.min(5, hunterSizeTier + sizeAdvantage);
        if (preySizeTier > maximumPreyTier) return false;

        double followRange = hunter.getAttributeValue(Attributes.FOLLOW_RANGE);
        double detectionRange = Math.max(18.0D, Math.min(58.0D, followRange * 0.90D));
        if (enforceDetectionRange && hunter.distanceToSqr(prey) > detectionRange * detectionRange) return false;
        return !checkSight || hunter.hasLineOfSight(prey) || hunter.distanceToSqr(prey) <= 12.0D * 12.0D;
    }

    private static int nearbyPackCount(Mob hunter) {
        if (!(hunter.level() instanceof net.minecraft.server.level.ServerLevel level)) return 1;
        String id = registryId(hunter);
        AABB area = hunter.getBoundingBox().inflate(22.0D, 8.0D, 22.0D);
        return level.getEntitiesOfClass(Mob.class, area,
                member -> member.isAlive() && !member.isNoAi() && !member.isPassenger()
                        && (!(member instanceof AgeableMob ageable) || !ageable.isBaby())
                        && id.equals(registryId(member))).size();
    }

    private static int activePackHuntCount(Mob hunter, Mob prey) {
        AABB area = hunter.getBoundingBox().inflate(42.0D, 14.0D, 42.0D);
        String id = registryId(hunter);
        return hunter.level().getEntitiesOfClass(Mob.class, area,
                member -> member.isAlive() && !member.isNoAi() && !member.isPassenger()
                        && (!(member instanceof AgeableMob ageable) || !ageable.isBaby())
                        && id.equals(registryId(member))
                        && (member == hunter || member.getTarget() == prey)).size();
    }

    private static boolean isAquaticPrey(Mob prey, JournalData.Species species) {
        if (prey.isInWaterOrBubble()) return true;
        if (species == null) return false;
        String group = group(species);
        return group.contains("рыб") || group.contains("морск")
                || group.contains("водн") || group.contains("fish")
                || group.contains("marine") || group.contains("aquatic");
    }

    private static double preyScore(Mob hunter, Mob prey, double range) {
        JournalData.Species preySpecies = species(prey);
        double threat = preySpecies == null ? 1.0D : preySpecies.threat();
        double distance = hunter.distanceToSqr(prey);
        double score = distance / (range * range) * 100.0D + threat * 8.0D;
        score += Math.max(0.0D, prey.getBbWidth() - hunter.getBbWidth()) * 5.0D;
        int sizeDifference = WildlifeBodyProfile.sizeTier(prey)
                - WildlifeBodyProfile.sizeTier(hunter);
        if (sizeDifference > 0) score += sizeDifference * 7.0D;
        else score -= Math.min(2, -sizeDifference) * 2.0D;

        float healthRatio = prey.getHealth() / Math.max(1.0F, prey.getMaxHealth());
        if (healthRatio < 0.70F) score -= 14.0D;
        if (healthRatio < 0.35F) score -= 8.0D;
        if (prey instanceof AgeableMob ageable && ageable.isBaby()) score -= 7.0D;

        // A lone hunter avoids a dense defensive herd; a coordinated pack is
        // more willing to challenge a guarded target. No prey is spawned or moved.
        if (HerdEcology.isHerdSpecies(prey)) {
            List<Mob> companions = nearbySameSpecies(prey);
            int companionCount = companions.size();
            double groupPenalty = isPackHunter(hunter) ? 4.5D : 9.0D;
            score += Math.min(5, companionCount) * groupPenalty;
            if (companionCount >= 4 && predatorThreat(hunter) < 8) score += 10.0D;

            // Young animals travelling close to adults are not easy isolated prey.
            // A lone hunter strongly avoids the guarded centre of a family group;
            // a real pack can still challenge it, but the pack must accept the extra risk.
            if (prey instanceof AgeableMob ageable && ageable.isBaby()) {
                long nearbyAdults = companions.stream()
                        .filter(AgeableMob.class::isInstance)
                        .map(AgeableMob.class::cast)
                        .filter(adult -> adult.isAlive() && !adult.isBaby())
                        .count();
                if (nearbyAdults > 0) {
                    score += isPackHunter(hunter) ? 8.0D : 19.0D;
                    if (nearbyAdults >= 2) score += isPackHunter(hunter) ? 4.0D : 9.0D;
                }
            }

        }

        // Bleeding leaves stronger spoor regardless of whether the species is
        // classified as a herd animal. The existing injury timer is read-only here.
        if (prey.getPersistentData().getLong("prehistoric_survival_bleeding_until")
                > prey.level().getGameTime()) {
            score -= 7.0D;
        }

        // Prefer an unaware animal as an ambush opening. This only changes target
        // selection: native navigation, speed, attack timing and animations remain
        // entirely owned by the creature mod.
        boolean preyAware = prey.hasLineOfSight(hunter);
        boolean hunterSeesPrey = hunter.hasLineOfSight(prey);
        if (!preyAware) {
            score -= hunterSeesPrey ? 9.0D : 5.0D;
            if (hunterSeesPrey && distance <= 16.0D * 16.0D) score -= 2.0D;
        } else {
            score += 1.5D;
        }
        return score;
    }

    private static List<Mob> nearbySameSpecies(Mob prey) {
        AABB area = prey.getBoundingBox().inflate(10.0D, 5.0D, 10.0D);
        return prey.level().getEntitiesOfClass(Mob.class, area,
                candidate -> candidate != prey && candidate.isAlive() && !candidate.isNoAi()
                        && candidate.getType() == prey.getType());
    }

    /**
     * A non-leading pack member approaches a side angle around the shared prey.
     * The goal only owns MOVE/LOOK while closing the flank; once the prey is in
     * striking distance, it yields immediately to the creature mod's attack AI.
     */
    private static final class PackFlankGoal extends Goal {
        private final Mob hunter;
        private Mob prey;
        private Mob leader;
        private int role;
        private int nextAttemptTick;
        private int nextPathTick;
        private int failedRoutes;
        private boolean reachedEngagementRange;
        private boolean routeFailed;

        private PackFlankGoal(Mob hunter) {
            this.hunter = hunter;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean assignmentMatches(Mob target) {
            var data = hunter.getPersistentData();
            long until = data.getLong(PACK_HUNT_UNTIL);
            int assignedRole = data.getInt(PACK_HUNT_ROLE);
            boolean sameTarget = target.getUUID().toString()
                    .equals(data.getString(PACK_HUNT_TARGET_UUID));
            if (until <= hunter.level().getGameTime() || !sameTarget
                    || assignedRole < 1 || assignedRole > MAX_PACK_FLANKERS) {
                clearPackRole(hunter);
                return false;
            }
            return true;
        }

        private Mob findLeader(Mob target) {
            String leaderId = hunter.getPersistentData().getString(PACK_HUNT_LEADER_UUID);
            if (leaderId.isEmpty()) return null;
            AABB area = target.getBoundingBox().inflate(48.0D, 14.0D, 48.0D);
            return hunter.level().getEntitiesOfClass(Mob.class, area,
                    candidate -> candidate != hunter && candidate.isAlive() && !candidate.isNoAi()
                            && candidate.getType() == hunter.getType()
                            && candidate.getUUID().toString().equals(leaderId)
                            && candidate.getTarget() == target)
                    .stream().findFirst().orElse(null);
        }

        private double attackRange(Mob target) {
            return Math.max(2.4D,
                    (hunter.getBbWidth() + target.getBbWidth()) * 0.55D + 0.75D);
        }

        @Override
        public boolean canUse() {
            if (hunter.tickCount < nextAttemptTick) return false;
            nextAttemptTick = hunter.tickCount + PACK_FLANK_REPATH_TICKS;
            if (hunter.getPersistentData().getInt(PACK_HUNT_ROLE) > 0) {
                if (!(hunter.getTarget() instanceof Mob assigned)
                        || !assigned.getUUID().toString().equals(
                                hunter.getPersistentData().getString(PACK_HUNT_TARGET_UUID))
                        || hunter.getPersistentData().getLong(PACK_HUNT_UNTIL)
                                <= hunter.level().getGameTime()) {
                    clearPackRole(hunter);
                }
            }
            if (!hunter.isAlive() || hunter.isNoAi() || hunter.isPassenger()
                    || hunter.isInWaterOrBubble() || hunter.getTarget() instanceof Player
                    || !(hunter.getTarget() instanceof Mob target)
                    || !target.isAlive() || target.isInWaterOrBubble()
                    || !assignmentMatches(target)) return false;

            prey = target;
            role = hunter.getPersistentData().getInt(PACK_HUNT_ROLE);
            // Validate the leader even when the follower is already close enough
            // to attack; otherwise it could keep fighting after the leader retreats.
            leader = findLeader(prey);
            if (leader == null) {
                hunter.setTarget(null);
                clearPackRole(hunter);
                prey = null;
                return false;
            }
            double reach = attackRange(prey);
            return hunter.distanceToSqr(prey) > reach * reach;
        }

        @Override
        public void start() {
            nextPathTick = 0;
            failedRoutes = 0;
            routeFailed = false;
            reachedEngagementRange = false;
        }

        @Override
        public boolean canContinueToUse() {
            if (prey == null || !prey.isAlive() || prey.level() != hunter.level()
                    || hunter.getTarget() != prey || leader == null
                    || !leader.isAlive() || leader.getTarget() != prey
                    || hunter.isInWaterOrBubble() || prey.isInWaterOrBubble()
                    || routeFailed || !assignmentMatches(prey)) return false;

            if (hunter.distanceToSqr(prey) <= attackRange(prey) * attackRange(prey)) {
                reachedEngagementRange = true;
                return false;
            }
            return true;
        }

        private boolean isSafeFlankBlock(BlockPos pos) {
            if (!hunter.level().hasChunkAt(pos)) return false;
            var feet = hunter.level().getBlockState(pos);
            var head = hunter.level().getBlockState(pos.above());
            var floor = hunter.level().getBlockState(pos.below());
            return feet.getCollisionShape(hunter.level(), pos).isEmpty()
                    && head.getCollisionShape(hunter.level(), pos.above()).isEmpty()
                    && !floor.getCollisionShape(hunter.level(), pos.below()).isEmpty();
        }

        @Override
        public void tick() {
            if (hunter.tickCount < nextPathTick || prey == null || leader == null) return;
            nextPathTick = hunter.tickCount + PACK_FLANK_REPATH_TICKS;
            hunter.getLookControl().setLookAt(prey, 30.0F, 30.0F);

            double dx = prey.getX() - leader.getX();
            double dz = prey.getZ() - leader.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.001D) return;

            double baseAngle = Math.atan2(dz, dx);
            double side = role == 1 ? 1.0D : -1.0D;
            double radius = Math.max(2.0D, attackRange(prey) - 0.35D);
            boolean moved = false;

            // Try the exact flank first, then two modest angle offsets if terrain
            // blocks the direct approach. Every candidate must be in a loaded chunk.
            for (int attempt = 0; attempt < 3; attempt++) {
                double offset = (attempt - 1) * 0.42D;
                double angle = baseAngle + side * (Math.PI / 2.0D + offset);
                double x = prey.getX() + Math.cos(angle) * radius;
                double z = prey.getZ() + Math.sin(angle) * radius;
                BlockPos destination = BlockPos.containing(x, prey.getY(), z);
                if (!isSafeFlankBlock(destination)) continue;

                moved = hunter.getNavigation().moveTo(
                        destination.getX() + 0.5D, destination.getY(),
                        destination.getZ() + 0.5D, 1.05D);
                if (moved) break;
            }

            if (moved) {
                failedRoutes = 0;
            } else if (++failedRoutes >= 3) {
                routeFailed = true;
            }
        }

        @Override
        public void stop() {
            hunter.getNavigation().stop();
            boolean leaderStillHunting = leader != null && leader.isAlive()
                    && prey != null && prey.isAlive() && leader.getTarget() == prey;
            if (prey != null && hunter.getTarget() == prey && !leaderStillHunting) {
                // A flanker must not keep chasing after its pack leader abandons
                // the hunt. Its own prey-scanning goal can later choose another target.
                hunter.setTarget(null);
            }

            // Preserve a valid role when the flanker has reached attack range so
            // it can resume its side approach if the prey escapes again.
            if (routeFailed || !leaderStillHunting) {
                clearPackRole(hunter);
            }
            prey = null;
            leader = null;
        }
    }

    private static void clearPackRole(Mob mob) {
        var data = mob.getPersistentData();
        data.remove(PACK_HUNT_ROLE);
        data.remove(PACK_HUNT_TARGET_UUID);
        data.remove(PACK_HUNT_LEADER_UUID);
        data.remove(PACK_HUNT_UNTIL);
    }

    private static final class PreyTargetGoal extends Goal {
        private final Mob hunter;
        private Mob selectedPrey;
        private int nextScanTick;
        private int unseenTicks;
        private int noProgressTicks;
        private int pursuitTicks;
        private int lastSuitabilityCheckTick;
        private double lastDistanceSqr;
        private boolean abandoned;
        private final double memoryRange;

        private PreyTargetGoal(Mob hunter) {
            this.hunter = hunter;
            setFlags(EnumSet.of(Flag.TARGET));
            double followRange = hunter.getAttributeValue(Attributes.FOLLOW_RANGE);
            memoryRange = Math.min(84.0D, Math.max(32.0D, followRange * 1.35D));
        }

        @Override
        public boolean canUse() {
            if (!hunter.isAlive() || hunter.isNoAi()) return false;
            long gameTime = hunter.level().getGameTime();
            if (hunter.getPersistentData().getLong(HUNT_REST_UNTIL) > gameTime
                    || hunter.getPersistentData().getLong(HUNT_RETRY_AFTER) > gameTime) {
                return false;
            }

            Mob existing = hunter.getTarget() instanceof Mob current ? current : null;
            if (hunter.getTarget() instanceof Player) return false;
            if (existing != null && existing.isAlive()) return false;
            if (existing != null) hunter.setTarget(null);
            if (hunter.tickCount < nextScanTick) return false;

            nextScanTick = hunter.tickCount + 25 + hunter.getRandom().nextInt(20);
            selectedPrey = findPrey();
            return selectedPrey != null;
        }

        private boolean isTemporarilyAvoided(Mob candidate) {
            var data = hunter.getPersistentData();
            long until = data.getLong(HUNT_AVOID_PREY_UNTIL);
            if (until <= hunter.level().getGameTime()) {
                data.remove(HUNT_AVOID_PREY_UUID);
                data.remove(HUNT_AVOID_PREY_UNTIL);
                return false;
            }
            return candidate.getUUID().toString().equals(data.getString(HUNT_AVOID_PREY_UUID));
        }

        private Mob findPrey() {
            double followRange = hunter.getAttributeValue(Attributes.FOLLOW_RANGE);
            double range = Math.max(18.0D, Math.min(58.0D, followRange * 0.90D));
            AABB area = hunter.getBoundingBox().inflate(range, Math.min(14.0D, range * 0.45D), range);
            int packCount = isPackHunter(hunter) ? nearbyPackCount(hunter) : 1;
            List<Mob> candidates = hunter.level().getEntitiesOfClass(Mob.class, area,
                    candidate -> !isTemporarilyAvoided(candidate)
                            && isSuitablePrey(hunter, candidate, true, packCount));
            return candidates.stream()
                    .min(Comparator.comparingDouble(candidate -> preyScore(hunter, candidate, range)))
                    .orElse(null);
        }

        @Override
        public void start() {
            unseenTicks = 0;
            noProgressTicks = 0;
            pursuitTicks = 0;
            abandoned = false;
            lastSuitabilityCheckTick = hunter.tickCount;
            lastDistanceSqr = selectedPrey == null ? Double.MAX_VALUE
                    : hunter.distanceToSqr(selectedPrey);
            if (selectedPrey != null) hunter.setTarget(selectedPrey);
        }

        @Override
        public boolean canContinueToUse() {
            if (selectedPrey == null || !selectedPrey.isAlive()
                    || selectedPrey.level() != hunter.level()
                    || hunter.getTarget() != selectedPrey) return false;

            long gameTime = hunter.level().getGameTime();
            if (hunter.getPersistentData().getLong(HUNT_REST_UNTIL) > gameTime) return false;

            double distance = hunter.distanceToSqr(selectedPrey);
            if (distance > memoryRange * memoryRange) {
                abandoned = true;
                return false;
            }

            pursuitTicks++;
            if (pursuitTicks >= MAX_PURSUIT_TICKS) {
                abandoned = true;
                return false;
            }

            // Re-evaluate the size / threat match periodically. A solo hunter may
            // have selected a large target while supported by its pack; if the
            // companions disperse, it can decide that the same target is no longer
            // worth the risk rather than pursuing indefinitely.
            if (hunter.tickCount - lastSuitabilityCheckTick >= SUITABILITY_RECHECK_TICKS) {
                lastSuitabilityCheckTick = hunter.tickCount;
                int packCount = isPackHunter(hunter) ? activePackHuntCount(hunter, selectedPrey) : 1;
                if (!isSuitablePrey(hunter, selectedPrey, false, packCount, false)) {
                    abandoned = true;
                    return false;
                }
            }

            if (hunter.hasLineOfSight(selectedPrey)) {
                unseenTicks = 0;
            } else {
                unseenTicks++;
                if (unseenTicks > UNSEEN_MEMORY_TICKS) {
                    abandoned = true;
                    return false;
                }
            }

            // If a target remains far away and the hunter makes no measurable
            // progress for several seconds, release it. Close-range combat is
            // exempt so a stationary attack animation is not mistaken for a stuck path.
            if (distance <= 8.0D * 8.0D || distance + 1.0D < lastDistanceSqr) {
                noProgressTicks = 0;
            } else {
                noProgressTicks++;
            }
            lastDistanceSqr = distance;
            if (noProgressTicks >= NO_PROGRESS_LIMIT_TICKS) {
                abandoned = true;
                return false;
            }
            return true;
        }

        @Override
        public void stop() {
            if (hunter.getTarget() == selectedPrey) hunter.setTarget(null);

            // A failed pursuit gets a brief recovery window and avoids the exact
            // same animal for a short time. A kill uses the separate, longer rest
            // timer above; ordinary target changes and self-defence are untouched.
            long gameTime = hunter.level().getGameTime();
            if (abandoned && selectedPrey != null && selectedPrey.isAlive()
                    && hunter.isAlive()
                    && hunter.getPersistentData().getLong(HUNT_REST_UNTIL) <= gameTime) {
                var data = hunter.getPersistentData();
                data.putLong(HUNT_RETRY_AFTER,
                        gameTime + 100L + hunter.getRandom().nextInt(80));
                data.putString(HUNT_AVOID_PREY_UUID, selectedPrey.getUUID().toString());
                data.putLong(HUNT_AVOID_PREY_UNTIL, gameTime + FAILED_HUNT_AVOID_TICKS);
            }

            selectedPrey = null;
            unseenTicks = 0;
            noProgressTicks = 0;
            pursuitTicks = 0;
            abandoned = false;
            nextScanTick = hunter.tickCount + 20;
        }
    }
}
