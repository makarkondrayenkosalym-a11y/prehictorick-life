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

/** Readable inscription marker; each generated ruin can only be researched once per player. */
public final class AncientRuinMarkerBlock extends Block {
    public AncientRuinMarkerBlock() {
        super(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS)
                .strength(2.0F, 5.0F).sound(SoundType.STONE));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.CONSUME;

        String siteId = level.dimension().location() + ":" + pos.asLong();
        boolean discovered = JournalData.registerRuinDiscovery(serverPlayer, siteId);
        player.displayClientMessage(Component.translatable(discovered
                ? "message.prehistoric_survival.ruin.discovered"
                : "message.prehistoric_survival.ruin.already_read"), false);
        level.playSound(null, pos, discovered ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.CHAIN_HIT,
                SoundSource.BLOCKS, 0.7F, discovered ? 1.15F : 0.8F);
        return InteractionResult.CONSUME;
    }
}
