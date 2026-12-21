package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FoodWebEcology {
    private static final String DATA_ID = "prehistoric_survival_carcass_resources";
    private static final String NEXT_CARCASS_SCAN = "prehistoric_survival_next_carcass_scan";
    private static final String NEXT_CARCASS_FEED = "prehistoric_survival_next_carcass_feed";

    private static final int MAX_CARCASSES_PER_DIMENSION = 128;
    private static final long DECAY_INTERVAL_TICKS = 1_200L;
    private static final long MAX_CARCASS_AGE_TICKS = 12_000L;
    private static final long FEED_COOLDOWN_TICKS = 1_200L;
    private static final double MAX_SCAVENGE_RANGE = 34.0D;

    private static final Set<String> OPPORTUNISTIC_SCAVENGERS = Set.of(
            "alexsmobs:vulture",
            "alexsmobs:tasmanian_devil",
            "alexsmobs:grizzly_bear"
    );
    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private FoodWebEcology() {
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }

    private static boolean canScavenge(Mob mob) {
        String id = registryId(mob);
        if (OPPORTUNISTIC_SCAVENGERS.contains(id)) return true;
        JournalData.Species species = JournalData.species(id);
        return species != null
                && species.group().toLowerCase(java.util.Locale.ROOT).contains("хищ");
    }

    private static CarcassData data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                CarcassData::load, CarcassData::new, DATA_ID);
    }

    @SubscribeEvent
    public static void onWildlifeDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob mob)
                || !(mob.level() instanceof ServerLevel level)) return;

        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null) return;

        BlockPos position = mob.blockPosition().immutable();
        if (!level.hasChunkAt(position)) return;

        int biomass = Math.max(1, Math.min(10,
                (int) Math.ceil(mob.getBbWidth() * Math.max(4.0F, mob.getMaxHealth()) / 30.0D)));
        Carcass carcass = new Carcass(mob.getUUID(), species.id(), position,
                level.getGameTime(), biomass, mob.isInWaterOrBubble());
        data(level).add(carcass);
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !mob.isAlive() || !canScavenge(mob) || !GOALS_INSTALLED.add(mob)) return;
        mob.goalSelector.addGoal(5, new CarcassFeedingGoal(mob));
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 100L != 0L) return;
        data(level).prune(level.getGameTime());
    }

    private static final class CarcassFeedingGoal extends Goal {
        private final Mob mob;
        private Carcass target;
        private Path path;
        private int activeTicks;
        private boolean fed;

        private CarcassFeedingGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive()
                    || mob.isNoAi() || mob.isPassenger() || mob.getTarget() != null
                    || mob.getPersistentData().getLong(NEXT_CARCASS_FEED) > level.getGameTime()
                    || mob.tickCount % 60 != Math.floorMod(mob.getId(), 60)) return false;

            long now = level.getGameTime();
            CompoundTag persistent = mob.getPersistentData();
            if (now < persistent.getLong(NEXT_CARCASS_SCAN)) return false;
            persistent.putLong(NEXT_CARCASS_SCAN,
                    now + 80L + mob.getRandom().nextInt(81));

            double range = OPPORTUNISTIC_SCAVENGERS.contains(registryId(mob))
                    ? MAX_SCAVENGE_RANGE : Math.min(28.0D, 16.0D + mob.getBbWidth() * 3.0D);
            target = data(level).nearest(mob, range, now);
            if (target == null) return false;

            path = mob.getNavigation().createPath(target.position, 0);
            return path != null && path.canReach();
        }

        @Override
        public boolean canContinueToUse() {
            if (!(mob.level() instanceof ServerLevel level) || target == null
                    || !mob.isAlive() || mob.isNoAi() || mob.isPassenger()
                    || mob.getTarget() != null || fed || activeTicks >= 400
                    || !level.hasChunkAt(target.position)
                    || mob.distanceToSqr(target.position.getX() + 0.5D,
                    target.position.getY() + 0.5D, target.position.getZ() + 0.5D)
                    > (MAX_SCAVENGE_RANGE + 4.0D) * (MAX_SCAVENGE_RANGE + 4.0D)) return false;
            return data(level).contains(target.id);
        }

        @Override
        public void start() {
            activeTicks = 0;
            fed = false;
            if (path != null) mob.getNavigation().moveTo(path, 0.92D);
        }

        @Override
        public void tick() {
            activeTicks++;
            if (!(mob.level() instanceof ServerLevel level) || target == null
                    || mob.distanceToSqr(target.position.getX() + 0.5D,
                    target.position.getY() + 0.5D, target.position.getZ() + 0.5D) > 6.25D) return;

            mob.getNavigation().stop();
            if (data(level).consume(target.id)) {
                mob.heal(Math.min(4.0F, Math.max(1.0F, mob.getMaxHealth() * 0.06F)));
                mob.getPersistentData().putLong(NEXT_CARCASS_FEED,
                        level.getGameTime() + FEED_COOLDOWN_TICKS);
                level.sendParticles(ParticleTypes.COMPOSTER,
                        mob.getX(), mob.getY() + 0.3D, mob.getZ(),
                        3, 0.22D, 0.08D, 0.22D, 0.015D);
            }
            fed = true;
        }

        @Override
        public void stop() {
            if (!fed) mob.getNavigation().stop();
            target = null;
            path = null;
        }
    }

    private static final class CarcassData extends SavedData {
        private final List<Carcass> carcasses = new ArrayList<>();

        private static CarcassData load(CompoundTag tag) {
            CarcassData data = new CarcassData();
            if (tag.contains("Carcasses", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Carcasses", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag item = list.getCompound(i);
                    if (item.hasUUID("Id") && item.contains("Species", Tag.TAG_STRING)) {
                        data.carcasses.add(Carcass.load(item));
                    }
                }
            }
            while (data.carcasses.size() > MAX_CARCASSES_PER_DIMENSION) {
                data.carcasses.remove(0);
            }
            return data;
        }

        private void add(Carcass carcass) {
            if (carcasses.stream().anyMatch(existing -> existing.id.equals(carcass.id))) return;
            carcasses.add(carcass);
            while (carcasses.size() > MAX_CARCASSES_PER_DIMENSION) carcasses.remove(0);
            setDirty();
        }

        private Carcass nearest(Mob mob, double radius, long now) {
            Carcass best = null;
            double bestDistance = radius * radius;
            boolean aquatic = mob.isInWaterOrBubble();
            for (int i = carcasses.size() - 1; i >= 0; i--) {
                Carcass carcass = carcasses.get(i);
                if (carcass.remaining <= 0 || carcass.aquatic != aquatic
                        || now - carcass.createdAt >= MAX_CARCASS_AGE_TICKS
                        || !mob.level().hasChunkAt(carcass.position)) continue;
                double distance = mob.distanceToSqr(carcass.position.getX() + 0.5D,
                        carcass.position.getY() + 0.5D, carcass.position.getZ() + 0.5D);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = carcass;
                }
            }
            return best;
        }

        private boolean contains(UUID id) {
            for (Carcass carcass : carcasses) {
                if (carcass.id.equals(id) && carcass.remaining > 0) return true;
            }
            return false;
        }

        private boolean consume(UUID id) {
            for (int i = carcasses.size() - 1; i >= 0; i--) {
                Carcass carcass = carcasses.get(i);
                if (!carcass.id.equals(id)) continue;
                if (carcass.remaining <= 0) return false;
                carcass.remaining--;
                if (carcass.remaining <= 0) carcasses.remove(i);
                setDirty();
                return true;
            }
            return false;
        }

        private void prune(long now) {
            boolean changed = false;
            for (int i = carcasses.size() - 1; i >= 0; i--) {
                Carcass carcass = carcasses.get(i);
                long elapsed = Math.max(0L, now - carcass.lastDecayAt);
                long decaySteps = elapsed / DECAY_INTERVAL_TICKS;
                if (decaySteps > 0L) {
                    carcass.remaining = Math.max(0,
                            carcass.remaining - (int) Math.min(Integer.MAX_VALUE, decaySteps));
                    carcass.lastDecayAt += decaySteps * DECAY_INTERVAL_TICKS;
                    changed = true;
                }
                if (carcass.remaining <= 0
                        || now - carcass.createdAt >= MAX_CARCASS_AGE_TICKS) {
                    carcasses.remove(i);
                    changed = true;
                }
            }
            if (changed) setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (Carcass carcass : carcasses) list.add(carcass.save());
            tag.put("Carcasses", list);
            return tag;
        }
    }

    private static final class Carcass {
        private final UUID id;
        private final String speciesId;
        private final BlockPos position;
        private final long createdAt;
        private long lastDecayAt;
        private int remaining;
        private final boolean aquatic;

        private Carcass(UUID id, String speciesId, BlockPos position,
                        long createdAt, int biomass, boolean aquatic) {
            this.id = id;
            this.speciesId = speciesId;
            this.position = position.immutable();
            this.createdAt = createdAt;
            this.lastDecayAt = createdAt;
            this.remaining = Math.max(1, Math.min(10, biomass));
            this.aquatic = aquatic;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putString("Species", speciesId);
            tag.putLong("Pos", position.asLong());
            tag.putLong("CreatedAt", createdAt);
            tag.putLong("LastDecayAt", lastDecayAt);
            tag.putInt("Remaining", remaining);
            tag.putBoolean("Aquatic", aquatic);
            return tag;
        }

        private static Carcass load(CompoundTag tag) {
            Carcass carcass = new Carcass(tag.getUUID("Id"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Pos")), tag.getLong("CreatedAt"),
                    tag.contains("Remaining", Tag.TAG_INT) ? tag.getInt("Remaining") : 1,
                    tag.getBoolean("Aquatic"));
            carcass.lastDecayAt = tag.contains("LastDecayAt", Tag.TAG_LONG)
                    ? tag.getLong("LastDecayAt") : carcass.createdAt;
            return carcass;
        }
    }
}
