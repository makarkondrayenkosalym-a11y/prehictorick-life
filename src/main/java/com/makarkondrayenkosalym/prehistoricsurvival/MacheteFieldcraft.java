package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gives the machete a useful field role: fast brush clearing and occasional
 * recovery of plant materials. All bonus drops and durability are server-side.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MacheteFieldcraft {
    private MacheteFieldcraft() {}

    private static boolean isBrush(BlockState state) {
        return state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FLOWERS)
                || state.is(Blocks.VINE)
                || state.is(Blocks.GLOW_LICHEN)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH)
                || state.is(Blocks.SWEET_BERRY_BUSH);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity().getMainHandItem().is(PrehistoricSurvival.MACHETE.get())
                && isBrush(event.getState())) {
            event.setNewSpeed(Math.max(event.getOriginalSpeed() * 3.5F, 1.0F));
        }
    }

    @SubscribeEvent
    public static void onBrushHarvest(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || event.getPlayer().level().isClientSide
                || !(event.getPlayer().level() instanceof ServerLevel level)) return;
        ItemStack blade = event.getPlayer().getMainHandItem();
        BlockState state = event.getState();
        if (!blade.is(PrehistoricSurvival.MACHETE.get()) || !isBrush(state)
                || event.getPlayer().isCreative()) return;

        BlockPos pos = event.getPos();
        ItemStack bonus = ItemStack.EMPTY;
        int roll = level.random.nextInt(100);
        if (state.is(Blocks.VINE) || state.is(Blocks.GLOW_LICHEN)) {
            if (roll < 28) bonus = new ItemStack(Items.STRING, 1 + level.random.nextInt(2));
        } else if (state.is(BlockTags.LEAVES)) {
            if (roll < 16) bonus = new ItemStack(Items.STICK, 1 + level.random.nextInt(2));
        } else if (state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)) {
            if (roll < 22) bonus = new ItemStack(Items.WHEAT_SEEDS, 1 + level.random.nextInt(2));
        } else if (state.is(Blocks.SWEET_BERRY_BUSH) && roll < 18) {
            bonus = new ItemStack(Items.SWEET_BERRIES, 1);
        }

        if (!bonus.isEmpty()) {
            ItemEntity drop = new ItemEntity(level,
                    pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D, bonus);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    2, 0.12D, 0.12D, 0.12D, 0.01D);
        }

        blade.hurtAndBreak(1, event.getPlayer(),
                player -> player.broadcastBreakEvent(net.minecraft.world.InteractionHand.MAIN_HAND));
    }
}
