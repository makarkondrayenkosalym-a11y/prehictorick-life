package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Unlit campfire kindling. Each flint strike consumes one flint and rolls
 * an independent 20% ignition chance. The block is replaced by a vanilla
 * lit campfire only after a successful strike.
 */
public final class CampfireBaseBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 6, 16, 3, 10),
            Block.box(6, 0, 0, 10, 3, 16),
            Block.box(4, 3, 7, 12, 4, 9),
            Block.box(7, 3, 4, 9, 4, 12),
            Block.box(5, 3, 5, 11, 5, 11)
    );

    public CampfireBaseBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
                .strength(0.45F, 1.0F)
                .noCollission()
                .noOcclusion()
                .sound(SoundType.WOOD));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos supportPos = pos.below();
        BlockState support = level.getBlockState(supportPos);
        return support.getFluidState().isEmpty()
                && support.isFaceSturdy(level, supportPos, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack flint = player.getItemInHand(hand);
        boolean isSpark = flint.is(PrimitiveForaging.FLINT_SPARK.get());
        boolean isTinder = flint.is(PrimitiveForaging.TINDER_BUNDLE.get());
        boolean isFlint = flint.is(PrimitiveForaging.FLINT_SHARD.get()) || flint.is(Items.FLINT) || isSpark;
        boolean isFireDrill = flint.getItem() instanceof FireDrillItem;
        if (!isFlint && !isFireDrill && !isTinder) {
            // Let Minecraft try the offhand before showing the empty-hand hint.
            if (flint.isEmpty() && player.getOffhandItem().isEmpty()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.campfire.use_flint"), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }

        // The client predicts the interaction; only the server consumes and rolls.
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!player.getAbilities().instabuild) {
            if (isFireDrill) {
                flint.hurtAndBreak(1, player, entity -> {});
            } else {
                flint.shrink(1);
            }
        }

        float ignitionChance = isFireDrill ? 0.35F : isSpark ? 0.70F : isTinder ? 0.55F : 0.20F;
        boolean ignited = level.getRandom().nextFloat() < ignitionChance;
        if (ignited) {
            BlockState burningCampfire = Blocks.CAMPFIRE.defaultBlockState()
                    .setValue(CampfireBlock.LIT, true)
                    .setValue(CampfireBlock.FACING, player.getDirection().getOpposite());
            level.setBlock(pos, burningCampfire, 3);
            if (level instanceof ServerLevel serverLevel) {
                CampfireFuelSystem.startNewFire(serverLevel, pos);
            }
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE,
                    SoundSource.BLOCKS, 0.85F, 0.92F + level.getRandom().nextFloat() * 0.16F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
                        10, 0.22D, 0.08D, 0.22D, 0.015D);
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                        7, 0.18D, 0.12D, 0.18D, 0.01D);
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.campfire.ignition_success"), true);
        } else {
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE,
                    SoundSource.BLOCKS, 0.55F, 0.75F + level.getRandom().nextFloat() * 0.15F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        pos.getX() + 0.5D, pos.getY() + 0.28D, pos.getZ() + 0.5D,
                        3, 0.12D, 0.04D, 0.12D, 0.005D);
            }
            player.displayClientMessage(Component.translatable(isFireDrill
                    ? "message.prehistoric_survival.campfire.fire_drill_failed"
                    : "message.prehistoric_survival.campfire.ignition_failed"), true);
        }

        return InteractionResult.CONSUME;
    }
}
