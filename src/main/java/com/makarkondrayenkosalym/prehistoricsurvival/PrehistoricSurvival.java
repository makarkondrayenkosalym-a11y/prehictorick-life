package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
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
    private static final ForgeConfigSpec.BooleanValue NIGHT_HUNT_RESPONSES_ENABLED;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_NOISE_THRESHOLD;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_NOISE_WINDOW_TICKS;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_COOLDOWN_TICKS;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_SPAWN_CHANCE;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_MAX_NEARBY_PREDATORS;
    private static final ForgeConfigSpec.IntValue NIGHT_HUNT_GROUP_SIZE;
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
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_TOTAL_BLOCKS;
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_ZONES;
    private static final ForgeConfigSpec.IntValue FLOOD_WORK_PER_TICK;
    private static final ForgeConfigSpec.IntValue FLOOD_WEAK_FENCE_BREAK_CHANCE;
    private static final ForgeConfigSpec.BooleanValue FLOOD_WILDLIFE_ATTRACTION_ENABLED;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_RADIUS;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_INTERVAL;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_ATTRACTION_DURATION;
    private static final ForgeConfigSpec.IntValue FLOOD_WILDLIFE_INVESTIGATORS;
    private static final ForgeConfigSpec.IntValue FLOOD_REFUGEE_GROUP_CHANCE;
    private static final ForgeConfigSpec.IntValue FLOOD_CROCODILE_GROUP_CHANCE;
    private static final ForgeConfigSpec.IntValue FLOOD_MAX_NEARBY_WILDLIFE;
    private static final ForgeConfigSpec.DoubleValue FLOOD_CROCODILE_PRESSURE;
    private static final ForgeConfigSpec.DoubleValue ATMOSPHERE_FOG_STRENGTH;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> FLOOD_REFUGEE_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> FLOOD_CROCODILIAN_IDS;
    private static final ForgeConfigSpec.BooleanValue ATMOSPHERE_ENABLED;
    private static final ForgeConfigSpec.BooleanValue THIRST_ENABLED;
    private static final ForgeConfigSpec.BooleanValue STAMINA_ENABLED;
    private static final ForgeConfigSpec.BooleanValue BODY_TEMPERATURE_ENABLED;
    private static final ForgeConfigSpec.BooleanValue INJURIES_ENABLED;
    private static final ForgeConfigSpec.BooleanValue FOOD_SPOILAGE_ENABLED;
    private static final ForgeConfigSpec.BooleanValue HUNTING_PROGRESSION_ENABLED;
    private static final ForgeConfigSpec.BooleanValue HERD_FAMILIES_ENABLED;
    private static final ForgeConfigSpec.BooleanValue NEST_ECOLOGY_ENABLED;
    private static final ForgeConfigSpec.BooleanValue SEASONAL_HERD_MIGRATION_ENABLED;
    private static final ForgeConfigSpec.IntValue HERD_MIGRATION_DISTANCE;
    private static final ForgeConfigSpec.BooleanValue DROUGHT_EVENTS_ENABLED;
    private static final ForgeConfigSpec.IntValue DROUGHT_CHANCE_PERCENT;
    private static final ForgeConfigSpec.IntValue DROUGHT_DRY_DAYS;
    private static final ForgeConfigSpec.IntValue DROUGHT_MIN_DURATION_DAYS;
    private static final ForgeConfigSpec.IntValue DROUGHT_MAX_DURATION_DAYS;
    private static final ForgeConfigSpec.IntValue DROUGHT_WARNING_TICKS;
    private static final ForgeConfigSpec.IntValue DROUGHT_COOLDOWN_DAYS;
    private static final ForgeConfigSpec.IntValue DROUGHT_RADIUS;
    private static final ForgeConfigSpec.DoubleValue DROUGHT_THIRST_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue WILDFIRE_EVENTS_ENABLED;
    private static final ForgeConfigSpec.IntValue WILDFIRE_CHANCE_PERCENT;
    private static final ForgeConfigSpec.IntValue WILDFIRE_WARNING_TICKS;
    private static final ForgeConfigSpec.IntValue WILDFIRE_COOLDOWN_DAYS;
    private static final ForgeConfigSpec.IntValue WILDFIRE_RADIUS;
    private static final ForgeConfigSpec.IntValue WILDFIRE_MAX_BURNED_BLOCKS;
    private static final ForgeConfigSpec.IntValue WILDFIRE_BLOCKS_PER_STEP;
    private static final ForgeConfigSpec.IntValue WILDFIRE_RECOVERY_DAYS;
    private static final ForgeConfigSpec.IntValue WILDFIRE_HERD_FLEE_RADIUS;
    private static final ForgeConfigSpec.BooleanValue DINOSAUR_SPAWN_COMPATIBILITY_ENABLED;
    private static final ForgeConfigSpec.ConfigValue<String> POPULATION_DENSITY_PROFILE;
    private static final ForgeConfigSpec.BooleanValue DISABLE_VANILLA_SLIME_NATURAL_SPAWNS;
    private static final ForgeConfigSpec.BooleanValue DISABLE_VANILLA_UNDEAD_NATURAL_SPAWNS;
    private static final ForgeConfigSpec.BooleanValue DISABLE_VANILLA_BAT_NATURAL_SPAWNS;
    private static final ForgeConfigSpec.BooleanValue REDUCE_VANILLA_CREEPER_NATURAL_SPAWNS;
    private static final ForgeConfigSpec.BooleanValue DISABLE_ALEXSMOBS_MONSTERS_NATURAL_SPAWNS;
    private static final ForgeConfigSpec.DoubleValue ALLOSAURUS_FOLLOW_RANGE;
    private static final ForgeConfigSpec.DoubleValue ALLOSAURUS_NIGHT_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue ALLOSAURUS_ATTACK_DAMAGE_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue ALLOSAURUS_FOLIAGE_BREAKING_ENABLED;
    private static final ForgeConfigSpec.DoubleValue THIRST_DRAIN_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue TEMPERATURE_CHANGE_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue FOOD_SPOILAGE_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue UNPREPARED_HUNT_DAMAGE;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> SMALL_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> PACK_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> APEX_IDS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> AQUATIC_IDS;
    private static final ForgeConfigSpec CONFIG;

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final RegistryObject<Block> HUNTING_SNARE_BLOCK =
            BLOCKS.register("hunting_snare", HuntingSnareBlock::new);
    public static final RegistryObject<Block> BEAR_TRAP_BLOCK =
            BLOCKS.register("bear_trap", BearTrapBlock::new);
    public static final RegistryObject<Block> WILD_NEST_BLOCK =
            BLOCKS.register("wild_nest", WildNestBlock::new);
    public static final RegistryObject<Block> IRONWORKING_STATION_BLOCK =
            BLOCKS.register("ironworking_station", IronworkingStationBlock::new);
    public static final RegistryObject<Block> STONE_SMOKEHOUSE_BLOCK =
            BLOCKS.register("stone_smokehouse", StoneSmokehouseBlock::new);
    public static final RegistryObject<Block> FIELD_GUIDE_BOARD_BLOCK =
            BLOCKS.register("field_guide_board", FieldGuideBoardBlock::new);
    public static final RegistryObject<Block> PALISADE_WALL_BLOCK =
            BLOCKS.register("palisade_wall", PalisadeWallBlock::new);
    public static final RegistryObject<Block> PALISADE_GATE_BLOCK =
            BLOCKS.register("palisade_gate", PalisadeGateBlock::new);
    public static final RegistryObject<Item> STONE_SMOKEHOUSE =
            ITEMS.register("stone_smokehouse",
                    () -> new CampEquipmentBlockItem(STONE_SMOKEHOUSE_BLOCK.get(),
                            "tooltip.prehistoric_survival.stone_smokehouse"));
    public static final RegistryObject<Item> FIELD_GUIDE_BOARD =
            ITEMS.register("field_guide_board", () -> new CampEquipmentBlockItem(
                    FIELD_GUIDE_BOARD_BLOCK.get(), "tooltip.prehistoric_survival.field_guide_board"));
    public static final RegistryObject<Item> PALISADE_WALL =
            ITEMS.register("palisade_wall", () -> new CampEquipmentBlockItem(PALISADE_WALL_BLOCK.get(),
                    "tooltip.prehistoric_survival.palisade_wall"));
    public static final RegistryObject<Item> PALISADE_GATE =
            ITEMS.register("palisade_gate", () -> new CampEquipmentBlockItem(PALISADE_GATE_BLOCK.get(),
                    "tooltip.prehistoric_survival.palisade_gate"));
    public static final RegistryObject<Item> SHARPENED_STAKE =
            ITEMS.register("sharpened_stake", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IRONWORKING_STATION =
            ITEMS.register("ironworking_station", () -> new CampEquipmentBlockItem(IRONWORKING_STATION_BLOCK.get(),
                    "tooltip.prehistoric_survival.ironworking_station"));
    public static final RegistryObject<Item> IRON_SHEET =
            ITEMS.register("iron_sheet", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STONE_HAMMER =
            ITEMS.register("stone_hammer", () -> new Item(new Item.Properties().durability(96)));
    public static final RegistryObject<Item> WILD_NEST = ITEMS.register("wild_nest",
            () -> new BlockItem(WILD_NEST_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> FIELD_KNIFE = ITEMS.register("field_knife",
            () -> new SwordItem(Tiers.STONE, 0, -2.6F, new Item.Properties().durability(180)));
    public static final RegistryObject<Item> WATER_FILTER = ITEMS.register("water_filter", WaterFilterItem::new);
    public static final RegistryObject<Item> RAW_GAME_MEAT = ITEMS.register("raw_game_meat", RawGameMeatItem::new);
    public static final RegistryObject<Item> SMALL_GAME_MEAT = ITEMS.register("small_game_meat",
            () -> new RawGameMeatItem(2, 0.12F));
    public static final RegistryObject<Item> LARGE_GAME_MEAT = ITEMS.register("large_game_meat",
            () -> new RawGameMeatItem(8, 0.78F));
    public static final RegistryObject<Item> BONE_SPEAR = ITEMS.register("bone_spear",
            () -> new ReachSpearItem(Tiers.STONE, 2, -2.35F, new Item.Properties().durability(180),
                    0.65D, "bone_spear"));
    public static final RegistryObject<Item> WATERSKIN = ITEMS.register("waterskin", WaterskinItem::new);
    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage", () -> new TreatmentItem(false));
    public static final RegistryObject<Item> HERBAL_MEDICINE = ITEMS.register("herbal_medicine", HerbalMedicineItem::new);
    public static final RegistryObject<Item> SPLINT = ITEMS.register("splint", () -> new TreatmentItem(true));
    public static final RegistryObject<Item> DRIED_MEAT = ITEMS.register("dried_meat", SmokedMeatItem::new);
    public static final RegistryObject<Item> SMALL_DRIED_MEAT = ITEMS.register("small_dried_meat",
            () -> new SmokedMeatItem(3, 0.22F));
    public static final RegistryObject<Item> LARGE_DRIED_MEAT = ITEMS.register("large_dried_meat",
            () -> new SmokedMeatItem(9, 0.92F));
    public static final RegistryObject<Item> REINFORCED_SPEAR = ITEMS.register("reinforced_spear",
            () -> new ReachSpearItem(Tiers.IRON, 2, -2.30F, new Item.Properties().durability(650),
                    1.00D, "reinforced_spear"));
    public static final RegistryObject<Item> HUNT_TROPHY = ITEMS.register("hunt_trophy", HuntTrophyItem::new);
    public static final RegistryObject<Item> HUNTING_SNARE = ITEMS.register("hunting_snare",
            () -> new BlockItem(HUNTING_SNARE_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> FORAGE_BAIT = ITEMS.register("forage_bait", ForageBaitItem::new);
    public static final RegistryObject<Item> BEAR_TRAP = ITEMS.register("bear_trap",
            () -> new CampEquipmentBlockItem(BEAR_TRAP_BLOCK.get(),
                    "tooltip.prehistoric_survival.block.bear_trap"));
    public static final RegistryObject<Item> CLUB = ITEMS.register("club",
            () -> new SwordItem(Tiers.WOOD, 3, -2.45F, new Item.Properties().durability(300)));
    public static final RegistryObject<Item> MACHETE = ITEMS.register("machete", MacheteItem::new);
    public static final RegistryObject<Item> FIELD_SPEAR = ITEMS.register("field_spear",
            () -> new ReachSpearItem(Tiers.IRON, 2, -2.60F, new Item.Properties().durability(1_000),
                    1.15D, "field_spear"));
    public static final RegistryObject<Item> DRIED_APPLE = ITEMS.register("dried_apple",
            () -> new PlantFoodItem(5, 0.45F, 360_000L));
    public static final RegistryObject<Item> DRIED_CARROT = ITEMS.register("dried_carrot",
            () -> new PlantFoodItem(4, 0.40F, 360_000L));
    public static final RegistryObject<Item> DRIED_POTATO = ITEMS.register("dried_potato",
            () -> new PlantFoodItem(3, 0.30F, 360_000L));
    public static final RegistryObject<Item> EXPEDITION_RATION = ITEMS.register("expedition_ration",
            ExpeditionRationItem::new);

    /** Survival equipment, tools and loose crafting materials. */
    public static final RegistryObject<CreativeModeTab> SURVIVAL_ITEMS_TAB =
            CREATIVE_TABS.register("survival_items", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.prehistoric_survival.items"))
                    .icon(() -> new ItemStack(WATERSKIN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(WATERSKIN.get());
                        output.accept(WATER_FILTER.get());
                        output.accept(BANDAGE.get());
                        output.accept(SPLINT.get());
                        output.accept(HERBAL_MEDICINE.get());
                        output.accept(FIELD_KNIFE.get());
                        output.accept(SHARPENED_STAKE.get());
                        output.accept(IRON_SHEET.get());
                        output.accept(STONE_HAMMER.get());
                        output.accept(CLUB.get());
                        output.accept(BONE_SPEAR.get());
                        output.accept(REINFORCED_SPEAR.get());
                        output.accept(MACHETE.get());
                        output.accept(FIELD_SPEAR.get());
                        output.accept(FORAGE_BAIT.get());
                        output.accept(HUNT_TROPHY.get());
                        for (RegistryObject<Item> item : PrimitiveForaging.itemsForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : CampExpansion.itemsForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : ArchaeologyExpansion.itemsForCreativeTab()) output.accept(item.get());
                    }).build());

    /** Raw and preserved meat, trail food and plant provisions. */
    public static final RegistryObject<CreativeModeTab> SURVIVAL_MEAT_TAB =
            CREATIVE_TABS.register("survival_meat", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.prehistoric_survival.meat"))
                    .icon(() -> new ItemStack(DRIED_MEAT.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(RAW_GAME_MEAT.get());
                        output.accept(SMALL_GAME_MEAT.get());
                        output.accept(LARGE_GAME_MEAT.get());
                        output.accept(DRIED_MEAT.get());
                        output.accept(SMALL_DRIED_MEAT.get());
                        output.accept(LARGE_DRIED_MEAT.get());
                        output.accept(DRIED_APPLE.get());
                        output.accept(DRIED_CARROT.get());
                        output.accept(DRIED_POTATO.get());
                        output.accept(EXPEDITION_RATION.get());
                        for (RegistryObject<Item> item : CampExpansion.foodForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : MeatRegistry.itemsForCreativeTab()) output.accept(item.get());
                    }).build());

    /** All placeable camp equipment, defenses, workstations and storage. */
    public static final RegistryObject<CreativeModeTab> SURVIVAL_BLOCKS_TAB =
            CREATIVE_TABS.register("survival_blocks", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.prehistoric_survival.blocks"))
                    .icon(() -> new ItemStack(CampExpansion.FLETCHING_RACK_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(IRONWORKING_STATION.get());
                        output.accept(STONE_SMOKEHOUSE.get());
                        output.accept(FIELD_GUIDE_BOARD.get());
                        output.accept(PALISADE_WALL.get());
                        output.accept(PALISADE_GATE.get());
                        output.accept(HUNTING_SNARE.get());
                        output.accept(BEAR_TRAP.get());
                        output.accept(WILD_NEST.get());
                        output.accept(CampCacheRegistry.CAMP_CACHE_ITEM.get());
                        for (RegistryObject<Item> item : PrimitiveForaging.blockItemsForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : CampExpansion.blockItemsForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : ArchaeologyExpansion.blocksForCreativeTab()) output.accept(item.get());
                        for (RegistryObject<Item> item : SurveyStakeExpansion.blockItemsForCreativeTab()) output.accept(item.get());
                    }).build());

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
        SMALL_RANGE = CONFIG_BUILDER.defineInRange("smallPredatorFollowRange", 38.0D, 8.0D, 96.0D);
        PACK_RANGE = CONFIG_BUILDER.defineInRange("packPredatorFollowRange", 52.0D, 8.0D, 128.0D);
        APEX_RANGE = CONFIG_BUILDER.defineInRange("apexPredatorFollowRange", 62.0D, 8.0D, 160.0D);
        AQUATIC_RANGE = CONFIG_BUILDER.defineInRange("aquaticPredatorFollowRange", 42.0D, 8.0D, 128.0D);
        SMALL_NIGHT = CONFIG_BUILDER.defineInRange("smallPredatorNightMultiplier", 1.15D, 1.0D, 2.0D);
        PACK_NIGHT = CONFIG_BUILDER.defineInRange("packPredatorNightMultiplier", 1.22D, 1.0D, 2.0D);
        APEX_NIGHT = CONFIG_BUILDER.defineInRange("apexPredatorNightMultiplier", 1.30D, 1.0D, 2.0D);
        AQUATIC_NIGHT = CONFIG_BUILDER.defineInRange("aquaticPredatorNightMultiplier", 1.16D, 1.0D, 2.0D);
        THREAT_RAMP_DAYS = CONFIG_BUILDER.defineInRange("daysUntilMaximumPredatorPressure", 40, 5, 200);
        THREAT_RAMP_MAX_BONUS = CONFIG_BUILDER.defineInRange("maximumProgressionFollowRangeBonus", 0.40D, 0.0D, 1.0D);

        CONFIG_BUILDER.push("night_hunting");
        NIGHT_HUNT_RESPONSES_ENABLED = CONFIG_BUILDER.comment(
                "One or two noisy actions after dark can attract a predator from the installed journal roster. Small hunters are common; apex threats remain rare. Cooldown and a local predator cap keep the response bounded.")
                .define("nightHuntResponsesEnabled", true);
        NIGHT_HUNT_NOISE_THRESHOLD = CONFIG_BUILDER.defineInRange(
                "nightHuntNoiseEventsToAttractPredators", 2, 1, 12);
        NIGHT_HUNT_NOISE_WINDOW_TICKS = CONFIG_BUILDER.defineInRange(
                "nightHuntNoiseAccumulationWindowTicks", 2400, 400, 12000);
        NIGHT_HUNT_COOLDOWN_TICKS = CONFIG_BUILDER.defineInRange(
                "nightHuntCooldownTicksPerPlayer", 18000, 2400, 72000);
        NIGHT_HUNT_SPAWN_CHANCE = CONFIG_BUILDER.defineInRange(
                "nightHuntResponseChancePercent", 60, 0, 100);
        NIGHT_HUNT_MAX_NEARBY_PREDATORS = CONFIG_BUILDER.defineInRange(
                "maximumNightHuntersNearOnePlayer", 6, 1, 16);
        NIGHT_HUNT_GROUP_SIZE = CONFIG_BUILDER.defineInRange(
                "nightHuntingGroupSize", 2, 1, 4);
        CONFIG_BUILDER.pop();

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
                "prehistoricfauna:poposaurus", "prehistoricfauna:dakotaraptor",
                "prehistoricfauna:velociraptor"
        ), value -> value instanceof String text && text.contains(":"));
        APEX_IDS = CONFIG_BUILDER.defineList("apexPredatorEntityIds", List.of(
                "prehistoricfauna:tyrannosaurus", "prehistoricfauna:yutyrannus"
        ), value -> value instanceof String text && text.contains(":"));
        AQUATIC_IDS = CONFIG_BUILDER.defineList("aquaticPredatorEntityIds", List.of(
                "prehistoricfauna:brachychampsa", "prehistoricfauna:calsoyasuchus",
                "unearthed_journey:purussaurus", "unearthed_journey:alligator",
                "alexsmobs:caiman",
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
        FLOOD_MAX_RISE = CONFIG_BUILDER.comment("River overflow height above the channel. The revised river event always rises by exactly one block.")
                .defineInRange("maximumFloodRiseBlocks", 1, 1, 1);
        FLOOD_CATASTROPHIC_CHANCE = CONFIG_BUILDER.comment("Legacy setting retained for old configs; the river overflow does not use catastrophic rises.")
                .defineInRange("catastrophicFloodChancePercent", 0, 0, 0);
        FLOOD_SEVERE_CHANCE = CONFIG_BUILDER.comment("Legacy setting retained for old configs; the river overflow does not use severe rises.")
                .defineInRange("severeFloodChancePercent", 0, 0, 0);
        FLOOD_RADIUS = CONFIG_BUILDER.comment("Maximum horizontal reach of the modest one-block riverbank overflow.")
                .defineInRange("floodRadiusBlocks", 14, 8, 24);
        FLOOD_SEARCH_RADIUS = CONFIG_BUILDER.comment("How far from an online player a natural river channel may be selected as the overflow origin.")
                .defineInRange("floodSourceSearchRadius", 32, 8, 64);
        FLOOD_MAX_BLOCKS = CONFIG_BUILDER.comment("Maximum blocks journaled by each local flood zone.")
                .defineInRange("maximumFloodChangedBlocksPerPlayerZone", 6000, 256, 20000);
        FLOOD_MAX_TOTAL_BLOCKS = CONFIG_BUILDER.comment("Global cap across every active player flood zone on this server.")
                .defineInRange("maximumFloodChangedBlocksTotal", 24000, 512, 64000);
        FLOOD_MAX_ZONES = CONFIG_BUILDER.comment("Maximum separate flood zones active at once. Nearby players share one overlapping zone.")
                .defineInRange("maximumSimultaneousPlayerFloodZones", 4, 1, 12);
        FLOOD_WORK_PER_TICK = CONFIG_BUILDER.comment("Global maximum block changes for all flood zones and restorations combined per server tick.")
                .defineInRange("floodBlockChangesPerTick", 12, 1, 64);
        FLOOD_WEAK_FENCE_BREAK_CHANCE = CONFIG_BUILDER.comment("Chance that a wooden fence breaks temporarily when hit by a catastrophic flood rising over 10 blocks. Solid plank walls are never destroyed.")
                .defineInRange("catastrophicFloodWoodenFenceBreakChancePercent", 25, 0, 100);
        FLOOD_WILDLIFE_ATTRACTION_ENABLED = CONFIG_BUILDER.comment("Let nearby configured predators investigate recurring flood-water noise. This does not spawn mobs or redirect an active attacker.")
                .define("floodAttractsNearbyWildlife", true);
        FLOOD_WILDLIFE_ATTRACTION_RADIUS = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionRadius", 56, 16, 128);
        FLOOD_WILDLIFE_ATTRACTION_INTERVAL = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionIntervalTicks", 1200, 200, 6000);
        FLOOD_WILDLIFE_ATTRACTION_DURATION = CONFIG_BUILDER.defineInRange("floodWildlifeAttractionDurationTicks", 1800, 200, 10000);
        FLOOD_WILDLIFE_INVESTIGATORS = CONFIG_BUILDER.defineInRange("maxWildlifeInvestigatorsPerFloodNoise", 3, 1, 8);
        FLOOD_REFUGEE_GROUP_CHANCE = CONFIG_BUILDER.defineInRange("floodEdgeHerbivoreGroupChancePercent", 25, 0, 100);
        FLOOD_CROCODILE_GROUP_CHANCE = CONFIG_BUILDER.defineInRange("floodEdgeCrocodilianGroupChancePercent", 40, 0, 100);
        FLOOD_MAX_NEARBY_WILDLIFE = CONFIG_BUILDER.defineInRange("maximumAdditionalWildlifeNearOneFloodZone", 24, 0, 64);
        FLOOD_CROCODILE_PRESSURE = CONFIG_BUILDER.defineInRange("floodCrocodilianFollowRangeMultiplier", 1.55D, 1.0D, 2.5D);
        FLOOD_REFUGEE_IDS = CONFIG_BUILDER.defineList("floodRefugeeHerbivoreEntityIds", List.of(
                "prehistoricfauna:edmontosaurus", "prehistoricfauna:triceratops",
                "prehistoricfauna:protoceratops", "prehistoricfauna:psittacosaurus",
                "prehistoricfauna:ankylosaurus", "prehistoricfauna:camptosaurus",
                "prehistoricfauna:dryosaurus", "prehistoricfauna:scelidosaurus",
                "prehistoricfauna:plesiohadros", "prehistoricfauna:placerias",
                "prehistoricfauna:exaeretodon", "prehistoricfauna:ischigualastia"
        ), value -> value instanceof String text && text.contains(":"));
        FLOOD_CROCODILIAN_IDS = CONFIG_BUILDER.defineList("floodEdgeCrocodilianEntityIds", List.of(
                "prehistoricfauna:brachychampsa", "prehistoricfauna:calsoyasuchus"
        ), value -> value instanceof String text && text.contains(":"));
        ATMOSPHERE_FOG_STRENGTH = CONFIG_BUILDER.defineInRange("nightAndStormFogStrength", 1.25D, 0.25D, 1.8D);
        ATMOSPHERE_ENABLED = CONFIG_BUILDER.comment("Enable local client fog during stormy nights, forests and wetlands.")
                .define("atmosphereFogEnabled", true);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("survival_needs");
        THIRST_ENABLED = CONFIG_BUILDER.comment("Enable the addon hydration system. Disable this when another mod already handles thirst.")
                .define("thirstEnabled", true);
        STAMINA_ENABLED = CONFIG_BUILDER.comment("Enable sprint stamina and recovery.")
                .define("staminaEnabled", true);
        BODY_TEMPERATURE_ENABLED = CONFIG_BUILDER.comment("Enable biome, weather and clothing-based body temperature.")
                .define("bodyTemperatureEnabled", true);
        THIRST_DRAIN_MULTIPLIER = CONFIG_BUILDER.defineInRange("thirstDrainMultiplier", 1.0D, 0.25D, 4.0D);
        TEMPERATURE_CHANGE_MULTIPLIER = CONFIG_BUILDER.defineInRange("temperatureChangeMultiplier", 1.0D, 0.25D, 4.0D);
        INJURIES_ENABLED = CONFIG_BUILDER.comment("Enable bleeding and sprain injuries after dangerous damage.")
                .define("injuriesEnabled", true);
        FOOD_SPOILAGE_ENABLED = CONFIG_BUILDER.comment("Enable freshness loss for raw and smoked meat carried in player inventories; the camp cache preserves stored meat.")
                .define("foodSpoilageEnabled", true);
        FOOD_SPOILAGE_MULTIPLIER = CONFIG_BUILDER.defineInRange("foodSpoilageMultiplier", 1.0D, 0.25D, 4.0D);
        HUNTING_PROGRESSION_ENABLED = CONFIG_BUILDER.comment("Scale combat against dangerous catalogued prey by hunting experience; carcasses remain harvestable at every level.")
                .define("huntingProgressionEnabled", true);
        UNPREPARED_HUNT_DAMAGE = CONFIG_BUILDER.defineInRange("unpreparedSelfDefenceDamageMultiplier", 0.50D, 0.05D, 1.0D);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("herd_ecology");
        HERD_FAMILIES_ENABLED = CONFIG_BUILDER.comment(
                "Enable juvenile following and adult group members moving to protect attacked young.")
                .define("herdFamilyBehaviorEnabled", true);
        NEST_ECOLOGY_ENABLED = CONFIG_BUILDER.comment(
                "Allow selected compatible prehistoric species to build and guard persistent nest clutches.")
                .define("nestEcologyEnabled", true);
        SEASONAL_HERD_MIGRATION_ENABLED = CONFIG_BUILDER.comment(
                "Enable local seasonal migration routes for selected overworld herd species.")
                .define("seasonalHerdMigrationEnabled", true);
        HERD_MIGRATION_DISTANCE = CONFIG_BUILDER.comment(
                "Approximate distance in blocks to a seasonal herd waypoint. Destinations must already be in loaded chunks.")
                .defineInRange("herdMigrationDistance", 56, 24, 96);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("climate_ecology");
        DROUGHT_EVENTS_ENABLED = CONFIG_BUILDER.comment(
                "Enable local dry-spell and drought events in warm grassland / open woodland areas.")
                .define("droughtEventsEnabled", true);
        DROUGHT_CHANCE_PERCENT = CONFIG_BUILDER.comment(
                "Chance each qualifying dry day to start a drought after the configured dry-spell length.")
                .defineInRange("droughtChancePercentPerDryDay", 18, 0, 100);
        DROUGHT_DRY_DAYS = CONFIG_BUILDER.defineInRange("dryDaysBeforeDrought", 3, 1, 10);
        DROUGHT_MIN_DURATION_DAYS = CONFIG_BUILDER.defineInRange("minimumDroughtDurationDays", 2, 1, 10);
        DROUGHT_MAX_DURATION_DAYS = CONFIG_BUILDER.defineInRange("maximumDroughtDurationDays", 4, 1, 10);
        DROUGHT_WARNING_TICKS = CONFIG_BUILDER.defineInRange("droughtWarningLeadTimeTicks", 2400, 200, 24000);
        DROUGHT_COOLDOWN_DAYS = CONFIG_BUILDER.defineInRange("droughtCooldownDays", 12, 1, 60);
        DROUGHT_RADIUS = CONFIG_BUILDER.defineInRange("droughtRadiusBlocks", 80, 32, 192);
        DROUGHT_THIRST_MULTIPLIER = CONFIG_BUILDER.defineInRange("droughtOutdoorThirstMultiplier", 1.30D, 1.0D, 2.5D);
        WILDFIRE_EVENTS_ENABLED = CONFIG_BUILDER.comment("Enable rare, bounded brushfire events during active local droughts.")
                .define("wildfireEventsEnabled", true);
        WILDFIRE_CHANCE_PERCENT = CONFIG_BUILDER.defineInRange("wildfireChancePercentPerDroughtDay", 8, 0, 100);
        WILDFIRE_WARNING_TICKS = CONFIG_BUILDER.defineInRange("wildfireWarningLeadTimeTicks", 1200, 200, 12000);
        WILDFIRE_COOLDOWN_DAYS = CONFIG_BUILDER.defineInRange("wildfireCooldownDays", 18, 1, 90);
        WILDFIRE_RADIUS = CONFIG_BUILDER.defineInRange("wildfireMaximumRadiusBlocks", 18, 8, 32);
        WILDFIRE_MAX_BURNED_BLOCKS = CONFIG_BUILDER.defineInRange("wildfireMaximumBurnedBlocks", 110, 10, 300);
        WILDFIRE_BLOCKS_PER_STEP = CONFIG_BUILDER.defineInRange("wildfireSurfaceBlocksPerStep", 4, 1, 8);
        WILDFIRE_RECOVERY_DAYS = CONFIG_BUILDER.defineInRange("wildfireSoilRecoveryDays", 3, 1, 10);
        WILDFIRE_HERD_FLEE_RADIUS = CONFIG_BUILDER.defineInRange("wildfireHerdFleeRadius", 40, 12, 96);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("dinosaur_spawns");
        DINOSAUR_SPAWN_COMPATIBILITY_ENABLED = CONFIG_BUILDER.comment("Allow selected Prehistoric Fauna land dinosaurs to use safe natural stone / gravel surfaces in the Overworld. This relaxes only the mod's restrictive soil check; light, collision, liquid and natural-spawn checks remain.")
                .define("dinosaurSpawnCompatibilityEnabled", true);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("population_director");
        POPULATION_DENSITY_PROFILE = CONFIG_BUILDER
                .comment("Natural population profile for Prehistoric Fauna, Unearthed Journey, Unusual Prehistory, ShineaL's Prehistoric Expansion and safe registered Alex's Mobs wildlife. Balanced uses 4x, Abundant uses 8x and Very Abundant uses 18x natural spawn weight. Off-habitat land roamers receive a lower secondary weight so small, medium and large herbivores / predators can appear across the Overworld without replacing their preferred habitats. Small dinosaurs and flying species use expanded Overworld land habitats; hostile mobs and ordinary small fish remain filtered. Natural spawn checks, placement rules and category caps still apply.")
                .define("populationDensityProfile", "very_abundant",
                        value -> value instanceof String text
                                && (text.equalsIgnoreCase("balanced")
                                || text.equalsIgnoreCase("abundant")
                                || text.equalsIgnoreCase("very_abundant")));
        DISABLE_VANILLA_SLIME_NATURAL_SPAWNS = CONFIG_BUILDER
                .comment("Prevent vanilla Minecraft slimes from spawning naturally (including slime chunks and swamp spawns). Spawn eggs, commands and spawners still work.")
                .define("disableVanillaSlimeNaturalSpawns", true);
        DISABLE_VANILLA_UNDEAD_NATURAL_SPAWNS = CONFIG_BUILDER
                .comment("Prevent vanilla undead (zombies, husks, zombie villagers, zombified piglins, skeletons, strays, wither skeletons, drowned and phantoms) from spawning naturally. Spawn eggs, commands and spawners still work.")
                .define("disableVanillaUndeadNaturalSpawns", true);
        DISABLE_VANILLA_BAT_NATURAL_SPAWNS = CONFIG_BUILDER
                .comment("Prevent vanilla bats from spawning naturally. Spawn eggs, commands and spawners still work.")
                .define("disableVanillaBatNaturalSpawns", true);
        REDUCE_VANILLA_CREEPER_NATURAL_SPAWNS = CONFIG_BUILDER
                .comment("Reduce vanilla creeper natural and chunk-generation spawns by 80%. Spawn eggs, commands and spawners remain unaffected.")
                .define("reduceVanillaCreeperNaturalSpawns", true);
        DISABLE_ALEXSMOBS_MONSTERS_NATURAL_SPAWNS = CONFIG_BUILDER
                .comment("Prevent Alex's Mobs MONSTER-category mobs and named hostile monsters such as Farseer from spawning naturally. Sharks and aquatic wildlife are preserved. Spawn eggs, commands and spawners still work.")
                .define("disableAlexsMobsHostileNaturalSpawns", true);
        CONFIG_BUILDER.pop();

        CONFIG_BUILDER.push("allosaurus");
        ALLOSAURUS_FOLLOW_RANGE = CONFIG_BUILDER
                .comment("Allosaurus target detection distance. Its original attack AI is preserved.")
                .defineInRange("allosaurusFollowRange", 72.0D, 24.0D, 128.0D);
        ALLOSAURUS_NIGHT_MULTIPLIER = CONFIG_BUILDER
                .comment("Additional Allosaurus follow-range multiplier during the night.")
                .defineInRange("allosaurusNightFollowRangeMultiplier", 1.38D, 1.0D, 2.0D);
        ALLOSAURUS_ATTACK_DAMAGE_MULTIPLIER = CONFIG_BUILDER
                .comment("Multiplier for the Allosaurus base attack damage.")
                .defineInRange("allosaurusAttackDamageMultiplier", 1.15D, 1.0D, 1.5D);
        ALLOSAURUS_FOLIAGE_BREAKING_ENABLED = CONFIG_BUILDER
                .comment("Allow a chasing Allosaurus to push through leaves and small plants. Requires mobGriefing and never breaks logs or player-built blocks.")
                .define("allosaurusFoliageBreakingEnabled", true);
        CONFIG_BUILDER.pop();

        CONFIG = CONFIG_BUILDER.build();
    }

    private static final String BASE_RANGE_KEY = "prehistoric_survival_base_follow_range";
    private static final String PROFILE_RANGE_KEY = "prehistoric_survival_profile_follow_range";
    private static final String BASE_ATTACK_DAMAGE_KEY = "prehistoric_survival_allosaurus_base_attack_damage";
    private static final String ALLOSAURUS_ID = "prehistoricfauna:allosaurus";
    private static final String BREAKING_BLOCK_KEY = "prehistoric_survival_breaking_block";
    private static final String BREAK_PROGRESS_KEY = "prehistoric_survival_break_progress";
    private static final Set<Mob> NOISE_GOALS_INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Mob> FLOOD_ESCAPE_GOALS_INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());

    public static boolean isAtmosphereEnabled() {
        return ATMOSPHERE_ENABLED.get();
    }

    public static double getAtmosphereFogStrength() {
        return ATMOSPHERE_FOG_STRENGTH.get();
    }

    public static boolean isThirstEnabled() { return THIRST_ENABLED.get(); }
    public static boolean isStaminaEnabled() { return STAMINA_ENABLED.get(); }
    public static boolean isBodyTemperatureEnabled() { return BODY_TEMPERATURE_ENABLED.get(); }
    public static double getThirstDrainMultiplier() { return THIRST_DRAIN_MULTIPLIER.get(); }
    public static double getTemperatureChangeMultiplier() { return TEMPERATURE_CHANGE_MULTIPLIER.get(); }
    public static boolean isInjuriesEnabled() { return INJURIES_ENABLED.get(); }
    public static boolean isFoodSpoilageEnabled() { return FOOD_SPOILAGE_ENABLED.get(); }
    public static double getFoodSpoilageMultiplier() { return FOOD_SPOILAGE_MULTIPLIER.get(); }
    public static boolean isHuntingProgressionEnabled() { return HUNTING_PROGRESSION_ENABLED.get(); }
    public static double getUnpreparedHuntDamage() { return UNPREPARED_HUNT_DAMAGE.get(); }
    public static boolean isHerdFamiliesEnabled() { return HERD_FAMILIES_ENABLED.get(); }
    public static boolean isNestEcologyEnabled() { return NEST_ECOLOGY_ENABLED.get(); }
    public static boolean isVanillaSlimeNaturalSpawnsDisabled() { return DISABLE_VANILLA_SLIME_NATURAL_SPAWNS.get(); }
    public static boolean isVanillaUndeadNaturalSpawnsDisabled() { return DISABLE_VANILLA_UNDEAD_NATURAL_SPAWNS.get(); }
    public static boolean isVanillaBatNaturalSpawnsDisabled() { return DISABLE_VANILLA_BAT_NATURAL_SPAWNS.get(); }
    public static boolean isVanillaCreeperNaturalSpawnsReduced() { return REDUCE_VANILLA_CREEPER_NATURAL_SPAWNS.get(); }
    public static boolean isAlexMobsMonstersNaturalSpawnsDisabled() { return DISABLE_ALEXSMOBS_MONSTERS_NATURAL_SPAWNS.get(); }
    public static boolean isSeasonalHerdMigrationEnabled() { return SEASONAL_HERD_MIGRATION_ENABLED.get(); }
    public static int getHerdMigrationDistance() { return HERD_MIGRATION_DISTANCE.get(); }
    public static boolean isDroughtEventsEnabled() { return DROUGHT_EVENTS_ENABLED.get(); }
    public static int getDroughtChancePercent() { return DROUGHT_CHANCE_PERCENT.get(); }
    public static int getDroughtDryDays() { return DROUGHT_DRY_DAYS.get(); }
    public static int getDroughtMinDurationDays() { return DROUGHT_MIN_DURATION_DAYS.get(); }
    public static int getDroughtMaxDurationDays() { return DROUGHT_MAX_DURATION_DAYS.get(); }
    public static int getDroughtWarningTicks() { return DROUGHT_WARNING_TICKS.get(); }
    public static int getDroughtCooldownDays() { return DROUGHT_COOLDOWN_DAYS.get(); }
    public static int getDroughtRadius() { return DROUGHT_RADIUS.get(); }
    public static double getDroughtThirstMultiplier() { return DROUGHT_THIRST_MULTIPLIER.get(); }
    public static boolean isWildfireEventsEnabled() { return WILDFIRE_EVENTS_ENABLED.get(); }
    public static int getWildfireChancePercent() { return WILDFIRE_CHANCE_PERCENT.get(); }
    public static int getWildfireWarningTicks() { return WILDFIRE_WARNING_TICKS.get(); }
    public static int getWildfireCooldownDays() { return WILDFIRE_COOLDOWN_DAYS.get(); }
    public static int getWildfireRadius() { return WILDFIRE_RADIUS.get(); }
    public static int getWildfireMaxBurnedBlocks() { return WILDFIRE_MAX_BURNED_BLOCKS.get(); }
    public static int getWildfireBlocksPerStep() { return WILDFIRE_BLOCKS_PER_STEP.get(); }
    public static int getWildfireRecoveryDays() { return WILDFIRE_RECOVERY_DAYS.get(); }
    public static int getWildfireHerdFleeRadius() { return WILDFIRE_HERD_FLEE_RADIUS.get(); }
    public static boolean isDinosaurSpawnCompatibilityEnabled() { return DINOSAUR_SPAWN_COMPATIBILITY_ENABLED.get(); }
    public static boolean areNightHuntResponsesEnabled() { return NIGHT_HUNT_RESPONSES_ENABLED.get(); }
    public static int getNightHuntNoiseThreshold() { return NIGHT_HUNT_NOISE_THRESHOLD.get(); }
    public static int getNightHuntNoiseWindowTicks() { return NIGHT_HUNT_NOISE_WINDOW_TICKS.get(); }
    public static int getNightHuntCooldownTicks() {
        return Math.max(2_400, (int) Math.round(NIGHT_HUNT_COOLDOWN_TICKS.get() * 0.65D));
    }
    public static int getNightHuntSpawnChance() {
        return Math.min(95, (int) Math.round(NIGHT_HUNT_SPAWN_CHANCE.get() * 1.35D));
    }
    public static int getNightHuntMaxNearbyPredators() {
        return Math.min(16, (int) Math.ceil(NIGHT_HUNT_MAX_NEARBY_PREDATORS.get() * 1.25D));
    }
    public static int getNightHuntGroupSize() {
        return Math.min(4, (int) Math.ceil(NIGHT_HUNT_GROUP_SIZE.get() * 1.50D));
    }

    public static String getPopulationDensityProfile() {
        String profile = POPULATION_DENSITY_PROFILE.get();
        if (profile == null) return "balanced";
        String normalized = profile.toLowerCase(java.util.Locale.ROOT);
        return normalized.equals("abundant") || normalized.equals("very_abundant") ? normalized : "balanced";
    }

    public PrehistoricSurvival() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CampCacheRegistry.register(modBus);
        MeatRegistry.register(modBus);
        TrackingParticleTypes.register(modBus);
        PrimitiveForaging.register(modBus);
        CampExpansion.register(modBus);
        ArchaeologyExpansion.register(modBus);
        SurveyStakeExpansion.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
        JournalNetwork.register();
        MinecraftForge.EVENT_BUS.register(new GameplayEvents());
    }

    private static PredatorProfile profileFor(String registryId) {
        if (ALLOSAURUS_ID.equals(registryId)) {
            return new PredatorProfile(ALLOSAURUS_FOLLOW_RANGE.get(), ALLOSAURUS_NIGHT_MULTIPLIER.get());
        }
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

            String registryId = id.toString();
            if (ALLOSAURUS_ID.equals(registryId)) {
                AttributeInstance attackDamage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
                if (attackDamage != null) {
                    CompoundTag data = mob.getPersistentData();
                    if (!data.contains(BASE_ATTACK_DAMAGE_KEY)) {
                        data.putDouble(BASE_ATTACK_DAMAGE_KEY, attackDamage.getBaseValue());
                    }
                    attackDamage.setBaseValue(data.getDouble(BASE_ATTACK_DAMAGE_KEY)
                            * ALLOSAURUS_ATTACK_DAMAGE_MULTIPLIER.get());
                }
            }

            if (FLOOD_REFUGEE_IDS.get().contains(registryId)
                    && FLOOD_ESCAPE_GOALS_INSTALLED.add(mob)) {
                mob.goalSelector.addGoal(1, new FloodEscapeGoal(mob));
            }

            PredatorProfile profile = profileFor(registryId);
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

            if (NOISE_GOALS_INSTALLED.add(mob)) {
                mob.goalSelector.addGoal(3, new NoiseDiversionGoal(mob, 1.08D));
            }
        }

        @SubscribeEvent
        public void onLivingTick(LivingEvent.LivingTickEvent event) {
            if (event.getEntity().level().isClientSide()) return;
            if (event.getEntity() instanceof Player player) {
                applyWetlandMovement(player);
                if (player.tickCount % 10 == 0) {
                    recordMovementNoise(player);
                    RiverAmbushManager.tick(player);
                }
                if (player.tickCount % 200 == 0) {
                    recordRawMeatScent(player);
                }
                return;
            }
            if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 20 != 0) return;

            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null) return;
            PredatorProfile profile = profileFor(id.toString());
            if (profile == null) return;

            if (ALLOSAURUS_ID.equals(id.toString()) && ALLOSAURUS_FOLIAGE_BREAKING_ENABLED.get()) {
                tryBreakFoliageObstacle(mob);
            }

            if (APEX_IDS.get().contains(id.toString())) {
                tryBreakWoodenObstacle(mob);
            }

            AttributeInstance range = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (range != null && mob.getPersistentData().contains(PROFILE_RANGE_KEY)) {
                range.setBaseValue(mob.getPersistentData().getDouble(PROFILE_RANGE_KEY) * nightMultiplier(mob, profile));
            }
        }

        private static void recordMovementNoise(Player player) {
            if (!player.isSprinting() || player.isCrouching()) return;
            Vec3 velocity = player.getDeltaMovement();
            double horizontalSpeedSqr = velocity.x * velocity.x + velocity.z * velocity.z;
            if (horizontalSpeedSqr < 0.0025D) return;
            createPlayerNoise(player, "prehistoric_survival_movement_noise", 80L,
                    30, 56, 90, 190, 1, 2);
        }

        /**
         * Raw, un-smoked meat leaves a scent trail. Nearby tracked predators can investigate
         * the player's last position, with a stronger signal at night. Smoked meat is safe.
         * This runs every ten seconds and adds only a short-lived point to the existing
         * bounded noise system; it never spawns or force-loads entities/chunks.
         */
        private static void recordRawMeatScent(Player player) {
            if (!(player.level() instanceof ServerLevel level)
                    || !player.isAlive() || player.isCreative() || player.isSpectator()) return;
            int rawUnits = 0;
            for (ItemStack stack : player.getInventory().items) {
                if (!stack.isEmpty() && stack.getItem() instanceof MeatFoodItem meat && !meat.isSmoked()) {
                    rawUnits += stack.getCount();
                }
            }
            ItemStack offhand = player.getOffhandItem();
            if (!offhand.isEmpty() && offhand.getItem() instanceof MeatFoodItem meat && !meat.isSmoked()) {
                rawUnits += offhand.getCount();
            }
            if (rawUnits <= 0) return;

            int intensity = Math.min(4, (rawUnits + 1) / 2);
            long time = Math.floorMod(level.getDayTime(), 24000L);
            boolean night = time >= 13000L && time < 23000L;
            int radius = night ? 34 + intensity * 8 : 20 + intensity * 6;
            int duration = night ? 500 : 280;
            int investigators = night ? 3 : 1;
            NoiseStore.add(level, player.position(), radius, duration, investigators);
        }

        private static void createPlayerNoise(Player player, String cooldownKey, long cooldown,
                                              int dayRadius, int nightRadius,
                                              int dayDuration, int nightDuration,
                                              int dayInvestigators, int nightInvestigators) {
            if (!(player.level() instanceof ServerLevel level)
                    || !player.isAlive() || player.isCreative() || player.isSpectator()) return;
            CompoundTag persistent = player.getPersistentData();
            long now = level.getGameTime();
            if (persistent.contains(cooldownKey)
                    && now - persistent.getLong(cooldownKey) < cooldown) return;
            long time = Math.floorMod(level.getDayTime(), 24000L);
            boolean night = time >= 13000L && time < 23000L;
            NoiseStore.add(level, player.position(),
                    night ? nightRadius : dayRadius,
                    night ? nightDuration : dayDuration,
                    night ? nightInvestigators : dayInvestigators);
            if (night) NightHuntManager.recordNoise(player, cooldownKey);
            persistent.putLong(cooldownKey, now);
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
            Player player = event.getPlayer();
            if (player.level() instanceof ServerLevel level) {
                FloodEventManager.markPlayerBlockChange(level, event.getPos());
                createPlayerNoise(player, "prehistoric_survival_mining_noise", 24L,
                        40, 64, 110, 190, 1, 3);
            }
        }

        @SubscribeEvent
        public void onPlayerPlaceFloodBlock(BlockEvent.EntityPlaceEvent event) {
            if (event.getEntity() instanceof Player player && player.level() instanceof ServerLevel level) {
                FloodEventManager.markPlayerBlockChange(level, event.getPos());
                createPlayerNoise(player, "prehistoric_survival_build_noise", 35L,
                        30, 48, 80, 130, 1, 2);
            }
        }

        @SubscribeEvent
        public void onPlayerCombatNoise(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
            if (event.getEntity().level().isClientSide()
                    || !(event.getSource().getEntity() instanceof Player player)) return;
            createPlayerNoise(player, "prehistoric_survival_combat_noise", 30L,
                    46, 72, 140, 230, 2, 4);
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
                ClimateEcology.tick(level);
                WildfireEcology.tick(level);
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

        /**
         * A pursuing Allosaurus can force a narrow path through foliage.
         * The ray is checked once per second by onLivingTick. Logs, trunks,
         * doors, fences and all other solid blocks are left untouched.
         */
        private static void tryBreakFoliageObstacle(Mob mob) {
            if (!(mob.getTarget() instanceof Player target)
                    || !target.isAlive()
                    || mob.distanceToSqr(target) > 576.0D
                    || !mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                return;
            }

            BlockHitResult hit = mob.level().clip(new ClipContext(
                    mob.getEyePosition(), target.getEyePosition(),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mob));
            if (hit.getType() != HitResult.Type.BLOCK) return;

            BlockPos blockPos = hit.getBlockPos();
            if (!mob.level().hasChunkAt(blockPos)) return;

            BlockState state = mob.level().getBlockState(blockPos);
            boolean foliage = state.is(BlockTags.LEAVES)
                    || state.getBlock() instanceof BushBlock
                    || state.is(Blocks.VINE);
            if (!foliage) return;

            if (mob.level().destroyBlock(blockPos, false, mob)) {
                mob.level().playSound(null, blockPos, state.getSoundType().getBreakSound(),
                        SoundSource.BLOCKS, 0.65F, 0.78F + mob.getRandom().nextFloat() * 0.22F);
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
     * Server-wide weather event with separate locally simulated flood zones.
     * Each online player's nearby waterway can receive a zone, while overlapping
     * player zones are merged. Work and journal sizes have global safety caps.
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
            tickZones(level, data, now);
        }

        private static void tickWeather(ServerLevel level, FloodData data, long now) {
            if (!FLOOD_EVENTS_ENABLED.get()) {
                if (data.weatherStage == WARNING) {
                    data.weatherStage = IDLE;
                    data.rainTicks = 0;
                    data.attemptedDuringStorm = false;
                    data.setDirty();
                }
                for (FloodZone zone : data.zones) {
                    if (zone.stage == ACTIVE) {
                        beginRestoration(level, data, zone,
                                "Наводнения отключены. Начинается безопасное восстановление затопленной области.");
                    }
                }
                return;
            }

            if (data.weatherStage == IDLE) {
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
                        data.weatherStage = WARNING;
                        data.warningEndsAt = now + FLOOD_WARNING_TICKS.get();
                        announce(level, "Предупреждение: реки могут выйти из берегов. Вода поднимется примерно на один блок и затопит низкие участки рядом с руслом.");
                    }
                }
                data.setDirty();
                return;
            }

            if (data.weatherStage == WARNING) {
                if (!level.isRaining()) {
                    data.weatherStage = IDLE;
                    data.rainTicks = 0;
                    data.setDirty();
                    announce(level, "Ливень прекратился. Предупреждение о наводнении отменено.");
                    return;
                }
                if (now >= data.warningEndsAt) {
                    startFloodsForPlayers(level, data, now);
                }
            }
        }

        private static void startFloodsForPlayers(ServerLevel level, FloodData data, long now) {
            List<? extends Player> players = new ArrayList<>(level.players());
            if (players.isEmpty()) {
                cancelWarning(level, data, now, "Шторм прошёл, но рядом не было игроков для локальной симуляции наводнения.");
                return;
            }

            int maxZones = FLOOD_MAX_ZONES.get();
            int startIndex = level.random.nextInt(players.size());
            int createdZones = 0;
            int skippedOverlaps = 0;

            for (int offset = 0; offset < players.size() && data.zones.size() < maxZones; offset++) {
                Player player = players.get((startIndex + offset) % players.size());
                if (!player.isAlive()) continue;

                BlockPos source = findWaterSourceNearPlayer(level, player);
                if (source == null) continue;
                if (overlapsExistingZone(data, source)) {
                    skippedOverlaps++;
                    continue;
                }

                int currentJournalSize = totalJournaledBlocks(data);
                if (currentJournalSize >= FLOOD_MAX_TOTAL_BLOCKS.get()) break;

                int rise = rollFloodRise(level);
                FloodZone zone = new FloodZone();
                zone.centerX = source.getX();
                zone.centerZ = source.getZ();
                zone.sourceY = source.getY();
                zone.floodOrigin = source.asLong();
                zone.playerX = player.blockPosition().getX();
                zone.playerZ = player.blockPosition().getZ();
                zone.minimumFloodY = Math.max(level.getMinBuildHeight() + 1, source.getY() - 1);
                zone.maximumFloodY = Math.min(level.getMaxBuildHeight() - 3, source.getY() + 1);
                zone.rise = rise;
                zone.radius = Math.min(FLOOD_RADIUS.get(), 14);
                zone.pending.addLast(source.asLong());
                zone.visited.add(source.asLong());
                zone.floodBuilding = true;
                zone.stage = ACTIVE;

                int minimumDays = FLOOD_MIN_DURATION_DAYS.get();
                int maximumDays = Math.max(minimumDays, FLOOD_MAX_DURATION_DAYS.get());
                int durationDays;
                if (rise >= 12) {
                    durationDays = Math.max(2, minimumDays + level.random.nextInt(maximumDays - minimumDays + 1));
                    if (level.random.nextBoolean()) durationDays++;
                } else if (rise >= 5) {
                    durationDays = minimumDays + level.random.nextInt(maximumDays - minimumDays + 1);
                } else {
                    durationDays = minimumDays;
                }
                zone.eventEndsAt = now + durationDays * 24000L;
                data.zones.add(zone);
                createdZones++;
                level.playSound(null, source, SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.WEATHER, 0.72F, 0.72F + level.random.nextFloat() * 0.12F);
            }

            data.weatherStage = IDLE;
            data.rainTicks = 0;
            data.attemptedDuringStorm = true;
            data.nextAllowedAt = now + FLOOD_COOLDOWN_DAYS.get() * 24000L;
            data.setDirty();

            if (createdZones == 0) {
                announce(level, skippedOverlaps > 0
                        ? "Вода поднимается в уже затопленных районах, новые отдельные зоны не нужны."
                        : "Ливень прошёл, но рядом с игроками не нашлось подходящей реки для небольшого разлива берегов.");
                return;
            }

            announce(level, "РАЗЛИВ РЕК НАЧИНАЕТСЯ В " + createdZones
                    + " МЕСТАХ СЕРВЕРА! Вода поднимается на один блок и выходит на низкие берега рядом с руслом.");
        }

        private static void cancelWarning(ServerLevel level, FloodData data, long now, String message) {
            data.weatherStage = IDLE;
            data.rainTicks = 0;
            data.attemptedDuringStorm = true;
            data.nextAllowedAt = now + 3L * 24000L;
            data.setDirty();
            announce(level, message);
        }

        private static boolean overlapsExistingZone(FloodData data, BlockPos source) {
            int overlapDistance = FLOOD_RADIUS.get() + 12;
            long maxDistanceSqr = (long) overlapDistance * overlapDistance;
            for (FloodZone zone : data.zones) {
                long dx = (long) source.getX() - zone.centerX;
                long dz = (long) source.getZ() - zone.centerZ;
                if (dx * dx + dz * dz <= maxDistanceSqr) return true;
            }
            return false;
        }

        private static int totalJournaledBlocks(FloodData data) {
            int total = 0;
            for (FloodZone zone : data.zones) total += zone.changedBlocks.size();
            return total;
        }

        /** River overflow is restrained: it reaches exactly one block above the current river level. */
        private static int rollFloodRise(ServerLevel level) {
            return 1;
        }

        private static BlockPos findWaterSourceNearPlayer(ServerLevel level, Player player) {
            int searchRadius = FLOOD_SEARCH_RADIUS.get();
            int searchRadiusSqr = searchRadius * searchRadius;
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
                        BlockState above = level.getBlockState(cursor.above());
                        if (!state.getFluidState().is(FluidTags.WATER)
                                || !state.getFluidState().isSource()
                                || !level.canSeeSky(cursor)
                                || (!above.isAir() && !above.canBeReplaced())) {
                            continue;
                        }

                        int connectedWater = 0;
                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            BlockPos neighbor = cursor.relative(direction);
                            if (level.hasChunkAt(neighbor)
                                    && level.getBlockState(neighbor).getFluidState().is(FluidTags.WATER)) {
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
                        if (!isRiverBiome(biome)) continue;
                        score -= 90.0D;

                        if (score < bestScore) {
                            bestScore = score;
                            best = cursor.immutable();
                        }
                    }
                }
            }
            return best;
        }

        private static boolean isRiverBiome(String path) {
            return path != null && path.toLowerCase(java.util.Locale.ROOT).contains("river");
        }

        private static boolean isWaterwayBiome(String path) {
            return path.contains("river") || path.contains("ocean") || path.contains("beach")
                    || path.contains("lake") || path.contains("swamp") || path.contains("marsh")
                    || path.contains("bog") || path.contains("fen") || path.contains("pebas");
        }

        private static void tickZones(ServerLevel level, FloodData data, long now) {
            if (data.zones.isEmpty()) return;
            List<FloodZone> snapshot = new ArrayList<>(data.zones);
            for (FloodZone zone : snapshot) {
                if (zone.stage == ACTIVE) {
                    if (FLOOD_WILDLIFE_ATTRACTION_ENABLED.get()
                            && now - zone.lastWildlifeNoiseAt >= FLOOD_WILDLIFE_ATTRACTION_INTERVAL.get()) {
                        NoiseStore.add(level, Vec3.atCenterOf(BlockPos.of(zone.floodOrigin)),
                                FLOOD_WILDLIFE_ATTRACTION_RADIUS.get(),
                                FLOOD_WILDLIFE_ATTRACTION_DURATION.get(),
                                FLOOD_WILDLIFE_INVESTIGATORS.get());
                        zone.lastWildlifeNoiseAt = now;
                        data.setDirty();
                    }
                    if (now >= zone.eventEndsAt) {
                        beginRestoration(level, data, zone,
                                "Вода начинает отступать. Растительность и временно затопленные места будут постепенно восстановлены.");
                    }
                }
            }

            int zoneCount = data.zones.size();
            int globalBudget = FLOOD_WORK_PER_TICK.get();
            int zonesThisTick = Math.min(zoneCount, globalBudget);
            if (zonesThisTick <= 0) return;
            int startIndex = (int) (now % Math.max(1, zoneCount));

            for (int i = 0; i < zonesThisTick; i++) {
                FloodZone zone = data.zones.get((startIndex + i) % zoneCount);
                int zoneBudget = globalBudget / zonesThisTick
                        + (i < globalBudget % zonesThisTick ? 1 : 0);
                if (zone.stage == ACTIVE && zone.floodBuilding) {
                    processFloodFront(level, data, zone, zoneBudget);
                } else if (zone.stage == RESTORING) {
                    processRestoration(level, data, zone, zoneBudget);
                    if (zone.changedBlocks.isEmpty() && zone.restorationQueue.isEmpty()) {
                        finishRestoration(level, data, zone);
                    }
                }
            }
        }

        private static void processFloodFront(ServerLevel level, FloodData data, FloodZone zone, int maxChanges) {
            if (!zone.floodBuilding || zone.pending.isEmpty()) {
                finishFloodFront(level, data, zone);
                return;
            }

            int changes = 0;
            int inspected = 0;
            int inspectionLimit = Math.max(16, maxChanges * 8);

            while (!zone.pending.isEmpty() && changes < maxChanges && inspected < inspectionLimit) {
                long packed = zone.pending.removeFirst();
                inspected++;
                BlockPos pos = BlockPos.of(packed);
                if (!isInsideFloodBounds(zone, pos)) continue;

                if (!level.hasChunkAt(pos)) {
                    zone.pending.addLast(packed);
                    continue;
                }

                BlockState state = level.getBlockState(pos);
                if (state.getFluidState().is(FluidTags.WATER)) {
                    enqueueNeighbors(zone, pos);
                    continue;
                }

                if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN)) {
                    enqueueNeighbors(zone, pos);
                    continue;
                }
                if (state.getBlock() instanceof TrapDoorBlock && state.getValue(TrapDoorBlock.OPEN)) {
                    enqueueNeighbors(zone, pos);
                    continue;
                }
                if (state.getBlock() instanceof FenceGateBlock && state.getValue(FenceGateBlock.OPEN)) {
                    enqueueNeighbors(zone, pos);
                    continue;
                }

                if (state.getBlock() instanceof DoorBlock
                        && state.is(BlockTags.WOODEN_DOORS)
                        && !state.getValue(DoorBlock.OPEN)) {
                    if (changes > 0 && changes + 2 > maxChanges) {
                        zone.pending.addFirst(packed);
                        break;
                    }
                    int opened = openWoodenDoor(level, data, zone, pos, state);
                    if (opened > 0) {
                        changes += opened;
                        enqueueNeighbors(zone, pos);
                        enqueueNeighbors(zone, state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                                ? pos.above() : pos.below());
                    }
                    continue;
                }

                if (state.getBlock() instanceof TrapDoorBlock
                        && state.is(BlockTags.WOODEN_TRAPDOORS)
                        && !state.getValue(TrapDoorBlock.OPEN)) {
                    BlockState opened = state.setValue(TrapDoorBlock.OPEN, true);
                    if (recordAndSet(level, data, zone, pos, state, opened)) {
                        changes++;
                        enqueueNeighbors(zone, pos);
                    }
                    continue;
                }

                if (state.getBlock() instanceof FenceGateBlock && !state.getValue(FenceGateBlock.OPEN)) {
                    BlockState opened = state.setValue(FenceGateBlock.OPEN, true);
                    if (recordAndSet(level, data, zone, pos, state, opened)) {
                        changes++;
                        enqueueNeighbors(zone, pos);
                    }
                    continue;
                }

                if (zone.rise > 10 && state.getBlock() instanceof FenceBlock
                        && level.random.nextInt(100) < FLOOD_WEAK_FENCE_BREAK_CHANCE.get()) {
                    if (recordAndSet(level, data, zone, pos, state, Blocks.AIR.defaultBlockState())) {
                        changes++;
                        enqueueNeighbors(zone, pos);
                    }
                    continue;
                }

                if (level.getBlockEntity(pos) != null || isClosedBarrier(state)) continue;

                // Water can rise one block above the exposed river channel, then spread
                // over adjacent low banks. Never fill caves, roofs or enclosed interiors.
                BlockState groundBelow = level.getBlockState(pos.below());
                boolean supportedBank = groundBelow.isFaceSturdy(level, pos.below(), Direction.UP);
                boolean aboveRiver = groundBelow.getFluidState().is(FluidTags.WATER)
                        && groundBelow.getFluidState().isSource();
                if (!level.canSeeSky(pos) || (!supportedBank && !aboveRiver)) continue;

                BlockState floodedState = null;
                if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    if (!state.getValue(BlockStateProperties.WATERLOGGED)) {
                        floodedState = state.setValue(BlockStateProperties.WATERLOGGED, true);
                    } else {
                        enqueueNeighbors(zone, pos);
                        continue;
                    }
                } else if (state.isAir()
                        || (state.canBeReplaced()
                        && !state.is(BlockTags.TALL_FLOWERS)
                        && !(state.getBlock() instanceof DoublePlantBlock))
                        || state.is(BlockTags.SAPLINGS)
                        || state.is(BlockTags.SMALL_FLOWERS)
                        || state.getBlock() instanceof CropBlock) {
                    floodedState = Blocks.WATER.defaultBlockState();
                }

                if (floodedState == null) {
                    // A solid, exposed riverbank block is not itself replaced. Queue its
                    // surface cell one block higher so the next flood-front pass can cover it.
                    if (!state.isAir() && state.getFluidState().isEmpty()
                            && state.isFaceSturdy(level, pos, Direction.UP)
                            && level.getBlockEntity(pos) == null) {
                        BlockPos surface = pos.above();
                        if (isInsideFloodBounds(zone, surface)
                                && level.hasChunkAt(surface)
                                && level.getBlockState(surface).isAir()) {
                            long surfacePacked = surface.asLong();
                            if (zone.visited.add(surfacePacked)) zone.pending.addLast(surfacePacked);
                        }
                    }
                    continue;
                }
                if (zone.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()
                        || totalJournaledBlocks(data) >= FLOOD_MAX_TOTAL_BLOCKS.get()) {
                    zone.pending.clear();
                    break;
                }

                if (recordAndSet(level, data, zone, pos, state, floodedState)) {
                    changes++;
                    enqueueNeighbors(zone, pos);
                    if (floodedState.getFluidState().is(FluidTags.WATER)) {
                        level.sendParticles(ParticleTypes.SPLASH,
                                pos.getX() + 0.5D, pos.getY() + 0.85D, pos.getZ() + 0.5D,
                                2, 0.25D, 0.08D, 0.25D, 0.015D);
                    }
                }
            }

            if (zone.pending.isEmpty()
                    || zone.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()
                    || totalJournaledBlocks(data) >= FLOOD_MAX_TOTAL_BLOCKS.get()) {
                finishFloodFront(level, data, zone);
            }
            if (inspected > 0) data.setDirty();
        }

        private static void finishFloodFront(ServerLevel level, FloodData data, FloodZone zone) {
            if (!zone.floodBuilding) return;
            zone.pending.clear();
            zone.floodBuilding = false;
            if (!zone.edgeWildlifeAttempted) {
                zone.edgeWildlifeAttempted = true;
                spawnFloodEdgeWildlife(level, zone);
            }
            data.setDirty();
            announce(level, "Волна достигла своего предела. Вода останется в этой зоне до спада наводнения.");
        }

        private static void spawnFloodEdgeWildlife(ServerLevel level, FloodZone zone) {
            BlockPos origin = BlockPos.of(zone.floodOrigin);
            String biome = level.getBiome(origin).unwrapKey()
                    .map(key -> key.location().getPath()).orElse("");
            boolean wetland = isWaterwayBiome(biome);

            if (level.random.nextInt(100) < FLOOD_REFUGEE_GROUP_CHANCE.get()) {
                spawnWildlifeGroup(level, zone, FLOOD_REFUGEE_IDS.get(), false,
                        2 + level.random.nextInt(2));
            }
            if (wetland && level.random.nextInt(100) < FLOOD_CROCODILE_GROUP_CHANCE.get()) {
                spawnWildlifeGroup(level, zone, FLOOD_CROCODILIAN_IDS.get(), true,
                        1 + level.random.nextInt(2));
            }
        }

        private static void spawnWildlifeGroup(ServerLevel level, FloodZone zone,
                                                List<? extends String> entityIds,
                                                boolean crocodilian, int requestedCount) {
            BlockPos origin = BlockPos.of(zone.floodOrigin);
            AABB nearbyBox = new AABB(zone.centerX - 40, origin.getY() - 12, zone.centerZ - 40,
                    zone.centerX + 40, origin.getY() + 24, zone.centerZ + 40);
            if (level.getEntitiesOfClass(Mob.class, nearbyBox).size() >= FLOOD_MAX_NEARBY_WILDLIFE.get()) return;

            List<String> shuffledIds = new ArrayList<>(entityIds);
            int spawned = 0;
            while (!shuffledIds.isEmpty() && spawned == 0) {
                int choice = level.random.nextInt(shuffledIds.size());
                String idText = shuffledIds.remove(choice);
                ResourceLocation id = ResourceLocation.tryParse(idText);
                if (id == null) continue;
                EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
                if (type == null) continue;

                for (int i = 0; i < requestedCount; i++) {
                    Entity entity = type.create(level);
                    if (!(entity instanceof Mob mob)) {
                        if (entity != null) entity.discard();
                        break;
                    }

                    BlockPos spawnPos = findWildlifeEdgePosition(level, zone, mob, crocodilian);
                    if (spawnPos == null) {
                        mob.discard();
                        break;
                    }

                    mob.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                            level.random.nextFloat() * 360.0F, 0.0F);
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
                    mob.getPersistentData().putBoolean("prehistoric_survival_flood_refugee", !crocodilian);
                    mob.getPersistentData().putBoolean("prehistoric_survival_flood_edge_predator", crocodilian);
                    if (!level.noCollision(mob) || !level.addFreshEntity(mob)) {
                        mob.discard();
                        break;
                    }
                    spawned++;
                }
            }
        }

        private static BlockPos findWildlifeEdgePosition(ServerLevel level, FloodZone zone,
                                                         Mob mob, boolean crocodilian) {
            double vx = (double) zone.playerX - zone.centerX;
            double vz = (double) zone.playerZ - zone.centerZ;
            double baseAngle = Math.atan2(vz, vx);
            if (Math.abs(vx) + Math.abs(vz) < 0.01D) baseAngle = level.random.nextDouble() * Math.PI * 2.0D;

            int minimumRadius = crocodilian ? Math.max(6, zone.radius - 8) : zone.radius + 2;
            int maximumRadius = crocodilian ? zone.radius + 4 : zone.radius + 12;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

            for (int attempt = 0; attempt < 64; attempt++) {
                double angle = baseAngle + (level.random.nextDouble() - 0.5D) * 1.65D;
                int radius = minimumRadius + level.random.nextInt(Math.max(1, maximumRadius - minimumRadius + 1));
                int x = zone.centerX + (int) Math.round(Math.cos(angle) * radius);
                int z = zone.centerZ + (int) Math.round(Math.sin(angle) * radius);

                int preferredY = zone.sourceY + level.random.nextInt(7) - 3;
                for (int dy = 6; dy >= -8; dy--) {
                    cursor.set(x, preferredY + dy, z);
                    if (!level.hasChunkAt(cursor)) continue;

                    BlockState feet = level.getBlockState(cursor);
                    BlockState head = level.getBlockState(cursor.above());
                    BlockState ground = level.getBlockState(cursor.below());
                    if (!feet.isAir() || !head.isAir()
                            || !ground.getFluidState().isEmpty()
                            || !ground.isFaceSturdy(level, cursor.below(), Direction.UP)) {
                        continue;
                    }

                    if (crocodilian && !hasAdjacentWater(level, cursor)) continue;
                    if (!crocodilian && feet.getFluidState().is(FluidTags.WATER)) continue;

                    mob.moveTo(cursor.getX() + 0.5D, cursor.getY(), cursor.getZ() + 0.5D,
                            level.random.nextFloat() * 360.0F, 0.0F);
                    if (level.noCollision(mob)) return cursor.immutable();
                }
            }
            return null;
        }

        private static boolean hasAdjacentWater(ServerLevel level, BlockPos pos) {
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (level.hasChunkAt(neighbor)
                        && level.getBlockState(neighbor).getFluidState().is(FluidTags.WATER)) return true;
            }
            return false;
        }

        private static boolean recordAndSet(ServerLevel level, FloodData data, FloodZone zone,
                                            BlockPos pos, BlockState original, BlockState replacement) {
            long packed = pos.asLong();
            if (zone.changedBlocks.containsKey(packed) || level.getBlockEntity(pos) != null) return false;
            if (zone.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()
                    || totalJournaledBlocks(data) >= FLOOD_MAX_TOTAL_BLOCKS.get()) return false;
            zone.changedBlocks.put(packed, new FloodBlockRecord(original, replacement));
            if (!level.setBlock(pos, replacement, 3)) {
                zone.changedBlocks.remove(packed);
                return false;
            }
            return true;
        }

        private static int openWoodenDoor(ServerLevel level, FloodData data, FloodZone zone,
                                          BlockPos clickedPos, BlockState clickedState) {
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
                    || !upper.is(BlockTags.WOODEN_DOORS)) return 0;

            BlockState openedLower = lower.setValue(DoorBlock.OPEN, true);
            BlockState openedUpper = upper.setValue(DoorBlock.OPEN, true);
            if (!recordAndSet(level, data, zone, lowerPos, lower, openedLower)) return 0;
            if (!recordAndSet(level, data, zone, upperPos, upper, openedUpper)) {
                level.setBlock(lowerPos, lower, 3);
                zone.changedBlocks.remove(lowerPos.asLong());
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
            return false;
        }

        private static void enqueueNeighbors(FloodZone zone, BlockPos pos) {
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!isInsideFloodBounds(zone, next)) continue;
                long packed = next.asLong();
                if (zone.visited.size() >= FLOOD_MAX_BLOCKS.get() * 8 && !zone.visited.contains(packed)) continue;
                if (zone.visited.add(packed)) zone.pending.addLast(packed);
            }
        }

        private static boolean isInsideFloodBounds(FloodZone zone, BlockPos pos) {
            if (pos.getY() < zone.minimumFloodY || pos.getY() > zone.maximumFloodY) return false;
            long dx = (long) pos.getX() - zone.centerX;
            long dz = (long) pos.getZ() - zone.centerZ;
            return dx * dx + dz * dz <= (long) zone.radius * zone.radius;
        }

        private static void beginRestoration(ServerLevel level, FloodData data, FloodZone zone, String message) {
            if (zone.stage == RESTORING) return;
            zone.stage = RESTORING;
            zone.floodBuilding = false;
            zone.pending.clear();
            zone.restorationQueue.clear();

            List<Long> positions = new ArrayList<>(zone.changedBlocks.keySet());
            for (int i = positions.size() - 1; i >= 0; i--) {
                zone.restorationQueue.addLast(positions.get(i));
            }
            data.setDirty();
            announce(level, message);
        }

        private static void processRestoration(ServerLevel level, FloodData data, FloodZone zone, int maxChanges) {
            if (zone.restorationQueue.isEmpty()) {
                if (!zone.changedBlocks.isEmpty()) rebuildRestorationQueue(data, zone);
                return;
            }

            int processed = 0;
            int inspected = 0;
            int inspectionLimit = Math.max(16, maxChanges * 8);
            while (!zone.restorationQueue.isEmpty() && processed < maxChanges && inspected < inspectionLimit) {
                long packed = zone.restorationQueue.removeFirst();
                inspected++;
                FloodBlockRecord record = zone.changedBlocks.get(packed);
                if (record == null) continue;

                BlockPos pos = BlockPos.of(packed);
                if (!level.hasChunkAt(pos)) {
                    zone.restorationQueue.addLast(packed);
                    continue;
                }

                BlockState current = level.getBlockState(pos);
                boolean playerTouched = zone.playerTouched.contains(packed);
                boolean stillFloodOwned = current.equals(record.expectedState)
                        || (current.getBlock() == record.expectedState.getBlock()
                        && record.expectedState.getFluidState().is(FluidTags.WATER)
                        && current.getFluidState().is(FluidTags.WATER));

                if (!playerTouched && stillFloodOwned) {
                    level.setBlock(pos, record.originalState, 3);
                }

                zone.changedBlocks.remove(packed);
                zone.playerTouched.remove(packed);
                processed++;
            }

            if (inspected > 0) data.setDirty();
        }

        private static void rebuildRestorationQueue(FloodData data, FloodZone zone) {
            zone.restorationQueue.clear();
            List<Long> positions = new ArrayList<>(zone.changedBlocks.keySet());
            for (int i = positions.size() - 1; i >= 0; i--) zone.restorationQueue.addLast(positions.get(i));
            data.setDirty();
        }

        private static void finishRestoration(ServerLevel level, FloodData data, FloodZone zone) {
            if (!zone.changedBlocks.isEmpty()) {
                rebuildRestorationQueue(data, zone);
                return;
            }
            data.zones.remove(zone);
            data.setDirty();
            announce(level, "В одной из зон сервера вода отступила. Все нетронутые игроками растения и блоки восстановлены.");
        }

        private static void onFluidPlacement(BlockEvent.FluidPlaceBlockEvent event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;
            FloodData data = data(level);
            BlockPos pos = event.getPos();
            BlockPos source = event.getLiquidPos();
            long sourcePacked = source.asLong();
            long destinationPacked = pos.asLong();

            for (FloodZone zone : data.zones) {
                boolean sourceInside = isInsideFloodBounds(zone, source);
                boolean destinationInside = isInsideFloodBounds(zone, pos);
                boolean sourceOwnedByFlood = !zone.playerTouched.contains(sourcePacked)
                        && (zone.changedBlocks.containsKey(sourcePacked)
                        || (zone.stage == ACTIVE && sourcePacked == zone.floodOrigin));

                if (zone.stage == RESTORING) {
                    if (sourceOwnedByFlood && event.getNewState().getFluidState().is(FluidTags.WATER)) {
                        event.setNewState(event.getOriginalState());
                        return;
                    }
                    continue;
                }

                if (zone.stage != ACTIVE || !event.getNewState().getFluidState().is(FluidTags.WATER)) continue;
                if (!sourceOwnedByFlood) continue;

                if (!destinationInside) {
                    event.setNewState(event.getOriginalState());
                    return;
                }
                if (!sourceInside || zone.changedBlocks.containsKey(destinationPacked)) return;
                if (level.getBlockEntity(pos) != null
                        || zone.changedBlocks.size() >= FLOOD_MAX_BLOCKS.get()
                        || totalJournaledBlocks(data) >= FLOOD_MAX_TOTAL_BLOCKS.get()) {
                    event.setNewState(event.getOriginalState());
                    return;
                }

                zone.changedBlocks.put(destinationPacked, new FloodBlockRecord(event.getOriginalState(), event.getNewState()));
                data.setDirty();
                return;
            }
        }

        private static void markPlayerInteraction(ServerLevel level, BlockPos pos) {
            FloodData data = data(level);
            long clicked = pos.asLong();
            long above = pos.above().asLong();
            long below = pos.below().asLong();
            boolean changed = false;
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE && zone.stage != RESTORING) continue;
                if (zone.changedBlocks.containsKey(clicked)) changed |= zone.playerTouched.add(clicked);
                if (zone.changedBlocks.containsKey(above)) changed |= zone.playerTouched.add(above);
                if (zone.changedBlocks.containsKey(below)) changed |= zone.playerTouched.add(below);
                if (zone.floodOrigin == clicked) changed |= zone.playerTouched.add(clicked);
            }
            if (changed) data.setDirty();
        }

        private static void markPlayerBucketInteraction(ServerLevel level, BlockPos first, BlockPos second) {
            FloodData data = data(level);
            long a = first.asLong();
            long b = second.asLong();
            boolean changed = false;
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE && zone.stage != RESTORING) continue;
                if (zone.changedBlocks.containsKey(a) || a == zone.floodOrigin) changed |= zone.playerTouched.add(a);
                if (zone.changedBlocks.containsKey(b) || b == zone.floodOrigin) changed |= zone.playerTouched.add(b);
            }
            if (changed) data.setDirty();
        }

        private static void markPlayerBlockChange(ServerLevel level, BlockPos pos) {
            FloodData data = data(level);
            long packed = pos.asLong();
            boolean changed = false;
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE && zone.stage != RESTORING) continue;
                if (zone.changedBlocks.containsKey(packed)) changed |= zone.playerTouched.add(packed);
            }
            if (changed) data.setDirty();
        }

        private static double predatorPressureMultiplier(Mob mob) {
            if (!(mob.level() instanceof ServerLevel level)
                    || !level.dimension().equals(Level.OVERWORLD)) return 1.0D;

            ResourceLocation mobId = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            boolean aquatic = mobId != null && AQUATIC_IDS.get().contains(mobId.toString());

            FloodData data = data(level);
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE) continue;
                long dx = (long) mob.blockPosition().getX() - zone.centerX;
                long dz = (long) mob.blockPosition().getZ() - zone.centerZ;
                int pressureRadius = zone.radius + 16;
                if (dx * dx + dz * dz > (long) pressureRadius * pressureRadius) continue;
                if (mob.blockPosition().getY() > zone.maximumFloodY + 12) continue;
                return aquatic ? FLOOD_CROCODILE_PRESSURE.get() : FLOOD_PREDATOR_PRESSURE.get();
            }
            return 1.0D;
        }

        private static boolean isMobInsideActiveFlood(Mob mob) {
            if (!(mob.level() instanceof ServerLevel level)) return false;
            FloodData data = data(level);
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE) continue;
                long dx = (long) mob.blockPosition().getX() - zone.centerX;
                long dz = (long) mob.blockPosition().getZ() - zone.centerZ;
                int radius = zone.radius + 4;
                if (dx * dx + dz * dz <= (long) radius * radius
                        && mob.blockPosition().getY() <= zone.maximumFloodY + 8) return true;
            }
            return false;
        }

        private static BlockPos findEscapePosition(Mob mob) {
            if (!(mob.level() instanceof ServerLevel level)) return null;
            FloodData data = data(level);
            FloodZone nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (FloodZone zone : data.zones) {
                if (zone.stage != ACTIVE) continue;
                double dx = mob.getX() - zone.centerX;
                double dz = mob.getZ() - zone.centerZ;
                double distance = dx * dx + dz * dz;
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = zone;
                }
            }
            if (nearest == null) return null;

            double dx = mob.getX() - nearest.centerX;
            double dz = mob.getZ() - nearest.centerZ;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.01D) {
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                dx = Math.cos(angle);
                dz = Math.sin(angle);
                length = 1.0D;
            }
            dx /= length;
            dz /= length;
            double baseAngle = Math.atan2(dz, dx);

            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int attempt = 0; attempt < 20; attempt++) {
                double angle = baseAngle + (level.random.nextDouble() - 0.5D) * 1.4D;
                int distance = nearest.radius + 10 + level.random.nextInt(13);
                int x = nearest.centerX + (int) Math.round(Math.cos(angle) * distance);
                int z = nearest.centerZ + (int) Math.round(Math.sin(angle) * distance);
                int baseY = mob.blockPosition().getY() + level.random.nextInt(9) - 4;

                for (int dy = 8; dy >= -10; dy--) {
                    cursor.set(x, baseY + dy, z);
                    if (!level.hasChunkAt(cursor)) continue;
                    BlockState feet = level.getBlockState(cursor);
                    BlockState head = level.getBlockState(cursor.above());
                    BlockState ground = level.getBlockState(cursor.below());
                    if (!feet.isAir() || !head.isAir() || !ground.getFluidState().isEmpty()
                            || !ground.isFaceSturdy(level, cursor.below(), Direction.UP)) continue;

                    double moveX = cursor.getX() + 0.5D - mob.getX();
                    double moveY = cursor.getY() - mob.getY();
                    double moveZ = cursor.getZ() + 0.5D - mob.getZ();
                    AABB candidateBox = mob.getBoundingBox().move(moveX, moveY, moveZ);
                    if (level.noCollision(mob, candidateBox)) return cursor.immutable();
                }
            }
            return null;
        }

        private static void announce(ServerLevel level, String message) {
            for (Player player : level.players()) {
                player.displayClientMessage(Component.literal(message), false);
            }
        }

        private record FloodBlockRecord(BlockState originalState, BlockState expectedState) {
        }

        private static final class FloodZone {
            private int stage = ACTIVE;
            private int centerX;
            private int centerZ;
            private int playerX;
            private int playerZ;
            private long floodOrigin;
            private int sourceY;
            private int minimumFloodY;
            private int maximumFloodY;
            private int rise;
            private int radius;
            private boolean floodBuilding;
            private boolean edgeWildlifeAttempted;
            private long eventEndsAt;
            private long lastWildlifeNoiseAt;

            private final ArrayDeque<Long> pending = new ArrayDeque<>();
            private final Set<Long> visited = new HashSet<>();
            private final LinkedHashMap<Long, FloodBlockRecord> changedBlocks = new LinkedHashMap<>();
            private final Set<Long> playerTouched = new HashSet<>();
            private final ArrayDeque<Long> restorationQueue = new ArrayDeque<>();

            private CompoundTag save() {
                CompoundTag tag = new CompoundTag();
                tag.putInt("Stage", stage);
                tag.putInt("CenterX", centerX);
                tag.putInt("CenterZ", centerZ);
                tag.putInt("PlayerX", playerX);
                tag.putInt("PlayerZ", playerZ);
                tag.putLong("FloodOrigin", floodOrigin);
                tag.putInt("SourceY", sourceY);
                tag.putInt("MinimumFloodY", minimumFloodY);
                tag.putInt("MaximumFloodY", maximumFloodY);
                tag.putInt("Rise", rise);
                tag.putInt("Radius", radius);
                tag.putBoolean("FloodBuilding", floodBuilding);
                tag.putBoolean("EdgeWildlifeAttempted", edgeWildlifeAttempted);
                tag.putLong("EventEndsAt", eventEndsAt);
                tag.putLong("LastWildlifeNoiseAt", lastWildlifeNoiseAt);
                tag.putLongArray("Pending", FloodData.toLongArray(pending));
                tag.putLongArray("Visited", FloodData.toLongArray(visited));
                tag.putLongArray("PlayerTouched", FloodData.toLongArray(playerTouched));
                tag.putLongArray("RestorationQueue", FloodData.toLongArray(restorationQueue));

                ListTag blocks = new ListTag();
                for (Map.Entry<Long, FloodBlockRecord> entry : changedBlocks.entrySet()) {
                    CompoundTag item = new CompoundTag();
                    item.putLong("Pos", entry.getKey());
                    item.put("Original", NbtUtils.writeBlockState(entry.getValue().originalState()));
                    item.put("Expected", NbtUtils.writeBlockState(entry.getValue().expectedState()));
                    blocks.add(item);
                }
                tag.put("ChangedBlocks", blocks);
                return tag;
            }

            private static FloodZone load(CompoundTag tag) {
                FloodZone zone = new FloodZone();
                zone.stage = Math.max(ACTIVE, Math.min(RESTORING, tag.getInt("Stage")));
                zone.centerX = tag.getInt("CenterX");
                zone.centerZ = tag.getInt("CenterZ");
                zone.playerX = tag.getInt("PlayerX");
                zone.playerZ = tag.getInt("PlayerZ");
                zone.floodOrigin = tag.getLong("FloodOrigin");
                zone.sourceY = tag.getInt("SourceY");
                zone.minimumFloodY = tag.getInt("MinimumFloodY");
                zone.maximumFloodY = tag.getInt("MaximumFloodY");
                zone.rise = Math.max(1, tag.getInt("Rise"));
                zone.radius = Math.max(1, tag.getInt("Radius"));
                zone.floodBuilding = tag.getBoolean("FloodBuilding");
                zone.edgeWildlifeAttempted = tag.getBoolean("EdgeWildlifeAttempted");
                zone.eventEndsAt = tag.getLong("EventEndsAt");
                zone.lastWildlifeNoiseAt = tag.getLong("LastWildlifeNoiseAt");
                for (long value : tag.getLongArray("Pending")) zone.pending.addLast(value);
                for (long value : tag.getLongArray("Visited")) zone.visited.add(value);
                for (long value : tag.getLongArray("PlayerTouched")) zone.playerTouched.add(value);
                for (long value : tag.getLongArray("RestorationQueue")) zone.restorationQueue.addLast(value);
                if (tag.contains("ChangedBlocks", Tag.TAG_LIST)) {
                    ListTag list = tag.getList("ChangedBlocks", Tag.TAG_COMPOUND);
                    for (int i = 0; i < list.size(); i++) {
                        CompoundTag item = list.getCompound(i);
                        long packed = item.getLong("Pos");
                        BlockState original = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), item.getCompound("Original"));
                        BlockState expected = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), item.getCompound("Expected"));
                        zone.changedBlocks.put(packed, new FloodBlockRecord(original, expected));
                    }
                }
                if (zone.stage == RESTORING && zone.restorationQueue.isEmpty() && !zone.changedBlocks.isEmpty()) {
                    List<Long> positions = new ArrayList<>(zone.changedBlocks.keySet());
                    for (int i = positions.size() - 1; i >= 0; i--) zone.restorationQueue.addLast(positions.get(i));
                }
                return zone;
            }
        }

        private static final class FloodData extends SavedData {
            private static final int SCHEMA_VERSION = 2;
            private int weatherStage = IDLE;
            private int rainTicks;
            private boolean attemptedDuringStorm;
            private long warningEndsAt;
            private long nextAllowedAt;
            private final List<FloodZone> zones = new ArrayList<>();

            @Override
            public void setDirty() {
                super.setDirty();
            }

            private static FloodData load(CompoundTag tag) {
                FloodData data = new FloodData();
                int savedSchema = tag.getInt("Schema");
                boolean newSchema = tag.contains("WeatherStage", Tag.TAG_INT);
                if (newSchema) {
                    data.weatherStage = Math.max(IDLE, Math.min(WARNING, tag.getInt("WeatherStage")));
                    data.rainTicks = Math.max(0, tag.getInt("RainTicks"));
                    data.attemptedDuringStorm = tag.getBoolean("AttemptedDuringStorm");
                    data.warningEndsAt = tag.getLong("WarningEndsAt");
                    data.nextAllowedAt = tag.getLong("NextAllowedAt");
                    if (tag.contains("Zones", Tag.TAG_LIST)) {
                        ListTag list = tag.getList("Zones", Tag.TAG_COMPOUND);
                        for (int i = 0; i < list.size(); i++) data.zones.add(FloodZone.load(list.getCompound(i)));
                    }
                    if (savedSchema < SCHEMA_VERSION) {
                        migrateOldZonesToRestoration(data.zones);
                        data.setDirty();
                    }
                    return data;
                }

                // Migrate old 0.3.1 single-zone SavedData without losing its restoration journal.
                int legacyStage = tag.getInt("Stage");
                data.weatherStage = legacyStage == WARNING ? WARNING : IDLE;
                data.rainTicks = Math.max(0, tag.getInt("RainTicks"));
                data.attemptedDuringStorm = tag.getBoolean("AttemptedDuringStorm");
                data.warningEndsAt = tag.getLong("WarningEndsAt");
                data.nextAllowedAt = tag.getLong("NextAllowedAt");
                if (legacyStage == ACTIVE || legacyStage == RESTORING) {
                    CompoundTag legacyZone = new CompoundTag();
                    legacyZone.putInt("Stage", legacyStage);
                    for (String key : List.of("CenterX", "CenterZ", "SourceY", "MinimumFloodY",
                            "MaximumFloodY", "Radius")) {
                        legacyZone.putInt(key, tag.getInt(key));
                    }
                    for (String key : List.of("FloodOrigin", "EventEndsAt")) {
                        legacyZone.putLong(key, tag.getLong(key));
                    }
                    for (String key : List.of("FloodBuilding")) {
                        legacyZone.putBoolean(key, tag.getBoolean(key));
                    }
                    for (String key : List.of("Pending", "Visited", "PlayerTouched", "RestorationQueue")) {
                        legacyZone.putLongArray(key, tag.getLongArray(key));
                    }
                    if (tag.contains("ChangedBlocks", Tag.TAG_LIST)) {
                        legacyZone.put("ChangedBlocks", tag.getList("ChangedBlocks", Tag.TAG_COMPOUND).copy());
                    }
                    FloodZone migrated = FloodZone.load(legacyZone);
                    data.zones.add(migrated);
                }
                if (savedSchema < SCHEMA_VERSION) {
                    migrateOldZonesToRestoration(data.zones);
                    data.setDirty();
                }
                return data;
            }

            private static void migrateOldZonesToRestoration(List<FloodZone> zones) {
                for (FloodZone zone : zones) {
                    if (zone.stage != ACTIVE) continue;
                    zone.stage = RESTORING;
                    zone.floodBuilding = false;
                    zone.pending.clear();
                    zone.restorationQueue.clear();
                    List<Long> positions = new ArrayList<>(zone.changedBlocks.keySet());
                    for (int i = positions.size() - 1; i >= 0; i--) {
                        zone.restorationQueue.addLast(positions.get(i));
                    }
                }
            }

            @Override
            public CompoundTag save(CompoundTag tag) {
                tag.putInt("Schema", SCHEMA_VERSION);
                tag.putInt("WeatherStage", weatherStage);
                tag.putInt("RainTicks", rainTicks);
                tag.putBoolean("AttemptedDuringStorm", attemptedDuringStorm);
                tag.putLong("WarningEndsAt", warningEndsAt);
                tag.putLong("NextAllowedAt", nextAllowedAt);
                ListTag list = new ListTag();
                for (FloodZone zone : zones) list.add(zone.save());
                tag.put("Zones", list);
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
            if (mob.distanceToSqr(target) < 9.0D || !point.hasRoom()) return false;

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
            if (!(mob.level() instanceof ServerLevel level) || noiseId == null
                    || !NoiseStore.claim(level, noiseId, mob.getUUID())) {
                noiseId = null;
                destination = null;
                return;
            }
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
                long time = Math.floorMod(mob.level().getDayTime(), 24000L);
                double nightSpeed = time >= 13000L && time < 23000L ? 1.22D : 1.0D;
                mob.getNavigation().moveTo(destination.x, destination.y, destination.z, speed * nightSpeed);
            }
        }
    }

    private static final class FloodEscapeGoal extends Goal {
        private final Mob mob;
        private BlockPos destination;
        private int repathDelay;

        private FloodEscapeGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!(mob.level() instanceof ServerLevel) || mob.isNoAi()
                    || !mob.isAlive() || mob.getTarget() != null || mob.isPassenger()
                    || !FloodEventManager.isMobInsideActiveFlood(mob)) return false;
            destination = FloodEventManager.findEscapePosition(mob);
            return destination != null;
        }

        @Override
        public boolean canContinueToUse() {
            return destination != null && mob.isAlive() && mob.getTarget() == null
                    && FloodEventManager.isMobInsideActiveFlood(mob)
                    && mob.distanceToSqr(Vec3.atCenterOf(destination)) > 9.0D;
        }

        @Override
        public void start() {
            repathDelay = 0;
            moveToSafety();
        }

        @Override
        public void tick() {
            if (destination == null) return;
            mob.getLookControl().setLookAt(destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D);
            if (--repathDelay <= 0) {
                repathDelay = 20;
                moveToSafety();
            }
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
            destination = null;
        }

        private void moveToSafety() {
            if (destination != null && mob.getTarget() == null) {
                mob.getNavigation().moveTo(destination.getX() + 0.5D,
                        destination.getY(), destination.getZ() + 0.5D, 1.12D);
            }
        }
    }

}
