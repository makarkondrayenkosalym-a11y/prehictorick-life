package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Stone-built smoker upgrade with the vanilla smoker inventory and all smoking recipes. */
public final class StoneSmokehouseBlock extends SmokerBlock {
    public StoneSmokehouseBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.SMOKER)
                .strength(2.6F, 5.0F).sound(SoundType.STONE));
    }
}
