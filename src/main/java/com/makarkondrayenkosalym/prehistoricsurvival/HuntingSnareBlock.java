package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Primitive floor snare. Plant bait lets it hold a slightly larger herbivore for longer. */
public final class HuntingSnareBlock extends Block {
    public static final BooleanProperty BAITED = BooleanProperty.create("baited");
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 2.0D, 14.0D);

    public HuntingSnareBlock() {
        super(Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(0.25F));
        registerDefaultState(defaultBlockState().setValue(BAITED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BAITED);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(PrehistoricSurvival.FORAGE_BAIT.get())) return InteractionResult.PASS;
        if (state.getValue(BAITED)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.snare.already_baited"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!player.getAbilities().instabuild) held.shrink(1);
        level.setBlock(pos, state.setValue(BAITED, true), 3);
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.snare.baited"), true);
        return InteractionResult.CONSUME;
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
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof net.minecraft.world.entity.Mob mob) {
            HuntingProgression.tryTriggerSnare(mob, pos, state.getValue(BAITED));
        }
        super.entityInside(state, level, pos, entity);
    }
}
