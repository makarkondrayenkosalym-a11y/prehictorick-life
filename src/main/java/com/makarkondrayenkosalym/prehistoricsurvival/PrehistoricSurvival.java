package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

@Mod(PrehistoricSurvival.MOD_ID)
public final class PrehistoricSurvival {
    public static final String MOD_ID = "prehistoric_survival";

    private static final ForgeConfigSpec.Builder CONFIG_BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.DoubleValue SWAMP_WATER_FACTOR;
    private static final ForgeConfigSpec.DoubleValue SWAMP_MUD_FACTOR;
    private static final ForgeConfigSpec.IntValue DECOY_RADIUS;
    private static final ForgeConfigSpec.IntValue DECOY_DURATION;
    private static final ForgeConfigSpec.IntValue DECOY_MAX_INVESTIGATORS;
    private static final ForgeConfigSpec.DoubleValue SMALL_RANGE;
    private static final ForgeConfigSpec.DoubleValue PACK_RANGE;
    private static final ForgeConfigSpec.DoubleValue APEX_RANGE;
    private static final ForgeConfigSpec.DoubleValue AQUATIC_RANGE;
    private static final ForgeConfigSpec.DoubleValue SMALL_NIGHT;
    private static final ForgeConfigSpec.DoubleValue PACK_NIGHT;
    private static final ForgeConfigSpec.DoubleValue APEX_NIGHT;
    private static final ForgeConfigSpec.DoubleValue AQUATIC_NIGHT;
    private static final ForgeConfigSpec.IntValue THREAT_RAMP_DAYS;
    private static final ForgeConfigSpec.DoubleValue THREAT_RAMP_MAX_BONUS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> SMALL_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> PACK_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> APEX_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> AQUATIC_IDS;
    private static final ForgeConfigSpec CONFIG;

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> BONE_SPEAR = ITEMS.register("bone_spear",
            () -> new SwordItem(Tiers.STONE, 2, -2.7F, new Item.Properties()));

    static {
        CONFIG_BUILDER.push("wetlands");
        SWAMP_WATER_FACTOR = CONFIG_BUILDER.comment("Horizontal movement multiplier while swimming in swamp, marsh and Pebas wetland biomes.")
                .defineInRange("swampWaterFactor", 0.86D, 0.35D, 1.0D);
        SWAMP_MUD_FACTOR = CONFIG_BUILDER.comment("Horizontal movement multiplier on mud-like ground in swamp, marsh and Pebas wetland biomes.")
                .defineInRange("swampMudFactor", 0.78D, 0.35D, 1.0D);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("distraction");
        DECOY_RADIUS = CONFIG_BUILDER.defineInRange("snowballNoiseRadius", 42, 8, 128);
        DECOY_DURATION = CONFIG_BUILDER.defineInRange("snowballNoiseDurationTicks", 160, 20, 600);
        DECOY_MAX_INVESTIGATORS = CONFIG_BUILDER.defineInRange("maxPredatorsInvestigatingOneSnowball", 2, 1, 8);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("predator_senses");
        SMALL_RANGE = CONFIG_BUILDER.defineInRange("smallPredatorFollowRange", 30.0D, 8.0D, 96.0D);
        PACK_RANGE = CONFIG_BUILDER.defineInRange("packPredatorFollowRange", 38.0D, 8.0D, 128.0D);
        APEX_RANGE = CONFIG_BUILDER.defineInRange("apexPredatorFollowRange", 52.0D, 8.0D, 160.0D);
        AQUATIC_RANGE = CONFIG_BUILDER.defineInRange("aquaticPredatorFollowRange", 42.0D, 8.0D, 128.0D);
        SMALL_NIGHT = CONFIG_BUILDER.defineInRange("smallPredatorNightMultiplier", 1.12D, 1.0D, 2.0D);
        PACK_NIGHT = CONFIG_BUILDER.defineInRange("packPredatorNightMultiplier", 1.18D, 1.0D, 2.0D);
        APEX_NIGHT = CONFIG_BUILDER.defineInRange("apexPredatorNightMultiplier", 1.28D, 1.0D, 2.0D);
        AQUATIC_NIGHT = CONFIG_BUILDER.defineInRange("aquaticPredatorNightMultiplier", 1.16D, 1.0D, 2.0D);
        THREAT_RAMP_DAYS = CONFIG_BUILDER.defineInRange("daysUntilMaximumPredatorPressure", 40, 5, 200);
        THREAT_RAMP_MAX_BONUS = CONFIG_BUILDER.defineInRange("maximumProgressionFollowRangeBonus", 0.35D, 0.0D, 1.0D);

        SMALL_IDS = CONFIG_BUILDER.defineList("smallPredatorEntityIds", List.of(
                "prehistoricfauna:coelophysis", "prehistoricfauna:megapnosaurus",
                "prehistoricfauna:kayentavenator", "prehistoricfauna:hesperornithoides",
                "prehistoricfauna:tanycolagreus", "prehistoricfauna:macelognathus",
                "prehistoricfauna:dilophosaurus"
        ), value -> value instanceof String text && text.contains(":"));
        PACK_IDS = CONFIG_BUILDER.defineList("packAndMidSizePredatorEntityIds", List.of(
                "prehistoricfauna:allosaurus", "prehistoricfauna:ceratosaurus",
                "prehistoricfauna:torvosaurus", "prehistoricfauna:sinraptor",
                "prehistoricfauna:yangchuanosaurus", "prehistoricfauna:herrerasaurus",
                "prehistoricfauna:postosuchus", "prehistoricfauna:saurosuchus",
                "prehistoricfauna:poposaurus", "unearthed_journey:alligator"
        ), value -> value instanceof String text && text.contains(":"));
        APEX_IDS = CONFIG_BUILDER.defineList("apexPredatorEntityIds", List.of(
                "prehistoricfauna:tyrannosaurus", "prehistoricfauna:yutyrannus",
                "unearthed_journey:purussaurus"
        ), value -> value instanceof String text && text.contains(":"));
        AQUATIC_IDS = CONFIG_BUILDER.defineList("aquaticPredatorEntityIds", List.of(
                "unearthed_journey:megalodon", "unearthed_journey:livyatan"
        ), value -> value instanceof String text && text.contains(":"));
        CONFIG_BUILDER.pop();
        CONFIG = CONFIG_BUILDER.build();
    }

