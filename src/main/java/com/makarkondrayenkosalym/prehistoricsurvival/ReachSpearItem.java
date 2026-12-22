package com.makarkondrayenkosalym.prehistoricsurvival;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Spear weapon with a small, tiered melee reach bonus. */
public final class ReachSpearItem extends SwordItem {
    private final double reachBonus;
    private final UUID reachModifierId;

    public ReachSpearItem(Tier tier, int damage, float attackSpeed, Item.Properties properties,
                          double reachBonus, String registryPath) {
        super(tier, damage, attackSpeed, properties);
        this.reachBonus = Math.max(0.0D, Math.min(1.5D, reachBonus));
        this.reachModifierId = UUID.nameUUIDFromBytes(
                ("prehistoric_survival:" + registryPath + ":entity_reach").getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> original = super.getAttributeModifiers(slot, stack);
        if (slot != EquipmentSlot.MAINHAND || reachBonus <= 0.0D) return original;
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(original);
        builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(
                reachModifierId, "Spear reach", reachBonus, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.prehistoric_survival.spear_reach",
                String.format(Locale.ROOT, "%.2f", reachBonus)).withStyle(ChatFormatting.GOLD));
    }
}
