package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Raw meat harvested from a catalogued prehistoric or wild species. */
public final class RawGameMeatItem extends Item {
    private static final String CLEAN_HARVEST = "CleanFieldHarvest";

    public RawGameMeatItem() {
        this(5, 0.35F);
    }

    public RawGameMeatItem(int nutrition, float saturation) {
        super(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationMod(saturation).meat().build()));
    }

    public static ItemStack create(int count, boolean cleanHarvest) {
        return create(count, cleanHarvest, 2);
    }

    public static ItemStack create(int count, boolean cleanHarvest, int bodyTier) {
        net.minecraft.world.item.Item meat = bodyTier <= 1
                ? PrehistoricSurvival.SMALL_GAME_MEAT.get()
                : bodyTier >= 4 ? PrehistoricSurvival.LARGE_GAME_MEAT.get()
                : PrehistoricSurvival.RAW_GAME_MEAT.get();
        ItemStack stack = new ItemStack(meat, count);
        if (cleanHarvest) {
            stack.getOrCreateTag().putBoolean(CLEAN_HARVEST, true);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTag();
        boolean clean = tag != null && tag.getBoolean(CLEAN_HARVEST);
        tooltip.add(Component.literal(clean
                ? "Качество: аккуратная разделка"
                : "Качество: обычная полевая добыча")
                .withStyle(clean ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        if (stack.is(PrehistoricSurvival.SMALL_GAME_MEAT.get())) {
            tooltip.add(Component.literal("Небольшой кусочек мяса мелкой добычи.")
                    .withStyle(ChatFormatting.GRAY));
        } else if (stack.is(PrehistoricSurvival.LARGE_GAME_MEAT.get())) {
            tooltip.add(Component.literal("Большая мясная порция сытной добычи.")
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.literal("Приготовьте или законсервируйте мясо до порчи.")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