    private static final String BASE_RANGE_KEY = "prehistoric_survival_base_follow_range";
    private static final String PROFILE_RANGE_KEY = "prehistoric_survival_profile_follow_range";
    private static final String BREAKING_BLOCK_KEY = "prehistoric_survival_breaking_block";
    private static final String BREAK_PROGRESS_KEY = "prehistoric_survival_break_progress";
    private static final Set<Mob> GOALS_INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());

    public PrehistoricSurvival() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        modBus.addListener(this::addCreativeItems);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
        MinecraftForge.EVENT_BUS.register(new GameplayEvents());
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(BONE_SPEAR);
        }
    }

    private static PredatorProfile profileFor(String registryId) {
        if (APEX_IDS.get().contains(registryId)) return new PredatorProfile(APEX_RANGE.get(), APEX_NIGHT.get());
        if (AQUATIC_IDS.get().contains(registryId)) return new PredatorProfile(AQUATIC_RANGE.get(), AQUATIC_NIGHT.get());
        if (PACK_IDS.get().contains(registryId)) return new PredatorProfile(PACK_RANGE.get(), PACK_NIGHT.get());
        if (SMALL_IDS.get().contains(registryId)) return new PredatorProfile(SMALL_RANGE.get(), SMALL_NIGHT.get());
        return null;
    }

    private static double nightMultiplier(Mob mob, PredatorProfile profile) {
        long worldDay = Math.max(0L, mob.level().getDayTime() / 24000L);
        double progression = Math.min(1.0D, (double) worldDay / THREAT_RAMP_DAYS.get());
        double dayRamp = 1.0D + THREAT_RAMP_MAX_BONUS.get() * progression;
        long time = Math.floorMod(mob.level().getDayTime(), 24000L);
        double nightRamp = time >= 13000L && time < 23000L ? profile.nightMultiplier : 1.0D;
        return dayRamp * nightRamp;
    }

    private record PredatorProfile(double followRange, double nightMultiplier) {
    }

    private static final class GameplayEvents {
        @SubscribeEvent
        public void onEntityJoin(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null) return;

            PredatorProfile profile = profileFor(id.toString());
            if (profile == null) return;

            AttributeInstance range = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (range != null) {
                if (!mob.getPersistentData().contains(BASE_RANGE_KEY)) {
                    mob.getPersistentData().putDouble(BASE_RANGE_KEY, range.getBaseValue());
                }
                double configured = Math.max(mob.getPersistentData().getDouble(BASE_RANGE_KEY), profile.followRange);
                mob.getPersistentData().putDouble(PROFILE_RANGE_KEY, configured);
                range.setBaseValue(configured * nightMultiplier(mob, profile));
            }

            if (GOALS_INSTALLED.add(mob)) {
                mob.goalSelector.addGoal(3, new NoiseDiversionGoal(mob, 1.08D));
            }
        }

        @SubscribeEvent
        public void onLivingTick(LivingEvent.LivingTickEvent event) {
            if (event.getEntity().level().isClientSide()) return;
            if (event.getEntity() instanceof Player player) {
                applyWetlandMovement(player);
                return;
            }
            if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 20 != 0) return;

            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null) return;
            PredatorProfile profile = profileFor(id.toString());
            if (profile == null) return;

            if (APEX_IDS.get().contains(id.toString())) {
                tryBreakWoodenObstacle(mob);
            }

            AttributeInstance range = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (range != null && mob.getPersistentData().contains(PROFILE_RANGE_KEY)) {
                range.setBaseValue(mob.getPersistentData().getDouble(PROFILE_RANGE_KEY) * nightMultiplier(mob, profile));
            }
        }

        @SubscribeEvent
        public void onSnowballImpact(ProjectileImpactEvent event) {
            if (!(event.getProjectile() instanceof Snowball snowball)
                    || !(snowball.getOwner() instanceof Player)
                    || !(snowball.level() instanceof ServerLevel level)) return;

            NoiseStore.add(level, event.getRayTraceResult().getLocation(),
                    DECOY_RADIUS.get(), DECOY_DURATION.get(), DECOY_MAX_INVESTIGATORS.get());
        }

        @SubscribeEvent
        public void onLevelTick(TickEvent.LevelTickEvent event) {
            if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
                NoiseStore.tick(level);
            }
        }

        private static void tryBreakWoodenObstacle(Mob mob) {
            if (!(mob.getTarget() instanceof Player target)
                    || mob.distanceToSqr(target) > 144.0D
                    || mob.hasLineOfSight(target)
                    || !mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                mob.getPersistentData().remove(BREAKING_BLOCK_KEY);
                mob.getPersistentData().remove(BREAK_PROGRESS_KEY);
                return;
            }

            BlockHitResult hit = mob.level().clip(new ClipContext(
                    mob.getEyePosition(), target.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
            if (hit.getType() != HitResult.Type.BLOCK) {
                mob.getPersistentData().remove(BREAKING_BLOCK_KEY);
                mob.getPersistentData().remove(BREAK_PROGRESS_KEY);
                return;
            }

            BlockPos blockPos = hit.getBlockPos();
            BlockState state = mob.level().getBlockState(blockPos);
            if (!state.is(BlockTags.LOGS)
                    && !state.is(BlockTags.PLANKS)
                    && !state.is(BlockTags.WOODEN_DOORS)
                    && !state.is(BlockTags.WOODEN_TRAPDOORS)
                    && !state.is(BlockTags.WOODEN_FENCES)) {
                mob.getPersistentData().remove(BREAKING_BLOCK_KEY);
                mob.getPersistentData().remove(BREAK_PROGRESS_KEY);
                return;
            }

            CompoundTag data = mob.getPersistentData();
            if (!data.contains(BREAKING_BLOCK_KEY) || data.getLong(BREAKING_BLOCK_KEY) != blockPos.asLong()) {
                data.putLong(BREAKING_BLOCK_KEY, blockPos.asLong());
                data.putInt(BREAK_PROGRESS_KEY, 0);
            }

            int progress = data.getInt(BREAK_PROGRESS_KEY) + 1;
            data.putInt(BREAK_PROGRESS_KEY, progress);
            mob.level().playSound(null, blockPos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS,
                    0.85F, 0.75F + mob.getRandom().nextFloat() * 0.2F);

            if (progress >= 4) {
                mob.level().destroyBlock(blockPos, true, mob);
                data.remove(BREAKING_BLOCK_KEY);
                data.remove(BREAK_PROGRESS_KEY);
            }
        }

        private static void applyWetlandMovement(Player player) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;

            BlockPos pos = player.blockPosition();
            boolean wetland = player.level().getBiome(pos).unwrapKey().map(key -> {
                String path = key.location().getPath();
                return path.contains("swamp") || path.contains("marsh") || path.contains("bog") || path.equals("pebas");
            }).orElse(false);
            if (!wetland) return;

            if (player.isInWater()) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x * SWAMP_WATER_FACTOR.get(), velocity.y, velocity.z * SWAMP_WATER_FACTOR.get());
            }

            BlockState ground = player.level().getBlockState(pos.below());
            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(ground.getBlock());
            if (player.onGround() && blockId != null && isSoftWetlandGround(blockId)) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x * SWAMP_MUD_FACTOR.get(), velocity.y, velocity.z * SWAMP_MUD_FACTOR.get());
                if (player.isSprinting()) player.setSprinting(false);
            }
        }

        private static boolean isSoftWetlandGround(ResourceLocation id) {
            String path = id.getPath();
            return path.equals("mud") || path.equals("clay") || path.equals("soul_sand")
                    || path.equals("peat") || path.equals("mangrove_roots")
                    || path.equals("muddy_mangrove_roots");
        }
    }

    private static final class NoiseStore {
        private static final Map<ServerLevel, List<NoisePoint>> ACTIVE = new WeakHashMap<>();

        private static void add(ServerLevel level, Vec3 point, int radius, int duration, int maxInvestigators) {
            List<NoisePoint> points = ACTIVE.computeIfAbsent(level, key -> new ArrayList<>());
            prune(level, points);
            if (points.size() >= 12) points.remove(0);
            points.add(new NoisePoint(UUID.randomUUID(), BlockPos.containing(point).immutable(),
                    level.getGameTime() + duration, radius, maxInvestigators));
        }

        private static Optional<NoisePoint> nearest(ServerLevel level, Vec3 origin) {
            List<NoisePoint> points = ACTIVE.get(level);
            if (points == null) return Optional.empty();
            prune(level, points);
            return points.stream().filter(NoisePoint::hasRoom)
                    .filter(point -> origin.distanceToSqr(Vec3.atCenterOf(point.position)) <= (double) point.radius * point.radius)
                    .min(Comparator.comparingDouble(point -> origin.distanceToSqr(Vec3.atCenterOf(point.position))));
        }

        private static boolean claim(ServerLevel level, UUID noiseId, UUID mobId) {
            NoisePoint point = find(level, noiseId);
            return point != null && point.claim(mobId);
        }

        private static boolean active(ServerLevel level, UUID noiseId) {
            return find(level, noiseId) != null;
        }

        private static void release(ServerLevel level, UUID noiseId, UUID mobId) {
            NoisePoint point = find(level, noiseId);
            if (point != null) point.investigators.remove(mobId);
        }

        private static NoisePoint find(ServerLevel level, UUID id) {
            List<NoisePoint> points = ACTIVE.get(level);
            if (points == null) return null;
            prune(level, points);
            return points.stream().filter(point -> point.id.equals(id)).findFirst().orElse(null);
        }

        private static void tick(ServerLevel level) {
            List<NoisePoint> points = ACTIVE.get(level);
            if (points == null) return;
            prune(level, points);
            if (points.isEmpty()) ACTIVE.remove(level);
        }

        private static void prune(ServerLevel level, List<NoisePoint> points) {
            points.removeIf(point -> point.expiresAt <= level.getGameTime());
        }
    }

    private static final class NoisePoint {
        private final UUID id;
        private final BlockPos position;
        private final long expiresAt;
        private final int radius;
        private final int maxInvestigators;
        private final Set<UUID> investigators = new HashSet<>();

        private NoisePoint(UUID id, BlockPos position, long expiresAt, int radius, int maxInvestigators) {
            this.id = id;
            this.position = position;
            this.expiresAt = expiresAt;
            this.radius = radius;
            this.maxInvestigators = maxInvestigators;
        }

        private boolean hasRoom() {
            return investigators.size() < maxInvestigators;
        }

        private boolean claim(UUID mobId) {
            if (investigators.contains(mobId)) return true;
            if (!hasRoom()) return false;
            investigators.add(mobId);
            return true;
        }
    }

    private static final class NoiseDiversionGoal extends Goal {
        private final Mob mob;
        private final double speed;
        private UUID noiseId;
        private Vec3 destination;
        private int repathDelay;

        private NoiseDiversionGoal(Mob mob, double speed) {
            this.mob = mob;
            this.speed = speed;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel level) || mob.isNoAi()
                    || mob.isPassenger() || mob.getTarget() != null) return false;

            Optional<NoisePoint> noise = NoiseStore.nearest(level, mob.position());
            if (noise.isEmpty()) return false;

            NoisePoint point = noise.get();
            Vec3 target = Vec3.atCenterOf(point.position);
            if (mob.distanceToSqr(target) < 9.0D || !NoiseStore.claim(level, point.id, mob.getUUID())) return false;

            noiseId = point.id;
            destination = target;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (!(mob.level() instanceof ServerLevel level) || noiseId == null || destination == null) return false;
            return mob.getTarget() == null && NoiseStore.active(level, noiseId)
                    && mob.distanceToSqr(destination) > 4.0D;
        }

        @Override
        public void start() {
            repathDelay = 0;
            moveToNoise();
        }

        @Override
        public void tick() {
            if (destination == null) return;
            mob.getLookControl().setLookAt(destination.x, destination.y, destination.z);
            if (--repathDelay <= 0) {
                repathDelay = 10;
                moveToNoise();
            }
        }

        @Override
        public void stop() {
            if (mob.level() instanceof ServerLevel level && noiseId != null) {
                NoiseStore.release(level, noiseId, mob.getUUID());
            }
            mob.getNavigation().stop();
            noiseId = null;
            destination = null;
        }

        private void moveToNoise() {
            if (destination != null && mob.getTarget() == null) {
                mob.getNavigation().moveTo(destination.x, destination.y, destination.z, speed);
            }
        }
    }
}
