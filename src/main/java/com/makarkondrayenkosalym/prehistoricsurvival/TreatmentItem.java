package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Slow-use medical item. false treats bleeding; true applies a splint to a sprain. */
public final class TreatmentItem extends Item {
    private final boolean sprainTreatment;

    public TreatmentItem(boolean sprainTreatment) {
        super(new Item.Properties().stacksTo(8));
        this.sprainTreatment = sprainTreatment;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
                                                  InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player && !level.isClientSide
                && SurvivalInjuries.treat(player, sprainTreatment)) {
            stack.shrink(1);
        }
        return stack;
    }
}
