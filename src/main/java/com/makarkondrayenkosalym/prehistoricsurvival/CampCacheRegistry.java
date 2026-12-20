package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registrations for the camp cache and its persistent inventory. */
public final class CampCacheRegistry {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Block> CAMP_CACHE =
            BLOCKS.register("camp_cache", CampCacheBlock::new);
    public static final RegistryObject<Item> CAMP_CACHE_ITEM =
            ITEMS.register("camp_cache", () -> new BlockItem(CAMP_CACHE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<CampCacheBlockEntity>> CAMP_CACHE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("camp_cache", () ->
                    BlockEntityType.Builder.of(CampCacheBlockEntity::new, CAMP_CACHE.get()).build(null));

    private CampCacheRegistry() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(CampCacheRegistry::addCreativeItem);
    }

    private static void addCreativeItem(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CAMP_CACHE_ITEM);
        }
    }
}
