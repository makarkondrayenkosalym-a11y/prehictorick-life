package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Heavy timber wall made from sharpened stakes; provides a real solid camp perimeter. */
public final class PalisadeWallBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 1, 3, 16, 5),
            Block.box(6, 0, 1, 10, 16, 5),
            Block.box(13, 0, 1, 16, 16, 5),
            Block.box(0, 0, 11, 3, 16, 15),
            Block.box(6, 0, 11, 10, 16, 15),
            Block.box(13, 0, 11, 16, 16, 15),
            Block.box(0, 4, 4, 16, 7, 12),
            Block.box(0, 11, 4, 16, 14, 12));

    public PalisadeWallBlock() {
        super(Properties.copy(Blocks.SPRUCE_PLANKS)
                .strength(5.0F, 9.0F)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        // Treat the wall as a complete barrier for both players and mob pathfinding.
        return Block.box(0, 0, 0, 16, 16, 16);
    }
}
