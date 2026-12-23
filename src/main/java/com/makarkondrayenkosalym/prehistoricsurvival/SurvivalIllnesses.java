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

/**
 * Persistent, independently tracked food-borne and wound infections.
 * The separate timers prevent one infection from silently replacing the other.
 * Legacy single-infection NBT is migrated lazily when a player is next processed.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SurvivalIllnesses {
    private static final String ROOT = "prehistoric_survival_illnesses";
    private static final String TYPE = "Type";
    private static final String REMAINING = "RemainingTicks";
    private static final String NEXT_SYMPTOM = "NextSymptom";
    private static final String STOMACH_REMAINING = "StomachRemainingTicks";
    private static final String WOUND_REMAINING = "WoundRemainingTicks";
    private static final String NEXT_STOMACH_SYMPTOM = "NextStomachSymptom";
    private static final String NEXT_WOUND_SYMPTOM = "NextWoundSymptom";
    private static final int NONE = 0;
    private static final int STOMACH = 1;
    private static final int WOUND = 2;

    private SurvivalIllnesses() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        CompoundTag values = persistent.getCompound(ROOT);
        migrateLegacy(values);
        return values;
    }

    private static void migrateLegacy(CompoundTag values) {
        if (!values.contains(TYPE, Tag.TAG_INT)) return;
        int oldType = values.getInt(TYPE);
        long oldRemaining = Math.max(0L, values.getLong(REMAINING));
        long oldNext = Math.max(0L, values.getLong(NEXT_SYMPTOM));
        if (oldType == STOMACH && oldRemaining > 0L) {
            values.putLong(STOMACH_REMAINING,
                    Math.max(values.getLong(STOMACH_REMAINING), oldRemaining));
            values.putLong(NEXT_STOMACH_SYMPTOM, oldNext);
        } else if (oldType == WOUND && oldRemaining > 0L) {
            values.putLong(WOUND_REMAINING,
                    Math.max(values.getLong(WOUND_REMAINING), oldRemaining));
            values.putLong(NEXT_WOUND_SYMPTOM, oldNext);
        }
        values.remove(TYPE);
        values.remove(REMAINING);
        values.remove(NEXT_SYMPTOM);
    }

    public static boolean hasIllness(ServerPlayer player) {
        CompoundTag values = data(player);
        return values.getLong(STOMACH_REMAINING) > 0L
                || values.getLong(WOUND_REMAINING) > 0L;
    }

    public static boolean hasWoundInfection(ServerPlayer player) {
        return data(player).getLong(WOUND_REMAINING) > 0L;
    }

    /** Targeted antiseptic care clears only the wound infection, preserving stomach illness. */
    public static boolean treatWound(ServerPlayer player) {
        CompoundTag values = data(player);
        if (values.getLong(WOUND_REMAINING) <= 0L) return false;
        values.putLong(WOUND_REMAINING, 0L);
        values.putLong(NEXT_WOUND_SYMPTOM, 0L);
        if (values.getLong(STOMACH_REMAINING) <= 0L) {
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.WEAKNESS);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                "message.prehistoric_survival.illness.wound_treated")
                .withStyle(ChatFormatting.GREEN), true);
        if (values.getLong(STOMACH_REMAINING) <= 0L) {
            player.getPersistentData().remove(ROOT);
        }
        return true;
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
        if (type == STOMACH) {
            values.putLong(STOMACH_REMAINING,
                    Math.max(values.getLong(STOMACH_REMAINING), duration));
            values.putLong(NEXT_STOMACH_SYMPTOM, 0L);
        } else if (type == WOUND) {
            values.putLong(WOUND_REMAINING,
                    Math.max(values.getLong(WOUND_REMAINING), duration));
            values.putLong(NEXT_WOUND_SYMPTOM, 0L);
        }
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
        CompoundTag values = data(player);
        double multiplier = 1.0D;
        if (values.getLong(STOMACH_REMAINING) > 0L) multiplier = 1.35D;
        if (values.getLong(WOUND_REMAINING) > 0L) multiplier = Math.max(multiplier, 1.50D);
        return multiplier;
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()
                || player.tickCount % 20 != 0 || !player.isAlive()
                || player.isCreative() || player.isSpectator()) return;

        CompoundTag values = data(player);
        long stomach = Math.max(0L, values.getLong(STOMACH_REMAINING));
        long wound = Math.max(0L, values.getLong(WOUND_REMAINING));
        boolean hadIllness = stomach > 0L || wound > 0L;
        if (!hadIllness) return;

        long now = player.level().getGameTime();
        if (stomach > 0L) {
            stomach = Math.max(0L, stomach - 20L);
            values.putLong(STOMACH_REMAINING, stomach);
            if (stomach > 0L && now >= values.getLong(NEXT_STOMACH_SYMPTOM)) {
                values.putLong(NEXT_STOMACH_SYMPTOM, now + 140L);
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false));
                if (player.getFoodData().getFoodLevel() > 4) {
                    player.getFoodData().setFoodLevel(
                            Math.max(4, player.getFoodData().getFoodLevel() - 1));
                }
            }
        }

        if (wound > 0L) {
            wound = Math.max(0L, wound - 20L);
            values.putLong(WOUND_REMAINING, wound);
            if (wound > 0L && now >= values.getLong(NEXT_WOUND_SYMPTOM)) {
                values.putLong(NEXT_WOUND_SYMPTOM, now + 100L);
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false));
            }
        }

        if (stomach == 0L && wound == 0L) {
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
        CompoundTag newData = replacement.getPersistentData();

        if (event.isWasDeath()) {
            // Infections are temporary survival setbacks, not permanent character data.
            // A death creates a clean survivor; only a dimension clone keeps the timers.
            oldData.remove(ROOT);
            newData.remove(ROOT);
            replacement.removeEffect(MobEffects.CONFUSION);
            replacement.removeEffect(MobEffects.HUNGER);
            replacement.removeEffect(MobEffects.WEAKNESS);
            replacement.removeEffect(MobEffects.POISON);
            return;
        }

        if (oldData.contains(ROOT, Tag.TAG_COMPOUND)) {
            newData.put(ROOT, oldData.getCompound(ROOT).copy());
        }
    }
}
