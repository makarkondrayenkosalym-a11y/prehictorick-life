package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Stone-built smoker with the vanilla smoker block entity, inventory and smoking recipes.
 * It uses ordinary furnace fuel; crafting it does not require an unobtainable campfire.
 */
public final class StoneSmokehouseBlock extends SmokerBlock {
    public StoneSmokehouseBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                .strength(2.6F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());
    }
}
