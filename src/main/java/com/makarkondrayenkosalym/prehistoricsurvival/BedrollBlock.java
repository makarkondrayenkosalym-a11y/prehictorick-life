package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A portable sleep mat: it works in cold, damp and threatened places, but does not set spawn. */
public final class BedrollBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1, 0, 2, 15, 3, 14);

    public BedrollBlock() {
        super(BlockBehaviour.Properties.of().strength(0.35F).sound(SoundType.WOOL)
                .noOcclusion().noCollission());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        long time = Math.floorMod(level.getDayTime(), 24_000L);
        boolean night = time >= 12_542L || time < 100L;
        if (!night && !level.isThundering()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_day"), true);
            return InteractionResult.CONSUME;
        }

        if (serverPlayer.isSleeping()) return InteractionResult.CONSUME;
        // startSleeping skips the vanilla bed safety scan, allowing a risky field sleep.
        // CampSleepRules explicitly excludes this block so cold/wet restrictions do not reapply.
        serverPlayer.startSleeping(pos);
        serverPlayer.serverLevel().updateSleepingPlayerList();
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER,
                SoundSource.BLOCKS, 0.75F, 0.75F);
        serverPlayer.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.sleep.bedroll_started"), true);
        return InteractionResult.CONSUME;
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
}
