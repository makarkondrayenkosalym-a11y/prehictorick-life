package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/** Paleontology and surface archaeology content for expedition play. */
public final class ArchaeologyExpansion {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Block> FOSSIL_BED = BLOCKS.register("fossil_bed",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
                    .strength(2.8F, 4.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> AMBER_ORE = BLOCKS.register("amber_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GOLD_ORE)
                    .strength(3.0F, 4.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ANCIENT_RUIN_MARKER = BLOCKS.register(
            "ancient_ruin_marker", AncientRuinMarkerBlock::new);

    public static final RegistryObject<Item> FOSSIL_FRAGMENT =
            ITEMS.register("fossil_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FOSSIL_TOOTH =
            ITEMS.register("fossil_tooth", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> AMBER =
            ITEMS.register("amber", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_RESIN =
            ITEMS.register("ancient_resin", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_SPECIMEN =
            ITEMS.register("ancient_specimen", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FIELD_TROWEL =
            ITEMS.register("field_trowel", () -> new FieldTrowelItem(
                    new Item.Properties().durability(180)));
    public static final RegistryObject<Item> FOSSIL_BED_ITEM =
            ITEMS.register("fossil_bed", () -> new BlockItem(FOSSIL_BED.get(), new Item.Properties()));
    public static final RegistryObject<Item> AMBER_ORE_ITEM =
            ITEMS.register("amber_ore", () -> new BlockItem(AMBER_ORE.get(), new Item.Properties()));

    public static final RegistryObject<Feature<?>> ANCIENT_RUIN =
            FEATURES.register("ancient_ruin", () -> new AncientRuinFeature(NoneFeatureConfiguration.CODEC));

    private ArchaeologyExpansion() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
    }

    public static List<RegistryObject<Item>> itemsForCreativeTab() {
        return List.of(FOSSIL_FRAGMENT, FOSSIL_TOOTH, AMBER, ANCIENT_RESIN,
                ANCIENT_SPECIMEN, FIELD_TROWEL);
    }

    public static List<RegistryObject<Item>> blocksForCreativeTab() {
        return List.of(FOSSIL_BED_ITEM, AMBER_ORE_ITEM);
    }
}
