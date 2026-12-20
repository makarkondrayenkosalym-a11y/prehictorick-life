package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.saveddata.SavedData;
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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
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
    private static final ForgeConfigSpec.BooleanValue FLOOD_EVENTS_ENABLED;
    private static final ForgeConfigSpec.IntValue FLOOD_RAIN_REQUIRED_TICKS;
    private static final ForgeConfigSpec.IntValue FLOOD_CHANCE_PERCENT;
    private static final ForgeConfigSpec.IntValue FLOOD_WARNING_TICKS;
    private static final ForgeConfigSpec.IntValue FLOOD_MIN_DURATION_DAYS;
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_DURATION_DAYS;
    private static final ForgeConfigSpec.IntValue FLOOD_COOLDOWN_DAYS;
    private static final ForgeConfigSpec.DoubleValue FLOOD_PREDATOR_PRESSURE;
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_RISE;
    private static final ForgeConfigSpec.IntValue FLOOD_CATASTROPHIC_CHANCE;
    private static final ForgeConfigSpec.IntValue FLOOD_SEVERE_CHANCE;
    private static final ForgeConfigSpec.IntValue FLOOD_RADIUS;
    private static final ForgeConfigSpec.IntValue FLOOD_SEARCH_RADIUS;
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_BLOCKS;
    private static final ForgeConfigSpec.IntValue FLOOD_WORK_PER_TICK;
    private static final ForgeConfigSpec.BooleanValue FLOOD_WILDLIFE_ATTRACTION_ENABLED;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_RADIUS;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_INTERVAL;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_DURATION;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_INVESTIGATORS;
    private static final ForgeConfigSpec.BooleanValue ATMOSPHERE_ENABLED;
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

        CONFIG_BUILDER.push("flood_events");
        FLOOD_EVENTS_ENABLED = CONFIG_BUILDER.comment("Enable persistent storm warnings and increased predator pressure in low-lying wetlands during severe rain.")
                .define("floodEventsEnabled", true);
        FLOOD_RAIN_REQUIRED_TICKS = CONFIG_BUILDER.comment("Continuous rain ticks required before a storm can trigger a flood warning.")
                .defineInRange("rainTicksBeforeFloodWarning", 6000, 1200, 240000);
        FLOOD_CHANCE_PERCENT = CONFIG_BUILDER.comment("Chance for a qualifying rainstorm to trigger a flood warning.")
                .defineInRange("floodWarningChancePercent", 35, 0, 100);
        FLOOD_WARNING_TICKS = CONFIG_BUILDER.comment("Warning lead time in ticks before the dangerous storm phase begins.")
                .defineInRange("floodWarningLeadTimeTicks", 2400, 200, 24000);
        FLOOD_MIN_DURATION_DAYS = CONFIG_BUILDER.defineInRange("minimumFloodDangerDays", 1, 1, 10);
        FLOOD_MAX_DURATION_DAYS = CONFIG_BUILDER.defineInRange("maximumFloodDangerDays", 2, 1, 10);
        FLOOD_COOLDOWN_DAYS = CONFIG_BUILDER.defineInRange("floodEventCooldownDays", 6, 1, 30);
        FLOOD_PREDATOR_PRESSURE = CONFIG_BUILDER.comment("Follow-range multiplier for configured predators near the active flood zone.")
                .defineInRange("floodSeasonPredatorPressureMultiplier", 1.25D, 1.0D, 2.0D);
        FLOOD_MAX_RISE = CONFIG_BUILDER.comment("Hard maximum flood rise in blocks. Catastrophic events can reach this value, but are rare.")
                .defineInRange("maximumFloodRiseBlocks", 20, 1, 20);
        FLOOD_CATASTROPHIC_CHANCE = CONFIG_BUILDER.comment("Chance (percent) that a flood is catastrophic, with a rise between 12 blocks and the configured maximum.")
                .defineInRange("catastrophicFloodChancePercent", 3, 0, 20);
        FLOOD_SEVERE_CHANCE = CONFIG_BUILDER.comment("Chance (percent) after the catastrophic roll that a flood is severe, with a rise of about 5-9 blocks.")
                .defineInRange("severeFloodChancePercent", 17, 0, 60);
        FLOOD_RADIUS = CONFIG_BUILDER.comment("Maximum horizontal radius of the temporary flood front around its chosen water source.")
                .defineInRange("floodRadiusBlocks", 28, 8, 64);
        FLOOD_SEARCH_RADIUS = CONFIG_BUILDER.comment("How far from an online player a natural water source may be selected as the flood origin.")
                .defineInRange("floodSourceSearchRadius", 24, 8, 64);
        FLOOD_MAX_BLOCKS = CONFIG_BUILDER.comment("Safety cap on the number of blocks journaled and changed by one flood. Limits lag and save-file growth.")
                .defineInRange("maximumFloodChangedBlocks", 12000, 256, 40000);
        FLOOD_WORK_PER_TICK = CONFIG_BUILDER.comment("Maximum flood or restoration block changes processed per server tick.")
                .defineInRange("floodBlockChangesPerTick", 12, 1, 64);
        FLOOD_WILDLIFE_ATTRACTION_ENABLED = CONFIG_BUILDER.comment("Let nearby configured predators investigate recurring flood-water noise. This does not spawn mobs or redirect an active attacker.")
                .define("floodAttractsNearbyWildlife", true);
        FLOOD_WILDLIFE_ATTRACTION_RADIUS = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionRadius", 56, 16, 128);
        FLOOD_WILDLIFE_ATTRACTION_INTERVAL = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionIntervalTicks", 1200, 200, 6000);
        FLOOD_WILDLIFE_ATTRACTION_DURATION = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionDurationTicks", 1800, 200, 10000);
        FLOOD_WILDLIFE_INVESTIGATORS = CONFIG_BUILDER.defineInRange("maxWildlifeInvestigatorsPerFloodNoise", 3, 1, 8);
        ATMOSPHERE_ENABLED = CONFIG_BUILDER.comment("Enable local client fog during stormy nights, forests and wetlands.")
                .define("atmosphereFogEnabled", true);
        CONFIG_BUILDER.pop();
        CONFIG = CONFIG_BUILDER.build();
    }

    private static final String BASE_RANGE_KEY = "prehistoric_survival_base_follow_range";
    private static final String PROFILE_RANGE_KEY = "prehistoric_survival_profile_follow_range";
    private static final String BREAKING_BLOCK_KEY = "prehistoric_survival_breaking_block";
    private static final String BREAK_PROGRESS_KEY = "prehistoric_survival_break_progress";
    private static final Set<Mob> GOALS_INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());

    public static boolean isAtmosphereEnabled() {
        return ATMOSPHERE_ENABLED.get();
    }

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
        return dayRamp * nightRamp * FloodEventManager.predatorPressureMultiplier(mob);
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
        public void onFloodFluidPlacement(BlockEvent.FluidPlaceBlockEvent event) {
            FloodEventManager.onFluidPlacement(event);
        }

        @SubscribeEvent
        public void onBucketInteraction(PlayerInteractEvent.RightClickBlock event) {
            if (!(event.getEntity().level() instanceof ServerLevel level)) return;
            BlockPos clicked = event.getPos();
            FloodEventManager.markPlayerInteraction(level, clicked);
            if (!event.getItemStack().is(Items.BUCKET) && !event.getItemStack().is(Items.WATER_BUCKET)) return;
            Direction face = event.getFace();
            if (face == null) return;
            FloodEventManager.markPlayerBucketInteraction(level, clicked, clicked.relative(face));
        }

        @SubscribeEvent
        public void onPlayerBreakFloodBlock(BlockEvent.BreakEvent event) {
            if (event.getPlayer().level() instanceof ServerLevel level) {
                FloodEventManager.markPlayerBlockChange(level, event.getPos());
            }
        }

        @SubscribeEvent
        public void onPlayerPlaceFloodBlock(BlockEvent.EntityPlaceEvent event) {
            if (event.getEntity() instanceof Player player && player.level() instanceof ServerLevel level) {
                FloodEventManager.markPlayerBlockChange(level, event.getPos());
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
                FloodEventManager.tick(level);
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
                return path.contains("swamp") || path.contains("marsh") || path.contains("bog")
                        || path.contains("fen") || path.contains("mire") || path.contains("mangrove")
                        || path.contains("wetland") || path.equals("pebas");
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


    /**
     * Persistent, bounded and reversible flood events.
     *
     * Water is only placed into air, replaceable vegetation and waterloggable
     * passages. Solid house walls and block entities are preserved. Every
     * changed state is journaled in SavedData and only restored if the block
     * still matches the flood-owned state. Unloaded chunks are never forced.
     */
    private static final class FloodEventManager {
        private static final String DATA_ID = "prehistoric_survival_flood_event";
        private static final int IDLE = 0;
        private static final int WARNING = 1;
        private static final int ACTIVE = 2;
        private static final int RESTORING = 3;

        private static FloodData data(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(FloodData::load, FloodData::new, DATA_ID);
        }

        private static void tick(ServerLevel level) {
            if (!level.dimension().equals(Level.OVERWORLD)) return;

            FloodData data = data(level);
            long now = level.getGameTime();

            if (now % 20L == 0L) {
                tickWeather(level, data, now);
            }

            if (data.stage == ACTIVE) {
                if (FLOOD_WILDLIFE_ATTRACTION_ENABLED.get()
                        && now % FLOOD_WILDLIFE_ATTRACTION_INTERVAL.get() == 0L) {
                    NoiseStore.add(level, Vec3.atCenterOf(BlockPos.of(data.floodOrigin)),
                            FLOOD_WILDLIFE_ATTRACTION_RADIUS.get(),
                            FLOOD_WILDLIFE_ATTRACTION_DURATION.get(),
                            FLOOD_WILDLIFE_INVESTIGATORS.get());
                }
                processFloodFront(level, data);
                if (now >= data.eventEndsAt) {
                    beginRestoration(level, data, "Вода начинает отступать. Растительность и временно затопленные места будут постепенно восстановлены.");
                }
            } else if (data.stage == RESTORING) {
                processRestoration(level, data);
            }
        }

        private static void tickWeather(ServerLevel level, FloodData data, long now) {
            if (!FLOOD_EVENTS_ENABLED.get()) {
                if (data.stage == WARNING) {
                    data.stage = IDLE;
                    data.rainTicks = 0;
                    data.attemptedDuringStorm = false;
                    data.setDirty();
                } else if (data.stage == ACTIVE) {
                    beginRestoration(level, data, "События наводнений отключены. Начинается безопасное восстановление затопленной области.");
                }
                return;
            }

            if (data.stage == IDLE) {
                if (!level.isRaining()) {
                    if (data.rainTicks != 0 || data.attemptedDuringStorm) {
                        data.rainTicks = 0;
                        data.attemptedDuringStorm = false;
                        data.setDirty();
                    }
                    return;
                }

                data.rainTicks = Math.min(FLOOD_RAIN_REQUIRED_TICKS.get(), data.rainTicks + 20);
                if (!data.attemptedDuringStorm
                        && now >= data.nextAllowedAt
                        && data.rainTicks >= FLOOD_RAIN_REQUIRED_TICKS.get()) {
                    data.attemptedDuringStorm = true;
                    if (level.random.nextInt(100) < FLOOD_CHANCE_PERCENT.get()) {
                        data.stage = WARNING;
                        data.warningEndsAt = now + FLOOD_WARNING_TICKS.get();
                        announce(level, "Предупреждение о наводнении: ливень затянулся. В низинах может резко подняться вода. Ищите возвышенность.");
                    }
                }
                data.setDirty();
                return;
            }

            if (data.stage == WARNING && now >= data.warningEndsAt) {
                startFlood(level, data, now);
            }
        }

        private static void startFlood(ServerLevel level, FloodData data, long now) {
            BlockPos source = findWaterSourceNearPlayers(level);
            if (source == null) {
                data.stage = IDLE;
                data.nextAllowedAt = now + 3L * 24000L;
                data.rainTicks = 0;
                data.attemptedDuringStorm = true;
                data.setDirty();
                announce(level, "Ливень ослабевает, но рядом не нашлось подходящей реки или водоёма для сильного разлива.");
                return;
            }

            int rise = rollFloodRise(level);
            int maximumY = level.getMaxBuildHeight() - 3;
            data.centerX = source.getX();
            data.centerZ = source.getZ();
            data.sourceY = source.getY();
            data.floodOrigin = source.asLong();
            data.minimumFloodY = Math.max(level.getMinBuildHeight() + 1, source.getY() - 10);
            data.maximumFloodY = Math.min(maximumY, source.getY() + rise);
            data.radius = FLOOD_RADIUS.get();
            data.pending.clear();
            data.visited.clear();
            data.changedBlocks.clear();
            data.playerTouched.clear();
            data.restorationQueue.clear();

            long seed = source.asLong();
            data.pending.addLast(seed);
            data.visited.add(seed);
            data.floodBuilding = true;
            data.stage = ACTIVE;

            int minimumDays = FLOOD_MIN_DURATION_DAYS.get();
            int maximumDays = Math.max(minimumDays, FLOOD_MAX_DURATION_DAYS.get());
            int durationDays;
            if (rise >= 12) {
                durationDays = Math.max(2, minimumDays + level.random.nextInt(maximumDays - minimumDays + 1));
            } else if (rise >= 5) {
                durationDays = minimumDays + level.random.nextInt(maximumDays - minimumDays + 1);
            } else {
                durationDays = minimumDays;
            }
            data.eventEndsAt = now + durationDays * 24000L;
            data.setDirty();

            announce(level, "НАВОДНЕНИЕ! Вода поднимается примерно на " + rise + " блок(а/ов). Найдите высокий участок и не оставайтесь в низине.");
            level.playSound(null, source, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.85F, 0.72F);
        }

        private static int rollFloodRise(ServerLevel level) {
            int maximum = FLOOD_MAX_RISE.get();
            if (maximum <= 1) return 1;

            int catastrophicChance = FLOOD_CATASTROPHIC_CHANCE.get();
            int severeChance = FLOOD_SEVERE_CHANCE.get();
            int roll = level.random.nextInt(100);

            if (roll < catastrophicChance) {
                int minimumCatastrophic = Math.min(12, maximum);
                return minimumCatastrophic + level.random.nextInt(maximum - minimumCatastrophic + 1);
            }

            if (roll < catastrophicChance + severeChance) {
                int minimumSevere = Math.min(5, maximum);
                int maximumSevere = Math.min(9, maximum);
                return minimumSevere + level.random.nextInt(maximumSevere - minimumSevere + 1);
            }

            return 1 + level.random.nextInt(Math.min(3, maximum));
        }

        private static BlockPos findWaterSourceNearPlayers(ServerLevel level) {
            List<? extends Player> players = new ArrayList<>(level.players());
            if (players.isEmpty()) return null;

            int searchRadius = FLOOD_SEARCH_RADIUS.get();
            int searchRadiusSqr = searchRadius * searchRadius;
            int startIndex = level.random.nextInt(players.size());

            for (int playerOffset = 0; playerOffset < players.size(); playerOffset++) {
                Player player = players.get((startIndex + playerOffset) % players.size());
                if (!player.isAlive()) continue;

                BlockPos origin = player.blockPosition();
                int minY = Math.max(level.getMinBuildHeight() + 1, origin.getY() - 12);
                int maxY = Math.min(level.getMaxBuildHeight() - 2, origin.getY() + 2);
                BlockPos best = null;
                double bestScore = Double.MAX_VALUE;
                BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

                for (int dx = -searchRadius; dx <= searchRadius; dx++) {
                    for (int dz = -searchRadius; dz <= searchRadius; dz++) {
                        int horizontalDistanceSqr = dx * dx + dz * dz;
                        if (horizontalDistanceSqr > searchRadiusSqr) continue;

                        int x = origin.getX() + dx;
                        int z = origin.getZ() + dz;
                        for (int y = minY; y <= maxY; y++) {
                            cursor.set(x, y, z);
                            if (!level.hasChunkAt(cursor)) continue;

                            BlockState state = level.getBlockState(cursor);
                            if (!state.getFluidState().is(FluidTags.WATER)
                                    || !state.getFluidState().isSource()
                                    || (!level.getBlockState(cursor.above()).isAir()
                                    && !level.getBlockState(cursor.above()).canBeReplaced())) {
                                continue;
                            }

                            int connectedWater = 0;
                            for (Direction direction : Direction.Plane.HORIZONTAL) {
                                if (level.getBlockState(cursor.relative(direction)).getFluidState().is(FluidTags.WATER)) {
                                    connectedWater++;
                                }
                            }
                            if (connectedWater == 0) continue;

                            double verticalDistance = (double) y - origin.getY();
                            double score = horizontalDistanceSqr
                                    + verticalDistance * verticalDistance * 2.5D
                                    - connectedWater * 18.0D;

                            String biome = level.getBiome(cursor).unwrapKey()
                                    .map(key -> key.location().getPath()).orElse("");
                            if (isWaterwayBiome(biome)) score -= 90.0D;

                            if (score < bestScore) {
                                bestScore = score;
                                best = cursor.immutable();
                            }
                        }
                    }
                }

                if (best != null) return best;
            }
            return null;
        }

        private static boolean isWaterwayBiome(String path) {
            return path.contains("river") || path.contains("ocean") || path.contains("beach")
                    || path.contains("lake") || path.contains("swamp") || path.contains("marsh")
                    || path.contains("bog") || path.contains("fen") || path.contains("pebas");
        }

        private static void processFloodFront(ServerLevel level, FloodData data) {
            if (!data.floodBuilding || data.pending.isEmpty()) {
                if (data.floodBuilding) {
                    data.floodBuilding = false;
                    data.setDirty();
                    announce(level, "Волна достигла своего предела. Вода останется на этой территории до спада наводнения.");
                }
                return;
            }

            int changes = 0;
            int inspected = 0;
            int workLimit = FLOOD_WORK_PER_TICK.get();
            int inspectionLimit = workLimit * 8;

            while (!data.pending.isEmpty() && changes < workLimit && inspected < inspectionLimit) {
                long packed = data.pending.removeFirst();
                inspected++;
                BlockPos pos = BlockPos.of(packed);
                if (!isInsideFloodBounds(data, pos)) continue;

                if (!level.hasChunkAt(pos)) {
                    data.pending.addLast(packed);
                    continue;
                }

                BlockState state = level.getBlockState(pos);
                if (state.getFluidState().is(FluidTags.WATER)) {
                    enqueueNeighbors(data, pos);
                    continue;
                }

                if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN)) {
                    enqueueNeighbors(data, pos);
                    continue;
                }

                if (state.getBlock() instanceof TrapDoorBlock && state.getValue(TrapDoorBlock.OPEN)) {
                    enqueueNeighbors(data, pos);
                    continue;
                }

                if (state.getBlock() instanceof FenceGateBlock && state.getValue(FenceGateBlock.OPEN)) {
                    enqueueNeighbors(data, pos);
                    continue;
                }

                if (state.getBlock() instanceof DoorBlock
                        && state.is(BlockTags.WOODEN_DOORS)
                        && !state.getValue(DoorBlock.OPEN)) {
                    int opened = openWoodenDoor(level, data, pos, state);
                    if (opened > 0) {
                        changes += opened;
                        enqueueNeighbors(data, pos);
                        enqueueNeighbors(data, state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                                ? pos.above() : pos.below());
                    }
                    continue;
                }

                if (state.getBlock() instanceof TrapDoorBlock
                        && state.is(BlockTags.WOODEN_TRAPDOORS)
                        && !state.getValue(TrapDoorBlock.OPEN)) {
                    BlockState opened = state.setValue(TrapDoorBlock.OPEN, true);
                    if (data.recordAndSet(level, pos, state, opened)) {
                        changes++;
                        enqueueNeighbors(data, pos);
                    }
                    continue;
                }

                if (state.getBlock() instanceof FenceGateBlock && !state.getValue(FenceGateBlock.OPEN)) {
                    BlockState opened = state.setValue(FenceGateBlock.OPEN, true);
                    if (data.recordAndSet(level, pos, state, opened)) {
                        changes++;
                        enqueueNeighbors(data, pos);
                    }
                    continue;
                }

                if (level.getBlockEntity(pos) != null || isClosedBarrier(state)) continue;

                BlockState floodedState = null;
                if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    if (!state.getValue(BlockStateProperties.WATERLOGGED)) {
                        floodedState = state.setValue(BlockStateProperties.WATERLOGGED, true);
                    } else {
                        enqueueNeighbors(data, pos);
                        continue;
                    }
                } else if (state.isAir()
                        || (state.canBeReplaced() && !state.is(BlockTags.TALL_FLOWERS))
                        || state.is(BlockTags.SAPLINGS)
                        || state.is(BlockTags.SMALL_FLOWERS)
                        || state.getBlock() instanceof CropBlock) {
                    floodedState = Blocks.WATER.defaultBlockState();
                }

                if (floodedState == null) continue;
                if (data.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()) {
                    data.pending.clear();
                    break;
                }

                if (data.recordAndSet(level, pos, state, floodedState)) {
                    changes++;
                    enqueueNeighbors(data, pos);
                }
            }

            if (data.pending.isEmpty() || data.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()) {
                data.pending.clear();
                data.floodBuilding = false;
                announce(level, "Подъём воды достиг предела затопленной зоны. Укрывайтесь выше уровня воды.");
            }
            if (inspected > 0) data.setDirty();
        }

        private static int openWoodenDoor(ServerLevel level, FloodData data, BlockPos clickedPos, BlockState clickedState) {
            BlockPos lowerPos = clickedState.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                    ? clickedPos : clickedPos.below();
            BlockPos upperPos = lowerPos.above();
            if (!level.hasChunkAt(lowerPos) || !level.hasChunkAt(upperPos)) return 0;

            BlockState lower = level.getBlockState(lowerPos);
            BlockState upper = level.getBlockState(upperPos);
            if (!(lower.getBlock() instanceof DoorBlock)
                    || lower.getBlock() != upper.getBlock()
                    || lower.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER
                    || upper.getValue(DoorBlock.HALF) != DoubleBlockHalf.UPPER
                    || !lower.is(BlockTags.WOODEN_DOORS)
                    || !upper.is(BlockTags.WOODEN_DOORS)) {
                return 0;
            }

            int requiredSlots = (data.changedBlocks.containsKey(lowerPos.asLong()) ? 0 : 1)
                    + (data.changedBlocks.containsKey(upperPos.asLong()) ? 0 : 1);
            if (data.changedBlocks.size() + requiredSlots > FLOOD_MAX_BLOCKS.get()) return 0;

            BlockState openedLower = lower.setValue(DoorBlock.OPEN, true);
            BlockState openedUpper = upper.setValue(DoorBlock.OPEN, true);
            if (!data.recordAndSet(level, lowerPos, lower, openedLower)) return 0;
            if (!data.recordAndSet(level, upperPos, upper, openedUpper)) {
                level.setBlock(lowerPos, lower, 3);
                data.changedBlocks.remove(lowerPos.asLong());
                data.setDirty();
                return 0;
            }
            data.setDirty();
            return 2;
        }

        private static boolean isClosedBarrier(BlockState state) {
            if (state.getBlock() instanceof DoorBlock) {
                return !state.is(BlockTags.WOODEN_DOORS) && !state.getValue(DoorBlock.OPEN);
            }
            if (state.getBlock() instanceof TrapDoorBlock) {
                return !state.is(BlockTags.WOODEN_TRAPDOORS) && !state.getValue(TrapDoorBlock.OPEN);
            }
            if (state.getBlock() instanceof FenceGateBlock) {
                return false;
            }
            return false;
        }

        private static void enqueueNeighbors(FloodData data, BlockPos pos) {
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!isInsideFloodBounds(data, next)) continue;
                long packed = next.asLong();
                if (data.visited.size() >= FLOOD_MAX_BLOCKS.get() * 8 && !data.visited.contains(packed)) {
                    continue;
                }
                if (data.visited.add(packed)) {
                    data.pending.addLast(packed);
                }
            }
        }

        private static boolean isInsideFloodBounds(FloodData data, BlockPos pos) {
            if (pos.getY() < data.minimumFloodY || pos.getY() > data.maximumFloodY) return false;
            long dx = (long) pos.getX() - data.centerX;
            long dz = (long) pos.getZ() - data.centerZ;
            return dx * dx + dz * dz <= (long) data.radius * data.radius;
        }

        private static void beginRestoration(ServerLevel level, FloodData data, String message) {
            if (data.stage == RESTORING) return;

            data.stage = RESTORING;
            data.floodBuilding = false;
            data.pending.clear();
            data.restorationQueue.clear();

            List<Long> positions = new ArrayList<>(data.changedBlocks.keySet());
            for (int i = positions.size() - 1; i >= 0; i--) {
                data.restorationQueue.addLast(positions.get(i));
            }

            data.setDirty();
            announce(level, message);
        }

        private static void processRestoration(ServerLevel level, FloodData data) {
            if (data.restorationQueue.isEmpty()) {
                finishRestoration(level, data);
                return;
            }

            int processed = 0;
            int inspected = 0;
            int workLimit = FLOOD_WORK_PER_TICK.get();
            int inspectionLimit = workLimit * 8;

            while (!data.restorationQueue.isEmpty() && processed < workLimit && inspected < inspectionLimit) {
                long packed = data.restorationQueue.removeFirst();
                inspected++;
                FloodBlockRecord record = data.changedBlocks.get(packed);
                if (record == null) continue;

                BlockPos pos = BlockPos.of(packed);
                if (!level.hasChunkAt(pos)) {
                    data.restorationQueue.addLast(packed);
                    continue;
                }

                BlockState current = level.getBlockState(pos);
                boolean playerTouched = data.playerTouched.contains(packed);
                boolean stillFloodOwned = current.equals(record.expectedState)
                        || (current.getBlock() == record.expectedState.getBlock()
                        && record.expectedState.getFluidState().is(FluidTags.WATER)
                        && current.getFluidState().is(FluidTags.WATER));

                if (!playerTouched && stillFloodOwned) {
                    level.setBlock(pos, record.originalState, 3);
                }

                data.changedBlocks.remove(packed);
                data.playerTouched.remove(packed);
                processed++;
            }

            if (inspected > 0) data.setDirty();
            if (data.restorationQueue.isEmpty() && data.changedBlocks.isEmpty()) {
                finishRestoration(level, data);
            }
        }

        private static void finishRestoration(ServerLevel level, FloodData data) {
            if (!data.changedBlocks.isEmpty()) {
                data.restorationQueue.clear();
                List<Long> remaining = new ArrayList<>(data.changedBlocks.keySet());
                for (int i = remaining.size() - 1; i >= 0; i--) {
                    data.restorationQueue.addLast(remaining.get(i));
                }
                data.setDirty();
                return;
            }

            data.stage = IDLE;
            data.rainTicks = 0;
            data.attemptedDuringStorm = true;
            data.nextAllowedAt = level.getGameTime() + FLOOD_COOLDOWN_DAYS.get() * 24000L;
            data.pending.clear();
            data.visited.clear();
            data.playerTouched.clear();
            data.restorationQueue.clear();
            data.floodBuilding = false;
            data.centerX = 0;
            data.centerZ = 0;
            data.floodOrigin = 0L;
            data.sourceY = 0;
            data.minimumFloodY = 0;
            data.maximumFloodY = 0;
            data.radius = 0;
            data.eventEndsAt = 0L;
            data.setDirty();
            announce(level, "Вода отступила. Все нетронутые игроком растения и блоки, смытые наводнением, восстановлены.");
        }

        private static void onFluidPlacement(BlockEvent.FluidPlaceBlockEvent event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;
            FloodData data = data(level);
            BlockPos pos = event.getPos();
            BlockPos source = event.getLiquidPos();
            long sourcePacked = source.asLong();
            long destinationPacked = pos.asLong();
            boolean sourceInside = isInsideFloodBounds(data, source);
            boolean destinationInside = isInsideFloodBounds(data, pos);
            boolean sourceOwnedByFlood = !data.playerTouched.contains(sourcePacked)
                    && (sourcePacked == data.floodOrigin || data.changedBlocks.containsKey(sourcePacked));

            if (data.stage == RESTORING) {
                if (sourceOwnedByFlood && event.getNewState().getFluidState().is(FluidTags.WATER)) {
                    event.setNewState(event.getOriginalState());
                }
                return;
            }

            if (data.stage != ACTIVE || !event.getNewState().getFluidState().is(FluidTags.WATER)) return;
            if (!sourceOwnedByFlood) return;

            if (!destinationInside) {
                event.setNewState(event.getOriginalState());
                return;
            }
            if (!sourceInside || data.changedBlocks.containsKey(destinationPacked)) return;
            if (level.getBlockEntity(pos) != null || data.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()) {
                event.setNewState(event.getOriginalState());
                return;
            }

            BlockState original = event.getOriginalState();
            data.changedBlocks.put(destinationPacked, new FloodBlockRecord(original, event.getNewState()));
            data.setDirty();
        }

        private static void markPlayerInteraction(ServerLevel level, BlockPos pos) {
            FloodData data = data(level);
            if (data.stage != ACTIVE && data.stage != RESTORING) return;
            boolean changed = false;
            BlockPos lowerOrUpper = pos.above();
            BlockPos otherHalf = pos.below();
            long clicked = pos.asLong();
            long above = lowerOrUpper.asLong();
            long below = otherHalf.asLong();
            if (data.changedBlocks.containsKey(clicked)) changed |= data.playerTouched.add(clicked);
            if (data.changedBlocks.containsKey(above)) changed |= data.playerTouched.add(above);
            if (data.changedBlocks.containsKey(below)) changed |= data.playerTouched.add(below);
            if (changed) data.setDirty();
        }

        private static void markPlayerBlockChange(ServerLevel level, BlockPos pos) {
            FloodData data = data(level);
            if (data.stage != ACTIVE && data.stage != RESTORING) return;
            long packed = pos.asLong();
            if (data.changedBlocks.containsKey(packed) && data.playerTouched.add(packed)) {
                data.setDirty();
            }
        }

        private static void markPlayerBucketInteraction(ServerLevel level, BlockPos first, BlockPos second) {
            FloodData data = data(level);
            if (data.stage != ACTIVE && data.stage != RESTORING) return;
            long a = first.asLong();
            long b = second.asLong();
            boolean changed = false;
            if (data.changedBlocks.containsKey(a) || a == data.floodOrigin) {
                changed |= data.playerTouched.add(a);
            }
            if (data.changedBlocks.containsKey(b) || b == data.floodOrigin) {
                changed |= data.playerTouched.add(b);
            }
            if (changed) data.setDirty();
        }

        private static double predatorPressureMultiplier(Mob mob) {
            if (!(mob.level() instanceof ServerLevel level)
                    || !level.dimension().equals(Level.OVERWORLD)) {
                return 1.0D;
            }

            FloodData data = data(level);
            if (data.stage != ACTIVE) return 1.0D;

            BlockPos mobPos = mob.blockPosition();
            long dx = (long) mobPos.getX() - data.centerX;
            long dz = (long) mobPos.getZ() - data.centerZ;
            int pressureRadius = data.radius + 16;
            if (dx * dx + dz * dz > (long) pressureRadius * pressureRadius) return 1.0D;
            if (mobPos.getY() > data.maximumFloodY + 12) return 1.0D;
            return FLOOD_PREDATOR_PRESSURE.get();
        }

        private static void announce(ServerLevel level, String message) {
            for (Player player : level.players()) {
                player.displayClientMessage(Component.literal(message), false);
            }
        }

        private record FloodBlockRecord(BlockState originalState, BlockState expectedState) {
        }

        private static final class FloodData extends SavedData {
            private int stage = IDLE;
            private int rainTicks;
            private boolean attemptedDuringStorm;
            private long warningEndsAt;
            private long eventEndsAt;
            private long nextAllowedAt;

            private int centerX;
            private int centerZ;
            private long floodOrigin;
            private int sourceY;
            private int minimumFloodY;
            private int maximumFloodY;
            private int radius;
            private boolean floodBuilding;

            private final ArrayDeque<Long> pending = new ArrayDeque<>();
            private final Set<Long> visited = new HashSet<>();
            private final LinkedHashMap<Long, FloodBlockRecord> changedBlocks = new LinkedHashMap<>();
            private final Set<Long> playerTouched = new HashSet<>();
            private final ArrayDeque<Long> restorationQueue = new ArrayDeque<>();

            private boolean recordAndSet(ServerLevel level, BlockPos pos, BlockState original, BlockState replacement) {
                long packed = pos.asLong();
                if (changedBlocks.containsKey(packed) || level.getBlockEntity(pos) != null) return false;
                changedBlocks.put(packed, new FloodBlockRecord(original, replacement));
                if (!level.setBlock(pos, replacement, 3)) {
                    changedBlocks.remove(packed);
                    return false;
                }
                return true;
            }

            private static FloodData load(CompoundTag tag) {
                FloodData data = new FloodData();
                data.stage = Math.max(IDLE, Math.min(RESTORING, tag.getInt("Stage")));
                data.rainTicks = Math.max(0, tag.getInt("RainTicks"));
                data.attemptedDuringStorm = tag.getBoolean("AttemptedDuringStorm");
                data.warningEndsAt = tag.getLong("WarningEndsAt");
                data.eventEndsAt = tag.getLong("EventEndsAt");
                data.nextAllowedAt = tag.getLong("NextAllowedAt");

                data.centerX = tag.getInt("CenterX");
                data.centerZ = tag.getInt("CenterZ");
                data.floodOrigin = tag.getLong("FloodOrigin");
                data.sourceY = tag.getInt("SourceY");
                data.minimumFloodY = tag.getInt("MinimumFloodY");
                data.maximumFloodY = tag.getInt("MaximumFloodY");
                data.radius = Math.max(0, tag.getInt("Radius"));
                data.floodBuilding = tag.getBoolean("FloodBuilding");

                for (long value : tag.getLongArray("Pending")) data.pending.addLast(value);
                for (long value : tag.getLongArray("Visited")) data.visited.add(value);
                for (long value : tag.getLongArray("PlayerTouched")) data.playerTouched.add(value);
                for (long value : tag.getLongArray("RestorationQueue")) data.restorationQueue.addLast(value);

                if (tag.contains("ChangedBlocks", Tag.TAG_LIST)) {
                    ListTag list = tag.getList("ChangedBlocks", Tag.TAG_COMPOUND);
                    for (int i = 0; i < list.size(); i++) {
                        CompoundTag item = list.getCompound(i);
                        long packed = item.getLong("Pos");
                        BlockState original = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), item.getCompound("Original"));
                        BlockState expected = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), item.getCompound("Expected"));
                        data.changedBlocks.put(packed, new FloodBlockRecord(original, expected));
                    }
                }

                if (data.stage == RESTORING && data.restorationQueue.isEmpty() && !data.changedBlocks.isEmpty()) {
                    List<Long> positions = new ArrayList<>(data.changedBlocks.keySet());
                    for (int i = positions.size() - 1; i >= 0; i--) data.restorationQueue.addLast(positions.get(i));
                }
                return data;
            }

            @Override
            public CompoundTag save(CompoundTag tag) {
                tag.putInt("Stage", stage);
                tag.putInt("RainTicks", rainTicks);
                tag.putBoolean("AttemptedDuringStorm", attemptedDuringStorm);
                tag.putLong("WarningEndsAt", warningEndsAt);
                tag.putLong("EventEndsAt", eventEndsAt);
                tag.putLong("NextAllowedAt", nextAllowedAt);

                tag.putInt("CenterX", centerX);
                tag.putInt("CenterZ", centerZ);
                tag.putLong("FloodOrigin", floodOrigin);
                tag.putInt("SourceY", sourceY);
                tag.putInt("MinimumFloodY", minimumFloodY);
                tag.putInt("MaximumFloodY", maximumFloodY);
                tag.putInt("Radius", radius);
                tag.putBoolean("FloodBuilding", floodBuilding);

                tag.putLongArray("Pending", toLongArray(pending));
                tag.putLongArray("Visited", toLongArray(visited));
                tag.putLongArray("PlayerTouched", toLongArray(playerTouched));
                tag.putLongArray("RestorationQueue", toLongArray(restorationQueue));

                ListTag list = new ListTag();
                for (Map.Entry<Long, FloodBlockRecord> entry : changedBlocks.entrySet()) {
                    CompoundTag item = new CompoundTag();
                    item.putLong("Pos", entry.getKey());
                    item.put("Original", NbtUtils.writeBlockState(entry.getValue().originalState()));
                    item.put("Expected", NbtUtils.writeBlockState(entry.getValue().expectedState()));
                    list.add(item);
                }
                tag.put("ChangedBlocks", list);
                return tag;
            }

            private static long[] toLongArray(Collection<Long> values) {
                long[] result = new long[values.size()];
                int index = 0;
                for (Long value : values) result[index++] = value;
                return result;
            }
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
