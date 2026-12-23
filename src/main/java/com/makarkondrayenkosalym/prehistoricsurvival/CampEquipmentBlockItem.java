package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Block item with a short, localized field-use instruction. */
public final class CampEquipmentBlockItem extends BlockItem {
    private final String instructionKey;

    public CampEquipmentBlockItem(Block block, String instructionKey) {
        super(block, new Properties());
        this.instructionKey = instructionKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable(instructionKey).withStyle(ChatFormatting.GRAY));
        if (CampBlockUpgrades.isUpgradeable(getBlock())) {
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.block_upgrade_hint")
                    .withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.block_upgrade_cost_stone")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.block_upgrade_cost_reinforced")
                    .withStyle(ChatFormatting.GRAY));
            String path = CampBlockUpgrades.path(getBlock());
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.block_upgrade_effect."
                    + path + ".1").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.prehistoric_survival.block_upgrade_effect."
                    + path + ".2").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
