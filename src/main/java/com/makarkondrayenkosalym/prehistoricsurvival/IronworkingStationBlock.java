package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Primitive ironworking station. One ingot plus an offhand stone hammer yields
 * two sheets; armour recipes consume sheets instead of raw ingots.
 */
public final class IronworkingStationBlock extends Block {
    public IronworkingStationBlock() {
        super(Properties.copy(Blocks.ANVIL).strength(4.0F, 8.0F).sound(SoundType.ANVIL).noOcclusion());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack ingot = player.getMainHandItem();
        ItemStack hammer = player.getOffhandItem();
        if (!ingot.is(Items.IRON_INGOT)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.ironworking.need_ingot"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!hammer.is(PrehistoricSurvival.STONE_HAMMER.get())) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.ironworking.need_hammer"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!player.getAbilities().instabuild) {
            ingot.shrink(1);
            hammer.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(InteractionHand.OFF_HAND));
        }
        int sheetOutput = 2 + CampBlockUpgrades.level(level, pos);
        ItemStack sheets = new ItemStack(PrehistoricSurvival.IRON_SHEET.get(), sheetOutput);
        if (!player.getInventory().add(sheets)) player.drop(sheets, false);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 0.85F);
        level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.ironworking.done"), true);
        return InteractionResult.CONSUME;
    }
}
