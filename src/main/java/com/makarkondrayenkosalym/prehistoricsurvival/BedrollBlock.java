package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A two-block bedroll with a thin mattress that rests directly on the ground. */
public final class BedrollBlock extends BedBlock {
    private static final VoxelShape LOW_PROFILE = Block.box(0, 0, 0, 16, 3, 16);

    public BedrollBlock() {
        super(DyeColor.BROWN, BlockBehaviour.Properties.of()
                .strength(0.35F, 0.5F).sound(SoundType.WOOL).noOcclusion());
    }

    /**
     * BedBlock defaults to ENTITYBLOCK_ANIMATED and therefore bypasses ordinary
     * blockstate JSON models. Bedroll is a low-profile camping mat, not a vanilla
     * bed renderer; force the custom foot/head models and their textures to render.
     */
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LOW_PROFILE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return LOW_PROFILE;
    }
}
