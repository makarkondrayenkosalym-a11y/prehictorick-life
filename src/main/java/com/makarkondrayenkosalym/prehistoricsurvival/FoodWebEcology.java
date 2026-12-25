package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Shared carcass resource ledger. Land carcasses are visible and field-dressable;
 * the same meat units remain available to native-navigation scavenging goals.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FoodWebEcology {
    private static final String DATA_ID = "prehistoric_survival_carcass_resources";
    private static final String NEXT_CARCASS_SCAN = "prehistoric_survival_next_carcass_scan";
    private static final String NEXT_CARCASS_FEED = "prehistoric_survival_next_carcass_feed";

    private static final int MAX_CARCASSES_PER_DIMENSION = 128;
    private static final long DECAY_INTERVAL_TICKS = 1_200L;
    private static final long MAX_CARCASS_AGE_TICKS = 12_000L;
    private static final long FEED_COOLDOWN_TICKS = 1_200L;
    private static final double MAX_SCAVENGE_RANGE = 42.0D;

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
        if (species == null) return false;
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        return group.contains("хищ") || group.contains("опасн")
                || group.contains("predator") || group.contains("carnivore")
                || group.contains("dangerous");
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

        int bodyTier = FieldHarvesting.bodyTierFor(mob, species);
        boolean juvenile = mob instanceof AgeableMob ageable && ageable.isBaby();
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        boolean aquatic = mob.isInWaterOrBubble() || group.contains("рыб");
        boolean insect = MeatRegistry.isInsectSpecies(species.id());
        int biomass = WildlifeBodyProfile.carcassUnits(mob);

        ServerPlayer killer = HuntingProgression.responsiblePlayer(event.getSource());
        int huntingLevel = killer == null ? 1 : JournalData.skillLevel(killer, "HuntingExperience");
        int skillYieldBonus = Math.min(3, Math.max(0, (huntingLevel - 1) / 3));
        boolean cleanKill = killer != null
                && killer.getMainHandItem().is(PrehistoricSurvival.FIELD_KNIFE.get());
        int rolledMeat = juvenile
                ? Math.max(1, (bodyTier + mob.getRandom().nextInt(2)) / 2)
                : bodyTier + mob.getRandom().nextInt(2) + skillYieldBonus;
        if (cleanKill) rolledMeat++;

        int hide = bodyTier >= 3
                ? 1 + (bodyTier - 2) / 2 + mob.getRandom().nextInt(2)
                : (mob.getRandom().nextInt(100) < 40 ? 1 : 0);
        int bones = bodyTier >= 2
                ? 1 + (bodyTier - 2) / 2 + mob.getRandom().nextInt(2)
                : (mob.getRandom().nextInt(100) < 25 ? 1 : 0);
        int sinew = bodyTier >= 2
                ? 1 + (bodyTier - 2) / 3
                : (mob.getRandom().nextInt(100) < 15 ? 1 : 0);
        if (juvenile) {
            hide = Math.max(0, hide - 1);
            bones = Math.max(0, bones - 1);
            sinew = Math.max(0, sinew - 1);
        }
        if (cleanKill && bodyTier >= 2) hide++;

        // Keep the old physical-biomass reserve, but never lower the player's old skill-scaled meat yield.
        int meat = Math.max(1, Math.min(10, Math.max(biomass, rolledMeat)));

        // Only place a remnant where it will not replace terrain, plants, water or a structure.
        boolean physical = !aquatic && !insect && mob.onGround()
                && level.getBlockState(position).isAir()
                && level.getFluidState(position).isEmpty()
                && level.getBlockState(position.below())
                    .isFaceSturdy(level, position.below(), Direction.UP);
        if (!physical) {
            hide = 0;
            bones = 0;
            sinew = 0;
        }

        // Every carcass can be dressed; rank affects combat and trophy eligibility only.
        boolean harvestAllowed = true;
        Carcass carcass = new Carcass(mob.getUUID(), species.id(), position,
                level.getGameTime(), meat, bodyTier, species.threat(), juvenile,
                hide, bones, sinew, physical, !juvenile && species.threat() >= 8,
                aquatic, harvestAllowed);
        if (physical) {
            int size = sizeForTier(bodyTier);
            BlockState blockState = CampExpansion.CARCASS.get().defaultBlockState()
                    .setValue(CarcassBlock.SIZE, size)
                    .setValue(CarcassBlock.STAGE, 0);
            carcass.physical = level.setBlock(position, blockState, 3);
        }
        data(level).add(level, carcass);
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
        data(level).prune(level);
    }

    @SubscribeEvent
    public static void preventManualCarcassBreaking(BlockEvent.BreakEvent event) {
        if (!event.getState().is(CampExpansion.CARCASS.get())) return;
        if (event.getPlayer().isCreative() || event.getPlayer().isSpectator()) return;
        if (!(event.getPlayer().level() instanceof ServerLevel level)
                || data(level).at(event.getPos()) == null) return;
        event.setCanceled(true);
        event.getPlayer().displayClientMessage(Component.translatable(
                "message.prehistoric_survival.butchery.use_knife").withStyle(ChatFormatting.GOLD), true);
    }

    /** Used by FieldHarvesting to prevent immediate drops when a visible carcass was placed. */
    public static boolean hasPhysicalCarcass(ServerLevel level, UUID mobId) {
        Carcass carcass = data(level).byId(mobId);
        return carcass != null && carcass.physical;
    }

    /** Called when a creative player removes the temporary carcass block. */
    public static void onCarcassBlockRemoved(Level level, BlockPos position) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        data(serverLevel).removeAt(position);
    }

    /** Server-authoritative staged field dressing. Each stage costs one knife durability. */
    public static InteractionResult harvestAt(Level level, BlockPos position, Player player,
                                               InteractionHand hand) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.CONSUME;
        }
        ItemStack knife = player.getItemInHand(hand);
        if (!knife.is(PrehistoricSurvival.FIELD_KNIFE.get())) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.need_knife").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

        CarcassData store = data(serverLevel);
        Carcass carcass = store.at(position);
        if (carcass == null || !carcass.physical) {
            // A carcass can expire while its chunk is unloaded; clear that orphaned visual on interaction.
            if (serverLevel.getBlockState(position).is(CampExpansion.CARCASS.get())) {
                serverLevel.removeBlock(position, false);
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.empty").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        if (!carcass.butcheryRewardPaid && !serverPlayer.isCreative() && !serverPlayer.isSpectator()) {
            JournalData.registerButchery(serverPlayer, carcass.threat);
            carcass.butcheryRewardPaid = true;
            store.setDirty();
        }

        long now = serverLevel.getGameTime();
        if (now - carcass.createdAt >= MAX_CARCASS_AGE_TICKS) {
            store.remove(serverLevel, carcass);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.rotten").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

        if (carcass.meatRemaining > 0) {
            int huntingLevel = JournalData.skillLevel(serverPlayer, "HuntingExperience");
            int perCut = 3 + Math.min(1, Math.max(0, (huntingLevel - 1) / 4));
            int amount = Math.min(carcass.meatRemaining, perCut);
            ItemStack meat = RawGameMeatItem.create(amount, true, carcass.bodyTier,
                    carcass.speciesId, carcass.juvenile, carcass.threat);
            // FoodPreservation uses the Overworld clock for carried inventory, even in other dimensions.
            long foodClockNow = serverLevel.getServer().overworld().getGameTime();
            FoodPreservation.setInitialAge(meat, now - carcass.createdAt, foodClockNow);
            giveOrDrop(serverPlayer, serverLevel, position, meat);

            carcass.meatRemaining -= amount;
            carcass.remaining = carcass.meatRemaining;
            if (carcass.primeCutPending) {
                if (serverPlayer.getRandom().nextInt(100) < 11) {
                    ItemStack primeCut = new ItemStack(MeatRegistry.PRIME_DELICACY.get());
                    FoodPreservation.setInitialAge(primeCut, now - carcass.createdAt, foodClockNow);
                    giveOrDrop(serverPlayer, serverLevel, position, primeCut);
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.butchery.prime_cut").withStyle(ChatFormatting.LIGHT_PURPLE), true);
                }
                carcass.primeCutPending = false;
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.meat", amount)
                    .withStyle(ChatFormatting.GREEN), true);
            finishStage(serverLevel, store, carcass, knife, player, hand);
            return InteractionResult.CONSUME;
        }

        if (carcass.hideRemaining > 0) {
            int amount = carcass.hideRemaining;
            carcass.hideRemaining = 0;
            giveOrDrop(serverPlayer, serverLevel, position, new ItemStack(Items.LEATHER, amount));
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.hide", amount)
                    .withStyle(ChatFormatting.GOLD), true);
            finishStage(serverLevel, store, carcass, knife, player, hand);
            return InteractionResult.CONSUME;
        }

        if (carcass.boneRemaining > 0 || carcass.sinewRemaining > 0) {
            int bones = carcass.boneRemaining;
            int sinew = carcass.sinewRemaining;
            carcass.boneRemaining = 0;
            carcass.sinewRemaining = 0;
            if (bones > 0) giveOrDrop(serverPlayer, serverLevel, position, new ItemStack(Items.BONE, bones));
            if (sinew > 0) giveOrDrop(serverPlayer, serverLevel, position,
                    new ItemStack(CampExpansion.ANIMAL_SINEW.get(), sinew));
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.butchery.bones", bones, sinew)
                    .withStyle(ChatFormatting.GRAY), true);
            finishStage(serverLevel, store, carcass, knife, player, hand);
            return InteractionResult.CONSUME;
        }

        store.remove(serverLevel, carcass);
        return InteractionResult.CONSUME;
    }

    private static void finishStage(ServerLevel level, CarcassData store, Carcass carcass,
                                    ItemStack knife, Player player, InteractionHand hand) {
        knife.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
        store.setDirty();
        if (carcass.meatRemaining <= 0 && carcass.hideRemaining <= 0
                && carcass.boneRemaining <= 0 && carcass.sinewRemaining <= 0) {
            store.remove(level, carcass);
            level.playSound(null, carcass.position, net.minecraft.sounds.SoundEvents.BONE_BLOCK_BREAK,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.55F, 0.8F);
        } else {
            updateBlockVisual(level, carcass);
            level.playSound(null, carcass.position,
                    net.minecraft.sounds.SoundEvents.SHEEP_SHEAR, net.minecraft.sounds.SoundSource.BLOCKS,
                    0.75F, 0.8F + level.random.nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.CRIT,
                    carcass.position.getX() + 0.5D, carcass.position.getY() + 0.35D,
                    carcass.position.getZ() + 0.5D, 4, 0.2D, 0.1D, 0.2D, 0.02D);
        }
    }

    private static void giveOrDrop(ServerPlayer player, ServerLevel level, BlockPos position, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) {
            ItemEntity drop = new ItemEntity(level, position.getX() + 0.5D,
                    position.getY() + 0.25D, position.getZ() + 0.5D, stack);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
    }

    private static int sizeForTier(int bodyTier) {
        return bodyTier <= 2 ? 1 : bodyTier <= 4 ? 2 : 3;
    }

    private static void updateBlockVisual(ServerLevel level, Carcass carcass) {
        if (!carcass.physical || !level.hasChunkAt(carcass.position)) return;
        BlockState current = level.getBlockState(carcass.position);
        if (!current.is(CampExpansion.CARCASS.get())) return;
        int stage = carcass.meatRemaining > 0 ? 0
                : carcass.hideRemaining > 0 ? 1 : 2;
        BlockState changed = current.setValue(CarcassBlock.SIZE, sizeForTier(carcass.bodyTier))
                .setValue(CarcassBlock.STAGE, stage);
        if (changed != current) level.setBlock(carcass.position, changed, 3);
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
            persistent.putLong(NEXT_CARCASS_SCAN, now + 80L + mob.getRandom().nextInt(81));

            double range = OPPORTUNISTIC_SCAVENGERS.contains(registryId(mob))
                    ? MAX_SCAVENGE_RANGE : Math.min(30.0D, 18.0D + mob.getBbWidth() * 3.0D);
            // Fresh, large carcasses carry farther on the wind; rain and age
            // suppress the scent so animals do not path across an entire region.
            target = data(level).nearest(mob, range, now);
            if (target == null) return false;

            path = mob.getNavigation().createPath(target.position, 0);
            return path != null && path.canReach()
                    && data(level).claim(target.id, mob, level, now);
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
            return data(level).refreshClaim(target.id, mob, level, level.getGameTime());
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
            if (data(level).consume(target.id, level, mob)) {
                // A visible feeding site is a danger cue for nearby herbivore groups.
                HerdEcology.notifyCarcassDanger(level, target.position, mob);
                mob.heal(Math.min(4.0F, Math.max(1.0F, mob.getMaxHealth() * 0.06F)));
                mob.getPersistentData().putLong(NEXT_CARCASS_FEED,
                        level.getGameTime() + FEED_COOLDOWN_TICKS);
                level.sendParticles(ParticleTypes.COMPOSTER,
                        mob.getX(), mob.getY() + 0.3D, mob.getZ(), 3,
                        0.22D, 0.08D, 0.22D, 0.015D);
            }
            fed = true;
        }

        @Override
        public void stop() {
            if (!fed) mob.getNavigation().stop();
            if (target != null && mob.level() instanceof ServerLevel level) {
                data(level).releaseClaim(target.id, mob);
            }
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

        private void add(ServerLevel level, Carcass carcass) {
            if (carcasses.stream().anyMatch(existing -> existing.id.equals(carcass.id))) return;
            carcasses.add(carcass);
            while (carcasses.size() > MAX_CARCASSES_PER_DIMENSION) {
                Carcass evicted = carcasses.remove(0);
                removeBlock(level, evicted);
            }
            setDirty();
        }

        private Carcass byId(UUID id) {
            for (Carcass carcass : carcasses) if (carcass.id.equals(id)) return carcass;
            return null;
        }

        private Carcass at(BlockPos position) {
            for (Carcass carcass : carcasses) {
                if (carcass.physical && carcass.position.equals(position)) return carcass;
            }
            return null;
        }

        private Carcass nearest(Mob mob, double radius, long now) {
            Carcass best = null;
            double bestDistance = Double.MAX_VALUE;
            boolean aquatic = mob.isInWaterOrBubble();
            for (int i = carcasses.size() - 1; i >= 0; i--) {
                Carcass carcass = carcasses.get(i);
                if (carcass.meatRemaining <= 0 || carcass.aquatic != aquatic
                        || now - carcass.createdAt >= MAX_CARCASS_AGE_TICKS
                        || !mob.level().hasChunkAt(carcass.position)) continue;
                double distance = mob.distanceToSqr(carcass.position.getX() + 0.5D,
                        carcass.position.getY() + 0.5D, carcass.position.getZ() + 0.5D);
                double age = Math.max(0L, now - carcass.createdAt);
                double freshness = Math.max(0.0D, 1.0D - age / (double) MAX_CARCASS_AGE_TICKS);
                double meatFactor = Math.min(1.0D, carcass.meatRemaining / 4.0D);
                double sizeFactor = 0.80D + carcass.bodyTier * 0.06D;
                double scentRange = radius * (0.62D + freshness * 0.23D + meatFactor * 0.15D) * sizeFactor;
                if (mob.level().isRainingAt(carcass.position)) scentRange *= 0.78D;
                if (mob.level().isThundering()) scentRange *= 0.88D;
                scentRange = Math.min(MAX_SCAVENGE_RANGE, scentRange);
                if (distance <= scentRange * scentRange && distance < bestDistance) {
                    bestDistance = distance;
                    best = carcass;
                }
            }
            return best;
        }

        private boolean contains(UUID id) {
            Carcass carcass = byId(id);
            return carcass != null && carcass.meatRemaining > 0;
        }

        /**
         * A carcass has one temporary feeding claimant. A clearly more dominant
         * animal may take over; equal-sized scavengers wait for the short lease
         * to expire instead of all trying to eat the same resource simultaneously.
         */
        private boolean claim(UUID id, Mob challenger, ServerLevel level, long now) {
            Carcass carcass = byId(id);
            if (carcass == null || carcass.meatRemaining <= 0) return false;
            if (carcass.claimedBy == null || carcass.claimUntil <= now
                    || carcass.claimedBy.equals(challenger.getUUID())) {
                carcass.claimedBy = challenger.getUUID();
                carcass.claimUntil = now + 100L;
                return true;
            }

            var currentEntity = level.getEntity(carcass.claimedBy);
            if (!(currentEntity instanceof Mob current) || !current.isAlive()
                    || current.level() != level) {
                carcass.claimedBy = challenger.getUUID();
                carcass.claimUntil = now + 100L;
                return true;
            }

            if (dominance(challenger) >= dominance(current) + 6) {
                carcass.claimedBy = challenger.getUUID();
                carcass.claimUntil = now + 100L;
                return true;
            }
            return false;
        }

        private boolean refreshClaim(UUID id, Mob mob, ServerLevel level, long now) {
            return claim(id, mob, level, now);
        }

        private void releaseClaim(UUID id, Mob mob) {
            Carcass carcass = byId(id);
            if (carcass != null && mob.getUUID().equals(carcass.claimedBy)) {
                carcass.claimedBy = null;
                carcass.claimUntil = 0L;
            }
        }

        private boolean consume(UUID id, ServerLevel level, Mob feeder) {
            Carcass carcass = byId(id);
            if (carcass == null || carcass.meatRemaining <= 0
                    || carcass.claimedBy == null
                    || !carcass.claimedBy.equals(feeder.getUUID())
                    || carcass.claimUntil < level.getGameTime()) return false;
            carcass.meatRemaining--;
            carcass.remaining = carcass.meatRemaining;
            if (carcass.meatRemaining <= 0 && carcass.hideRemaining <= 0
                    && carcass.boneRemaining <= 0 && carcass.sinewRemaining <= 0) {
                remove(level, carcass);
            } else {
                updateBlockVisual(level, carcass);
                setDirty();
            }
            return true;
        }

        private void removeAt(BlockPos position) {
            Carcass carcass = at(position);
            if (carcass != null) {
                carcasses.remove(carcass);
                setDirty();
            }
        }

        private void remove(ServerLevel level, Carcass carcass) {
            carcasses.remove(carcass);
            removeBlock(level, carcass);
            setDirty();
        }

        private void prune(ServerLevel level) {
            long now = level.getGameTime();
            boolean changed = false;
            for (int i = carcasses.size() - 1; i >= 0; i--) {
                Carcass carcass = carcasses.get(i);
                long elapsed = Math.max(0L, now - carcass.lastDecayAt);
                long decaySteps = elapsed / DECAY_INTERVAL_TICKS;
                if (decaySteps > 0L) {
                    int decay = (int) Math.min(Integer.MAX_VALUE, decaySteps);
                    carcass.meatRemaining = Math.max(0, carcass.meatRemaining - decay);
                    carcass.remaining = carcass.meatRemaining;
                    carcass.lastDecayAt += decaySteps * DECAY_INTERVAL_TICKS;
                    changed = true;
                }
                boolean expired = now - carcass.createdAt >= MAX_CARCASS_AGE_TICKS;
                boolean empty = carcass.meatRemaining <= 0 && carcass.hideRemaining <= 0
                        && carcass.boneRemaining <= 0 && carcass.sinewRemaining <= 0;
                if (expired || empty) {
                    carcasses.remove(i);
                    removeBlock(level, carcass);
                    changed = true;
                } else if (decaySteps > 0L) {
                    updateBlockVisual(level, carcass);
                }
            }
            if (changed) setDirty();
        }

        private static void removeBlock(ServerLevel level, Carcass carcass) {
            if (carcass.physical && level.hasChunkAt(carcass.position)
                    && level.getBlockState(carcass.position).is(CampExpansion.CARCASS.get())) {
                level.removeBlock(carcass.position, false);
            }
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (Carcass carcass : carcasses) list.add(carcass.save());
            tag.put("Carcasses", list);
            return tag;
        }
    }

    private static int dominance(Mob mob) {
        JournalData.Species species = JournalData.species(registryId(mob));
        int threat = species == null ? 3 : Math.max(0, Math.min(10, species.threat()));
        int size = (int) Math.round(Math.max(0.0D, mob.getBbWidth()) * 5.0D);
        return threat * 4 + Math.min(20, size);
    }

    private static final class Carcass {
        private final UUID id;
        private final String speciesId;
        private final BlockPos position;
        private final long createdAt;
        private long lastDecayAt;
        private int remaining;
        private int meatRemaining;
        private final int bodyTier;
        private final int threat;
        private final boolean juvenile;
        private int hideRemaining;
        private int boneRemaining;
        private int sinewRemaining;
        private boolean physical;
        private boolean primeCutPending;
        private boolean butcheryRewardPaid;
        private final boolean aquatic;
        private final boolean harvestAllowed;
        // Runtime-only lease: intentionally not serialized, so no stale owner can survive a restart.
        private UUID claimedBy;
        private long claimUntil;

        private Carcass(UUID id, String speciesId, BlockPos position, long createdAt,
                        int meat, int bodyTier, int threat, boolean juvenile,
                        int hide, int bones, int sinew, boolean physical, boolean primeCutPending,
                        boolean aquatic, boolean harvestAllowed) {
            this.id = id;
            this.speciesId = speciesId;
            this.position = position.immutable();
            this.createdAt = createdAt;
            this.lastDecayAt = createdAt;
            this.meatRemaining = Math.max(0, Math.min(10, meat));
            this.remaining = this.meatRemaining;
            this.bodyTier = Math.max(1, Math.min(5, bodyTier));
            this.threat = Math.max(0, Math.min(10, threat));
            this.juvenile = juvenile;
            this.hideRemaining = Math.max(0, Math.min(8, hide));
            this.boneRemaining = Math.max(0, Math.min(8, bones));
            this.sinewRemaining = Math.max(0, Math.min(8, sinew));
            this.physical = physical;
            this.primeCutPending = primeCutPending;
            this.aquatic = aquatic;
            this.harvestAllowed = harvestAllowed;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", id);
            tag.putString("Species", speciesId);
            tag.putLong("Pos", position.asLong());
            tag.putLong("CreatedAt", createdAt);
            tag.putLong("LastDecayAt", lastDecayAt);
            tag.putInt("Remaining", remaining);
            tag.putInt("MeatRemaining", meatRemaining);
            tag.putInt("BodyTier", bodyTier);
            tag.putInt("Threat", threat);
            tag.putBoolean("Juvenile", juvenile);
            tag.putInt("HideRemaining", hideRemaining);
            tag.putInt("BoneRemaining", boneRemaining);
            tag.putInt("SinewRemaining", sinewRemaining);
            tag.putBoolean("Physical", physical);
            tag.putBoolean("PrimeCutPending", primeCutPending);
            tag.putBoolean("ButcheryRewardPaid", butcheryRewardPaid);
            tag.putBoolean("Aquatic", aquatic);
            tag.putBoolean("HarvestAllowed", harvestAllowed);
            return tag;
        }

        private static Carcass load(CompoundTag tag) {
            int oldRemaining = Math.max(0, tag.getInt("Remaining"));
            Carcass carcass = new Carcass(tag.getUUID("Id"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Pos")), tag.getLong("CreatedAt"),
                    tag.contains("MeatRemaining", Tag.TAG_INT) ? tag.getInt("MeatRemaining") : oldRemaining,
                    tag.contains("BodyTier", Tag.TAG_INT) ? tag.getInt("BodyTier") : 2,
                    tag.contains("Threat", Tag.TAG_INT) ? tag.getInt("Threat") : 0,
                    tag.getBoolean("Juvenile"),
                    tag.getInt("HideRemaining"), tag.getInt("BoneRemaining"),
                    tag.getInt("SinewRemaining"), tag.getBoolean("Physical"),
                    tag.getBoolean("PrimeCutPending"), tag.getBoolean("Aquatic"),
                    !tag.contains("HarvestAllowed", Tag.TAG_BYTE) || tag.getBoolean("HarvestAllowed"));
            carcass.remaining = tag.contains("MeatRemaining", Tag.TAG_INT)
                    ? Math.max(0, tag.getInt("MeatRemaining")) : oldRemaining;
            carcass.butcheryRewardPaid = tag.getBoolean("ButcheryRewardPaid");
            carcass.lastDecayAt = tag.contains("LastDecayAt", Tag.TAG_LONG)
                    ? tag.getLong("LastDecayAt") : carcass.createdAt;
            // Legacy records retain their original land/water classification.
            return carcass;
        }
    }
}
