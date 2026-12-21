package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ages perishable meat carried in player inventories. Each stack stores its own
 * last ageing time so food can move between a player and a camp cache without
 * counting the same interval twice.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FoodPreservation {
    private static final String ROOT = "prehistoric_survival_food";
    private static final String LAST_TIME = "LastSpoilageTime";
    private static final String ITEM_LAST_TIME = "PrehistoricLastSpoilageTime";
    private static final String AGE = "PrehistoricSpoilageTicks";
    private static final long RAW_MEAT_LIFETIME = 48_000L;
    private static final long RAW_FISH_LIFETIME = 36_000L;
    private static final long COOKED_MEAT_LIFETIME = 120_000L;
    private static final long MAX_CATCH_UP = 720_000L;
    private static final double CAMP_CACHE_RATE = 0.25D;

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

        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        CompoundTag foodData = persistent.getCompound(ROOT);
        long now = player.getServer().overworld().getGameTime();
        long legacyLast = foodData.getLong(LAST_TIME);
        if (legacyLast <= 0L || legacyLast > now) legacyLast = now;
        foodData.putLong(LAST_TIME, now);

        if (player.isCreative() || player.isSpectator() || !PrehistoricSurvival.isFoodSpoilageEnabled()) {
            stampInventory(player, now);
            return;
        }

        boolean spoiledAny = false;
        double rate = Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier());
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || !isPerishable(stack)) continue;

            ItemStack updated = advanceStack(stack, now, rate, legacyLast);
            if (updated != stack) {
                player.getInventory().setItem(slot, updated);
                spoiledAny = true;
            }
        }

        if (spoiledAny) {
            player.getInventory().setChanged();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Часть мяса испортилась в походе. Коптите добычу или храните её в походном тайнике.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    private static void stampInventory(ServerPlayer player, long now) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            stampIfMissing(stack, now);
            refreshTimestamp(stack, now);
        }
    }

    static boolean isPerishable(ItemStack stack) {
        return !stack.isEmpty() && lifetimeFor(stack) > 0L;
    }

    static void stampIfMissing(ItemStack stack, long now) {
        if (!isPerishable(stack) || now <= 0L) return;
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(ITEM_LAST_TIME, Tag.TAG_LONG)) {
            tag.putLong(ITEM_LAST_TIME, now);
        }
    }

    static void refreshTimestamp(ItemStack stack, long now) {
        if (!isPerishable(stack) || now <= 0L) return;
        stack.getOrCreateTag().putLong(ITEM_LAST_TIME, now);
    }

    static ItemStack advanceStoredStack(ItemStack stack, long now) {
        if (!PrehistoricSurvival.isFoodSpoilageEnabled()) {
            refreshTimestamp(stack, now);
            return stack;
        }
        double storageRate = CAMP_CACHE_RATE
                * Math.max(0.0D, PrehistoricSurvival.getFoodSpoilageMultiplier());
        return advanceStack(stack, now, storageRate, now);
    }

    private static ItemStack advanceStack(ItemStack stack, long now, double rate, long fallbackLast) {
        long lifetime = lifetimeFor(stack);
        if (lifetime <= 0L || now <= 0L) return stack;

        CompoundTag tag = stack.getOrCreateTag();
        long last = tag.contains(ITEM_LAST_TIME, Tag.TAG_LONG)
                ? tag.getLong(ITEM_LAST_TIME) : fallbackLast;
        if (last <= 0L || last > now) {
            tag.putLong(ITEM_LAST_TIME, now);
            return stack;
        }

        long elapsed = Math.min(now - last, MAX_CATCH_UP);
        long ageing = Math.max(0L, Math.round(elapsed * rate));
        long age = Math.max(0L, tag.getLong(AGE)) + ageing;
        tag.putLong(ITEM_LAST_TIME, now);

        if (age >= lifetime) {
            return new ItemStack(Items.ROTTEN_FLESH, stack.getCount());
        }

        tag.putLong(AGE, age);
        return stack;
    }

    private static long lifetimeFor(ItemStack stack) {
        if (stack.is(PrehistoricSurvival.RAW_GAME_MEAT.get())
                || stack.is(PrehistoricSurvival.SMALL_GAME_MEAT.get())
                || stack.is(PrehistoricSurvival.LARGE_GAME_MEAT.get())) return RAW_MEAT_LIFETIME;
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
