package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Reusable charcoal filter. One durability point purifies one full waterskin refill.
 */
public final class WaterFilterItem extends Item {
    public WaterFilterItem() {
        super(new Item.Properties().durability(32));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal("Очищает болотную, мангровую и другую загрязнённую воду.")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Как использовать: положи в левую руку, присядь и наполни флягу.")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Один пункт прочности очищает все 3 порции во фляге.")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Грязную воду также можно прокипятить у горящего костра.")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
