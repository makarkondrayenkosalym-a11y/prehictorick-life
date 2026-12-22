package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Persistent, local climate pressure for herd ecology. */
public final class ClimateEcology {
    private static final String DATA_ID = "prehistoric_survival_climate";
    private static final int IDLE = 0, WARNING = 1, ACTIVE = 2;

    private ClimateEcology() {}

    private static ClimateData data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ClimateData::load, ClimateData::new, DATA_ID);
    }

    /** Called at END level tick. Persistent climate work is throttled to 20 ticks. */
    public static void tick(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD) || level.getGameTime() % 20L != 0L) return;
        ClimateData data = data(level);
        long now = level.getGameTime();

        int currentSeason = season(level);
        if (data.lastSeason < 0) {
            data.lastSeason = currentSeason;
            data.setDirty();
        } else if (data.lastSeason != currentSeason) {
            data.lastSeason = currentSeason;
            data.setDirty();
            String seasonMessage = "Начался сезон: " + seasonName(currentSeason)
                    + ". Животные постепенно меняют маршруты, а условия поиска корма изменились.";
            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(Component.literal(seasonMessage), false);
            }
        }

        if (!PrehistoricSurvival.isDroughtEventsEnabled()) {
            if (data.stage != IDLE || data.dryDays != 0) {
                notifyNearby(level, data, "Сухой период отменён настройками мира.");
                data.stage = IDLE;
                data.dryDays = 0;
                data.nextAllowedAt = now + 24000L;
                data.setDirty();
            }
            return;
        }

        if (data.stage == WARNING && now >= data.warningEndsAt) {
            data.stage = ACTIVE;
            data.endsAt = now + data.plannedDurationTicks;
            notifyNearby(level, data, data.severity > 1
                    ? "Началась сильная засуха. На открытом воздухе жажда усиливается, стада чаще ищут воду."
                    : "Началась засуха. Корм становится скуднее, животные чаще ищут воду.");
            data.setDirty();
        } else if (data.stage == ACTIVE && now >= data.endsAt) {
            notifyNearby(level, data, "Засуха закончилась. Условия в этой местности постепенно нормализуются.");
            data.stage = IDLE;
            data.severity = 0;
            data.dryDays = 0;
            data.nextAllowedAt = now + PrehistoricSurvival.getDroughtCooldownDays() * 24000L;
            data.setDirty();
        }

        if (now % 24000L != 0L || data.lastDailyCheck == now) return;
        data.lastDailyCheck = now;
        if (data.stage != IDLE || now < data.nextAllowedAt) {
            data.setDirty();
            return;
        }

        List<ServerPlayer> eligible = eligibleDrylandPlayers(level);
        if (eligible.isEmpty()) {
            data.dryDays = 0;
            data.setDirty();
            return;
        }

        data.dryDays = Math.min(20, data.dryDays + 1);
        if (data.dryDays < PrehistoricSurvival.getDroughtDryDays()
                || level.random.nextInt(100) >= PrehistoricSurvival.getDroughtChancePercent()) {
            data.setDirty();
            return;
        }

        ServerPlayer origin = eligible.get(level.random.nextInt(eligible.size()));
        BlockPos pos = origin.blockPosition();
        data.centerX = pos.getX();
        data.centerZ = pos.getZ();
        data.radius = PrehistoricSurvival.getDroughtRadius();
        data.severity = level.random.nextInt(100) < 22 ? 2 : 1;
        int minDays = PrehistoricSurvival.getDroughtMinDurationDays();
        int maxDays = Math.max(minDays, PrehistoricSurvival.getDroughtMaxDurationDays());
        int durationDays = minDays + level.random.nextInt(maxDays - minDays + 1);
        data.plannedDurationTicks = durationDays * 24000L;
        data.warningEndsAt = now + PrehistoricSurvival.getDroughtWarningTicks();
        data.endsAt = 0L;
        data.stage = WARNING;
        notifyNearby(level, data,
                "Надвигается засуха. Следи за запасами воды и не задерживайся надолго в открытой местности.");
        data.setDirty();
    }

    private static List<ServerPlayer> eligibleDrylandPlayers(ServerLevel level) {
        List<ServerPlayer> result = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
            BlockPos pos = player.blockPosition();
            if (level.isRainingAt(pos)) continue;
            var biome = level.getBiome(pos).value();
            if (biome.getBaseTemperature() < 0.72F) continue;
            var key = ForgeRegistries.BIOMES.getKey(biome);
            if (key == null) continue;
            String path = key.getPath().toLowerCase(java.util.Locale.ROOT);
            if (path.contains("swamp") || path.contains("mangrove") || path.contains("jungle")
                    || path.contains("desert") || path.contains("badlands")
                    || path.contains("snow") || path.contains("frozen")) continue;
            if (path.contains("plains") || path.contains("savanna") || path.contains("steppe")
                    || path.contains("grassland") || path.contains("meadow")
                    || path.contains("forest")) result.add(player);
        }
        return result;
    }

    private static void notifyNearby(ServerLevel level, ClimateData data, String message) {
        int radius = Math.max(32, data.radius + 32);
        long radiusSqr = (long) radius * radius;
        for (Player player : level.players()) {
            long dx = (long) player.getX() - data.centerX;
            long dz = (long) player.getZ() - data.centerZ;
            if (dx * dx + dz * dz <= radiusSqr) {
                player.displayClientMessage(Component.literal(message), false);
            }
        }
    }

    public static boolean isDroughtAt(Level level, BlockPos pos) {
        if (!PrehistoricSurvival.isDroughtEventsEnabled()
                || !(level instanceof ServerLevel serverLevel)
                || !serverLevel.dimension().equals(Level.OVERWORLD)) return false;
        ClimateData climate = data(serverLevel);
        if (climate.stage != ACTIVE) return false;
        long dx = (long) pos.getX() - climate.centerX;
        long dz = (long) pos.getZ() - climate.centerZ;
        return dx * dx + dz * dz <= (long) climate.radius * climate.radius;
    }

    /** Bounded 0.08–1.0 forage score for grazing and migration waypoint selection. */
    public static double forageQuality(Level level, BlockPos pos) {
        var biome = level.getBiome(pos).value();
        var key = ForgeRegistries.BIOMES.getKey(biome);
        String path = key == null ? "" : key.getPath().toLowerCase(java.util.Locale.ROOT);
        double quality = 0.56D;

        if (path.contains("jungle") || path.contains("swamp") || path.contains("mangrove")
                || path.contains("meadow")) {
            quality = 0.90D;
        } else if (path.contains("forest") || path.contains("plains") || path.contains("savanna")
                || path.contains("grassland") || path.contains("steppe")) {
            quality = 0.78D;
        } else if (path.contains("taiga") || path.contains("grove")) {
            quality = 0.66D;
        } else if (path.contains("desert") || path.contains("badlands")) {
            quality = 0.23D;
        } else if (path.contains("snow") || path.contains("frozen")) {
            quality = 0.38D;
        }

        int season = season(level);
        float temperature = biome.getBaseTemperature();
        if (season == 0 && (path.contains("plains") || path.contains("forest")
                || path.contains("meadow"))) quality += 0.08D;
        if (season == 1 && (path.contains("savanna") || path.contains("grassland"))) quality += 0.07D;
        if (season == 2 && !path.contains("desert") && !path.contains("badlands")) quality += 0.02D;
        if (season == 3) quality -= temperature < 0.25F ? 0.19D : 0.10D;
        if (temperature > 1.0F) quality -= 0.08D;
        if (temperature < 0.15F) quality -= 0.05D;
        if (level.isRainingAt(pos)) quality += 0.06D;
        if (isDroughtAt(level, pos)) quality -= 0.20D * droughtSeverity(level);
        quality -= WildfireEcology.foragePenalty(level, pos);
        return clamp(quality, 0.08D, 1.0D);
    }

    public static int season(Level level) {
        long day = Math.max(0L, level.getDayTime() / 24000L);
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            day = Math.max(0L, serverLevel.getServer().overworld().getDayTime() / 24000L);
        }
        return (int) ((day / 24L) % 4L);
    }

    public static String seasonName(int season) {
        return switch (Math.floorMod(season, 4)) {
            case 0 -> "весна";
            case 1 -> "лето";
            case 2 -> "осень";
            default -> "зима";
        };
    }

    /** Seasonal ambient temperature modifier in the same 0..100 scale as player body temperature. */
    public static double seasonalTemperatureModifier(Level level, BlockPos pos) {
        int current = season(level);
        double modifier = switch (current) {
            case 1 -> 3.5D;
            case 2 -> -2.0D;
            case 3 -> -7.0D;
            default -> 0.0D;
        };
        float biomeTemperature = level.getBiome(pos).value().getBaseTemperature();
        if (current == 3 && biomeTemperature < 0.15F) modifier -= 3.0D;
        if (current == 1 && biomeTemperature > 1.0F) modifier += 2.0D;
        return modifier;
    }

    public static double thirstMultiplier(ServerPlayer player) {
        if (!isDroughtAt(player.level(), player.blockPosition())
                || !player.level().canSeeSky(player.blockPosition()) || player.isInWater()) return 1.0D;
        double configured = PrehistoricSurvival.getDroughtThirstMultiplier();
        return 1.0D + (configured - 1.0D) * (droughtSeverity(player.level()) > 1 ? 1.35D : 1.0D);
    }

    public static double waterSeekingMultiplier(Mob mob) {
        if (!isDroughtAt(mob.level(), mob.blockPosition())) return 1.0D;
        return droughtSeverity(mob.level()) > 1 ? 0.48D : 0.62D;
    }

    private static int droughtSeverity(Level level) {
        if (!(level instanceof ServerLevel serverLevel)
                || !serverLevel.dimension().equals(Level.OVERWORLD)) return 0;
        ClimateData climate = data(serverLevel);
        return climate.stage == ACTIVE ? climate.severity : 0;
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static final class ClimateData extends SavedData {
        private int stage = IDLE;
        private int centerX;
        private int centerZ;
        private int radius;
        private int severity;
        private int dryDays;
        private long lastDailyCheck = Long.MIN_VALUE;
        private long warningEndsAt;
        private long endsAt;
        private long plannedDurationTicks;
        private long nextAllowedAt;
        private int lastSeason = -1;

        private static ClimateData load(CompoundTag tag) {
            ClimateData data = new ClimateData();
            data.stage = Math.max(IDLE, Math.min(ACTIVE, tag.getInt("Stage")));
            data.centerX = tag.getInt("CenterX");
            data.centerZ = tag.getInt("CenterZ");
            data.radius = Math.max(0, Math.min(256, tag.getInt("Radius")));
            data.severity = Math.max(0, Math.min(2, tag.getInt("Severity")));
            data.dryDays = Math.max(0, Math.min(20, tag.getInt("DryDays")));
            data.lastDailyCheck = tag.getLong("LastDailyCheck");
            data.warningEndsAt = tag.getLong("WarningEndsAt");
            data.endsAt = tag.getLong("EndsAt");
            data.plannedDurationTicks = Math.max(0L, tag.getLong("PlannedDurationTicks"));
            data.nextAllowedAt = Math.max(0L, tag.getLong("NextAllowedAt"));
            data.lastSeason = tag.contains("LastSeason") ? Math.floorMod(tag.getInt("LastSeason"), 4) : -1;
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putInt("Stage", stage);
            tag.putInt("CenterX", centerX);
            tag.putInt("CenterZ", centerZ);
            tag.putInt("Radius", radius);
            tag.putInt("Severity", severity);
            tag.putInt("DryDays", dryDays);
            tag.putLong("LastDailyCheck", lastDailyCheck);
            tag.putLong("WarningEndsAt", warningEndsAt);
            tag.putLong("EndsAt", endsAt);
            tag.putLong("PlannedDurationTicks", plannedDurationTicks);
            tag.putLong("NextAllowedAt", nextAllowedAt);
            tag.putInt("LastSeason", lastSeason);
            return tag;
        }
    }
}
