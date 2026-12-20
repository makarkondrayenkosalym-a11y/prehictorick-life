package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.server.level.ServerPlayer;

/** Server-authoritative hydration, stamina and body temperature. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SurvivalNeeds {
    private static final String ROOT = "prehistoric_survival_needs";
    private static final String HYDRATION = "Hydration";
    private static final String STAMINA = "Stamina";
    private static final String TEMPERATURE = "BodyTemperature";
    private static final String DEHYDRATION_TICKS = "DehydrationTicks";

    private SurvivalNeeds() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            CompoundTag fresh = new CompoundTag();
            fresh.putDouble(HYDRATION, 100.0D);
            fresh.putDouble(STAMINA, 100.0D);
            fresh.putDouble(TEMPERATURE, 50.0D);
            persistent.put(ROOT, fresh);
        }
        CompoundTag values = persistent.getCompound(ROOT);
        if (!values.contains(HYDRATION)) values.putDouble(HYDRATION, 100.0D);
        if (!values.contains(STAMINA)) values.putDouble(STAMINA, 100.0D);
        if (!values.contains(TEMPERATURE)) values.putDouble(TEMPERATURE, 50.0D);
        return values;
    }

    public static Stats snapshot(ServerPlayer player) {
        CompoundTag values = data(player);
        return new Stats(rounded(values.getDouble(HYDRATION)),
                rounded(values.getDouble(STAMINA)), rounded(values.getDouble(TEMPERATURE)));
    }

    private static int rounded(double value) {
        return (int) Math.round(clamp(value, 0.0D, 100.0D));
    }

    public static void restoreHydration(ServerPlayer player, double amount) {
        CompoundTag values = data(player);
        values.putDouble(HYDRATION, clamp(values.getDouble(HYDRATION) + amount, 0.0D, 100.0D));
        values.putLong(DEHYDRATION_TICKS, 0L);
        Stats stats = snapshot(player);
        JournalNetwork.sendNeeds(player, stats.hydration(), stats.stamina(), stats.temperature());
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("Вы утолили жажду.")
                .withStyle(ChatFormatting.AQUA), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0) return;
        CompoundTag values = data(player);

        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            values.putDouble(HYDRATION, 100.0D);
            values.putDouble(STAMINA, 100.0D);
            values.putDouble(TEMPERATURE, 50.0D);
            values.putLong(DEHYDRATION_TICKS, 0L);
            if (player.tickCount % 40 == 0) sendSnapshot(player, values);
            return;
        }

        updateHydration(player, values);
        updateStamina(player, values);
        updateTemperature(player, values);

        if (player.tickCount % 20 == 0) {
            applyConsequences(player, values);
            sendSnapshot(player, values);
        }
    }

    private static void updateHydration(ServerPlayer player, CompoundTag values) {
        if (!PrehistoricSurvival.isThirstEnabled()) {
            values.putDouble(HYDRATION, 100.0D);
            values.putLong(DEHYDRATION_TICKS, 0L);
            return;
        }
        double loss = 0.05D;
        if (player.isSprinting()) loss += 0.035D;
        if (values.getDouble(TEMPERATURE) >= 75.0D) loss += 0.025D;
        if (player.isOnFire()) loss += 0.05D;
        loss *= PrehistoricSurvival.getThirstDrainMultiplier();
        loss *= ClimateEcology.thirstMultiplier(player);
        double survivalEfficiency = Math.min(0.18D,
                Math.max(0, JournalData.skillLevel(player, "SurvivalExperience") - 1) * 0.02D);
        loss *= 1.0D - survivalEfficiency;
        double next = clamp(values.getDouble(HYDRATION) - loss, 0.0D, 100.0D);
        values.putDouble(HYDRATION, next);
        values.putLong(DEHYDRATION_TICKS, next <= 0.0D
                ? values.getLong(DEHYDRATION_TICKS) + 10L : 0L);
    }

    private static void updateStamina(ServerPlayer player, CompoundTag values) {
        if (!PrehistoricSurvival.isStaminaEnabled()) {
            values.putDouble(STAMINA, 100.0D);
            return;
        }
        double stamina = values.getDouble(STAMINA);
        double survivalEfficiency = Math.min(0.18D,
                Math.max(0, JournalData.skillLevel(player, "SurvivalExperience") - 1) * 0.02D);
        if (player.isSprinting()) {
            stamina -= 1.0D - survivalEfficiency;
            if (player.isInWater()) stamina -= 0.35D * (1.0D - survivalEfficiency);
        } else if (player.isSleeping()) {
            stamina += 1.25D;
        } else if (player.onGround()) {
            stamina += 0.48D;
        } else {
            stamina += 0.20D;
        }
        stamina = clamp(stamina, 0.0D, 100.0D);
        values.putDouble(STAMINA, stamina);
        if (stamina <= 1.0D && player.isSprinting()) player.setSprinting(false);
    }

    private static void updateTemperature(ServerPlayer player, CompoundTag values) {
        if (!PrehistoricSurvival.isBodyTemperatureEnabled()) {
            values.putDouble(TEMPERATURE, 50.0D);
            return;
        }
        double current = values.getDouble(TEMPERATURE);
        double target = ambientTemperature(player);
        double maximumStep = (player.isInWater() ? 0.13D : 0.045D)
                * PrehistoricSurvival.getTemperatureChangeMultiplier();
        values.putDouble(TEMPERATURE,
                clamp(current + clamp(target - current, -maximumStep, maximumStep), 0.0D, 100.0D));
    }

    private static double ambientTemperature(ServerPlayer player) {
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        double biomeTemperature = level.getBiome(pos).value().getBaseTemperature();
        double target = 50.0D + (biomeTemperature - 0.8D) * 27.0D;
        if (level.dimension() == Level.NETHER) target = 91.0D;
        else if (level.dimension() == Level.END) target = 38.0D;

        if (!level.canSeeSky(pos)) {
            target = 50.0D + (target - 50.0D) * 0.42D;
        } else {
            long time = Math.floorMod(level.getDayTime(), 24000L);
            if (time >= 13000L && time < 23000L) target -= 3.0D;
            if (level.isRainingAt(pos)) target -= 6.0D;
        }
        if (player.isInWater()) target -= 34.0D;
        if (player.isOnFire()) target += 34.0D;

        int leather = countLeatherArmour(player);
        if (target < 50.0D) target += (50.0D - target) * 0.12D * leather;
        else if (target > 50.0D) target -= (target - 50.0D) * 0.08D * leather;
        return clamp(target, 5.0D, 95.0D);
    }

    private static int countLeatherArmour(ServerPlayer player) {
        int count = 0;
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Items.LEATHER_HELMET)) count++;
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)) count++;
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(Items.LEATHER_LEGGINGS)) count++;
        if (player.getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS)) count++;
        return count;
    }

    private static void applyConsequences(ServerPlayer player, CompoundTag values) {
        double hydration = values.getDouble(HYDRATION);
        double stamina = values.getDouble(STAMINA);
        double temperature = values.getDouble(TEMPERATURE);

        if (PrehistoricSurvival.isThirstEnabled()) {
            if (hydration <= 20.0D)
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            if (hydration <= 8.0D)
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if (hydration <= 0.0D && values.getLong(DEHYDRATION_TICKS) >= 200L
                    && player.tickCount % 200 == 0) {
                player.hurt(player.damageSources().starve(), 1.0F);
            }
        }

        if (PrehistoricSurvival.isStaminaEnabled() && stamina <= 8.0D) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0, true, false));
        }

        if (PrehistoricSurvival.isBodyTemperatureEnabled()) {
            if (temperature <= 20.0D || temperature >= 82.0D)
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            if (temperature <= 10.0D || temperature >= 92.0D)
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if ((temperature <= 7.0D || temperature >= 93.0D) && player.tickCount % 200 == 0) {
                player.hurt(player.damageSources().starve(), 1.0F);
            }
        }
    }

    private static void sendSnapshot(ServerPlayer player, CompoundTag values) {
        JournalNetwork.sendNeeds(player, rounded(values.getDouble(HYDRATION)),
                rounded(values.getDouble(STAMINA)), rounded(values.getDouble(TEMPERATURE)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onWaterskinFill(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isCrouching()) return;
        ItemStack held = player.getItemInHand(event.getHand());
        if (!(held.getItem() instanceof WaterskinItem)) return;

        var fluid = event.getLevel().getFluidState(event.getPos());
        if (fluid.is(FluidTags.WATER) && fluid.isSource()) {
            boolean contaminated = isContaminatedWater(event.getLevel(), event.getPos());
            net.minecraft.world.InteractionHand filterHand =
                    event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                            ? net.minecraft.world.InteractionHand.OFF_HAND
                            : net.minecraft.world.InteractionHand.MAIN_HAND;
            EquipmentSlot filterSlot = filterHand == net.minecraft.world.InteractionHand.MAIN_HAND
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            ItemStack filter = player.getItemInHand(filterHand);
            boolean filtered = contaminated && filter.is(PrehistoricSurvival.WATER_FILTER.get());
            if (filtered) {
                filter.hurtAndBreak(1, player,
                        user -> user.broadcastBreakEvent(filterSlot));
            }
            WaterskinItem.refill(held, !contaminated || filtered);
            event.setCanceled(true);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    filtered ? "Фляга наполнена и очищена фильтром: 3 порции."
                            : contaminated ? "Фляга наполнена болотной водой. Она загрязнена!"
                            : "Фляга наполнена чистой водой: 3 порции.")
                    .withStyle(filtered || !contaminated ? ChatFormatting.AQUA : ChatFormatting.RED), true);
            return;
        }

        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (state.getBlock() instanceof CampfireBlock
                && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                && WaterskinItem.waterUnits(held) > 0 && !WaterskinItem.isWaterClean(held)) {
            WaterskinItem.purify(held);
            event.setCanceled(true);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Ты прокипятил воду у костра. Теперь она безопасна.")
                    .withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static boolean isContaminatedWater(Level level, BlockPos pos) {
        // Registry-path matching works for vanilla and modded swamp / wetland biome IDs.
        var biomeId = ForgeRegistries.BIOMES.getKey(level.getBiome(pos).value());
        if (biomeId == null) return false;
        String path = biomeId.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("swamp") || path.contains("mangrove")
                || path.contains("marsh") || path.contains("bog")
                || path.contains("fen") || path.contains("jungle")
                || path.contains("pebas");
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

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public record Stats(int hydration, int stamina, int temperature) {}
}
