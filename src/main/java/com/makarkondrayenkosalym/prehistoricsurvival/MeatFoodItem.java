package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** A perishable meat item whose nutritional value depends on its current freshness. */
public class MeatFoodItem extends Item {
    public static final String CLEAN_HARVEST_TAG = "CleanFieldHarvest";

    private final int nutrition;
    private final float saturation;
    private final boolean smoked;
    private final long shelfLifeTicks;
    private final boolean bonusEffect;

    public MeatFoodItem(int nutrition, float saturation, boolean smoked,
                        long shelfLifeTicks, boolean bonusEffect) {
        super(new Item.Properties()
                .stacksTo(64)
                .rarity(bonusEffect ? Rarity.RARE : Rarity.COMMON));
        this.nutrition = Math.max(1, nutrition);
        this.saturation = Math.max(0.0F, saturation);
        this.smoked = smoked;
        this.shelfLifeTicks = Math.max(1L, shelfLifeTicks);
        this.bonusEffect = bonusEffect;
    }

    public int getBaseNutrition() { return nutrition; }
    public float getBaseSaturation() { return saturation; }
    public boolean isSmoked() { return smoked; }
    public long getShelfLifeTicks() { return shelfLifeTicks; }
    public boolean hasBonusEffect() { return bonusEffect; }

    public int nutritionAtFreshness(int freshness) {
        double factor = 0.20D + 0.80D * Math.max(0, Math.min(100, freshness)) / 100.0D;
        return Math.max(1, (int) Math.round(nutrition * factor));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.canEat(false)) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof Player player)) return stack;

        int freshness = FoodPreservation.getFreshnessPercent(stack, level);
        double factor = 0.20D + 0.80D * freshness / 100.0D;
        if (!player.getAbilities().instabuild) {
            int effectiveNutrition = nutritionAtFreshness(freshness);
            // FoodData expects a saturation modifier (not pre-multiplied points).
            player.getFoodData().eat(effectiveNutrition, (float) (saturation * factor));
            stack.shrink(1);
        }

        if (freshness <= 25) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, true, true));
        }

        float poisoningChance = freshness <= 5 ? 0.55F
                : freshness <= 15 ? 0.35F
                : freshness <= 25 ? 0.15F : 0.0F;
        if (poisoningChance > 0.0F && player.getRandom().nextFloat() < poisoningChance) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0, true, true));
        }

        if (bonusEffect && freshness >= 80) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 140, 0, true, true));
            if (freshness >= 95) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, true, true));
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int freshness = FoodPreservation.getFreshnessPercent(stack, level);
        ChatFormatting freshnessColor = freshness >= 70 ? ChatFormatting.GREEN
                : freshness >= 30 ? ChatFormatting.GOLD : ChatFormatting.RED;

        tooltip.add(Component.translatable("tooltip.prehistoric_survival.freshness", freshness).withStyle(freshnessColor));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.nutrition", nutritionAtFreshness(freshness)).withStyle(ChatFormatting.GRAY));

        if (stack.getTag() != null && stack.getTag().getBoolean(CLEAN_HARVEST_TAG)) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.clean_harvest")
                    .withStyle(ChatFormatting.GOLD));
        }
        if (smoked) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.smoked")
                    .withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.raw")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.raw_scent")
                    .withStyle(ChatFormatting.RED));
        }
        if (freshness <= 25) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.spoiled_warning")
                    .withStyle(ChatFormatting.RED));
        }
        if (bonusEffect) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.bonus_effect")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
