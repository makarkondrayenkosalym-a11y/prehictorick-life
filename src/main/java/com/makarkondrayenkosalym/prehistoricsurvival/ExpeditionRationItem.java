package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A preserved field meal with food, hydration and a short burst of energy. */
public final class ExpeditionRationItem extends MeatFoodItem {
    private static final double HYDRATION_RESTORE = 12.0D;
    private static final double STAMINA_RESTORE = 20.0D;
    private static final int ENERGY_BOOST_TICKS = 160;

    public ExpeditionRationItem() {
        super(12, 1.0F, false, 1_200_000L, true);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player && !player.isCreative()) {
            SurvivalNeeds.restoreHydration(player, HYDRATION_RESTORE);
            SurvivalNeeds.restoreStamina(player, STAMINA_RESTORE);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                    ENERGY_BOOST_TICKS, 0, true, false));
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        int freshness = FoodPreservation.getFreshnessPercent(stack, level);
        ChatFormatting colour = freshness >= 70 ? ChatFormatting.GREEN
                : freshness >= 30 ? ChatFormatting.GOLD : ChatFormatting.RED;
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.freshness", freshness).withStyle(colour));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.nutrition",
                nutritionAtFreshness(freshness)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.expedition_ration")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.expedition_ration_effect")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
