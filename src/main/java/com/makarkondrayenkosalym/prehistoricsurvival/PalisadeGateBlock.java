package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Single-block wooden gate that opens by right-clicking; no redstone is required. */
public final class PalisadeGateBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private static final VoxelShape CLOSED_NS = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape CLOSED_EW = Block.box(6, 0, 0, 10, 16, 16);
    private static final VoxelShape OPEN_NORTH = Block.box(0, 0, 0, 3, 16, 16);
    private static final VoxelShape OPEN_EAST = Block.box(0, 0, 13, 16, 16, 16);
    private static final VoxelShape OPEN_SOUTH = Block.box(13, 0, 0, 16, 16, 16);
    private static final VoxelShape OPEN_WEST = Block.box(0, 0, 0, 16, 16, 3);

    public PalisadeGateBlock() {
        super(Properties.copy(Blocks.SPRUCE_FENCE_GATE)
                .strength(3.8F, 7.0F)
                .sound(SoundType.WOOD)
                .noOcclusion());
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(OPEN, false);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockState changed = state.cycle(OPEN);
            level.setBlock(pos, changed, 3);
            level.playSound(null, pos,
                    changed.getValue(OPEN) ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundSource.BLOCKS, 0.85F, changed.getValue(OPEN) ? 0.9F : 0.8F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static VoxelShape openShape(Direction facing) {
        return switch (facing) {
            case NORTH -> OPEN_NORTH;
            case EAST -> OPEN_EAST;
            case SOUTH -> OPEN_SOUTH;
            case WEST -> OPEN_WEST;
            default -> CLOSED_NS;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(OPEN)) return openShape(state.getValue(FACING));
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? CLOSED_NS : CLOSED_EW;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return getShape(state, level, pos, context);
    }
}
