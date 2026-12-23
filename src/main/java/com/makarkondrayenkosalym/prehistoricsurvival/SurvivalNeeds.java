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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
    private static final String WETNESS = "Wetness";
    private static final String CARRY_LOAD = "CarryLoad";
    private static final String NEXT_ENVIRONMENT_SCAN = "NextEnvironmentScan";
    private static final String ROOFED_SHELTER = "RoofedShelter";
    private static final String NEAR_FIRE = "NearFire";
    private static final String CAMP_COMFORT = "CampComfort";
    private static final String NEAR_HEAT_SOURCE = "NearHeatSource";
    private static final String NEAR_DRYING_RACK = "NearDryingRack";
    private static final String CAMP_LEVEL = "CampLevel";
    private static final String CAMP_WORKSTATIONS = "CampWorkstations";
    private static final String CAMP_DEFENSES = "CampDefenses";
    private static final String CAMP_STORAGE = "CampStorage";
    private static final String COLD_EXPOSURE_TICKS = "ColdExposureTicks";
    private static final String COLD_WARNING_SENT = "ColdWarningSent";
    private static final String HEAT_EXPOSURE_TICKS = "HeatExposureTicks";
    private static final String HEAT_WARNING_SENT = "HeatWarningSent";
    private static final double HARDCORE_NEED_PRESSURE = 1.50D;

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
        if (!values.contains(WETNESS)) values.putDouble(WETNESS, 0.0D);
        if (!values.contains(CARRY_LOAD)) values.putDouble(CARRY_LOAD, 0.0D);
        return values;
    }

    public static Stats snapshot(ServerPlayer player) {
        CompoundTag values = data(player);
        return new Stats(rounded(values.getDouble(HYDRATION)),
                rounded(values.getDouble(STAMINA)), rounded(values.getDouble(TEMPERATURE)));
    }

    public static int wetnessPercent(ServerPlayer player) {
        return rounded(data(player).getDouble(WETNESS));
    }

    public static int bodyTemperature(ServerPlayer player) {
        return rounded(data(player).getDouble(TEMPERATURE));
    }

    /** Drying stored garments removes some of the player's accumulated wetness. */
    public static void dryPlayer(ServerPlayer player, double amount) {
        CompoundTag values = data(player);
        double before = values.getDouble(WETNESS);
        double after = clamp(before - Math.max(0.0D, amount), 0.0D, 100.0D);
        values.putDouble(WETNESS, after);
        if (before > 0.0D && after < before) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.prehistoric_survival.drying_rack.clothes_dried",
                    rounded(after)).withStyle(ChatFormatting.AQUA), true);
        }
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

    /** Restore stamina from preserved expedition food without bypassing the normal 0-100 cap. */
    public static void restoreStamina(ServerPlayer player, double amount) {
        CompoundTag values = data(player);
        values.putDouble(STAMINA, clamp(values.getDouble(STAMINA) + amount, 0.0D, 100.0D));
        Stats stats = snapshot(player);
        JournalNetwork.sendNeeds(player, stats.hydration(), stats.stamina(), stats.temperature());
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
            values.putDouble(WETNESS, 0.0D);
            values.putDouble(CARRY_LOAD, 0.0D);
            values.putInt(COLD_EXPOSURE_TICKS, 0);
            values.putBoolean(COLD_WARNING_SENT, false);
            values.putInt(HEAT_EXPOSURE_TICKS, 0);
            values.putBoolean(HEAT_WARNING_SENT, false);
            if (player.tickCount % 40 == 0) sendSnapshot(player, values);
            return;
        }

        updateCampConditions(player, values);
        updateWetness(player, values);
        updateHydration(player, values);
        updateStamina(player, values);
        updateTemperature(player, values);
        updateColdExposure(player, values);
        updateHeatExposure(player, values);

        if (player.tickCount % 20 == 0) {
            if (values.getBoolean(CAMP_COMFORT) && player.onGround() && !player.isSprinting()) {
                ExpeditionData.recordCampRest(player, 20L);
            }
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
        loss *= HARDCORE_NEED_PRESSURE;
        loss *= ClimateEcology.thirstMultiplier(player);
        loss *= SurvivalIllnesses.thirstMultiplier(player);
        int heatExposure = Math.max(0, values.getInt(HEAT_EXPOSURE_TICKS));
        if (heatExposure > 0) {
            loss *= 1.0D + Math.min(0.28D, heatExposure / 9_000.0D * 0.28D);
        }
        double survivalEfficiency = Math.min(0.18D,
                Math.max(0, JournalData.skillLevel(player, "SurvivalExperience") - 1) * 0.02D);
        loss *= 1.0D - survivalEfficiency;
        // A prepared camp is a real recovery point, not just a temperature marker.
        if (values.getBoolean(CAMP_COMFORT) && player.onGround() && !player.isSprinting()) {
            int campLevel = Math.max(0, values.getInt(CAMP_LEVEL));
            loss *= 0.82D * (1.0D - campLevel * 0.035D);
            if (values.getInt(CAMP_WORKSTATIONS) >= 2) loss *= 0.97D;
        }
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
        double loadRatio = clamp(values.getDouble(CARRY_LOAD) / 100.0D, 0.0D, 1.25D);
        double wetnessRatio = clamp(values.getDouble(WETNESS) / 100.0D, 0.0D, 1.0D);
        double wetSprintPenalty = 1.0D + wetnessRatio * 0.45D;
        if (player.isSprinting()) {
            stamina -= (1.0D + loadRatio * 0.90D) * wetSprintPenalty
                    * 1.35D * (1.0D - survivalEfficiency);
            if (player.isInWater()) stamina -= 0.35D * (1.0D - survivalEfficiency);
        } else if (player.isSleeping()) {
            stamina += 1.10D;
        } else if (player.onGround()) {
            stamina += 0.40D - wetnessRatio * 0.20D;
        } else {
            stamina += 0.20D;
        }
        if (values.getBoolean(CAMP_COMFORT) && player.onGround() && !player.isSprinting()) {
            stamina += 0.30D + Math.max(0, values.getInt(CAMP_LEVEL)) * 0.08D;
            if (values.getInt(CAMP_WORKSTATIONS) >= 3 && values.getInt(CAMP_DEFENSES) > 0) {
                stamina += 0.05D;
            }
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
        double target = ambientTemperature(player, values);
        double maximumStep = (player.isInWater() ? 0.13D : 0.045D)
                * PrehistoricSurvival.getTemperatureChangeMultiplier() * 1.35D;
        values.putDouble(TEMPERATURE,
                clamp(current + clamp(target - current, -maximumStep, maximumStep), 0.0D, 100.0D));
    }

    private static double ambientTemperature(ServerPlayer player, CompoundTag values) {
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
        target += ClimateEcology.seasonalTemperatureModifier(level, pos);
        target -= values.getDouble(WETNESS) * 0.11D;
        if (values.getBoolean(NEAR_FIRE)) {
            target += (50.0D - target) * 0.24D + 2.5D;
        } else if (values.getBoolean(NEAR_HEAT_SOURCE)) {
            target += (50.0D - target) * 0.12D + 1.0D;
        }
        if (values.getBoolean(CAMP_COMFORT)) {
            target += (50.0D - target) * 0.16D;
            target += Math.max(0, values.getInt(CAMP_LEVEL)) * 1.25D;
        }

        int leather = countLeatherArmour(player);
        int fur = countFurArmour(player);
        double furInsulation = values.getDouble(WETNESS) >= 70.0D ? 0.105D : 0.18D;
        if (target < 50.0D) {
            target += (50.0D - target) * 0.12D * leather;
            target += (50.0D - target) * furInsulation * fur;
        } else if (target > 50.0D) {
            target -= (target - 50.0D) * 0.08D * leather;
            target -= (target - 50.0D) * (values.getDouble(WETNESS) >= 70.0D ? 0.025D : 0.045D) * fur;
        }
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

    private static int countFurArmour(ServerPlayer player) {
        int count = 0;
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(CampExpansion.FUR_HOOD.get())) count++;
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(CampExpansion.FUR_COAT.get())) count++;
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(CampExpansion.FUR_LEGGINGS.get())) count++;
        if (player.getItemBySlot(EquipmentSlot.FEET).is(CampExpansion.FUR_BOOTS.get())) count++;
        return count;
    }

    private static void applyConsequences(ServerPlayer player, CompoundTag values) {
        double hydration = values.getDouble(HYDRATION);
        double stamina = values.getDouble(STAMINA);
        double temperature = values.getDouble(TEMPERATURE);

        if (PrehistoricSurvival.isThirstEnabled()) {
            if (hydration <= 25.0D)
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            if (hydration <= 12.0D)
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if (hydration <= 0.0D && values.getLong(DEHYDRATION_TICKS) >= 160L
                    && player.tickCount % 160 == 0) {
                player.hurt(player.damageSources().starve(), 1.0F);
            }
        }

        if (PrehistoricSurvival.isStaminaEnabled() && stamina <= 8.0D) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0, true, false));
        }

        double carryLoad = values.getDouble(CARRY_LOAD);
        if (carryLoad >= 88.0D) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if (carryLoad >= 112.0D) player.setSprinting(false);
        }

        if (PrehistoricSurvival.isBodyTemperatureEnabled()) {
            if (values.getInt(COLD_EXPOSURE_TICKS) >= 4_800) {
                int severity = values.getInt(COLD_EXPOSURE_TICKS) >= 9_600 ? 1 : 0;
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, severity, true, false));
            }
            if (temperature <= 20.0D || temperature >= 82.0D)
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            int heatExposure = Math.max(0, values.getInt(HEAT_EXPOSURE_TICKS));
            if (heatExposure >= 3_600) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            }
            if (heatExposure >= 7_200) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            }
            if (temperature <= 10.0D || temperature >= 92.0D)
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            if ((temperature <= 7.0D || temperature >= 93.0D) && player.tickCount % 200 == 0) {
                player.hurt(player.damageSources().starve(), 1.0F);
            }
        }
    }

    private static void updateCampConditions(ServerPlayer player, CompoundTag values) {
        long now = player.level().getGameTime();
        if (now < values.getLong(NEXT_ENVIRONMENT_SCAN)) return;
        values.putLong(NEXT_ENVIRONMENT_SCAN, now + 100L);

        ExpeditionCamp.CampState camp = ExpeditionCamp.scan(player);
        boolean wasComfortable = values.getBoolean(CAMP_COMFORT);
        values.putBoolean(ROOFED_SHELTER, camp.roofed());
        values.putBoolean(NEAR_FIRE, camp.nearFire());
        values.putBoolean(NEAR_HEAT_SOURCE, camp.nearFire() || hasNearbyHeatSource(player));
        values.putBoolean(NEAR_DRYING_RACK, camp.nearDryingRack());
        values.putBoolean(CAMP_COMFORT, camp.comfortable());
        values.putInt(CAMP_LEVEL, camp.campLevel());
        values.putInt(CAMP_WORKSTATIONS, camp.workstations());
        values.putInt(CAMP_DEFENSES, camp.defenses());
        values.putInt(CAMP_STORAGE, camp.storageCount());
        if (!wasComfortable && camp.comfortable()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Лагерь обустроен: укрытие и костёр помогают восстановиться и согреться.")
                    .withStyle(ChatFormatting.GREEN), true);
        }

        double load = calculateCarryLoad(player);
        values.putDouble(CARRY_LOAD, load);
        if (load >= 88.0D && player.tickCount % 600 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Вы перегружены. Сбросьте часть вещей: бег будет быстрее расходовать силы.")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    /**
     * Cold exposure accumulates for five minutes in genuinely cold surroundings.
     * A torch / lantern reduces exposure; a campfire also warms the body faster.
     */
    private static void updateColdExposure(ServerPlayer player, CompoundTag values) {
        if (!PrehistoricSurvival.isBodyTemperatureEnabled()) {
            values.putInt(COLD_EXPOSURE_TICKS, 0);
            values.putBoolean(COLD_WARNING_SENT, false);
            return;
        }

        double ambient = ambientTemperature(player, values);
        int exposure = Math.max(0, values.getInt(COLD_EXPOSURE_TICKS));
        if (values.getBoolean(NEAR_HEAT_SOURCE)) {
            exposure = Math.max(0, exposure - 20);
        } else if (ambient <= 32.0D) {
            int coldGain = values.getDouble(WETNESS) >= 60.0D ? 19 : 13;
            exposure = Math.min(24_000, exposure + coldGain);
        } else {
            exposure = Math.max(0, exposure - 10);
        }
        values.putInt(COLD_EXPOSURE_TICKS, exposure);

        if (exposure >= 6_000 && !values.getBoolean(COLD_WARNING_SENT)) {
            values.putBoolean(COLD_WARNING_SENT, true);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.prehistoric_survival.cold.warning").withStyle(ChatFormatting.AQUA), true);
        }
        if (exposure == 0) values.putBoolean(COLD_WARNING_SENT, false);
    }

    /** Tracks heat exhaustion in prolonged hot, exposed conditions without instant damage. */
    private static void updateHeatExposure(ServerPlayer player, CompoundTag values) {
        if (!PrehistoricSurvival.isBodyTemperatureEnabled()) {
            values.putInt(HEAT_EXPOSURE_TICKS, 0);
            values.putBoolean(HEAT_WARNING_SENT, false);
            return;
        }

        double ambient = ambientTemperature(player, values);
        int exposure = Math.max(0, values.getInt(HEAT_EXPOSURE_TICKS));
        if (player.isInWaterOrBubble() || player.level().isRainingAt(player.blockPosition())
                || ambient <= 66.0D) {
            exposure = Math.max(0, exposure - 24);
        } else if (ambient >= 72.0D) {
            int gain = ambient >= 86.0D ? 15 : 9;
            if (values.getDouble(HYDRATION) <= 35.0D) gain += 4;
            if (values.getBoolean(ROOFED_SHELTER)) gain = Math.max(3, gain - 3);
            if (values.getBoolean(NEAR_HEAT_SOURCE)) gain += 2;
            exposure = Math.min(18_000, exposure + gain);
        } else {
            exposure = Math.max(0, exposure - 10);
        }
        values.putInt(HEAT_EXPOSURE_TICKS, exposure);

        if (exposure >= 2_400 && !values.getBoolean(HEAT_WARNING_SENT)) {
            values.putBoolean(HEAT_WARNING_SENT, true);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.prehistoric_survival.heat.warning").withStyle(ChatFormatting.GOLD), true);
        }
        if (exposure == 0) values.putBoolean(HEAT_WARNING_SENT, false);
    }

    private static boolean hasNearbyHeatSource(ServerPlayer player) {
        Level level = player.level();
        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.hasChunkAt(cursor)) continue;
                    BlockState state = level.getBlockState(cursor);
                    if (state.getBlock() instanceof CampfireBlock
                            && state.hasProperty(BlockStateProperties.LIT)
                            && state.getValue(BlockStateProperties.LIT)) return true;
                    if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)
                            || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH)
                            || state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN)) return true;
                }
            }
        }
        return false;
    }

    private static double calculateCarryLoad(ServerPlayer player) {
        double score = 0.0D;
        net.minecraft.world.entity.player.Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            var item = stack.getItem();
            if (item instanceof net.minecraft.world.item.BlockItem) {
                score += stack.getCount() * 0.045D;
            } else if (item.getMaxDamage() > 0) {
                score += 1.05D;
            } else if (item.isEdible()) {
                score += stack.getCount() * 0.022D;
            } else {
                score += stack.getCount() * 0.035D;
            }
        }
        return clamp(score / 70.0D * 100.0D, 0.0D, 125.0D);
    }

    private static void updateWetness(ServerPlayer player, CompoundTag values) {
        double wetness = values.getDouble(WETNESS);
        BlockPos pos = player.blockPosition();
        boolean roofed = values.getBoolean(ROOFED_SHELTER);
        boolean nearFire = values.getBoolean(NEAR_FIRE);

        if (player.isInWaterOrBubble()) {
            wetness += 1.10D;
        } else if (player.level().isRainingAt(pos) && player.level().canSeeSky(pos)) {
            wetness += 0.26D;
        } else if (nearFire) {
            wetness -= 1.35D;
        } else if (values.getBoolean(NEAR_DRYING_RACK) && roofed) {
            wetness -= 0.95D;
        } else if (roofed) {
            wetness -= 0.34D;
        } else {
            wetness -= 0.16D;
        }

        wetness = clamp(wetness, 0.0D, 100.0D);
        values.putDouble(WETNESS, wetness);
        if (wetness >= 70.0D && player.tickCount % 400 == 0) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.prehistoric_survival.wetness.warning")
                    .withStyle(ChatFormatting.AQUA), true);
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

        BlockPos waterPos = findWaterskinSource(player, event.getLevel(), event.getPos());
        if (waterPos != null) {
            boolean contaminated = isContaminatedWater(event.getLevel(), waterPos);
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
            event.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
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

    /**
     * Resolve source water along the player's view ray. RightClickBlock often reports
     * the solid floor under a shallow pool, which is not the fluid block being targeted.
     */
    private static BlockPos findWaterskinSource(ServerPlayer player, Level level, BlockPos clickedPos) {
        net.minecraft.world.phys.Vec3 eye = player.getEyePosition();
        net.minecraft.world.phys.Vec3 look = player.getLookAngle().normalize();
        net.minecraft.world.phys.Vec3 end = eye.add(look.scale(6.0D));

        net.minecraft.world.phys.BlockHitResult fluidHit = level.clip(new net.minecraft.world.level.ClipContext(
                eye, end,
                net.minecraft.world.level.ClipContext.Block.OUTLINE,
                net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY,
                player));
        if (fluidHit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            BlockPos hitPos = fluidHit.getBlockPos();
            var hitFluid = level.getFluidState(hitPos);
            if (hitFluid.is(FluidTags.WATER) && hitFluid.isSource()) return hitPos.immutable();
        }

        // Bounded fallback for modded fluid shapes and clicks on submerged terrain.
        BlockPos best = null;
        double bestDistance = 2.25D;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos candidate = clickedPos.offset(dx, dy, dz);
                    if (!level.hasChunkAt(candidate)) continue;
                    var fluid = level.getFluidState(candidate);
                    if (!fluid.is(FluidTags.WATER) || !fluid.isSource()) continue;

                    net.minecraft.world.phys.Vec3 center = net.minecraft.world.phys.Vec3.atCenterOf(candidate);
                    double alongRay = center.subtract(eye).dot(look);
                    if (alongRay < 0.0D || alongRay > 6.0D) continue;
                    net.minecraft.world.phys.Vec3 nearestPoint = eye.add(look.scale(alongRay));
                    double distance = center.distanceToSqr(nearestPoint);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = candidate.immutable();
                    }
                }
            }
        }
        return best;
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
