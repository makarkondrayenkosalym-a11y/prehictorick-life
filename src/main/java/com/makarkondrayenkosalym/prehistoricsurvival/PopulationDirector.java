package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PopulationDirector {
    private static final Set<String> RARE_APEX = Set.of(
            "prehistoricfauna:tyrannosaurus", "prehistoricfauna:yutyrannus");

    private static final Set<String> PREDATORS = Set.of(
            "prehistoricfauna:allosaurus", "prehistoricfauna:ceratosaurus",
            "prehistoricfauna:torvosaurus", "prehistoricfauna:sinraptor",
            "prehistoricfauna:yangchuanosaurus", "prehistoricfauna:herrerasaurus",
            "prehistoricfauna:postosuchus", "prehistoricfauna:saurosuchus",
            "prehistoricfauna:poposaurus", "prehistoricfauna:dakotaraptor",
            "prehistoricfauna:velociraptor", "prehistoricfauna:dilophosaurus",
            "prehistoricfauna:coelophysis", "prehistoricfauna:megapnosaurus",
            "prehistoricfauna:kayentavenator", "prehistoricfauna:hesperornithoides",
            "prehistoricfauna:tanycolagreus", "prehistoricfauna:macelognathus",
            "prehistoricfauna:byronosaurus", "prehistoricfauna:palaeosaniwa",
            "prehistoricfauna:yutyrannus", "prehistoricfauna:tyrannosaurus");

    private PopulationDirector() {}

    private static double multiplier() {
        return switch (PrehistoricSurvival.getPopulationDensityProfile()) {
            case "abundant" -> 1.35D;
            case "very_abundant" -> 1.65D;
            default -> 1.0D;
        };
    }

    @SubscribeEvent
    public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || event.getMobCategory() != MobCategory.CREATURE) return;
        double densityMultiplier = multiplier();
        if (densityMultiplier <= 1.0D) return;

        List<MobSpawnSettings.SpawnerData> original =
                new ArrayList<>(event.getSpawnerDataList());
        for (MobSpawnSettings.SpawnerData entry : original) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
            if (id == null || !id.getNamespace().equals("prehistoricfauna")
                    || RARE_APEX.contains(id.toString())) continue;
            int baseWeight = entry.getWeight().asInt();
            int extraWeight = (int) Math.round(baseWeight * (densityMultiplier - 1.0D));
            if (extraWeight > 0) {
                event.addSpawnerData(new MobSpawnSettings.SpawnerData(
                        entry.type, extraWeight, entry.minCount, entry.maxCount));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("prehistoric")
                .then(Commands.literal("diagnose")
                        .executes(context -> diagnose(context.getSource()))));
    }

    private static int diagnose(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = (ServerLevel) player.level();
        BlockPos pos = player.blockPosition();
        ResourceLocation biomeId = level.getBiome(pos).unwrapKey()
                .map(key -> key.location()).orElse(null);

        List<Mob> nearby = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(64.0D),
                mob -> mob.isAlive() && mob.distanceToSqr(player) <= 4096.0D);
        int dinosaurs = 0;
        int predators = 0;
        Map<String, Integer> species = new TreeMap<>();
        for (Mob mob : nearby) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null || !id.getNamespace().equals("prehistoricfauna")) continue;
            dinosaurs++;
            species.merge(id.getPath(), 1, Integer::sum);
            if (PREDATORS.contains(id.toString())) predators++;
        }

        List<MobSpawnSettings.SpawnerData> baseEntries =
                level.getBiome(pos).value().getMobSettings()
                        .getMobs(MobCategory.CREATURE).unwrap();
        List<MobSpawnSettings.SpawnerData> prehistoricEntries = new ArrayList<>();
        int totalWeight = 0;
        for (MobSpawnSettings.SpawnerData entry : baseEntries) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
            if (id == null || !id.getNamespace().equals("prehistoricfauna")) continue;
            prehistoricEntries.add(entry);
            totalWeight += entry.getWeight().asInt();
        }
        prehistoricEntries.sort(Comparator.comparingInt(
                (MobSpawnSettings.SpawnerData entry) -> entry.getWeight().asInt()).reversed());

        final int dinosaurCount = dinosaurs;
        final int predatorCount = predators;
        final int spawnWeight = totalWeight;
        final String biomeName = biomeId == null ? "unknown" : biomeId.toString();

        source.sendSuccess(() -> Component.literal("§6[Prehistoric Survival] Диагностика спавна"), false);
        source.sendSuccess(() -> Component.literal("§7Биом: §f" + biomeName), false);
        source.sendSuccess(() -> Component.literal("§7Профиль популяции: §f"
                + PrehistoricSurvival.getPopulationDensityProfile()), false);
        source.sendSuccess(() -> Component.literal("§7Загруженные существа в радиусе 64 блоков: §f"
                + nearby.size() + " §7(динозавры PF: §f" + dinosaurCount
                + "§7, хищники PF: §f" + predatorCount + "§7)"), false);
        source.sendSuccess(() -> Component.literal("§7Записи PF в базовой естественной таблице биома: §f"
                + prehistoricEntries.size() + " §7(суммарный исходный вес: §f"
                + spawnWeight + "§7)"), false);

        if (species.isEmpty()) {
            source.sendSuccess(() -> Component.literal("§8Рядом пока нет загруженных динозавров Prehistoric Fauna."), false);
        } else {
            String summary = species.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(8)
                    .map(entry -> entry.getKey() + " ×" + entry.getValue())
                    .reduce((first, second) -> first + ", " + second).orElse("");
            source.sendSuccess(() -> Component.literal("§7Рядом: §f" + summary), false);
        }

        int shown = Math.min(8, prehistoricEntries.size());
        for (int i = 0; i < shown; i++) {
            MobSpawnSettings.SpawnerData entry = prehistoricEntries.get(i);
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
            String line = id.getPath() + " — вес " + entry.getWeight().asInt()
                    + ", группа " + entry.minCount + "–" + entry.maxCount;
            source.sendSuccess(() -> Component.literal("§8• §7" + line), false);
        }
        source.sendSuccess(() -> Component.literal(
                "§8Это локальный срез загруженных мобов и таблицы текущего биома, не точное значение глобального mob cap."), false);
        return 1;
    }
}
