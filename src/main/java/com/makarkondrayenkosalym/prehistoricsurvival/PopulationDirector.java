package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Adds dense, biome-aware natural populations without force-spawning entities.
 * Optional creature registries are resolved dynamically so either ecosystem mod
 * can be installed independently. Natural mob caps and biome spawn attempts remain vanilla.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PopulationDirector {
    private static final String UNUSUAL = "unusualprehistory";
    private static final String SHINEAL = "shineals_prehistoric_expansion";
    private static final String FAUNA = "prehistoricfauna";
    private static final String UNEARTHED = "unearthed_journey";
    private static final Set<String> UNEARTHED_NATURAL_SPECIES = Set.of(
            "megalodon", "livyatan", "purussaurus", "alligator");
    private static final Set<String> EXCLUDED_OPTIONAL = Set.of(
            "unusualprehistory:iceberg_mammoth",
            "unusualprehistory:iceberg_smilodon",
            "unusualprehistory:sludge",
            "unusualprehistory:encrusted");

    private static final Set<String> RARE_APEX = Set.of(
            "prehistoricfauna:tyrannosaurus", "prehistoricfauna:yutyrannus",
            "shineals_prehistoric_expansion:ammit",
            "unusualprehistory:rex");
    private static final Set<String> PACK_PREDATORS = Set.of(
            "prehistoricfauna:dakotaraptor", "prehistoricfauna:velociraptor",
            "prehistoricfauna:sinraptor", "prehistoricfauna:coelophysis",
            "prehistoricfauna:megapnosaurus",
            "shineals_prehistoric_expansion:utahraptor",
            "unusualprehistory:veloci", "unusualprehistory:austroraptor");

    private static volatile List<net.minecraft.world.entity.EntityType<?>> optionalTypes;

    private PopulationDirector() {}

    private static List<net.minecraft.world.entity.EntityType<?>> optionalTypes() {
        List<net.minecraft.world.entity.EntityType<?>> cached = optionalTypes;
        if (cached != null) return cached;
        List<net.minecraft.world.entity.EntityType<?>> found = new ArrayList<>();
        for (var type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || type.getCategory() == MobCategory.MISC
                    || isExcludedNaturalCreature(id)
                    || EXCLUDED_OPTIONAL.contains(id.toString())) continue;
            if (id.getNamespace().equals(FAUNA) || id.getNamespace().equals(UNUSUAL)
                    || id.getNamespace().equals(SHINEAL)
                    || (id.getNamespace().equals(UNEARTHED)
                    && UNEARTHED_NATURAL_SPECIES.contains(id.getPath()))) {
                found.add(type);
            }
        }
        optionalTypes = List.copyOf(found);
        return optionalTypes;
    }

    /**
     * Optional swamp slime anomalies were accidentally included in this add-on's
     * global creature sweep. Keep their registry entries intact and skip them
     * when applying extra natural-spawn weights or optional-species additions.
     */
    private static boolean isExcludedNaturalCreature(ResourceLocation id) {
        String namespace = id.getNamespace();
        if (!namespace.equals(UNUSUAL) && !namespace.equals(SHINEAL)) return false;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("slime") || path.contains("sludge") || path.equals("encrusted");
    }

    private static double densityMultiplier() {
        return switch (PrehistoricSurvival.getPopulationDensityProfile()) {
            case "abundant" -> 1.80D;
            case "very_abundant" -> 3.00D;
            default -> 1.0D;
        };
    }

    @SubscribeEvent
    public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Holder<Biome> biome = level.getBiome(event.getPos());
        ResourceLocation biomeId = biome.unwrapKey().map(key -> key.location()).orElse(null);
        String biomePath = biomeId == null ? "" : biomeId.getPath().toLowerCase(java.util.Locale.ROOT);

        // Keep the Forge event's immutable source list untouched. The same builder
        // is used by /prehistoric diagnose so its report matches the add-on's
        // actual candidate and weighting logic for this biome/category.
        List<MobSpawnSettings.SpawnerData> original =
                new ArrayList<>(event.getSpawnerDataList());
        for (MobSpawnSettings.SpawnerData additional : additionalSpawnEntries(
                event.getMobCategory(), biome, biomePath, original)) {
            event.addSpawnerData(additional);
        }
    }

    private static boolean isSupportedPopulationNamespace(ResourceLocation id) {
        return id.getNamespace().equals(FAUNA)
                || id.getNamespace().equals(UNUSUAL)
                || id.getNamespace().equals(SHINEAL)
                || (id.getNamespace().equals(UNEARTHED)
                && UNEARTHED_NATURAL_SPECIES.contains(id.getPath()));
    }

    /**
     * Builds exactly the extra entries this add-on contributes for one biome
     * category. It does not mutate the supplied base list or spawn entities.
     */
    private static List<MobSpawnSettings.SpawnerData> additionalSpawnEntries(
            MobCategory category, Holder<Biome> biome, String biomePath,
            List<MobSpawnSettings.SpawnerData> original) {
        List<MobSpawnSettings.SpawnerData> additions = new ArrayList<>();
        Set<String> present = new HashSet<>();
        double multiplier = densityMultiplier();

        for (MobSpawnSettings.SpawnerData entry : original) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
            if (id == null || isExcludedNaturalCreature(id)) continue;
            present.add(id.toString());

            if (!isSupportedPopulationNamespace(id) || multiplier <= 1.0D) continue;
            if (isRareApex(id)) continue;
            if (!habitatMatches(id, entry.type.getCategory(), biome, biomePath)) continue;

            int extraWeight = (int) Math.round(entry.getWeight().asInt() * (multiplier - 1.0D));
            if (extraWeight > 0) {
                additions.add(new MobSpawnSettings.SpawnerData(
                        entry.type, extraWeight, entry.minCount, entry.maxCount));
            }
        }

        for (var type : optionalTypes()) {
            if (type.getCategory() != category) continue;
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || isExcludedNaturalCreature(id)
                    || present.contains(id.toString())
                    || !habitatMatches(id, type.getCategory(), biome, biomePath)) continue;

            int baseWeight = baseWeight(id, type.getCategory());
            int weight = Math.max(1, Math.min(90, (int) Math.round(baseWeight * multiplier)));
            int[] group = groupSize(id, type.getCategory());
            additions.add(new MobSpawnSettings.SpawnerData(type, weight, group[0], group[1]));
        }
        return additions;
    }

    private static boolean habitatMatches(ResourceLocation id, MobCategory category,
                                          Holder<Biome> biome, String path) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        boolean swamp = path.contains("swamp") || path.contains("mangrove")
                || path.contains("marsh") || path.contains("wetland") || path.contains("pebas");
        boolean desert = path.contains("desert") || path.contains("badlands") || path.contains("mesa");
        boolean cold = path.contains("snow") || path.contains("ice") || path.contains("frozen")
                || path.contains("grove") || biome.is(BiomeTags.IS_TAIGA);
        boolean forest = biome.is(BiomeTags.IS_FOREST) || path.contains("forest")
                || path.contains("woodland") || path.contains("wooded");
        boolean jungle = biome.is(BiomeTags.IS_JUNGLE) || path.contains("jungle");
        boolean savanna = biome.is(BiomeTags.IS_SAVANNA) || path.contains("savanna");
        boolean beach = biome.is(BiomeTags.IS_BEACH) || path.contains("beach") || path.contains("shore");
        boolean river = biome.is(BiomeTags.IS_RIVER) || path.contains("river");
        boolean mountain = biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(BiomeTags.IS_HILL)
                || path.contains("peak") || path.contains("mountain") || path.contains("highland");
        boolean ocean = biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)
                || path.contains("ocean") || path.contains("deep_sea");
        boolean deepOcean = biome.is(BiomeTags.IS_DEEP_OCEAN) || path.contains("deep_ocean")
                || path.contains("deep_sea");
        boolean plains = path.contains("plain") || path.contains("meadow") || path.contains("prairie")
                || path.contains("grassland") || path.contains("steppe") || path.contains("lowland");
        boolean landCommon = forest || jungle || savanna || plains || cold || desert || mountain || beach;

        if (category == MobCategory.WATER_CREATURE
                || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE
                || category == MobCategory.AXOLOTLS) {
            if (name.contains("megalodon") || name.contains("livyatan")) return ocean && deepOcean;
            if (name.contains("spinosaurus")) return swamp || river || ocean;
            if (name.contains("dunk") || name.contains("dunkleosteus")) return ocean && (cold || deepOcean);
            if (name.contains("hyneria") || name.contains("scau") || name.contains("eryon")
                    || name.contains("ophiodon")) return swamp || river;
            if (name.contains("leedsichthys") || name.contains("protosphyraena")
                    || name.contains("jaekelopterus") || name.contains("opabinia")
                    || name.contains("stethacanthus") || name.contains("tartuosteus")
                    || name.contains("ammon")) return ocean;
            if (name.contains("beelz") || name.contains("diplocaulus")
                    || name.contains("hynerpteon") || name.contains("palaeophis")
                    || name.contains("palaeophis_hatchling") || name.contains("panacanthocaris")
                    || name.contains("jawless_fish")) {
                return swamp || river || beach || ocean;
            }
            return ocean || river || swamp;
        }

        if (name.contains("ammit") || name.contains("serpopard")) return desert;
        if (name.contains("purussaurus") || name.equals("alligator")
                || name.contains("caiman")) return swamp || river;
        if (name.contains("spinosaurus")) return swamp || river || savanna;
        if (name.contains("barinasuchus") || name.contains("kaprosuchus")
                || name.contains("beelz") || name.contains("sludge")
                || name.contains("calsoyasuchus") || name.contains("brachychampsa")
                || name.contains("placerias") || name.contains("hynerpeton")) {
            return swamp || river || savanna;
        }
        if (name.contains("diplocaulus")) return swamp || river || beach;
        if (name.contains("dunk") || name.contains("dunkleosteus")) return false;
        if (name.contains("mammoth") || name.contains("yutyrannus")
                || name.contains("antarctopelta") || name.contains("smilodon")
                || name.contains("iceberg")) return cold;
        if (name.contains("therizino") || name.contains("gigantopith")
                || name.contains("pteranodon") || name.contains("psittacosaurus")
                || name.contains("veloci") && id.getNamespace().equals(UNUSUAL)) return jungle || forest;
        if (name.contains("utahraptor") || name.contains("phorusrhacidae")
                || name.contains("trike") || name.contains("triceratops")
                || name.contains("edmontosaurus") || name.contains("camptosaurus")) {
            return plains || savanna || forest;
        }
        if (name.contains("amargasaurus") || name.contains("carnotaurus")) return savanna || plains;
        if (name.contains("anuro") || name.contains("dodo") || name.contains("anurognathus")) {
            return forest || jungle;
        }
        if (name.contains("dimorphodon")) return beach || river;
        if (name.contains("harpy")) return mountain;
        if (name.contains("megalania") || name.contains("protoceratops")
                || name.contains("pinacosaurus") || name.contains("udanoceratops")) return desert || savanna;
        if (name.contains("brachi") || name.contains("brachiosaurus")
                || name.contains("paracer") || name.contains("megatherium")) {
            return plains || savanna || forest;
        }
        if (name.contains("unicorn") || name.contains("telecrex")
                || name.contains("kimmeridge") || name.contains("pterodaustro")) {
            return forest || jungle || plains || mountain;
        }
        if (name.contains("encrusted")) return swamp || ocean || beach;
        if (name.contains("rex") || name.contains("tyrannosaurus")
                || name.contains("allosaurus") || name.contains("carnotaurus")
                || name.contains("torvosaurus") || name.contains("ulughbegsaurus")
                || name.contains("majunga") || name.contains("hwachavenator")) {
            return forest || jungle || plains || savanna || desert;
        }
        // Prehistoric Fauna's core roster is intentionally common across suitable
        // terrestrial habitats; species-specific rules above still narrow special cases.
        if (FAUNA.equals(id.getNamespace())) return landCommon || swamp;

        // Unknown optional land mobs stay on land; never treat rivers or oceans as generic terrain.
        return landCommon || biome.is(BiomeTags.IS_BADLANDS)
                || biome.is(BiomeTags.IS_TAIGA) || (!ocean && !swamp && !river);
    }

    private static boolean isRareApex(ResourceLocation id) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return RARE_APEX.contains(id.toString()) || name.contains("ammit")
                || name.equals("rex") || name.contains("tyrannosaurus");
    }

    private static int baseWeight(ResourceLocation id, MobCategory category) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (isRareApex(id)) return 1;
        if (name.contains("spinosaurus") || name.contains("dunk")
                || name.contains("megalodon") || name.contains("livyatan")) return 3;
        if (PACK_PREDATORS.contains(id.toString()) || name.contains("utahraptor")
                || name.contains("carnotaurus") || name.contains("therizino")
                || name.contains("barinasuchus") || name.contains("kaprosuchus")
                || name.contains("smilodon") || name.contains("serpopard")
                || name.contains("harpy") || name.contains("megalania")
                || name.contains("palaeophis")) return 6;
        if (category == MobCategory.WATER_CREATURE || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE || category == MobCategory.AXOLOTLS) return 12;
        if (FAUNA.equals(id.getNamespace())) {
            JournalData.Species species = JournalData.species(id.toString());
            int threat = species == null ? 2 : species.threat();
            boolean predator = species != null
                    && species.group().toLowerCase(java.util.Locale.ROOT).contains("хищ");
            if (predator || threat >= 5) {
                return threat >= 8 ? 5 : threat >= 6 ? 7 : 9;
            }
            return threat >= 3 ? 14 : 18;
        }
        if (category == MobCategory.MONSTER) return 3;
        if (name.contains("ammon") || name.contains("opabinia") || name.contains("jawless")
                || name.contains("anuro") || name.contains("kimmeridge") || name.contains("dodo")) return 12;
        if (name.contains("mammoth") || name.contains("brachi") || name.contains("paracer")
                || name.contains("megatherium") || name.contains("trike")) return 9;
        if (name.contains("herb") || name.contains("edaph") || name.contains("coty")
                || name.contains("psitt") || name.contains("campto") || name.contains("dryo")) return 15;
        return 10;
    }

    private static int[] groupSize(ResourceLocation id, MobCategory category) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (RARE_APEX.contains(id.toString()) || name.contains("ammit")
                || name.equals("rex") || name.contains("tyrannosaurus")
                || name.contains("spinosaurus") || name.contains("dunkleosteus")
                || name.contains("megalodon") || name.contains("livyatan")
                || name.contains("harpy") || name.contains("serpopard")) return new int[]{1, 1};
        if (PACK_PREDATORS.contains(id.toString()) || name.contains("utahraptor")
                || name.contains("phorusrhacidae")) return new int[]{3, 5};
        if (name.contains("carnotaurus") || name.contains("barinasuchus")
                || name.contains("kaprosuchus") || name.contains("smilodon")
                || name.contains("megalania") || name.contains("allosaurus")
                || name.contains("ceratosaurus") || name.contains("sinraptor")
                || name.contains("dilophosaurus")) return new int[]{1, 3};
        if (category == MobCategory.WATER_CREATURE || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE || category == MobCategory.AXOLOTLS) {
            return new int[]{2, 4};
        }
        if (FAUNA.equals(id.getNamespace())) {
            JournalData.Species species = JournalData.species(id.toString());
            int threat = species == null ? 2 : species.threat();
            if (threat >= 8) return new int[]{1, 2};
            if (threat >= 5) return new int[]{2, 4};
            return new int[]{3, 6};
        }
        if (name.contains("mammoth") || name.contains("edmontosaurus")
                || name.contains("amargasaurus") || name.contains("triceratops")
                || name.contains("brachiosaurus")) return new int[]{2, 4};
        return new int[]{3, 6};
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!PrehistoricSurvival.isVanillaSlimeNaturalSpawnsDisabled()
                || event.getEntity().getType() != EntityType.SLIME) return;

        MobSpawnType spawnType = event.getSpawnType();
        if (spawnType == MobSpawnType.NATURAL
                || spawnType == MobSpawnType.CHUNK_GENERATION) {
            // FinalizeSpawn.setSpawnCancelled is the Forge-supported way to stop
            // the entity from joining the world. Spawn eggs, commands and spawners
            // intentionally remain available.
            event.setSpawnCancelled(true);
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
        Holder<Biome> biome = level.getBiome(pos);
        ResourceLocation biomeId = biome.unwrapKey().map(key -> key.location()).orElse(null);
        String biomePath = biomeId == null ? "" : biomeId.getPath().toLowerCase(java.util.Locale.ROOT);

        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64.0D),
                mob -> mob.isAlive() && mob.distanceToSqr(player) <= 4096.0D);

        Map<String, Integer> byMod = new TreeMap<>();
        Map<String, Integer> species = new TreeMap<>();
        int predatorCount = 0;
        for (Mob mob : nearby) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null) continue;
            String namespace = id.getNamespace();
            if (!namespace.equals(FAUNA) && !namespace.equals(UNUSUAL) && !namespace.equals(SHINEAL)
                    && !namespace.equals("alexsmobs") && !namespace.equals(UNEARTHED)) continue;
            byMod.merge(namespace, 1, Integer::sum);
            species.merge(id.toString(), 1, Integer::sum);
            JournalData.Species entry = JournalData.species(id.toString());
            if (entry != null && entry.threat() >= 5) predatorCount++;
        }

        List<MobSpawnSettings.SpawnerData> basePrehistoricEntries = new ArrayList<>();
        List<MobSpawnSettings.SpawnerData> populationDirectorEntries = new ArrayList<>();
        int baseWeight = 0;
        int addedWeight = 0;
        for (MobCategory category : MobCategory.values()) {
            List<MobSpawnSettings.SpawnerData> base =
                    new ArrayList<>(biome.value().getMobSettings().getMobs(category).unwrap());
            for (MobSpawnSettings.SpawnerData entry : base) {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
                if (id == null || !isSupportedPopulationNamespace(id)
                        || isExcludedNaturalCreature(id)) continue;
                basePrehistoricEntries.add(entry);
                baseWeight += entry.getWeight().asInt();
            }
            List<MobSpawnSettings.SpawnerData> additions =
                    additionalSpawnEntries(category, biome, biomePath, base);
            populationDirectorEntries.addAll(additions);
            for (MobSpawnSettings.SpawnerData entry : additions) {
                addedWeight += entry.getWeight().asInt();
            }
        }
        populationDirectorEntries.sort(Comparator.comparingInt(
                (MobSpawnSettings.SpawnerData entry) -> entry.getWeight().asInt()).reversed());

        source.sendSuccess(() -> Component.literal("§6[Prehistoric Survival] Диагностика экосистемы"), false);
        source.sendSuccess(() -> Component.literal("§7Биом: §f"
                + (biomeId == null ? "unknown" : biomeId.toString())), false);
        source.sendSuccess(() -> Component.literal("§7Профиль плотности: §f"
                + PrehistoricSurvival.getPopulationDensityProfile()), false);
        source.sendSuccess(() -> Component.literal("§7Ванильные слизни: "
                + (PrehistoricSurvival.isVanillaSlimeNaturalSpawnsDisabled()
                ? "§cестественный спавн отключён" : "§aестественный спавн разрешён")), false);

        final int predatorCountReport = predatorCount;
        source.sendSuccess(() -> Component.literal("§7Существа в радиусе 64 блоков: §f"
                + nearby.size() + " §7(доисторические хищники threat 5+: §c"
                + predatorCountReport + "§7)"), false);
        for (Map.Entry<String, Integer> entry : byMod.entrySet()) {
            source.sendSuccess(() -> Component.literal("§8• §7" + entry.getKey() + ": §f" + entry.getValue()), false);
        }

        final int baseCountReport = basePrehistoricEntries.size();
        final int baseWeightReport = baseWeight;
        final int addedCountReport = populationDirectorEntries.size();
        final int addedWeightReport = addedWeight;
        source.sendSuccess(() -> Component.literal("§7Доисторические виды в исходной таблице всех категорий: §f"
                + baseCountReport + " §7(суммарный вес: §f" + baseWeightReport + "§7)"), false);
        source.sendSuccess(() -> Component.literal("§7Дополнительные записи Population Director для этого биома: §a"
                + addedCountReport + " §7(суммарный вес: §f" + addedWeightReport + "§7)"), false);

        if (populationDirectorEntries.isEmpty()) {
            source.sendSuccess(() -> Component.literal(
                    "§cНовых подходящих записей нет. Проверьте установленные моды и категорию биома."), false);
        } else {
            source.sendSuccess(() -> Component.literal("§7Самые весомые добавления (первые 8):"), false);
            for (MobSpawnSettings.SpawnerData entry : populationDirectorEntries.stream().limit(8).toList()) {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
                if (id == null) continue;
                String categoryName = entry.type.getCategory().name().toLowerCase(java.util.Locale.ROOT);
                source.sendSuccess(() -> Component.literal("§8• §f" + id
                        + " §7вес " + entry.getWeight().asInt()
                        + " · группа " + entry.minCount + "–" + entry.maxCount
                        + " · " + categoryName), false);
            }
        }

        String summary = species.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10).map(entry -> entry.getKey() + " ×" + entry.getValue())
                .reduce((first, second) -> first + ", " + second).orElse("поблизости пока никого нет");
        source.sendSuccess(() -> Component.literal("§7Виды рядом: §f" + summary), false);
        source.sendSuccess(() -> Component.literal(
                "§8Это локальный срез. Вес спавна не гарантирует появление: действуют mob cap, свет, поверхность и другие проверки."), false);
        return 1;
    }
}
