package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class PlantFoodItem extends Item {
    private final long shelfLifeTicks;

    public PlantFoodItem(int nutrition, float saturation, long shelfLifeTicks) {
        super(new Item.Properties().stacksTo(64).food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationMod(saturation).build()));
        this.shelfLifeTicks = Math.max(1L, shelfLifeTicks);
    }

    public long getShelfLifeTicks() {
        return shelfLifeTicks;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int freshness = FoodPreservation.getFreshnessPercent(stack, level);
        ChatFormatting colour = freshness >= 70 ? ChatFormatting.GREEN
                : freshness >= 30 ? ChatFormatting.GOLD : ChatFormatting.RED;
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.freshness", freshness)
                .withStyle(colour));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.dried_plant_food")
                .withStyle(ChatFormatting.GRAY));
        if (freshness <= 25) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.spoiled_warning")
                    .withStyle(ChatFormatting.RED));
        }
    }
}
