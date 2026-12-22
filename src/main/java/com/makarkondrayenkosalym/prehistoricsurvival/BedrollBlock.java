package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Two-block portable bed. BedBlock handles correct placement and persistent sleep. */
public final class BedrollBlock extends BedBlock {
    public BedrollBlock() {
        super(DyeColor.BROWN, BlockBehaviour.Properties.of()
                .strength(0.35F, 0.5F).sound(SoundType.WOOL).noOcclusion());
    }
}
