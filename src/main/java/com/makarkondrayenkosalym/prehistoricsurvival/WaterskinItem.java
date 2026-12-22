package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Reusable leather water container with three drink portions. */
public final class WaterskinItem extends Item {
    private static final String WATER_UNITS = "WaterUnits";
    private static final String WATER_CLEAN = "WaterClean";
    private static final String WATER_RAIN = "Rainwater";
    private static final int CAPACITY = 3;

    public WaterskinItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static int waterUnits(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, Math.min(CAPACITY, stack.getTag().getInt(WATER_UNITS))) : 0;
    }

    public static void refill(ItemStack stack) {
        refill(stack, true);
    }

    /** Natural surface water; clean rivers hydrate less than rainwater. */
    public static void refill(ItemStack stack, boolean clean) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(WATER_UNITS, CAPACITY);
        tag.putBoolean(WATER_CLEAN, clean);
        tag.remove(WATER_RAIN);
    }

    public static void refillRainwater(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(WATER_UNITS, CAPACITY);
        tag.putBoolean(WATER_CLEAN, true);
        tag.putBoolean(WATER_RAIN, true);
    }

    public static boolean isRainwater(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(WATER_RAIN);
    }

    public static boolean isWaterClean(ItemStack stack) {
        // Old worlds had no quality tag; preserve the behaviour of already-filled skins.
        return !stack.hasTag() || !stack.getTag().contains(WATER_CLEAN)
                || stack.getTag().getBoolean(WATER_CLEAN);
    }

    public static void purify(ItemStack stack) {
        if (waterUnits(stack) > 0) stack.getOrCreateTag().putBoolean(WATER_CLEAN, true);
    }

    private static void setWaterUnits(ItemStack stack, int amount) {
        stack.getOrCreateTag().putInt(WATER_UNITS, Math.max(0, Math.min(CAPACITY, amount)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
                                                  InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (waterUnits(stack) <= 0) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal(
                    "Фляга пуста. Shift + ПКМ по воде или по блоку под водой — наполнить.")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player && !level.isClientSide) {
            boolean clean = isWaterClean(stack);
            boolean rainwater = isRainwater(stack);
            SurvivalNeeds.restoreHydration(player, rainwater ? 42.0D : clean ? 23.0D : 12.0D);
            setWaterUnits(stack, waterUnits(stack) - 1);
            if (!clean) {
                SurvivalIllnesses.exposeToDirtyWater(player);
                player.displayClientMessage(Component.literal(
                        "Грязная вода может вызвать кишечную инфекцию. Очисти оставшуюся воду.")
                        .withStyle(ChatFormatting.RED), true);
            } else {
                player.displayClientMessage(Component.literal(
                        "Осталось чистой воды во фляге: " + waterUnits(stack) + "/3")
                        .withStyle(ChatFormatting.AQUA), true);
            }
            if (waterUnits(stack) == 0) {
                stack.getOrCreateTag().remove(WATER_CLEAN);
                stack.getOrCreateTag().remove(WATER_RAIN);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<net.minecraft.network.chat.Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int units = waterUnits(stack);
        tooltip.add(Component.literal("Воды: " + units + "/" + CAPACITY)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Вместимость: 3 глотка. ПКМ — выпить один глоток.")
                .withStyle(ChatFormatting.GRAY));
        if (units == 0) {
            tooltip.add(Component.literal("Shift + ПКМ по источнику воды — наполнить.")
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal("Фильтр во второй руке очистит болотную воду.")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            String quality = !isWaterClean(stack) ? "Качество: загрязнённая"
                    : isRainwater(stack) ? "Качество: дождевая, чистая"
                    : "Качество: природная, чистая";
            tooltip.add(Component.literal(quality)
                    .withStyle(isWaterClean(stack) ? ChatFormatting.GREEN : ChatFormatting.RED));
            if (isRainwater(stack)) tooltip.add(Component.literal(
                    "Дождевая вода лучше утоляет жажду.").withStyle(ChatFormatting.AQUA));
            if (!isWaterClean(stack)) {
                tooltip.add(Component.literal("Грязная вода слабее утоляет жажду и может вызвать недомогание.")
                        .withStyle(ChatFormatting.RED));
                tooltip.add(Component.literal("Прокипяти её на горящем костре или используй фильтр при наполнении.")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
