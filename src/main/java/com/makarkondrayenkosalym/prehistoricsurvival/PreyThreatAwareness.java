package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Gives non-herd prey a chance to notice an approaching predator before the
 * first hit. Herd species keep using HerdEcology's alarm and cohesion goals.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PreyThreatAwareness {
    private static final int SCANS_PER_LEVEL_TICK = 3;
    private static final double DETECTION_RADIUS = 14.0D;
    private static final String RUN_KEY = "prehistoric_survival_prey_flee_until";

    private static final Set<String> VANILLA_PREY = Set.of(
            "minecraft:cow", "minecraft:sheep", "minecraft:pig", "minecraft:chicken",
            "minecraft:rabbit", "minecraft:horse", "minecraft:donkey", "minecraft:mule",
            "minecraft:llama", "minecraft:goat", "minecraft:mooshroom", "minecraft:camel",
            "minecraft:turtle"
    );

    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ServerLevel, TickBudget> SCAN_BUDGETS = new WeakHashMap<>();

    private PreyThreatAwareness() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    private static boolean isEligiblePrey(Mob mob) {
        if (mob.getType().getCategory() != MobCategory.CREATURE) return false;
        if (HerdEcology.isHerdSpecies(mob)) return false;

        String id = registryId(mob);
        if (VANILLA_PREY.contains(id)) return true;

        JournalData.Species species = JournalData.species(id);
        if (species == null || species.threat() > 3) return false;
        String group = species.group().toLowerCase(Locale.ROOT);
        if (group.contains("хищ") || group.contains("опасн")
                || group.contains("агрессив") || group.contains("водн")
                || group.contains("морск") || group.contains("рыб")
                || group.contains("летающ")) return false;
        return group.contains("травояд") || group.contains("животное")
                || group.contains("птица") || group.contains("мелк");
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !mob.isAlive() || mob.isNoAi() || !isEligiblePrey(mob)
                || !GOALS_INSTALLED.add(mob)) return;

        // Herd members are deliberately excluded above; their coordinated
        // alarm and family-defence system remains the sole owner of fleeing.
        mob.goalSelector.addGoal(0, new PredatorAvoidanceGoal(mob));
    }

    private static boolean consumeScan(ServerLevel level) {
        long now = level.getGameTime();
        TickBudget budget = SCAN_BUDGETS.computeIfAbsent(level, ignored -> new TickBudget());
        if (budget.tick != now) {
            budget.tick = now;
            budget.used = 0;
        }
        if (budget.used >= SCANS_PER_LEVEL_TICK) return false;
        budget.used++;
        return true;
    }

    private static final class TickBudget {
        private long tick = Long.MIN_VALUE;
        private int used;
    }

    private static final class PredatorAvoidanceGoal extends Goal {
        private final Mob prey;
        private Mob threat;
        private int nextScanTick;
        private long fleeUntil;

        private PredatorAvoidanceGoal(Mob prey) {
            this.prey = prey;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!prey.isAlive() || prey.isNoAi() || prey.isPassenger()
                    || prey.getTarget() != null || prey.tickCount < nextScanTick
                    || !(prey.level() instanceof ServerLevel level)) return false;

            // Advance the local cooldown even when the shared budget is full;
            // otherwise crowded areas would retry the same denied scan every tick.
            nextScanTick = prey.tickCount + 42 + prey.getRandom().nextInt(40);
            if (!consumeScan(level)) return false;
            threat = findNearbyPredator();
            return threat != null;
        }

        private Mob findNearbyPredator() {
            AABB area = prey.getBoundingBox().inflate(DETECTION_RADIUS, 8.0D, DETECTION_RADIUS);
            return prey.level().getEntitiesOfClass(Mob.class, area,
                    candidate -> candidate != prey && candidate.isAlive()
                            && !candidate.isNoAi()
                            && candidate.distanceToSqr(prey) <= DETECTION_RADIUS * DETECTION_RADIUS
                            && prey.hasLineOfSight(candidate)
                            && PredatorHuntingAI.isPredator(candidate))
                    .stream()
                    .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(prey)))
                    .orElse(null);
        }

        @Override
        public void start() {
            fleeUntil = prey.level().getGameTime() + 60L;
            moveAway();
        }

        @Override
        public boolean canContinueToUse() {
            return prey.isAlive() && prey.level().getGameTime() < fleeUntil;
        }

        @Override
        public void tick() {
            if (prey.tickCount % 10 != 0 || threat == null || !threat.isAlive()) return;
            if (prey.distanceToSqr(threat) <= 18.0D * 18.0D
                    && prey.hasLineOfSight(threat)) {
                fleeUntil = prey.level().getGameTime() + 40L;
                moveAway();
            }
        }

        private void moveAway() {
            if (threat == null || !threat.isAlive()) return;
            double dx = prey.getX() - threat.getX();
            double dz = prey.getZ() - threat.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.001D) {
                double angle = prey.getRandom().nextDouble() * Math.PI * 2.0D;
                dx = Math.cos(angle);
                dz = Math.sin(angle);
            } else {
                dx /= length;
                dz /= length;
            }

            // A small random turn prevents several animals from choosing the
            // exact same escape line and lets vanilla pathfinding pick safe ground.
            double turn = (prey.getRandom().nextDouble() - 0.5D) * 0.50D;
            double cos = Math.cos(turn);
            double sin = Math.sin(turn);
            double awayX = dx * cos - dz * sin;
            double awayZ = dx * sin + dz * cos;
            double distance = 9.0D + prey.getRandom().nextDouble() * 4.0D;
            prey.getNavigation().moveTo(
                    prey.getX() + awayX * distance,
                    prey.getY(),
                    prey.getZ() + awayZ * distance,
                    1.22D
            );
        }
    }
}
