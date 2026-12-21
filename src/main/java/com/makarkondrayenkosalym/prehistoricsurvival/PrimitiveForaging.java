package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrimitiveForaging {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Item> FLINT_PEBBLE =
            ITEMS.register("flint_pebble", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DRY_BRANCH =
            ITEMS.register("dry_branch", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLINT_SHARD =
            ITEMS.register("flint_shard", () -> new Item(new Item.Properties()));

    /** A short, weak but serviceable first tool. */
    public static final RegistryObject<Item> FLINT_HATCHET =
            ITEMS.register("flint_hatchet", () -> new AxeItem(Tiers.WOOD, 2.0F, -3.4F,
                    new Item.Properties().durability(72)));
    public static final RegistryObject<Item> FLINT_PICKAXE =
            ITEMS.register("flint_pickaxe", () -> new PickaxeItem(Tiers.WOOD, 1, -3.1F,
                    new Item.Properties().durability(84)));

    public static final RegistryObject<Item> TREE_BARK =
            ITEMS.register("tree_bark", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BARK_CORD =
            ITEMS.register("bark_cord", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROUGH_STONE =
            ITEMS.register("rough_stone", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STONE_TOOL_HEAD =
            ITEMS.register("stone_tool_head", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> STONE_HATCHET =
            ITEMS.register("stone_hatchet", () -> new AxeItem(Tiers.STONE, 4.0F, -3.1F,
                    new Item.Properties().durability(240)));
    public static final RegistryObject<Item> STONE_PICKAXE =
            ITEMS.register("stone_pickaxe", () -> new PickaxeItem(Tiers.STONE, 1, -2.8F,
                    new Item.Properties().durability(220)));

    // Kept registered so older worlds containing this item remain loadable. It is no longer
    // part of progression: stone tools are earned through materials, not a timed manual.
    public static final RegistryObject<Item> STONEWORKING_MANUAL =
            ITEMS.register("stoneworking_manual", StoneworkingManualItem::new);

    private static final VoxelShape STONE_SHAPE = Shapes.or(
            Block.box(2, 0, 3, 8, 3, 9), Block.box(8, 0, 5, 14, 2, 10),
            Block.box(6, 0, 10, 10, 1, 13));
    private static final VoxelShape BRANCH_SHAPE = Shapes.or(
            Block.box(1, 0, 6, 15, 2, 8), Block.box(5, 0, 2, 8, 1, 13),
            Block.box(10, 0, 7, 14, 1, 10));

    public static final RegistryObject<Block> LOOSE_STONES = BLOCKS.register("loose_stones",
            () -> new ForagePatchBlock(FLINT_PEBBLE, 1, 2, SoundType.STONE.getHitSound(), SoundType.STONE, STONE_SHAPE));
    public static final RegistryObject<Block> FALLEN_BRANCHES = BLOCKS.register("fallen_branches",
            () -> new ForagePatchBlock(DRY_BRANCH, 1, 2, SoundType.WOOD.getHitSound(), SoundType.WOOD, BRANCH_SHAPE));

    private PrimitiveForaging() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(PrimitiveForaging::addCreativeItems);
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FLINT_HATCHET);
            event.accept(FLINT_PICKAXE);
            event.accept(STONE_HATCHET);
            event.accept(STONE_PICKAXE);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(FLINT_PEBBLE);
            event.accept(DRY_BRANCH);
            event.accept(FLINT_SHARD);
            event.accept(TREE_BARK);
            event.accept(BARK_CORD);
            event.accept(ROUGH_STONE);
            event.accept(STONE_TOOL_HEAD);
        }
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

    @SubscribeEvent
    public static void collectPrimitiveMaterials(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.level().isClientSide || player.isCreative() || player.isSpectator()) return;

        ItemStack held = player.getMainHandItem();
        if (event.getState().is(BlockTags.LOGS) && held.is(FLINT_HATCHET.get())) {
            giveMaterial(player, TREE_BARK.get(), 1);
        }

        boolean naturalStone = event.getState().is(BlockTags.BASE_STONE_OVERWORLD)
                || event.getState().is(Blocks.COBBLESTONE);
        if (naturalStone && held.is(FLINT_PICKAXE.get())) {
            giveMaterial(player, ROUGH_STONE.get(), 1);
        }
    }

    private static void giveMaterial(Player player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
