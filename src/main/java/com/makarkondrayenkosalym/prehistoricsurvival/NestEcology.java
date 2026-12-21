package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Bounded nest and clutch simulation for selected ageable prehistoric species.
 * Nest records are dimension-local SavedData. Only already-loaded nest chunks
 * and small local entity boxes are inspected; no chunk is force-loaded.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NestEcology {
    private static final String DATA_ID = "prehistoric_survival_nests";
    private static final String NEXT_NEST_ATTEMPT = "prehistoric_survival_next_nest_attempt";
    private static final int MAX_NESTS_PER_DIMENSION = 48;
    private static final int MAX_LOCAL_SPECIES_POPULATION = 16;
    private static final long INITIAL_NEST_DELAY_MIN = 24_000L;
    private static final long INITIAL_NEST_DELAY_MAX = 48_000L;
    private static final long NEST_RETRY_TICKS = 12_000L;
    private static final long REBUILD_COOLDOWN_TICKS = 9L * 24_000L;
    private static final long HATCH_DELAY_MIN = 24_000L;
    private static final long HATCH_DELAY_MAX = 36_000L;
    private static final long HATCH_RETRY_TICKS = 1_200L;
    private static final long CLUTCH_EXPIRY_TICKS = 6L * 24_000L;

    private static final Set<String> NESTING_SPECIES = Set.of(
            "prehistoricfauna:velociraptor",
            "prehistoricfauna:dakotaraptor",
            "prehistoricfauna:ornithomimus",
            "prehistoricfauna:anzu",
            "prehistoricfauna:psittacosaurus",
            "prehistoricfauna:protoceratops",
            "prehistoricfauna:camptosaurus",
            "prehistoricfauna:dryosaurus",
            "prehistoricfauna:triceratops",
            "prehistoricfauna:ankylosaurus",
            "prehistoricfauna:stegosaurus",
            "shineals_prehistoric_expansion:anurognathus",
            "shineals_prehistoric_expansion:dimorphodon",
            "shineals_prehistoric_expansion:dodo",
            "shineals_prehistoric_expansion:phorusrhacidae",
            "shineals_prehistoric_expansion:pteranodon",
            "shineals_prehistoric_expansion:triceratops",
            "shineals_prehistoric_expansion:utahraptor",
            "shineals_prehistoric_expansion:therizinosaurus",
            "unusualprehistory:veloci",
            "unusualprehistory:austroraptor",
            "unusualprehistory:anuro",
            "unusualprehistory:trike",
            "unusualprehistory:majunga",
            "alexsmobs:emu"
    );

    private static final Set<Mob> GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private NestEcology() {
    }

    private static String registryId(Mob mob) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return id == null ? "" : id.toString();
    }

    private static boolean canBuildNest(AgeableMob mob) {
        return NESTING_SPECIES.contains(registryId(mob));
    }

    private static NestData data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                NestData::load, NestData::new, DATA_ID);
    }

    @SubscribeEvent
    public static void onMobJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()
                || !(event.getEntity() instanceof AgeableMob mob)
                || !mob.isAlive()
                || !PrehistoricSurvival.isNestEcologyEnabled()
                || !canBuildNest(mob)
                || !GOALS_INSTALLED.add(mob)) return;

        mob.goalSelector.addGoal(5, new NestGuardGoal(mob));
        mob.goalSelector.addGoal(9, new NestBuildingGoal(mob));
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 100L != 0L) return;

        if (PrehistoricSurvival.isNestEcologyEnabled()) {
            data(level).tick(level);
        }
    }

    @SubscribeEvent
    public static void onNestBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || event.getState().getBlock() != PrehistoricSurvival.WILD_NEST_BLOCK.get()) return;
        data(level).removeAt(event.getPos());
    }

    public static void inspect(Level level, BlockPos pos, net.minecraft.world.entity.player.Player player) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        Nest nest = data(serverLevel).at(pos);
        if (nest == null) {
            player.displayClientMessage(
                    Component.translatable("message.prehistoric_survival.nest.empty"), true);
            return;
        }

        JournalData.Species species = JournalData.species(nest.speciesId);
        String name = species == null ? nest.speciesId : species.name();
        long remaining = Math.max(0L, nest.hatchAt - serverLevel.getGameTime());
        int days = Math.max(1, (int) Math.ceil(remaining / 24_000.0D));
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.nest.inspect", name, nest.eggs, days), true);
    }

    private static BlockPos findNestSpot(ServerLevel level, AgeableMob adult, NestData nestData) {
        BlockPos origin = adult.blockPosition();
        for (int attempt = 0; attempt < 48; attempt++) {
            int dx = adult.getRandom().nextInt(25) - 12;
            int dz = adult.getRandom().nextInt(25) - 12;
            if (dx * dx + dz * dz < 25) continue;

            for (int dy = -2; dy <= 2; dy++) {
                BlockPos feet = origin.offset(dx, dy, dz);
                BlockPos ground = feet.below();
                BlockPos head = feet.above();
                if (!level.hasChunkAt(feet) || !level.hasChunkAt(ground)
                        || !level.hasChunkAt(head)) continue;
                if (!level.getFluidState(feet).isEmpty()
                        || !level.getFluidState(head).isEmpty()) continue;
                if (!level.getBlockState(feet).canBeReplaced()
                        || !level.getBlockState(head).canBeReplaced()) continue;

                BlockState groundState = level.getBlockState(ground);
                if (!isNaturalNestGround(groundState)
                        || !groundState.isFaceSturdy(level, ground, Direction.UP)) continue;
                if (level.getBlockEntity(feet) != null || nestData.isNear(feet, 24.0D)) continue;

                // Keep nests off water edges so a clutch is not placed inside a flooded bank.
                boolean waterNearby = false;
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos neighbor = feet.relative(direction);
                    if (level.hasChunkAt(neighbor)
                            && level.getFluidState(neighbor).isSource()) {
                        waterNearby = true;
                        break;
                    }
                }
                if (waterNearby) continue;
                return feet.immutable();
            }
        }
        return null;
    }

    private static boolean isNaturalNestGround(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK);
    }

    private static final class NestBuildingGoal extends Goal {
        private final AgeableMob adult;
        private BlockPos nestPosition;

        private NestBuildingGoal(AgeableMob adult) {
            this.adult = adult;
            setFlags(EnumSet.noneOf(Flag.class));
        }

        @Override
        public boolean canUse() {
            if (!(adult.level() instanceof ServerLevel level)
                    || !PrehistoricSurvival.isNestEcologyEnabled()
                    || !adult.isAlive() || adult.isBaby() || adult.isNoAi()
                    || adult.isPassenger() || adult.isInWaterOrBubble()
                    || adult.getTarget() != null
                    || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
                    || adult.tickCount % 100 != Math.floorMod(adult.getId(), 100)) return false;

            long now = level.getGameTime();
            var persistent = adult.getPersistentData();
            if (!persistent.contains(NEXT_NEST_ATTEMPT)) {
                persistent.putLong(NEXT_NEST_ATTEMPT,
                        now + INITIAL_NEST_DELAY_MIN
                                + adult.getRandom().nextInt((int) (INITIAL_NEST_DELAY_MAX - INITIAL_NEST_DELAY_MIN + 1)));
                return false;
            }
            if (now < persistent.getLong(NEXT_NEST_ATTEMPT)) return false;

            NestData nestData = data(level);
            if (nestData.hasParent(adult.getUUID())) {
                persistent.putLong(NEXT_NEST_ATTEMPT, now + NEST_RETRY_TICKS);
                return false;
            }

            nestPosition = findNestSpot(level, adult, nestData);
            if (nestPosition == null) {
                persistent.putLong(NEXT_NEST_ATTEMPT, now + NEST_RETRY_TICKS);
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            if (!(adult.level() instanceof ServerLevel level) || nestPosition == null) return;
            long now = level.getGameTime();
            int eggs = 1 + adult.getRandom().nextInt(3);
            long hatchAt = now + HATCH_DELAY_MIN
                    + adult.getRandom().nextInt((int) (HATCH_DELAY_MAX - HATCH_DELAY_MIN + 1));
            Nest nest = new Nest(UUID.randomUUID(), registryId(adult), nestPosition,
                    adult.getUUID(), now, hatchAt, eggs, now + CLUTCH_EXPIRY_TICKS);

            BlockState nestState = PrehistoricSurvival.WILD_NEST_BLOCK.get().defaultBlockState()
                    .setValue(WildNestBlock.EGGS, eggs);
            if (level.setBlock(nestPosition, nestState, 3) && data(level).add(nest)) {
                adult.getPersistentData().putLong(NEXT_NEST_ATTEMPT, now + REBUILD_COOLDOWN_TICKS);
                level.playSound(null, nestPosition, SoundEvents.GRASS_PLACE,
                        SoundSource.BLOCKS, 0.8F, 0.82F + adult.getRandom().nextFloat() * 0.18F);
                level.sendParticles(ParticleTypes.COMPOSTER,
                        nestPosition.getX() + 0.5D, nestPosition.getY() + 0.2D,
                        nestPosition.getZ() + 0.5D, 5, 0.28D, 0.08D, 0.28D, 0.01D);
            } else if (level.getBlockState(nestPosition).getBlock()
                    == PrehistoricSurvival.WILD_NEST_BLOCK.get()) {
                level.removeBlock(nestPosition, false);
            }
            nestPosition = null;
        }
    }

    private static final class NestGuardGoal extends Goal {
        private final AgeableMob adult;
        private Nest nest;
        private int activeTicks;
        private int repathDelay;

        private NestGuardGoal(AgeableMob adult) {
            this.adult = adult;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!(adult.level() instanceof ServerLevel level)
                    || !PrehistoricSurvival.isNestEcologyEnabled()
                    || !adult.isAlive() || adult.isBaby() || adult.isNoAi()
                    || adult.isPassenger() || adult.getTarget() != null
                    || adult.tickCount % 80 != Math.floorMod(adult.getId(), 80)) return false;

            nest = data(level).byParent(adult.getUUID());
            if (nest == null || nest.eggs <= 0 || !level.hasChunkAt(nest.position)) return false;
            if (adult.distanceToSqr(nest.position.getX() + 0.5D,
                    nest.position.getY() + 0.5D, nest.position.getZ() + 0.5D) <= 64.0D) return false;
            var path = adult.getNavigation().createPath(nest.position, 0);
            return path != null && path.canReach();
        }

        @Override
        public boolean canContinueToUse() {
            if (!(adult.level() instanceof ServerLevel level) || nest == null
                    || !PrehistoricSurvival.isNestEcologyEnabled()
                    || !adult.isAlive() || adult.isBaby() || adult.isNoAi()
                    || adult.isPassenger() || adult.getTarget() != null
                    || activeTicks >= 400 || !level.hasChunkAt(nest.position)
                    || !data(level).hasParent(adult.getUUID())) return false;
            return adult.distanceToSqr(nest.position.getX() + 0.5D,
                    nest.position.getY() + 0.5D, nest.position.getZ() + 0.5D) > 12.25D;
        }

        @Override
        public void start() {
            activeTicks = 0;
            repathDelay = 0;
            moveToNest();
        }

        @Override
        public void tick() {
            activeTicks++;
            if (--repathDelay <= 0) {
                moveToNest();
                repathDelay = 30;
            }
        }

        private void moveToNest() {
            if (nest != null && adult.level() instanceof ServerLevel level
                    && level.hasChunkAt(nest.position)) {
                adult.getNavigation().moveTo(nest.position.getX() + 0.5D,
                        nest.position.getY(), nest.position.getZ() + 0.5D, 0.88D);
            }
        }

        @Override
        public void stop() {
            adult.getNavigation().stop();
            nest = null;
        }
    }

    private static final class NestData extends SavedData {
        private final List<Nest> nests = new java.util.ArrayList<>();

        private static NestData load(CompoundTag tag) {
            NestData data = new NestData();
            if (tag.contains("Nests", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Nests", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag item = list.getCompound(i);
                    if (item.hasUUID("Id") && item.hasUUID("Parent")
                            && item.contains("Species", Tag.TAG_STRING)) {
                        data.nests.add(Nest.load(item));
                    }
                }
            }
            while (data.nests.size() > MAX_NESTS_PER_DIMENSION) data.nests.remove(0);
            return data;
        }

        private boolean add(Nest nest) {
            if (nests.size() >= MAX_NESTS_PER_DIMENSION
                    || hasParent(nest.parentId) || isNear(nest.position, 24.0D)) return false;
            nests.add(nest);
            setDirty();
            return true;
        }

        private Nest at(BlockPos position) {
            for (Nest nest : nests) if (nest.position.equals(position)) return nest;
            return null;
        }

        private Nest byParent(UUID parentId) {
            for (Nest nest : nests) if (nest.parentId.equals(parentId)) return nest;
            return null;
        }

        private boolean hasParent(UUID parentId) {
            return byParent(parentId) != null;
        }

        private boolean isNear(BlockPos position, double radius) {
            double maximum = radius * radius;
            for (Nest nest : nests) {
                if (nest.position.distSqr(position) <= maximum) return true;
            }
            return false;
        }

        private void removeAt(BlockPos position) {
            if (nests.removeIf(nest -> nest.position.equals(position))) setDirty();
        }

        private void tick(ServerLevel level) {
            long now = level.getGameTime();
            boolean changed = false;
            for (int i = nests.size() - 1; i >= 0; i--) {
                Nest nest = nests.get(i);
                if (!level.hasChunkAt(nest.position)) continue;

                BlockState state = level.getBlockState(nest.position);
                if (state.getBlock() != PrehistoricSurvival.WILD_NEST_BLOCK.get()) {
                    nests.remove(i);
                    changed = true;
                    continue;
                }
                int visibleEggs = state.getValue(WildNestBlock.EGGS);
                if (visibleEggs != nest.eggs) {
                    nest.eggs = visibleEggs;
                    changed = true;
                }
                if (nest.eggs <= 0) {
                    level.removeBlock(nest.position, false);
                    nests.remove(i);
                    changed = true;
                    continue;
                }
                if (now >= nest.expiresAt) {
                    level.removeBlock(nest.position, false);
                    nests.remove(i);
                    changed = true;
                    continue;
                }
                if (now < nest.hatchAt) continue;

                if (hasThreatNearby(level, nest)) {
                    nest.hatchAt = now + HATCH_RETRY_TICKS;
                    changed = true;
                    continue;
                }
                if (!hasGuardianNearby(level, nest)) {
                    nest.hatchAt = now + HATCH_RETRY_TICKS;
                    changed = true;
                    continue;
                }
                int localPopulation = localSpeciesPopulation(level, nest);
                if (localPopulation >= MAX_LOCAL_SPECIES_POPULATION) {
                    nest.hatchAt = now + 24_000L;
                    changed = true;
                    continue;
                }

                int availableSlots = MAX_LOCAL_SPECIES_POPULATION - localPopulation;
                int hatched = hatchClutch(level, nest, Math.min(nest.eggs, availableSlots));
                if (hatched <= 0) {
                    nest.hatchAt = now + 2_400L;
                    changed = true;
                    continue;
                }

                nest.eggs = Math.max(0, nest.eggs - hatched);
                if (nest.eggs == 0) {
                    level.removeBlock(nest.position, false);
                    nests.remove(i);
                } else {
                    level.setBlock(nest.position, state.setValue(WildNestBlock.EGGS, nest.eggs), 3);
                    nest.hatchAt = now + HATCH_RETRY_TICKS;
                }
                level.playSound(null, nest.position, SoundEvents.CHICKEN_EGG,
                        SoundSource.BLOCKS, 0.85F, 0.75F + level.random.nextFloat() * 0.2F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        nest.position.getX() + 0.5D, nest.position.getY() + 0.35D,
                        nest.position.getZ() + 0.5D, hatched * 3,
                        0.35D, 0.15D, 0.35D, 0.02D);
                changed = true;
            }
            if (changed) setDirty();
        }

        private static boolean hasThreatNearby(ServerLevel level, Nest nest) {
            AABB area = new AABB(nest.position).inflate(12.0D, 6.0D, 12.0D);
            return !level.getEntitiesOfClass(Mob.class, area, candidate -> {
                if (!candidate.isAlive() || registryId(candidate).equals(nest.speciesId)) return false;
                JournalData.Species species = JournalData.species(registryId(candidate));
                return species != null && species.threat() >= 5
                        && species.group().toLowerCase(java.util.Locale.ROOT).contains("хищ");
            }).isEmpty();
        }

        private static boolean hasGuardianNearby(ServerLevel level, Nest nest) {
            Entity parent = level.getEntity(nest.parentId);
            if (parent instanceof AgeableMob adult && adult.isAlive() && !adult.isBaby()
                    && registryId(adult).equals(nest.speciesId)
                    && adult.distanceToSqr(nest.position.getX() + 0.5D,
                    nest.position.getY() + 0.5D, nest.position.getZ() + 0.5D) <= 24.0D * 24.0D) {
                return true;
            }

            AABB area = new AABB(nest.position).inflate(12.0D, 6.0D, 12.0D);
            return !level.getEntitiesOfClass(AgeableMob.class, area, candidate ->
                    candidate.isAlive() && !candidate.isBaby()
                            && registryId(candidate).equals(nest.speciesId)).isEmpty();
        }

        private static int localSpeciesPopulation(ServerLevel level, Nest nest) {
            AABB area = new AABB(nest.position).inflate(36.0D, 12.0D, 36.0D);
            return level.getEntitiesOfClass(Mob.class, area,
                    candidate -> candidate.isAlive()
                            && registryId(candidate).equals(nest.speciesId)).size();
        }

        private static int hatchClutch(ServerLevel level, Nest nest, int maximumHatchlings) {
            ResourceLocation id = ResourceLocation.tryParse(nest.speciesId);
            if (id == null) return 0;
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (type == null) return 0;

            int hatched = 0;
            int clutchLimit = Math.max(0, Math.min(nest.eggs, maximumHatchlings));
            for (int egg = 0; egg < clutchLimit; egg++) {
                Entity entity = type.create(level);
                if (!(entity instanceof AgeableMob young)) {
                    if (entity != null) entity.discard();
                    continue;
                }

                double offsetX = (level.random.nextDouble() - 0.5D) * 0.9D;
                double offsetZ = (level.random.nextDouble() - 0.5D) * 0.9D;
                young.moveTo(nest.position.getX() + 0.5D + offsetX,
                        nest.position.getY() + 0.2D,
                        nest.position.getZ() + 0.5D + offsetZ,
                        level.random.nextFloat() * 360.0F, 0.0F);
                young.setBaby(true);
                if (level.addFreshEntity(young)) {
                    hatched++;
                } else {
                    young.discard();
                }
            }
            return hatched;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (Nest nest : nests) list.add(nest.save());
            tag.put("Nests", list);
            return tag;
        }
    }

    private static final class Nest {
        private final UUID id;
        private final String speciesId;
        private final BlockPos position;
        private final UUID parentId;
        private final long laidAt;
        private long hatchAt;
        private int eggs;
        private final long expiresAt;

        private Nest(UUID id, String speciesId, BlockPos position, UUID parentId,
                     long laidAt, long hatchAt, int eggs, long expiresAt) {
            this.id = id;
            this.speciesId = speciesId;
            this.position = position.immutable();
            this.parentId = parentId;
            this.laidAt = laidAt;
            this.hatchAt = hatchAt;
            this.eggs = Math.max(1, Math.min(3, eggs));
            this.expiresAt = expiresAt;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putString("Species", speciesId);
            tag.putLong("Pos", position.asLong());
            tag.putUUID("Parent", parentId);
            tag.putLong("LaidAt", laidAt);
            tag.putLong("HatchAt", hatchAt);
            tag.putInt("Eggs", eggs);
            tag.putLong("ExpiresAt", expiresAt);
            return tag;
        }

        private static Nest load(CompoundTag tag) {
            return new Nest(tag.getUUID("Id"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Pos")), tag.getUUID("Parent"),
                    tag.getLong("LaidAt"), tag.getLong("HatchAt"),
                    tag.getInt("Eggs"), tag.getLong("ExpiresAt"));
        }
    }
}
