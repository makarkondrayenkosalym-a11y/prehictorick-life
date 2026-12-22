package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RainCollectorBlock extends BaseEntityBlock {
    public static final IntegerProperty WATER_LEVEL = IntegerProperty.create("water_level", 0, 3);
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 4, 9, 4), Block.box(12, 0, 2, 14, 9, 4),
            Block.box(2, 0, 12, 4, 9, 14), Block.box(12, 0, 12, 14, 9, 14),
            Block.box(4, 7, 4, 12, 9, 12),
            Block.box(2, 9, 2, 14, 11, 14)
    );

    public RainCollectorBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.BARREL).strength(1.7F)
                .sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(defaultBlockState().setValue(WATER_LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATER_LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RainCollectorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type,
                PrimitiveForaging.RAIN_COLLECTOR_BLOCK_ENTITY.get(), RainCollectorBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RainCollectorBlockEntity collector)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof WaterskinItem) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (WaterskinItem.waterUnits(held) > 0) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.rain_collector.empty_flask")
                        .withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.CONSUME;
            }
            if (!collector.fillFlask(held)) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.rain_collector.empty")
                        .withStyle(ChatFormatting.GOLD), true);
                return InteractionResult.CONSUME;
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.rain_collector.filled")
                    .withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.CONSUME;
        }

        if (level.isClientSide) return InteractionResult.SUCCESS;
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.rain_collector.status",
                collector.storedWater(), RainCollectorBlockEntity.CAPACITY)
                .withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RainCollectorBlockEntity collector) {
            int stored = collector.removeAllWater();
            for (int i = 0; i < stored; i++) {
                ItemStack flask = new ItemStack(PrehistoricSurvival.WATERSKIN.get());
                WaterskinItem.refillRainwater(flask);
                net.minecraft.world.Containers.dropItemStack(level,
                        pos.getX(), pos.getY(), pos.getZ(), flask);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, net.minecraft.core.Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, net.minecraft.core.Direction direction,
                                  BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
