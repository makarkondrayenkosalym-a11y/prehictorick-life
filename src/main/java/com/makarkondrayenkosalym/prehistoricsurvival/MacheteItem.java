package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A light field blade balanced for close combat and clearing dense vegetation. */
public final class MacheteItem extends SwordItem {
    public MacheteItem() {
        super(Tiers.STONE, 5, -1.85F, new Properties().durability(600));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.machete.fieldcraft")
                .withStyle(ChatFormatting.GREEN));
    }
}
