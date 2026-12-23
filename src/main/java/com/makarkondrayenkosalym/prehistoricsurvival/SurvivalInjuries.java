package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-persisted injuries with separate treatments and gradual consequences. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SurvivalInjuries {
    private static final String ROOT = "prehistoric_survival_injuries";
    private static final String BLEEDING_TICKS = "BleedingTicks";
    private static final String BLEEDING_PULSE = "BleedingPulse";
    private static final String SPRAIN_TICKS = "SprainTicks";
    private static final String INJURY_COOLDOWN = "InjuryCooldown";
    private static final String UNTREATED_TICKS = "UntreatedTicks";
    private static final String INFECTION_ROLLED = "InfectionRolled";

    private SurvivalInjuries() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) persistent.put(ROOT, new CompoundTag());
        return persistent.getCompound(ROOT);
    }

    public static boolean hasBleeding(ServerPlayer player) {
        return data(player).getLong(BLEEDING_TICKS) > 0L;
    }

    public static boolean hasSprain(ServerPlayer player) {
        return data(player).getLong(SPRAIN_TICKS) > 0L;
    }

    public static boolean treat(ServerPlayer player, boolean sprain) {
        return treat(player, sprain, 0);
    }

    public static boolean treat(ServerPlayer player, boolean sprain, int clinicBonus) {
        CompoundTag values = data(player);
        if (sprain) {
            if (values.getLong(SPRAIN_TICKS) <= 0L) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Шина сейчас не нужна.").withStyle(ChatFormatting.GRAY), true);
                return false;
            }
            values.putLong(SPRAIN_TICKS, 0L);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Нога зафиксирована шиной.").withStyle(ChatFormatting.GREEN), true);
            return true;
        }

        boolean stoppedBleeding = values.getLong(BLEEDING_TICKS) > 0L;
        if (stoppedBleeding) {
            values.putLong(BLEEDING_TICKS, 0L);
            values.putLong(BLEEDING_PULSE, 0L);
            values.putLong(UNTREATED_TICKS, 0L);
        }
        float missingHealth = player.getMaxHealth() - player.getHealth();
        if (!stoppedBleeding && missingHealth < 0.5F) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Нет кровотечения и ран, требующих перевязки.").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        float healing = (stoppedBleeding ? 2.0F : 4.0F) + Math.max(0, Math.min(2, clinicBonus)) * 2.0F;
        player.heal(Math.min(healing, Math.max(0.0F, missingHealth)));
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                stoppedBleeding ? "Кровотечение остановлено. Бинт восстановил здоровье."
                        : "Вы перевязали рану и восстановили здоровье.")
                .withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    @SubscribeEvent
    public static void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getEntity().level().isClientSide()
                || !player.isAlive() || player.isCreative() || player.isSpectator()
                || !PrehistoricSurvival.isInjuriesEnabled() || event.getAmount() < 3.0F) return;

        CompoundTag values = data(player);
        long now = player.level().getGameTime();
        if (now < values.getLong(INJURY_COOLDOWN)) return;

        if (event.getSource().is(DamageTypes.FALL) && event.getAmount() >= 4.0F) {
            long duration = event.getAmount() >= 8.0F ? 3600L : 2200L;
            values.putLong(SPRAIN_TICKS, Math.max(values.getLong(SPRAIN_TICKS), duration));
            values.putLong(INJURY_COOLDOWN, now + 300L);
            player.setSprinting(false);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Вы подвернули ногу! Наложите шину, чтобы восстановиться.")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (event.getSource().getEntity() != null && player.getRandom().nextFloat() < 0.48F) {
            long bleedingDuration = event.getAmount() >= 6.0F ? 2700L : 1800L;
            values.putLong(BLEEDING_TICKS, Math.max(values.getLong(BLEEDING_TICKS), bleedingDuration));
            values.putLong(UNTREATED_TICKS, 0L);
            values.putBoolean(INFECTION_ROLLED, false);
            values.putLong(INJURY_COOLDOWN, now + 300L);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Рана кровоточит! Используйте бинт.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Correct a stuck swimming/crawl pose every tick; the slower injury simulation remains once per second.
        recoverStuckCrawl(player);
        if (player.tickCount % 20 != 0) return;
        CompoundTag values = data(player);

        if (!PrehistoricSurvival.isInjuriesEnabled() || !player.isAlive()
                || player.isCreative() || player.isSpectator()) {
            values.putLong(BLEEDING_TICKS, 0L);
            values.putLong(BLEEDING_PULSE, 0L);
            values.putLong(UNTREATED_TICKS, 0L);
            values.putLong(SPRAIN_TICKS, 0L);
            return;
        }

        long bleeding = values.getLong(BLEEDING_TICKS);
        if (bleeding > 0L) {
            bleeding = Math.max(0L, bleeding - 20L);
            values.putLong(BLEEDING_TICKS, bleeding);
            long untreated = values.getLong(UNTREATED_TICKS) + 20L;
            values.putLong(UNTREATED_TICKS, untreated);
            if (untreated >= 300L && !values.getBoolean(INFECTION_ROLLED)) {
                values.putBoolean(INFECTION_ROLLED, true);
                SurvivalIllnesses.contractWoundInfection(player);
            }
            values.putLong(BLEEDING_PULSE, values.getLong(BLEEDING_PULSE) + 20L);
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            if (values.getLong(BLEEDING_PULSE) >= 100L) {
                values.putLong(BLEEDING_PULSE, 0L);
                player.hurt(player.damageSources().generic(), 0.5F);
            }
            if (bleeding == 0L) {
                values.putLong(UNTREATED_TICKS, 0L);
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("Кровотечение постепенно остановилось.")
                                .withStyle(ChatFormatting.GREEN), true);
            }
        }

        long sprain = values.getLong(SPRAIN_TICKS);
        if (sprain > 0L) {
            sprain = Math.max(0L, sprain - 20L);
            values.putLong(SPRAIN_TICKS, sprain);
            player.setSprinting(false);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if (sprain == 0L) player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Растяжение прошло. Вы снова можете нормально двигаться.")
                            .withStyle(ChatFormatting.GREEN), true);
        }
    }

    /**
     * Swimming is Minecraft's crawl pose too. A knockback into a low opening can
     * leave a player crawling after leaving it; restore standing only when the full
     * standing hitbox fits, so this never forces a player out of a genuine tunnel.
     */
    private static void recoverStuckCrawl(ServerPlayer player) {
        if (player.getPose() != Pose.SWIMMING || player.isInWaterOrBubble()
                || player.isFallFlying() || player.isPassenger()) return;
        AABB standingSpace = player.getBoundingBox().expandTowards(0.0D, 1.2D, 0.0D);
        if (player.level().noCollision(player, standingSpace)) player.setPose(Pose.STANDING);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement)) return;

        CompoundTag oldData = original.getPersistentData();
        CompoundTag newData = replacement.getPersistentData();

        if (event.isWasDeath()) {
            // Bleeding and sprains belong to the old body and must not survive respawn.
            oldData.remove(ROOT);
            newData.remove(ROOT);
            replacement.removeEffect(MobEffects.WEAKNESS);
            replacement.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            return;
        }

        if (oldData.contains(ROOT, Tag.TAG_COMPOUND)) {
            newData.put(ROOT, oldData.getCompound(ROOT).copy());
        }
    }
}
