package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Two-block portable bed. It deliberately calls startSleeping directly:
 * unlike startSleepInBed, this skips the hostile-nearby check and never sets spawn.
 */
public final class BedrollBlock extends BedBlock {
    public BedrollBlock() {
        super(DyeColor.BROWN, BlockBehaviour.Properties.copy(Blocks.BROWN_BED)
                .strength(0.35F, 0.5F).sound(SoundType.WOOL).noOcclusion());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.CONSUME;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.CONSUME;

        // Both halves route the interaction to the head, just like a vanilla bed.
        BlockPos headPos = pos;
        BlockState headState = state;
        if (state.getValue(PART) != BedPart.HEAD) {
            headPos = pos.relative(state.getValue(FACING));
            headState = level.getBlockState(headPos);
        }
        if (!headState.is(this) || headState.getValue(PART) != BedPart.HEAD) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_broken"), true);
            return InteractionResult.CONSUME;
        }

        long time = Math.floorMod(level.getDayTime(), 24_000L);
        boolean night = time >= 12_542L || time < 100L;
        if (!night && !level.isThundering()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_day"), true);
            return InteractionResult.CONSUME;
        }
        if (serverPlayer.isSleeping()) return InteractionResult.CONSUME;

        // Do not persist the OCCUPIED state. Direct sleepers don't use vanilla's
        // wake-up callback to clear it, so a saved flag would permanently lock the bed.
        if (!level.getEntitiesOfClass(Player.class,
                    new AABB(headPos).inflate(1.0D, 0.6D, 1.0D),
                    other -> other != player && other.isSleeping()).isEmpty()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sleep.bedroll_occupied"), true);
            return InteractionResult.CONSUME;
        }

        // BedBlock's built-in placement/state logic is retained, but this direct
        // call bypasses the normal bed's nearby-monster restriction and spawn setting.
        serverPlayer.startSleeping(headPos);
        serverPlayer.serverLevel().updateSleepingPlayerList();
        level.playSound(null, headPos, SoundEvents.ARMOR_EQUIP_LEATHER,
                SoundSource.BLOCKS, 0.8F, 0.8F);
        serverPlayer.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.sleep.bedroll_started"), true);
        return InteractionResult.CONSUME;
    }
}
