package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A reusable bow-drill fire starter for primitive camps. */
public final class FireDrillItem extends Item {
    public FireDrillItem() {
        super(new Item.Properties().durability(64));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.fire_drill")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.fire_drill_chance")
                .withStyle(ChatFormatting.GOLD));
    }
}
