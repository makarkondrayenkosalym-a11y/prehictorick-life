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
 * Ages perishable meat carried in player inventories. Overworld game time is used,
 * so carried food also ages while the player is offline. Preserved dried meat is exempt.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FoodPreservation {
    private static final String ROOT = "prehistoric_survival_food";
    private static final String LAST_TIME = "LastSpoilageTime";
    private static final String AGE = "PrehistoricSpoilageTicks";
    private static final long RAW_MEAT_LIFETIME = 48_000L;
    private static final long RAW_FISH_LIFETIME = 36_000L;
    private static final long COOKED_MEAT_LIFETIME = 120_000L;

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
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) persistent.put(ROOT, new CompoundTag());
        CompoundTag foodData = persistent.getCompound(ROOT);

        long now = player.getServer().overworld().getGameTime();
        long last = foodData.getLong(LAST_TIME);
        foodData.putLong(LAST_TIME, now);
        if (player.isCreative() || player.isSpectator()
                || !PrehistoricSurvival.isFoodSpoilageEnabled() || last <= 0L || now <= last) return;

        long elapsed = Math.min(now - last, 720_000L);
        long ageing = Math.max(1L,
                Math.round(elapsed * PrehistoricSurvival.getFoodSpoilageMultiplier()));
        boolean spoiledAny = false;

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            long lifetime = lifetimeFor(stack);
            if (lifetime <= 0L) continue;

            CompoundTag stackTag = stack.getOrCreateTag();
            long age = Math.max(0L, stackTag.getLong(AGE)) + ageing;
            if (age >= lifetime) {
                player.getInventory().setItem(slot, new ItemStack(Items.ROTTEN_FLESH, stack.getCount()));
                spoiledAny = true;
            } else {
                stackTag.putLong(AGE, age);
            }
        }

        if (spoiledAny) {
            player.getInventory().setChanged();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Часть мяса испортилась в походе. Коптите добычу или храните её в лагере.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    private static long lifetimeFor(ItemStack stack) {
        if (stack.is(PrehistoricSurvival.RAW_GAME_MEAT.get())) return RAW_MEAT_LIFETIME;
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
