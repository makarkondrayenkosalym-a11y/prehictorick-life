package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Compact one-block sleeping mat; no respawn point and no hostile-nearby restriction. */
public final class BedrollBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 4.0D, 15.0D);

    public BedrollBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(0.35F, 0.5F)
                .sound(SoundType.WOOL)
                .noOcclusion());
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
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
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                               BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                        BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.CONSUME;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.CONSUME;

        long time = Math.floorMod(level.getDayTime(), 24_000L);
        boolean night = time >= 12_542L || time < 100L;
        if (!night && !level.isThundering()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_day"), true);
            return InteractionResult.CONSUME;
        }
        if (serverPlayer.isSleeping()) return InteractionResult.CONSUME;

        if (!level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(1.0D, 0.6D, 1.0D),
                other -> other != player && other.isSleeping()).isEmpty()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_occupied"), true);
            return InteractionResult.CONSUME;
        }

        serverPlayer.startSleeping(pos);
        serverPlayer.serverLevel().updateSleepingPlayerList();
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER,
                SoundSource.BLOCKS, 0.8F, 0.8F);
        serverPlayer.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.sleep.bedroll_started"), true);
        return InteractionResult.CONSUME;
    }
}
