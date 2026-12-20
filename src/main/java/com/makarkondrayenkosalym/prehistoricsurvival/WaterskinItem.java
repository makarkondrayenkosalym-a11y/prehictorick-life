package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Reusable leather water container with three drink portions. */
public final class WaterskinItem extends Item {
    private static final String WATER_UNITS = "WaterUnits";
    private static final int CAPACITY = 3;

    public WaterskinItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static int waterUnits(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, Math.min(CAPACITY, stack.getTag().getInt(WATER_UNITS))) : 0;
    }

    public static void refill(ItemStack stack) {
        stack.getOrCreateTag().putInt(WATER_UNITS, CAPACITY);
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
                    "Фляга пуста. Присядь и нажми ей по источнику воды.")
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
            SurvivalNeeds.restoreHydration(player, 35.0D);
            setWaterUnits(stack, waterUnits(stack) - 1);
            player.displayClientMessage(Component.literal(
                    "Осталось воды во фляге: " + waterUnits(stack) + "/3")
                    .withStyle(ChatFormatting.GRAY), true);
        }
        return stack;
    }
}
