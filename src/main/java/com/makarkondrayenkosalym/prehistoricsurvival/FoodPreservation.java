package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Stores spoilage on each food stack. Carried food ages normally; food inside
 * the camp cache ages at one quarter speed (four times slower).
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FoodPreservation {
    private static final String ITEM_LAST_TIME = "PrehistoricLastSpoilageTime";
    private static final String AGE = "PrehistoricSpoilageTicks";
    private static final String STORED_FOOD_RATE = "PrehistoricStoredFoodRate";
    private static final double STORED_FOOD_AGE_RATE = 0.25D;
    private static final long RAW_MEAT_LIFETIME = 48_000L;
    private static final long RAW_FISH_LIFETIME = 36_000L;
    private static final long COOKED_MEAT_LIFETIME = 120_000L;
    private static final long MAX_CATCH_UP = 720_000L;

    private FoodPreservation() {}

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 200 != 0) return;
        updateInventory(player);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) updateInventory(player);
    }

    private static void updateInventory(ServerPlayer player) {
        if (!player.isAlive()) return;

        long now = player.getServer().overworld().getGameTime();
        if (player.isCreative() || player.isSpectator() || !PrehistoricSurvival.isFoodSpoilageEnabled()) {
            pauseInventory(player, now);
            return;
        }

        boolean freshnessChanged = false;
        boolean newlySpoiled = false;
        double rate = Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier());

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || !isPerishable(stack)) continue;

            clearCampStorage(stack);
            stampIfMissing(stack, now);
            int before = getFreshnessPercent(stack, player.level());
            advanceStack(stack, now, rate);
            int after = getFreshnessPercent(stack, player.level());
            if (after != before) freshnessChanged = true;
            if (before > 0 && after == 0) newlySpoiled = true;
        }

        if (freshnessChanged) player.getInventory().setChanged();
        if (newlySpoiled) {
            player.displayClientMessage(Component.literal(
                    "Мясо испортилось! При низкой свежести еда вызывает тошноту и может отравить.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    private static void pauseInventory(ServerPlayer player, long now) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!isPerishable(stack)) continue;
            clearCampStorage(stack);
            stampIfMissing(stack, now);
            refreshTimestamp(stack, now);
        }
    }

    public static boolean isPerishable(ItemStack stack) {
        return !stack.isEmpty() && lifetimeFor(stack) > 0L;
    }

    public static void stampIfMissing(ItemStack stack, long now) {
        if (!isPerishable(stack) || now <= 0L) return;
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(ITEM_LAST_TIME, Tag.TAG_LONG)) {
            tag.putLong(ITEM_LAST_TIME, now);
        }
    }

    public static void refreshTimestamp(ItemStack stack, long now) {
        if (!isPerishable(stack) || now <= 0L) return;
        stack.getOrCreateTag().putLong(ITEM_LAST_TIME, now);
    }

    /** Mark a perishable stack as being inside camp storage. */
    public static void markCampStored(ItemStack stack) {
        if (isPerishable(stack)) stack.getOrCreateTag().putDouble(STORED_FOOD_RATE, STORED_FOOD_AGE_RATE);
    }

    /** Remove the storage modifier when a stack returns to a normal inventory. */
    public static void clearCampStorage(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) return;
        stack.getTag().remove(STORED_FOOD_RATE);
    }

    /** Age at carried-food speed up to the moment the stack enters the camp cache. */
    public static void enterCampStorage(ItemStack stack, long now) {
        if (!isPerishable(stack)) return;
        if (!PrehistoricSurvival.isFoodSpoilageEnabled()) {
            stampIfMissing(stack, now);
            refreshTimestamp(stack, now);
        } else {
            advanceStack(stack, now, Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier()));
        }
        markCampStored(stack);
    }

    /** Camp cache preservation: stored provisions age at one quarter of carried-food speed. */
    public static ItemStack advanceStoredStack(ItemStack stack, long now) {
        if (!isPerishable(stack)) return stack;
        markCampStored(stack);
        if (!PrehistoricSurvival.isFoodSpoilageEnabled()) {
            refreshTimestamp(stack, now);
            return stack;
        }
        double rate = Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier())
                * STORED_FOOD_AGE_RATE;
        advanceStack(stack, now, rate);
        return stack;
    }

    public static int getFreshnessPercent(ItemStack stack, Level level) {
        long lifetime = lifetimeFor(stack);
        if (lifetime <= 0L || !PrehistoricSurvival.isFoodSpoilageEnabled()) return 100;

        CompoundTag tag = stack.getTag();
        if (tag == null) return 100;

        long age = Math.max(0L, tag.getLong(AGE));
        long last = tag.getLong(ITEM_LAST_TIME);
        long now = worldTime(level);
        if (last > 0L && now > last) {
            long elapsed = Math.min(now - last, MAX_CATCH_UP);
            double storageRate = tag.contains(STORED_FOOD_RATE, Tag.TAG_DOUBLE)
                    ? Math.max(0.0D, Math.min(1.0D, tag.getDouble(STORED_FOOD_RATE)))
                    : 1.0D;
            age += Math.max(0L, Math.round(elapsed
                    * Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier())
                    * storageRate));
        }
        double remaining = 1.0D - Math.min(1.0D, age / (double) lifetime);
        return Math.max(0, Math.min(100, (int) Math.floor(remaining * 100.0D)));
    }

    private static long worldTime(Level level) {
        if (level == null) return 0L;
        if (level.getServer() != null) return level.getServer().overworld().getGameTime();
        return level.getGameTime();
    }

    private static void advanceStack(ItemStack stack, long now, double rate) {
        long lifetime = lifetimeFor(stack);
        if (lifetime <= 0L || now <= 0L) return;

        CompoundTag tag = stack.getOrCreateTag();
        long last = tag.getLong(ITEM_LAST_TIME);
        if (last <= 0L || last > now) {
            tag.putLong(ITEM_LAST_TIME, now);
            return;
        }

        long elapsed = Math.min(now - last, MAX_CATCH_UP);
        long ageing = Math.max(0L, Math.round(elapsed * rate));
        long age = Math.max(0L, tag.getLong(AGE)) + ageing;
        tag.putLong(AGE, Math.min(lifetime, age));
        tag.putLong(ITEM_LAST_TIME, now);
    }

    private static long lifetimeFor(ItemStack stack) {
        if (stack.isEmpty()) return -1L;
        if (stack.getItem() instanceof MeatFoodItem meat) return meat.getShelfLifeTicks();

        if (stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH)) {
            return RAW_FISH_LIFETIME;
        }
        if (stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.CHICKEN)
                || stack.is(Items.MUTTON) || stack.is(Items.RABBIT)) {
            return RAW_MEAT_LIFETIME;
        }
        if (stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON)
                || stack.is(Items.COOKED_BEEF) || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.COOKED_CHICKEN) || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.COOKED_RABBIT)) {
            return COOKED_MEAT_LIFETIME;
        }
        return -1L;
    }
}
