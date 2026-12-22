package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Persistent, treatable food-borne and wound infections. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SurvivalIllnesses {
    private static final String ROOT = "prehistoric_survival_illnesses";
    private static final String TYPE = "Type";
    private static final String REMAINING = "RemainingTicks";
    private static final String NEXT_SYMPTOM = "NextSymptom";
    private static final int NONE = 0;
    private static final int STOMACH = 1;
    private static final int WOUND = 2;

    private SurvivalIllnesses() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) persistent.put(ROOT, new CompoundTag());
        return persistent.getCompound(ROOT);
    }

    public static boolean hasIllness(ServerPlayer player) {
        CompoundTag values = data(player);
        return values.getInt(TYPE) != NONE && values.getLong(REMAINING) > 0L;
    }

    public static void exposeToDirtyWater(ServerPlayer player) {
        if (player.getRandom().nextFloat() < 0.45F) {
            inflict(player, STOMACH, 5400L);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Началось расстройство желудка. Отдохни, пей чистую воду и найди лекарство.")
                    .withStyle(ChatFormatting.RED), true);
        } else {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Грязная вода могла занести инфекцию. Пока серьёзных симптомов нет.")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    public static void contractWoundInfection(ServerPlayer player) {
        if (player.getRandom().nextFloat() < 0.34F) {
            inflict(player, WOUND, 7800L);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Рана воспаляется! Нужна лекарственная трава, обычный бинт уже не поможет.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    private static void inflict(ServerPlayer player, int type, long duration) {
        CompoundTag values = data(player);
        long old = values.getInt(TYPE) == type ? values.getLong(REMAINING) : 0L;
        values.putInt(TYPE, type);
        values.putLong(REMAINING, Math.max(old, duration));
        values.putLong(NEXT_SYMPTOM, 0L);
    }

    public static boolean treat(ServerPlayer player) {
        if (!hasIllness(player)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Сейчас лекарство не требуется: симптомов инфекции нет.")
                    .withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        player.getPersistentData().remove(ROOT);
        player.removeEffect(MobEffects.CONFUSION);
        player.removeEffect(MobEffects.HUNGER);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.POISON);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "Вы приняли лекарство. Симптомы инфекции отступают.")
                .withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    public static double thirstMultiplier(ServerPlayer player) {
        if (!hasIllness(player)) return 1.0D;
        return data(player).getInt(TYPE) == WOUND ? 1.50D : 1.35D;
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()
                || player.tickCount % 20 != 0 || !player.isAlive()
                || player.isCreative() || player.isSpectator()) return;

        CompoundTag values = data(player);
        int type = values.getInt(TYPE);
        long remaining = values.getLong(REMAINING);
        if (type == NONE || remaining <= 0L) {
            if (type != NONE) {
                player.getPersistentData().remove(ROOT);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Недуг прошёл. Самочувствие постепенно нормализуется.")
                        .withStyle(ChatFormatting.GREEN), true);
            }
            return;
        }

        remaining = Math.max(0L, remaining - 20L);
        values.putLong(REMAINING, remaining);
        long now = player.level().getGameTime();
        if (now >= values.getLong(NEXT_SYMPTOM)) {
            values.putLong(NEXT_SYMPTOM, now + (type == WOUND ? 100L : 140L));
            if (type == STOMACH) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false));
                if (player.getFoodData().getFoodLevel() > 4) {
                    player.getFoodData().setFoodLevel(Math.max(4, player.getFoodData().getFoodLevel() - 1));
                }
            } else if (type == WOUND) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false));
            }
        }

        if (remaining == 0L) {
            player.getPersistentData().remove(ROOT);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Недуг прошёл. Самочувствие постепенно нормализуется.")
                    .withStyle(ChatFormatting.GREEN), true);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement)) return;
        CompoundTag oldData = original.getPersistentData();
        if (oldData.contains(ROOT, Tag.TAG_COMPOUND)) {
            replacement.getPersistentData().put(ROOT, oldData.getCompound(ROOT).copy());
        }
    }
}
