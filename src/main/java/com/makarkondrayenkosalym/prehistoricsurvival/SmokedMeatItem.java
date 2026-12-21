package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Shelf-stable food made by smoking raw meat or fish. */
public final class SmokedMeatItem extends Item {
    public SmokedMeatItem() {
        this(6, 0.65F);
    }

    public SmokedMeatItem(int nutrition, float saturation) {
        super(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationMod(saturation).meat().build()));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int nutrition = stack.is(PrehistoricSurvival.SMALL_DRIED_MEAT.get()) ? 3
                : stack.is(PrehistoricSurvival.LARGE_DRIED_MEAT.get()) ? 9 : 6;
        tooltip.add(Component.literal("Питательность: " + nutrition + " единиц голода.")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Копчение удаляет влагу и надолго сохраняет добычу.")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Копти сырое мясо или рыбу в коптильне либо на костре.")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Не портится в походном инвентаре.")
                .withStyle(ChatFormatting.GREEN));
    }
}
