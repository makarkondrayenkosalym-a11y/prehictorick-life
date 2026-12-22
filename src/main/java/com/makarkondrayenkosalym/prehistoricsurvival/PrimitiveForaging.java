package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrimitiveForaging {
    private static final String TREE_FELLING = "prehistoric_survival_tree_felling_active";
    private static final int MAX_TREE_LOGS = 48;

    private static final Tier FLINT_AXE_TIER = new Tier() {
        @Override public int getUses() { return 22; }
        // Still primitive, but reliable enough to make the first hours playable.
        @Override public float getSpeed() { return 0.85F; }
        @Override public float getAttackDamageBonus() { return 0.0F; }
        @Override public int getLevel() { return 0; }
        @Override public int getEnchantmentValue() { return 4; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };

    private static final Tier FLINT_PICK_TIER = new Tier() {
        @Override public int getUses() { return 26; }
        // Deliberately slower than a wooden pickaxe: primitive stoneworking is laborious.
        // Below wood-tier efficiency, but no longer an unreasonable grind.
        @Override public float getSpeed() { return 0.72F; }
        @Override public float getAttackDamageBonus() { return 0.0F; }
        @Override public int getLevel() { return 0; }
        @Override public int getEnchantmentValue() { return 3; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Item> FLINT_PEBBLE =
            ITEMS.register("flint_pebble", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DRY_BRANCH =
            ITEMS.register("dry_branch", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLINT_SHARD =
            ITEMS.register("flint_shard", () -> new Item(new Item.Properties()));

    /** A short, weak and very slow first-stage axe. The crafting remainder preserves it when knapping. */
    public static final RegistryObject<Item> FLINT_HATCHET =
            ITEMS.register("flint_hatchet", () -> new AxeItem(FLINT_AXE_TIER, 1.0F, -3.55F,
                    new Item.Properties().durability(22)) {
                @Override public boolean hasCraftingRemainingItem() { return true; }
                @Override public ItemStack getCraftingRemainingItem(ItemStack stack) { return stack.copy(); }
            });

    /** Primitive pickaxe: it can work natural stone, but does so slowly. */
    public static final RegistryObject<Item> FLINT_PICKAXE =
            ITEMS.register("flint_pickaxe", () -> new PickaxeItem(FLINT_PICK_TIER, 0, -3.35F,
                    new Item.Properties().durability(26)) {
                @Override public boolean hasCraftingRemainingItem() { return true; }
                @Override public ItemStack getCraftingRemainingItem(ItemStack stack) { return stack.copy(); }
            });

    public static final RegistryObject<Item> TREE_BARK =
            ITEMS.register("tree_bark", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BARK_CORD =
            ITEMS.register("bark_cord", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROUGH_STONE =
            ITEMS.register("rough_stone", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> STONE_AXE_HEAD =
            ITEMS.register("stone_axe_head", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STONE_PICKAXE_HEAD =
            ITEMS.register("stone_pickaxe_head", () -> new Item(new Item.Properties()));

    /** Legacy item retained only so older inventories remain loadable. */
    public static final RegistryObject<Item> STONE_TOOL_HEAD =
            ITEMS.register("stone_tool_head", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> STONE_HATCHET =
            ITEMS.register("stone_hatchet", () -> new AxeItem(Tiers.STONE, 4.0F, -3.1F,
                    new Item.Properties().durability(240)));
    public static final RegistryObject<Item> STONE_PICKAXE =
            ITEMS.register("stone_pickaxe", () -> new PickaxeItem(Tiers.STONE, 1, -2.8F,
                    new Item.Properties().durability(220)));

    // Kept registered so worlds containing the earlier 1.10.39 manual still load.
    public static final RegistryObject<Item> STONEWORKING_MANUAL =
            ITEMS.register("stoneworking_manual", StoneworkingManualItem::new);

    public static final RegistryObject<Item> COAL_FRAGMENT =
            ITEMS.register("coal_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLINT_SPARK =
            ITEMS.register("flint_spark", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TINDER_BUNDLE =
            ITEMS.register("tinder_bundle", TinderBundleItem::new);
    public static final RegistryObject<Item> FIRE_DRILL =
            ITEMS.register("fire_drill", FireDrillItem::new);

    private static final VoxelShape STONE_SHAPE = Shapes.or(
            Block.box(2, 0, 3, 8, 3, 9), Block.box(8, 0, 5, 14, 2, 10),
            Block.box(6, 0, 10, 10, 1, 13));
    private static final VoxelShape BRANCH_SHAPE = Shapes.or(
            Block.box(1, 0, 6, 15, 2, 8), Block.box(5, 0, 2, 8, 1, 13),
            Block.box(10, 0, 7, 14, 1, 10));
    private static final VoxelShape COAL_SHAPE = Shapes.or(
            Block.box(2, 0, 4, 8, 3, 10), Block.box(7, 0, 2, 13, 2, 8),
            Block.box(8, 0, 8, 12, 1, 13));

    public static final RegistryObject<Block> LOOSE_STONES = BLOCKS.register("loose_stones",
            () -> new ForagePatchBlock(FLINT_PEBBLE, 1, 2, SoundType.STONE.getHitSound(), SoundType.STONE, STONE_SHAPE));
    public static final RegistryObject<Block> FALLEN_BRANCHES = BLOCKS.register("fallen_branches",
            () -> new ForagePatchBlock(DRY_BRANCH, 1, 2, SoundType.WOOD.getHitSound(), SoundType.WOOD, BRANCH_SHAPE));
    /** Rare coal fragments on natural clearings and forest floors. */
    public static final RegistryObject<Block> LOOSE_CHARCOAL = BLOCKS.register("loose_charcoal",
            () -> new ForagePatchBlock(COAL_FRAGMENT, 1, 1, SoundType.STONE.getHitSound(), SoundType.STONE, COAL_SHAPE));

    /** Unlit kindling base; a flint strike has a 20% chance to turn it into a live vanilla campfire. */
    public static final RegistryObject<Block> CAMPFIRE_BASE = BLOCKS.register(
            "campfire_base", CampfireBaseBlock::new);
    public static final RegistryObject<Item> CAMPFIRE_BASE_ITEM = ITEMS.register(
            "campfire_base", () -> new BlockItem(CAMPFIRE_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Block> DRYING_RACK = BLOCKS.register(
            "drying_rack", DryingRackBlock::new);
    public static final RegistryObject<Item> DRYING_RACK_ITEM = ITEMS.register(
            "drying_rack", () -> new CampEquipmentBlockItem(DRYING_RACK.get(),
                    "tooltip.prehistoric_survival.block.drying_rack"));
    public static final RegistryObject<BlockEntityType<DryingRackBlockEntity>> DRYING_RACK_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("drying_rack", () ->
                    BlockEntityType.Builder.of(DryingRackBlockEntity::new, DRYING_RACK.get()).build(null));

    public static final RegistryObject<Block> BEDROLL = BLOCKS.register("bedroll", BedrollBlock::new);
    public static final RegistryObject<Item> BEDROLL_ITEM = ITEMS.register("bedroll",
            () -> new CampEquipmentBlockItem(BEDROLL.get(),
                    "tooltip.prehistoric_survival.block.bedroll"));

    public static final RegistryObject<Block> SAWHORSE = BLOCKS.register("sawhorse", SawhorseBlock::new);
    public static final RegistryObject<Item> SAWHORSE_ITEM = ITEMS.register("sawhorse",
            () -> new CampEquipmentBlockItem(SAWHORSE.get(),
                    "tooltip.prehistoric_survival.block.sawhorse"));
    public static final RegistryObject<BlockEntityType<SawhorseBlockEntity>> SAWHORSE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("sawhorse", () ->
                    BlockEntityType.Builder.of(SawhorseBlockEntity::new, SAWHORSE.get()).build(null));
    public static final RegistryObject<Item> HAND_SAW = ITEMS.register("hand_saw", HandSawItem::new);

    public static final RegistryObject<Block> RAIN_COLLECTOR = BLOCKS.register(
            "rain_collector", RainCollectorBlock::new);
    public static final RegistryObject<Item> RAIN_COLLECTOR_ITEM = ITEMS.register("rain_collector",
            () -> new CampEquipmentBlockItem(RAIN_COLLECTOR.get(),
                    "tooltip.prehistoric_survival.block.rain_collector"));
    public static final RegistryObject<BlockEntityType<RainCollectorBlockEntity>> RAIN_COLLECTOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("rain_collector", () ->
                    BlockEntityType.Builder.of(RainCollectorBlockEntity::new, RAIN_COLLECTOR.get()).build(null));

    public static final RegistryObject<Block> SCARECROW = BLOCKS.register("scarecrow", ScarecrowBlock::new);
    public static final RegistryObject<Item> SCARECROW_ITEM = ITEMS.register("scarecrow",
            () -> new CampEquipmentBlockItem(SCARECROW.get(),
                    "tooltip.prehistoric_survival.block.scarecrow"));
    public static final RegistryObject<BlockEntityType<ScarecrowBlockEntity>> SCARECROW_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("scarecrow", () ->
                    BlockEntityType.Builder.of(ScarecrowBlockEntity::new, SCARECROW.get()).build(null));

    /** Defensive camp stakes that injure dangerous catalogued wildlife, never players. */
    public static final RegistryObject<Block> BONE_SPIKES =
            BLOCKS.register("bone_spikes", BoneSpikesBlock::new);
    public static final RegistryObject<Item> BONE_SPIKES_ITEM =
            ITEMS.register("bone_spikes", () -> new BlockItem(BONE_SPIKES.get(), new Item.Properties()));

    private PrimitiveForaging() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ITEMS.register(modBus);
    }

    /** Loose primitive materials, tools and manuals for the Items creative tab. */
    public static List<RegistryObject<Item>> itemsForCreativeTab() {
        return List.of(FLINT_PEBBLE, DRY_BRANCH, FLINT_SHARD, FLINT_HATCHET, FLINT_PICKAXE,
                TREE_BARK, BARK_CORD, ROUGH_STONE, STONE_AXE_HEAD, STONE_PICKAXE_HEAD,
                STONE_TOOL_HEAD, STONE_HATCHET, STONE_PICKAXE, STONEWORKING_MANUAL,
                COAL_FRAGMENT, FLINT_SPARK, TINDER_BUNDLE, FIRE_DRILL, HAND_SAW);
    }

    /** Functional camp constructions for the Blocks creative tab. */
    public static List<RegistryObject<Item>> blockItemsForCreativeTab() {
        return List.of(CAMPFIRE_BASE_ITEM, DRYING_RACK_ITEM, BEDROLL_ITEM, SAWHORSE_ITEM,
                RAIN_COLLECTOR_ITEM, SCARECROW_ITEM, BONE_SPIKES_ITEM);
    }

    @SubscribeEvent
    public static void preventHandChopping(BlockEvent.BreakEvent event) {
        if (!event.getState().is(BlockTags.LOGS)) return;
        Player player = event.getPlayer();
        if (player.isCreative() || player.isSpectator()) return;

        Item heldItem = player.getMainHandItem().getItem();
        if (heldItem == FLINT_HATCHET.get()) return;
        if (PrimitiveProgression.isStoneAgeUnlocked(player) && heldItem instanceof AxeItem) return;

        event.setCanceled(true);
        long now = player.level().getGameTime();
        var data = player.getPersistentData();
        if (now - data.getLong("prehistoric_survival_next_woodcut_hint") >= 40L) {
            data.putLong("prehistoric_survival_next_woodcut_hint", now);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.woodcutting.need_hatchet"), true);
        }
    }

    /**
     * Fell a connected natural tree from its lowest log. A nearby leaf canopy and
     * natural soil are required; player-built log walls and beams are ignored.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void fellNaturalTree(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.isCreative() || player.isSpectator()) return;
        if (!event.getState().is(BlockTags.LOGS)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (player.getPersistentData().getBoolean(TREE_FELLING)) return;

        Item held = player.getMainHandItem().getItem();
        boolean validHatchet = held == FLINT_HATCHET.get()
                || (PrimitiveProgression.isStoneAgeUnlocked(player) && held instanceof AxeItem);
        if (!validHatchet) return;

        BlockPos root = event.getPos();
        BlockState ground = level.getBlockState(root.below());
        boolean naturalSoil = ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND)
                || ground.is(Blocks.PODZOL) || ground.is(Blocks.MYCELIUM)
                || ground.is(Blocks.MUD) || ground.is(Blocks.ROOTED_DIRT);
        if (!naturalSoil) return;

        List<BlockPos> logs = findConnectedTreeLogs(level, root);
        if (logs.size() < 3) return;
        int lowestY = logs.stream().mapToInt(BlockPos::getY).min().orElse(root.getY());
        if (root.getY() != lowestY || !hasNearbyLeaves(level, logs)) return;

        event.setCanceled(true);
        player.getPersistentData().putBoolean(TREE_FELLING, true);
        logs.sort((first, second) -> Integer.compare(second.getY(), first.getY()));
        int felled = 0;
        try {
            for (BlockPos logPos : logs) {
                if (level.getBlockState(logPos).is(BlockTags.LOGS)
                        && level.destroyBlock(logPos, true, player)) {
                    felled++;
                    if (held == FLINT_HATCHET.get() || PrimitiveProgression.isStoneAgeUnlocked(player)) {
                        giveMaterial(player, TREE_BARK.get(), 1);
                    }
                }
            }
        } finally {
            player.getPersistentData().putBoolean(TREE_FELLING, false);
        }

        if (felled > 1) {
            player.getPersistentData().putBoolean("prehistoric_survival_tree_bark_found", true);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.woodcutting.tree_felled", felled), true);
            player.getMainHandItem().hurtAndBreak(felled, player,
                    p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        }
    }

    private static List<BlockPos> findConnectedTreeLogs(ServerLevel level, BlockPos root) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(root.immutable());

        while (!queue.isEmpty() && found.size() < MAX_TREE_LOGS) {
            BlockPos pos = queue.removeFirst();
            if (!visited.add(pos)) continue;
            if (Math.abs(pos.getX() - root.getX()) > 4
                    || Math.abs(pos.getZ() - root.getZ()) > 4
                    || pos.getY() < root.getY() - 1
                    || pos.getY() > root.getY() + 18) continue;
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(BlockTags.LOGS)) continue;

            found.add(pos);
            for (Direction direction : Direction.values()) queue.addLast(pos.relative(direction));
        }
        return found;
    }

    private static boolean hasNearbyLeaves(ServerLevel level, List<BlockPos> logs) {
        for (BlockPos log : logs) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -1; dy <= 4; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        BlockPos leafPos = log.offset(dx, dy, dz);
                        if (level.hasChunkAt(leafPos)
                                && level.getBlockState(leafPos).is(BlockTags.LEAVES)) return true;
                    }
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void collectPrimitiveMaterials(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        Player player = event.getPlayer();
        if (player.level().isClientSide || player.isCreative() || player.isSpectator()) return;
        if (player.getPersistentData().getBoolean(TREE_FELLING)) return;

        ItemStack held = player.getMainHandItem();
        if (event.getState().is(BlockTags.LOGS)
                && (held.is(FLINT_HATCHET.get())
                || (PrimitiveProgression.isStoneAgeUnlocked(player) && held.getItem() instanceof AxeItem))) {
            giveMaterial(player, TREE_BARK.get(), 1);
        }

        boolean naturalStone = event.getState().is(BlockTags.BASE_STONE_OVERWORLD)
                || event.getState().is(Blocks.COBBLESTONE);
        if (naturalStone && (held.is(FLINT_PICKAXE.get())
                || (held.is(STONE_PICKAXE.get()) && PrimitiveProgression.isStoneAgeUnlocked(player)))) {
            giveMaterial(player, ROUGH_STONE.get(), 1);
        }
    }

    @SubscribeEvent
    public static void preventForagePatchBreaking(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.isCreative() || player.isSpectator()) return;
        if (event.getState().is(LOOSE_STONES.get())
                || event.getState().is(FALLEN_BRANCHES.get())
                || event.getState().is(LOOSE_CHARCOAL.get())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.foraging.gather_by_hand"), true);
        }
    }

    private static void giveMaterial(Player player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
