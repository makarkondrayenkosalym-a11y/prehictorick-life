package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Careful excavation tool: improves recovery from fossil beds and amber seams. */
public final class FieldTrowelItem extends Item {
    public FieldTrowelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        boolean fossil = state.is(ArchaeologyExpansion.FOSSIL_BED.get());
        boolean amber = state.is(ArchaeologyExpansion.AMBER_ORE.get());
        if (!fossil && !amber) return InteractionResult.PASS;

        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.CONSUME;
        }

        ItemStack tool = context.getItemInHand();
        var random = serverLevel.getRandom();
        int fragments = 0;
        boolean rareFind = false;

        if (fossil) {
            fragments = 2 + random.nextInt(3);
            if (random.nextFloat() < 0.16F) {
                Block.popResource(level, pos, new ItemStack(ArchaeologyExpansion.FOSSIL_TOOTH.get()));
                rareFind = true;
            }
            if (random.nextFloat() < 0.06F) {
                Block.popResource(level, pos, new ItemStack(ArchaeologyExpansion.ANCIENT_RESIN.get()));
                rareFind = true;
            }
        } else {
            Block.popResource(level, pos, new ItemStack(ArchaeologyExpansion.AMBER.get(), 1 + random.nextInt(2)));
            if (random.nextFloat() < 0.30F) fragments = 1;
            if (random.nextFloat() < 0.12F) {
                Block.popResource(level, pos, new ItemStack(ArchaeologyExpansion.ANCIENT_RESIN.get()));
            }
            rareFind = true;
        }

        if (fragments > 0) {
            Block.popResource(level, pos, new ItemStack(ArchaeologyExpansion.FOSSIL_FRAGMENT.get(), fragments));
        }
        level.removeBlock(pos, false);
        if (!serverPlayer.getAbilities().instabuild) {
            tool.hurtAndBreak(1, serverPlayer, entity -> entity.broadcastBreakEvent(context.getHand()));
        }
        level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS,
                0.75F, 0.9F + random.nextFloat() * 0.2F);
        if (fossil) JournalData.registerFossilExcavation(serverPlayer, fragments, rareFind);
        else JournalData.registerAmberExcavation(serverPlayer, fragments);
        return InteractionResult.CONSUME;
    }
}
