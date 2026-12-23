package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** Prepared field dressing that stops bleeding and can clear a wound infection. */
public final class AntisepticDressingItem extends Item {
    public AntisepticDressingItem() {
        super(new Item.Properties().stacksTo(8));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level,
            net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !level.isClientSide
                && !SurvivalInjuries.hasBleeding(serverPlayer)
                && !SurvivalIllnesses.hasWoundInfection(serverPlayer)) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.antiseptic_dressing.not_needed")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 50;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player) || level.isClientSide) return stack;
        boolean bleedingStopped = SurvivalInjuries.treat(player, false);
        boolean infectionTreated = SurvivalIllnesses.treatWound(player);
        if ((bleedingStopped || infectionTreated) && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.antiseptic_dressing")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.antiseptic_dressing.use")
                .withStyle(ChatFormatting.AQUA));
    }
}
