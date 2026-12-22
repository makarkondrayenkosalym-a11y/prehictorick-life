package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Unique per-kill trophy; its stack NBT records the species and hunter. */
public final class HuntTrophyItem extends Item {
    private static final String SPECIES_ID = "HuntSpeciesId";
    private static final String SPECIES_NAME = "HuntSpeciesName";
    private static final String THREAT = "HuntThreat";
    private static final String HUNTER = "HuntHunter";

    public HuntTrophyItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack create(JournalData.Species species, String hunter) {
        ItemStack stack = new ItemStack(PrehistoricSurvival.HUNT_TROPHY.get());
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(SPECIES_ID, species.id());
        tag.putString(SPECIES_NAME, species.name());
        tag.putInt(THREAT, species.threat());
        tag.putString(HUNTER, hunter);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        String name = stack.hasTag() ? stack.getTag().getString(SPECIES_NAME) : "";
        if (name.isBlank()) return Component.literal("Охотничий трофей");
        return Component.literal("Трофей: " + name).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (!stack.hasTag()) return;
        CompoundTag tag = stack.getTag();
        tooltip.add(Component.literal("Вид: " + tag.getString(SPECIES_NAME)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Угроза: " + tag.getInt(THREAT) + "/10").withStyle(ChatFormatting.RED));
        String hunter = tag.getString(HUNTER);
        if (!hunter.isBlank()) {
            tooltip.add(Component.literal("Охотник: " + hunter).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
