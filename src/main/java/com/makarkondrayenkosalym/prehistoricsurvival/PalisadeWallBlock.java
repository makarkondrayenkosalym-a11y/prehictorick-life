package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Two-block-high camp palisade. One crafted item places both halves and both halves
 * behave as one structure when mined; the upper half never creates a duplicate drop.
 */
public final class PalisadeWallBlock extends Block {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<DoubleBlockHalf> HALF =
            BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape LOWER_SHAPE = Shapes.or(
            Block.box(0, 0, 1, 3, 16, 5),
            Block.box(6, 0, 1, 10, 16, 5),
            Block.box(13, 0, 1, 16, 16, 5),
            Block.box(0, 0, 11, 3, 16, 15),
            Block.box(6, 0, 11, 10, 16, 15),
            Block.box(13, 0, 11, 16, 16, 15),
            Block.box(0, 4, 4, 16, 7, 12),
            Block.box(0, 11, 4, 16, 14, 12));
    private static final VoxelShape UPPER_SHAPE = Shapes.or(
            Block.box(0, 0, 1, 3, 13, 5),
            Block.box(6, 0, 1, 10, 13, 5),
            Block.box(13, 0, 1, 16, 13, 5),
            Block.box(0, 0, 11, 3, 13, 15),
            Block.box(6, 0, 11, 10, 13, 15),
            Block.box(13, 0, 11, 16, 13, 15),
            Block.box(0, 4, 4, 16, 7, 12),
            Block.box(0, 10, 4, 16, 12, 12),
            Block.box(0, 13, 2, 3, 15, 4),
            Block.box(6, 13, 2, 10, 15, 4),
            Block.box(13, 13, 2, 16, 15, 4),
            Block.box(0, 13, 12, 3, 15, 14),
            Block.box(6, 13, 12, 10, 15, 14),
            Block.box(13, 13, 12, 16, 15, 14));

    public PalisadeWallBlock() {
        super(Properties.copy(Blocks.SPRUCE_PLANKS)
                .strength(5.0F, 9.0F)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops());
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos upperPos = context.getClickedPos().above();
        BlockState upperState = context.getLevel().getBlockState(upperPos);
        return upperState.canBeReplaced(context)
                ? defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (half == DoubleBlockHalf.UPPER && direction == Direction.DOWN) {
            BlockState below = level.getBlockState(pos.below());
            if (!below.is(this) || below.getValue(HALF) != DoubleBlockHalf.LOWER) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        if (half == DoubleBlockHalf.LOWER && direction == Direction.UP) {
            BlockState above = level.getBlockState(pos.above());
            if (!above.is(this) || above.getValue(HALF) != DoubleBlockHalf.UPPER) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockState below = level.getBlockState(pos.below());
            return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
        }
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos otherPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
            BlockState other = level.getBlockState(otherPos);
            if (other.is(this)) {
                if (state.getValue(HALF) == DoubleBlockHalf.UPPER && !player.getAbilities().instabuild) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                            new ItemStack(PrehistoricSurvival.PALISADE_WALL.get()));
                }
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : LOWER_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        // A continuous, full-width barrier prevents both player and dinosaur pathfinding.
        return Block.box(0, 0, 0, 16, 16, 16);
    }
}
