package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public final class HandSawItem extends Item {
    public HandSawItem() {
        // A damageable item already has a maximum stack size of one. Do not call stacksTo() here.
        super(new Item.Properties().durability(180));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.hand_saw")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.hand_saw_yield")
                .withStyle(ChatFormatting.GOLD));
    }
}
