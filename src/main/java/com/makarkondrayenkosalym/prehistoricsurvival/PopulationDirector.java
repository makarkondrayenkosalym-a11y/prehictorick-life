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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.phys.AABB;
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
import java.util.concurrent.ConcurrentHashMap;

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
    private static final String ALEXSMOBS = "alexsmobs";
    private static final Set<String> ALEXSMOBS_HOSTILE_MONSTERS = Set.of(
            "farseer", "skreecher", "underminer", "murmur", "murmur_head",
            "void_worm", "dropbear", "cosmaw", "warped_mosco", "froststalker",
            "spectre", "bone_serpent", "mungus", "soul_vulture", "skelewag");
    private static final Set<String> ALEXSMOBS_INSECTS = Set.of(
            "cockroach", "centipede", "leafcutter_ant", "tarantula_hawk");
    private static final Set<String> ALEXSMOBS_PROTECTED_AQUATIC = Set.of(
            "hammerhead_shark", "frilled_shark", "orca", "cachalot_whale",
            "giant_squid", "blobfish", "seal", "mantis_shrimp", "catfish",
            "flying_fish", "mudskipper", "comb_jelly", "cosmic_cod",
            "devils_hole_pupfish", "caiman");
    private static final Set<String> RIVER_PREDATORS = Set.of(
            "prehistoricfauna:brachychampsa",
            "prehistoricfauna:calsoyasuchus",
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "unusualprehistory:barinasuchus",
            "unusualprehistory:kaprosuchus",
            "unusualprehistory:beelz",
            "unusualprehistory:hyneria",
            "unusualprehistory:ophiodon_ozymandias",
            "unusualprehistory:palaeophis",
            "shineals_prehistoric_expansion:spinosaurus",
            "shineals_prehistoric_expansion:diplocaulus",
            "alexsmobs:caiman");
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
    private static volatile Map<String, JournalData.Species> habitatSpeciesCache;
    private static final Map<SpawnPoolKey, List<MobSpawnSettings.SpawnerData>> SPAWN_POOL_CACHE =
            new ConcurrentHashMap<>();

    private record SpawnPoolKey(ResourceLocation biomeId, MobCategory category, String densityProfile) {}

    private PopulationDirector() {}

    private static JournalData.Species cachedJournalSpecies(String id) {
        Map<String, JournalData.Species> cache = habitatSpeciesCache;
        if (cache == null) {
            synchronized (PopulationDirector.class) {
                cache = habitatSpeciesCache;
                if (cache == null) {
                    Map<String, JournalData.Species> built = new HashMap<>();
                    for (JournalData.Species species : JournalData.species()) {
                        built.put(species.id(), species);
                    }
                    cache = Map.copyOf(built);
                    habitatSpeciesCache = cache;
                }
            }
        }
        return cache.get(id);
    }

    private static List<net.minecraft.world.entity.EntityType<?>> optionalTypes() {
        List<net.minecraft.world.entity.EntityType<?>> cached = optionalTypes;
        if (cached != null) return cached;
        List<net.minecraft.world.entity.EntityType<?>> found = new ArrayList<>();
        for (var type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || type.getCategory() == MobCategory.MISC
                    || isExcludedBossNaturalSpawn(id)
                    || isFishOrSquid(id)
                    || isExcludedNaturalCreature(id)
                    || isAlexMobsNaturalMonster(id, type)
                    || !shouldExpandAlexMobsPopulation(id)
                    || EXCLUDED_OPTIONAL.contains(id.toString())) continue;
            if (isSupportedPopulationNamespace(id)) {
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
    private static final Set<String> MOWZIE_BOSSES = Set.of(
            "frostmaw", "ferrous_wroughtnaut", "wroughtnaut", "umvuthi", "barako", "tongbi");

    private static boolean isExcludedBossNaturalSpawn(ResourceLocation id) {
        String namespace = id.getNamespace().toLowerCase(java.util.Locale.ROOT);
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (path.contains("methuselah")) return true;
        // Prehistoric Fauna's oversized boss is commonly referred to as Henos/Genos.
        if (namespace.equals("prehistoricfauna")
                && (path.equals("henos") || path.equals("genos"))) return true;
        if (namespace.equals("mowziesmobs") && MOWZIE_BOSSES.contains(path)) return true;
        return path.contains("corrupt") || path.equals("genas") || path.contains("genas_");
    }

    private static boolean isExcludedNaturalCreature(ResourceLocation id) {
        String namespace = id.getNamespace();
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (path.endsWith("_skeleton") || path.endsWith("_skull") || path.contains("sentinel")
                || path.contains("hippocampus")) return true;
        if (namespace.equals(ALEXSMOBS)) return ALEXSMOBS_HOSTILE_MONSTERS.contains(path);
        if (!namespace.equals(UNUSUAL) && !namespace.equals(SHINEAL)) return false;
        return path.contains("slime") || path.contains("sludge") || path.equals("encrusted");
    }

    /**
     * Alex's Mobs passive land wildlife is left to its own biome tables. Expanding
     * every registered passive animal at the same 18x dinosaur weight caused
     * elephants, emus and insects to crowd the shared CREATURE cap.
     * Keep selected aquatic wildlife and small arthropods in the add-on roster.
     */
    private static boolean shouldExpandAlexMobsPopulation(ResourceLocation id) {
        if (!id.getNamespace().equals(ALEXSMOBS)) return true;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return ALEXSMOBS_PROTECTED_AQUATIC.contains(path) || ALEXSMOBS_INSECTS.contains(path);
    }

    private static double speciesDensityMultiplier(ResourceLocation id, String path, double configured) {
        if (!id.getNamespace().equals(ALEXSMOBS)) {
            if (isSmallInsectPath(path)) return 0.35D;
            // Keep the Megalodon at its current density; trim other aquatic
            // species slightly so ocean / river life does not crowd the world.
            if (path.contains("megalodon")) return configured;
            // Optional crocodilian packs contain many similar species. Keep the
            // full roster available without letting eleven crocodile variants
            // consume the entire CREATURE cap in every wetland.
            if (isCrocodilianPath(path)) {
                return configured * (path.contains("albino") ? 0.05D : 0.15D);
            }
            if (isOceanApex(path)) return configured * 0.95D;
            // Keep rare marine apex encounters nearly unchanged, but reduce common
            // aquatic entries that were overfilling small lakes and rivers.
            if (isAquaticPath(path)) return configured * 0.45D;
            return configured;
        }
        if (ALEXSMOBS_INSECTS.contains(path)) return 0.35D;
        if (ALEXSMOBS_PROTECTED_AQUATIC.contains(path)) return 0.55D;
        return 1.0D;
    }

    private static boolean isAlexMobsNaturalMonster(ResourceLocation id, EntityType<?> type) {
        if (!id.getNamespace().equals(ALEXSMOBS)) return false;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (ALEXSMOBS_PROTECTED_AQUATIC.contains(path) || ALEXSMOBS_INSECTS.contains(path)) return false;
        return type.getCategory() == MobCategory.MONSTER || ALEXSMOBS_HOSTILE_MONSTERS.contains(path);
    }

    /**
     * Regular fish and cephalopods are intentionally absent from this survival
     * ecosystem. Large aquatic mammals / reptiles and non-fish invertebrates remain.
     */
    private static boolean isFishOrSquid(ResourceLocation id) {
        if (id == null) return false;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        // Keep ordinary small fish and cephalopods out of the spawn pool,
        // but do not suppress marine megafauna, sharks or giant squid.
        if (containsAnyPath(path, "giant_squid", "giant_octopus")) return false;
        return containsAnyPath(path, "fish", "squid", "octopus", "cod",
                "salmon", "puffer", "carp", "killifish", "minnow", "cyprin",
                "piranha", "garfish", "pupfish", "mudskipper",
                "herring", "trout", "anchovy", "bass");
    }

    private static double densityMultiplier() {
        return switch (PrehistoricSurvival.getPopulationDensityProfile()) {
            case "abundant" -> 8.00D;
            case "very_abundant" -> 18.00D;
            default -> 4.00D;
        };
    }

    @SubscribeEvent
    public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;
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
        // Core creature packs are integrated dynamically. Crocodilians and
        // Titanoboa are also discovered by registry path so compatible add-ons
        // can integrate without a hard dependency or a guessed namespace.
        return id.getNamespace().equals(FAUNA)
                || id.getNamespace().equals(UNUSUAL)
                || id.getNamespace().equals(SHINEAL)
                || id.getNamespace().equals(UNEARTHED)
                || id.getNamespace().equals(ALEXSMOBS)
                || isCrocodilianPath(id.getPath().toLowerCase(java.util.Locale.ROOT))
                || isKnownOptionalWildlifePath(id.getPath().toLowerCase(java.util.Locale.ROOT));
    }

    private static boolean isAquaticCategory(MobCategory category) {
        return category == MobCategory.WATER_CREATURE
                || category == MobCategory.WATER_AMBIENT
                || category == MobCategory.UNDERGROUND_WATER_CREATURE
                || category == MobCategory.AXOLOTLS;
    }

    /**
     * Some creature packs register fish as CREATURE. These registry-path checks
     * make fish stay in water even when the source mod uses an unusual category.
     */
    private static boolean isAquaticPath(String name) {
        return name.contains("fish") || name.contains("carp") || name.contains("killifish")
                || name.contains("minnow") || name.contains("cyprin") || name.contains("piranha")
                || name.contains("garfish") || name.contains("coelacanth")
                || name.contains("hyneria") || name.contains("ophiodon")
                || name.contains("palaeophis") || name.contains("dunk")
                || name.contains("megalodon") || name.contains("livyatan")
                || name.contains("shark") || name.contains("whale") || name.contains("orca")
                || name.contains("cachalot") || name.contains("seal")
                || name.contains("giant_squid") || name.contains("giant_octopus")
                || name.contains("leedsichthys") || name.contains("protosphyraena")
                || name.contains("jaekelopterus") || name.contains("opabinia")
                || name.contains("stethacanthus") || name.contains("tartuosteus")
                || name.contains("hippocampus") || name.contains("jawless_fish")
                || name.contains("panacanthocaris") || name.contains("ammon")
                || name.contains("scau") || name.contains("eryon")
                || name.contains("purussaurus") || isCrocodilianPath(name)
                || name.contains("anomalocaris");
    }

    private static boolean isFreshwaterAquaticPath(String name) {
        return name.contains("killifish") || name.contains("carp") || name.contains("minnow")
                || name.contains("cyprin") || name.contains("piranha") || name.contains("garfish")
                || name.contains("catfish") || name.contains("hyneria")
                || name.contains("ophiodon") || name.contains("palaeophis")
                || name.contains("scau") || name.contains("eryon")
                || name.contains("diplocaulus") || name.contains("jawless_fish")
                || name.contains("panacanthocaris") || name.contains("purussaurus")
                || isCrocodilianPath(name);
    }

    private static boolean isSmallAquaticPath(String name) {
        return name.contains("killifish") || name.contains("carp") || name.contains("minnow")
                || name.contains("cyprin") || name.contains("piranha");
    }

    private static boolean isHadrosauridPath(String name) {
        return name.contains("edmontosaurus") || name.contains("camptosaurus")
                || name.contains("plesiohadros") || name.contains("telmasaurus")
                || name.contains("hadrosaur") || name.contains("maiasaura")
                || name.contains("parasaurolophus") || name.contains("lambeosaurus")
                || name.contains("gryposaurus") || name.contains("saurolophus");
    }

    private static boolean containsAnyPath(String name, String... fragments) {
        for (String fragment : fragments) {
            if (name.contains(fragment)) return true;
        }
        return false;
    }

    private static boolean isCrocodilianPath(String name) {
        return containsAnyPath(name, "alligator", "caiman", "crocodile", "gharial", "gator");
    }

    private static boolean isKnownOptionalWildlifePath(String name) {
        return containsAnyPath(name, "titanoboa", "baryonyx", "suchomimus", "irritator",
                "guanlong", "monolophosaurus", "acrocanthosaurus", "concavenator",
                "gorgosaurus", "tyrannotitan", "nigersaurus", "edmontonia",
                "ajnabia", "dimetrodon", "oviraptor", "tapejara", "protoceratops",
                "shunosaurus", "spinosaurus");
    }

    private static boolean isMangroveBiome(String biomePath) {
        return biomePath.contains("mangrove");
    }

    private static int[] spawnGroup(ResourceLocation id, MobCategory category, String biomePath) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (isMangroveBiome(biomePath) && name.contains("caiman")) return new int[]{3, 5};
        if (name.contains("albino")) return new int[]{1, 1};
        if (isCrocodilianPath(name)) return new int[]{2, 3};
        return groupSize(id, category);
    }

    private static boolean isPackPredatorPath(String name) {
        return containsAnyPath(name, "dakotaraptor", "velociraptor", "veloci",
                "utahraptor", "austroraptor", "sinraptor", "coelophysis",
                "megapnosaurus", "phorusrhacidae", "phorusrhacos",
                "dilong", "byronosaurus", "changyuraptor", "zhenyuanlong",
                "sinosauropteryx", "repenomamus");
    }

    private static boolean isPredatorPath(String name) {
        return containsAnyPath(name, "tyrannosaur", "rex", "allosaurus", "carnotaurus",
                "ceratosaurus", "torvosaurus", "spinosaurus", "megalania", "smilodon",
                "serpopard", "ammit", "harpy", "therizino", "palaeosaniwa",
                "saurosuchus", "postosuchus", "poposaurus", "herrerasaurus",
                "pteranodon", "hwachavenator", "majunga", "yangchuanosaurus",
                "mapusaurus", "giganotosaurus", "carcharodontosaurus", "megaraptor",
                "ulughbegsaurus", "dilophosaurus", "barinasuchus", "kaprosuchus",
                "purussaurus", "livyatan", "megalodon", "dunkleosteus",
                "baryonyx", "suchomimus", "irritator", "guanlong", "monolophosaurus",
                "acrocanthosaurus", "concavenator", "gorgosaurus", "tyrannotitan",
                "titanoboa", "dimetrodon");
    }

    private static boolean isLargeHerbivorePath(String name) {
        return containsAnyPath(name, "brachiosaurus", "brontosaurus", "camarasaurus",
                "mamenchisaurus", "shunosaurus", "omeisaurus", "mammoth",
                "paracer", "megatherium", "amargasaurus", "stegosaurus",
                "ankylosaurus", "triceratops", "antarctopelta", "dongbeititan",
                "abrosaurus", "diplodocus", "suuwassea", "tuojiangosaurus",
                "gigantspinosaurus", "huayangosaurus", "bashanosaurus",
                "nigersaurus", "edmontonia");
    }

    private static boolean isHerbivorePath(String name) {
        return containsAnyPath(name, "edmontosaurus", "camptosaurus", "hadrosaur",
                "dryosaurus", "ornithomimus", "psittacosaurus", "protoceratops",
                "pinacosaurus", "udanoceratops", "plesiohadros", "scelidosaurus",
                "pachycephalosaurus", "gargoyleosaurus", "scutellosaurus",
                "beipiaosaurus", "incisivosaurus", "anzu", "dodo", "placerias",
                "ischigualastia", "exaeretodon", "thescelosaurus",
                "nigersaurus", "edmontonia", "ajnabia");
    }

    private static boolean isSmallHerbivorePath(String name) {
        return containsAnyPath(name, "dryosaurus", "psittacosaurus", "incisivosaurus",
                "ornithomimus", "protoceratops", "pachycephalosaurus", "scutellosaurus",
                "scelidosaurus", "thescelosaurus", "beipiaosaurus", "anzu", "dodo",
                "gargoyleosaurus", "pinacosaurus", "udanoceratops");
    }

    private static boolean isSmallPredatorPath(String name) {
        return containsAnyPath(name, "coelophysis", "megapnosaurus", "kayentavenator",
                "tanycolagreus", "hesperornithoides", "macelognathus", "dilong",
                "byronosaurus", "sinosauropteryx", "microraptor", "compsognathus",
                "ornitholestes", "repenomamus");
    }

    private static boolean isLargePredatorPath(String name) {
        return containsAnyPath(name, "allosaurus", "carnotaurus", "ceratosaurus",
                "torvosaurus", "spinosaurus", "megalania", "giganotosaurus",
                "carcharodontosaurus", "mapusaurus", "ulughbegsaurus",
                "yangchuanosaurus", "majunga", "hwachavenator", "therizino", "smilodon",
                "saurosuchus", "postosuchus", "herrerasaurus", "baryonyx", "suchomimus",
                "irritator", "monolophosaurus", "acrocanthosaurus", "concavenator",
                "gorgosaurus", "tyrannotitan", "titanoboa");
    }

    private static boolean isJournalPredator(ResourceLocation id, MobCategory category) {
        if (category == MobCategory.MONSTER) return true;
        JournalData.Species species = cachedJournalSpecies(id.toString());
        if (species == null) return false;
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        return group.contains("хищ") || group.contains("опас")
                || group.contains("агрессив") || group.contains("predator");
    }

    private static boolean isBroadOverworldLandBiome(Holder<Biome> biome, String path) {
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)
                || path.contains("ocean") || path.contains("deep_sea")) return false;
        if (containsAnyPath(path, "cave", "underground", "nether", "the_end",
                "end_highlands", "end_midlands", "small_end_islands",
                "ocean", "deep_sea", "sea", "reef", "coral", "underwater")) return false;
        return biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE)
                || biome.is(BiomeTags.IS_SAVANNA) || biome.is(BiomeTags.IS_BADLANDS)
                || biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(BiomeTags.IS_HILL)
                || biome.is(BiomeTags.IS_TAIGA) || biome.is(BiomeTags.IS_BEACH)
                || biome.is(BiomeTags.IS_RIVER)
                || path.contains("plains") || path.contains("meadow")
                || path.contains("forest") || path.contains("wood")
                || path.contains("jungle") || path.contains("savanna")
                || path.contains("desert") || path.contains("badlands")
                || path.contains("mesa") || path.contains("arid")
                || path.contains("taiga") || path.contains("grove")
                || path.contains("snow") || path.contains("frozen")
                || path.contains("ice") || path.contains("tundra") || path.contains("glacier")
                || path.contains("mountain") || path.contains("peak")
                || path.contains("highland") || path.contains("swamp")
                || path.contains("mangrove") || path.contains("marsh")
                || path.contains("wetland") || path.contains("river")
                || path.contains("beach") || path.contains("shore")
                || path.contains("steppe") || path.contains("grassland")
                || path.contains("prairie") || path.contains("woodland")
                || biome.value().getBaseTemperature() > 0.2F;
    }

    /**
     * Low-weight secondary range for terrestrial roamers. The primary habitat
     * remains stronger; this pool prevents a biome from missing an entire size
     * or feeding tier when a source mod gives its species a very narrow table.
     */
    private static int secondaryLandSpawnWeight(ResourceLocation id, MobCategory category,
                                                Holder<Biome> biome, String biomePath) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (!isSupportedPopulationNamespace(id) || !shouldExpandAlexMobsPopulation(id)
                || category != MobCategory.CREATURE && category != MobCategory.MONSTER
                || isAquaticCategory(category) || isAquaticPath(name) || isFishOrSquid(id)
                || isSmallInsectPath(name) || isFlyingWildlifePath(name)
                || !isBroadOverworldLandBiome(biome, biomePath)) return 0;

        // Keep true habitat specialists in their preferred regions. T. rex is
        // the exception: it may rarely roam any warm terrestrial biome so that
        // plains and ordinary forests always have a possible apex encounter.
        if (isRareApex(id)) {
            if (name.contains("tyrannosaurus") || name.equals("rex")) {
                return isColdLandBiome(biome, biomePath) ? 0 : 5;
            }
            return 0;
        }
        if (containsAnyPath(name, "yutyrannus", "mammoth", "iceberg",
                "smilodon", "ammit", "serpopard", "dodo", "harpy", "dimorphodon",
                "pteranodon", "anuro", "spinosaurus", "purussaurus", "alligator",
                "caiman", "brachychampsa", "calsoyasuchus", "barinasuchus",
                "kaprosuchus", "beelz", "hyneria", "ophiodon", "palaeophis")) return 0;

        boolean predator = isJournalPredator(id, category)
                || isPredatorPath(name) || isPackPredatorPath(name);
        boolean small = isSmallHerbivorePath(name) || isSmallPredatorPath(name)
                || isSmallWildlifePath(name);
        boolean large = isLargeHerbivorePath(name) || isHadrosauridPath(name)
                || isLargePredatorPath(name);
        if (predator) {
            if (small) return 12;
            if (large) return 8;
            return 10;
        }
        if (small) return 12;
        if (large) return 8;
        return 10;
    }

    private static String landPopulationTier(ResourceLocation id, MobCategory category) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (isAquaticCategory(category) || isAquaticPath(name) || isFlyingWildlifePath(name)) return "";
        boolean predator = isJournalPredator(id, category)
                || isPredatorPath(name) || isPackPredatorPath(name);
        boolean small = isSmallHerbivorePath(name) || isSmallPredatorPath(name)
                || isSmallWildlifePath(name);
        boolean large = isLargeHerbivorePath(name) || isHadrosauridPath(name)
                || isLargePredatorPath(name);
        String size = small ? "мелкие" : large ? "крупные" : "средние";
        return size + (predator ? " хищники" : " травоядные");
    }

    private static boolean isOceanApex(String name) {
        return name.contains("megalodon") || name.contains("livyatan")
                || name.contains("dunk") || name.contains("dunkleosteus")
                || name.contains("protosphyraena") || name.contains("jaekelopterus");
    }

    private static boolean isRiverPredator(ResourceLocation id) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return RIVER_PREDATORS.contains(id.toString())
                || name.contains("purussaurus") || name.contains("brachychampsa")
                || name.contains("calsoyasuchus") || name.contains("barinasuchus")
                || name.contains("kaprosuchus") || name.contains("spinosaurus")
                || isCrocodilianPath(name);
    }

    /**
     * Builds exactly the extra entries this add-on contributes for one biome
     * category. It does not mutate the supplied base list or spawn entities.
     */
    private static List<MobSpawnSettings.SpawnerData> additionalSpawnEntries(
            MobCategory category, Holder<Biome> biome, String biomePath,
            List<MobSpawnSettings.SpawnerData> original) {
        ResourceLocation biomeId = biome.unwrapKey().map(key -> key.location()).orElse(null);
        if (biomeId == null) {
            return buildAdditionalSpawnEntries(category, biome, biomePath, original);
        }
        SpawnPoolKey key = new SpawnPoolKey(biomeId, category,
                PrehistoricSurvival.getPopulationDensityProfile());
        return SPAWN_POOL_CACHE.computeIfAbsent(key, ignored -> List.copyOf(
                buildAdditionalSpawnEntries(category, biome, biomePath, original)));
    }

    private static List<MobSpawnSettings.SpawnerData> buildAdditionalSpawnEntries(
            MobCategory category, Holder<Biome> biome, String biomePath,
            List<MobSpawnSettings.SpawnerData> original) {
        List<MobSpawnSettings.SpawnerData> additions = new ArrayList<>();
        Set<String> present = new HashSet<>();
        double multiplier = densityMultiplier();
        boolean river = biome.is(BiomeTags.IS_RIVER) || biomePath.contains("river");
        boolean desert = isAridBiome(biome, biomePath);
        boolean savanna = isSavannaBiome(biome, biomePath);
        boolean plains = isPlainsBiome(biomePath);
        boolean jungle = biome.is(BiomeTags.IS_JUNGLE) || biomePath.contains("jungle");

        for (MobSpawnSettings.SpawnerData entry : original) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
            if (id == null || isExcludedBossNaturalSpawn(id) || isFishOrSquid(id)
                    || isExcludedNaturalCreature(id) || isAlexMobsNaturalMonster(id, entry.type)) continue;
            present.add(id.toString());

            if (!isSupportedPopulationNamespace(id) || multiplier <= 1.0D
                    || !shouldExpandAlexMobsPopulation(id)) continue;
            String speciesPath = id.getPath().toLowerCase(java.util.Locale.ROOT);
            boolean tyrannosaurHabitat = (speciesPath.contains("tyrannosaurus")
                    || speciesPath.equals("rex"))
                    && habitatMatches(id, entry.type.getCategory(), biome, biomePath);
            boolean desertAmmit = speciesPath.contains("ammit") && desert;
            boolean coldLand = isColdLandBiome(biome, biomePath);
            boolean coldYutyrannus = speciesPath.contains("yutyrannus") && coldLand;
            boolean titanoboaHabitat = speciesPath.contains("titanoboa") && jungle;
            if (isRareApex(id) && !tyrannosaurHabitat && !desertAmmit
                    && !coldYutyrannus && !titanoboaHabitat) continue;
            if (!habitatMatches(id, entry.type.getCategory(), biome, biomePath)) {
                int roamingBase = secondaryLandSpawnWeight(id, entry.type.getCategory(), biome, biomePath);
                if (roamingBase > 0) {
                    int roamingWeight = Math.max(1,
                            Math.min(180, (int) Math.round(roamingBase * multiplier)));
                    int[] roamingGroup = spawnGroup(id, entry.type.getCategory(), biomePath);
                    additions.add(new MobSpawnSettings.SpawnerData(
                            entry.type, roamingWeight, roamingGroup[0], roamingGroup[1]));
                }
                continue;
            }

            double speciesMultiplier = speciesDensityMultiplier(id, speciesPath, multiplier);
            // Source-mod spawn tables can contain huge herbivores at high weights.
            // Keep them present but rarer, while boosting pack and medium predators.
            if (isRareApex(id)) {
                speciesMultiplier = Math.min(speciesMultiplier, 1.35D);
            } else if (isLargeHerbivorePath(speciesPath)) {
                speciesMultiplier *= 1.05D;
            } else if (isRiverPredator(id)) {
                JournalData.Species riverSpecies = JournalData.species(id.toString());
                int threat = riverSpecies == null ? 5 : riverSpecies.threat();
                speciesMultiplier *= threat >= 9 ? 0.40D : threat >= 8 ? 0.60D : 0.90D;
            } else if (isPackPredatorPath(speciesPath)) {
                speciesMultiplier *= 1.75D;
            } else if (isPredatorPath(speciesPath) || isJournalPredator(id, entry.type.getCategory())) {
                speciesMultiplier *= 1.70D;
            }
            if (isCrocodilianPath(speciesPath) && (jungle || biomePath.contains("swamp")
                    || isMangroveBiome(biomePath))) {
                speciesMultiplier *= isMangroveBiome(biomePath) && speciesPath.contains("caiman")
                        ? 1.85D : isMangroveBiome(biomePath) ? 1.35D : 1.20D;
            }
            if (river && isRiverPredator(id)) speciesMultiplier *= 1.75D;
            int entryWeight = entry.getWeight().asInt();
            int extraWeight = (int) Math.round(entryWeight * Math.max(0.0D, speciesMultiplier - 1.0D));
            if (isForestBiome(biome, biomePath)) {
                int preferredForestWeight = forestSpeciesWeight(speciesPath);
                if (preferredForestWeight > 0) {
                    int targetWeight = Math.min(240, (int) Math.round(preferredForestWeight * multiplier));
                    extraWeight = Math.max(extraWeight,
                            Math.max(0, targetWeight - entryWeight));
                }
            }
            if (coldLand) {
                int coldWeight = coldForestSpeciesWeight(speciesPath);
                if (coldWeight > 0) {
                    int preferredTotalWeight = Math.min(240,
                            (int) Math.round(coldWeight * multiplier));
                    extraWeight = Math.max(extraWeight,
                            Math.max(0, preferredTotalWeight - entryWeight));
                }
            }
            if (isFlyingWildlifePath(speciesPath)) {
                int preferredFlightWeight = Math.min(240,
                        (int) Math.round(flyingSpeciesWeight(speciesPath) * multiplier));
                extraWeight = Math.max(extraWeight,
                        Math.max(0, preferredFlightWeight - entryWeight));
            }
            if (desert) {
                int preferredAridWeight = aridSpeciesWeight(speciesPath);
                if (preferredAridWeight > 0) {
                    int targetWeight = Math.min(240,
                            (int) Math.round(preferredAridWeight * multiplier));
                    extraWeight = Math.max(extraWeight, Math.max(0, targetWeight - entryWeight));
                }
            }
            if (savanna) {
                int preferredSavannaWeight = savannaSpeciesWeight(speciesPath);
                if (preferredSavannaWeight > 0) {
                    int targetWeight = Math.min(240,
                            (int) Math.round(preferredSavannaWeight * multiplier));
                    extraWeight = Math.max(extraWeight, Math.max(0, targetWeight - entryWeight));
                }
            }
            if (plains) {
                int preferredPlainsWeight = plainsSpeciesWeight(speciesPath);
                if (preferredPlainsWeight > 0) {
                    int targetWeight = Math.min(240,
                            (int) Math.round(preferredPlainsWeight * multiplier));
                    extraWeight = Math.max(extraWeight, Math.max(0, targetWeight - entryWeight));
                }
            }
            if (jungle) {
                int preferredJungleWeight = jungleSpeciesWeight(speciesPath);
                if (preferredJungleWeight > 0) {
                    int targetWeight = Math.min(240,
                            (int) Math.round(preferredJungleWeight * multiplier));
                    extraWeight = Math.max(extraWeight, Math.max(0, targetWeight - entryWeight));
                }
            }
            // Keep each species entry under the same 240 cap used by optional additions.
            extraWeight = Math.min(extraWeight, Math.max(0, 240 - entryWeight));
            if (extraWeight > 0) {
                int[] group = spawnGroup(id, entry.type.getCategory(), biomePath);
                additions.add(new MobSpawnSettings.SpawnerData(
                        entry.type, extraWeight, group[0], group[1]));
            }
        }

        for (var type : optionalTypes()) {
            if (type.getCategory() != category) continue;
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || isFishOrSquid(id) || isExcludedNaturalCreature(id)
                    || isAlexMobsNaturalMonster(id, type)
                    || !shouldExpandAlexMobsPopulation(id)
                    || present.contains(id.toString())) continue;

            boolean preferredHabitat = habitatMatches(id, type.getCategory(), biome, biomePath);
            int roamingBase = preferredHabitat ? 0
                    : secondaryLandSpawnWeight(id, type.getCategory(), biome, biomePath);
            if (!preferredHabitat && roamingBase <= 0) continue;

            int baseWeight = preferredHabitat ? baseWeight(id, type.getCategory(), biomePath, biome)
                    : roamingBase;
            String speciesPath = id.getPath().toLowerCase(java.util.Locale.ROOT);
            if (jungle) {
                int preferredJungleWeight = jungleSpeciesWeight(speciesPath);
                if (preferredJungleWeight > 0) baseWeight = preferredJungleWeight;
            }
            double speciesMultiplier = speciesDensityMultiplier(id, speciesPath, multiplier);
            if (isRiverPredator(id)) {
                JournalData.Species riverSpecies = JournalData.species(id.toString());
                int threat = riverSpecies == null ? 5 : riverSpecies.threat();
                speciesMultiplier *= threat >= 9 ? 0.40D : threat >= 8 ? 0.60D : 0.90D;
            }
            if (isCrocodilianPath(speciesPath) && (jungle || biomePath.contains("swamp")
                    || isMangroveBiome(biomePath))) {
                speciesMultiplier *= isMangroveBiome(biomePath) && speciesPath.contains("caiman")
                        ? 1.85D : isMangroveBiome(biomePath) ? 1.35D : 1.20D;
            }
            if (isRareApex(id)) speciesMultiplier = Math.min(speciesMultiplier, 1.35D);
            if (river && isRiverPredator(id)) speciesMultiplier *= 1.75D;
            int maximumWeight = preferredHabitat ? 240 : 180;
            int weight = Math.max(1,
                    Math.min(maximumWeight, (int) Math.round(baseWeight * speciesMultiplier)));
            int[] group = spawnGroup(id, type.getCategory(), biomePath);
            additions.add(new MobSpawnSettings.SpawnerData(type, weight, group[0], group[1]));
        }
        return additions;
    }

    private static boolean isAridBiome(Holder<Biome> biome, String path) {
        return biome.is(BiomeTags.IS_BADLANDS) || path.contains("desert")
                || path.contains("badlands") || path.contains("mesa")
                || path.contains("wasteland") || path.contains("deadlands")
                || path.contains("arid");
    }

    private static boolean isSavannaBiome(Holder<Biome> biome, String path) {
        return biome.is(BiomeTags.IS_SAVANNA) || path.contains("savanna");
    }

    private static boolean isPlainsBiome(String path) {
        return containsAnyPath(path, "plains", "meadow", "prairie", "grassland",
                "steppe", "lowland", "veld");
    }

    /** Balanced predator tiers for open grasslands. T. rex remains a rare solo apex. */
    private static int plainsSpeciesWeight(String name) {
        if (name.contains("tyrannosaurus") || name.equals("rex")) return 6;
        if (containsAnyPath(name, "coelophysis", "megapnosaurus", "kayentavenator",
                "tanycolagreus", "dilophosaurus", "velociraptor", "veloci",
                "utahraptor", "dakotaraptor", "austroraptor", "phorusrhac",
                "guanlong", "byronosaurus")) return 11;
        if (containsAnyPath(name, "allosaurus", "ceratosaurus", "sinraptor",
                "carnotaurus", "hwachavenator", "majunga", "ulughbegsaurus",
                "herrerasaurus", "yangchuanosaurus", "baryonyx", "suchomimus",
                "irritator", "gorgosaurus", "tyrannotitan")) return 8;
        return 0;
    }

    /** Jungle habitats need their own terrestrial predator ladder. */
    private static int jungleSpeciesWeight(String name) {
        if (name.contains("titanoboa")) return 3;
        if (name.contains("tyrannosaurus") || name.equals("rex")) return 4;
        if (containsAnyPath(name, "coelophysis", "megapnosaurus", "kayentavenator",
                "tanycolagreus", "dilophosaurus", "velociraptor", "veloci",
                "utahraptor", "austroraptor", "byronosaurus", "guanlong")) return 15;
        if (containsAnyPath(name, "allosaurus", "ceratosaurus", "sinraptor",
                "herrerasaurus", "baryonyx", "suchomimus", "irritator",
                "monolophosaurus", "acrocanthosaurus", "concavenator",
                "gorgosaurus", "tyrannotitan", "mapusaurus", "megaraptor")) return 10;
        if (containsAnyPath(name, "psittacosaurus", "beipiaosaurus", "incisivosaurus",
                "ankylosaurus", "triceratops", "stegosaurus", "camptosaurus")) return 20;
        return 0;
    }

    private static int aridSpeciesWeight(String name) {
        if (name.contains("megalania")) return 24;
        if (containsAnyPath(name, "protoceratops", "pinacosaurus", "udanoceratops",
                "psittacosaurus")) return 24;
        // Desert predators were appearing too frequently in the 18x Very Abundant profile.
        // Lower selection weights only; preserve the species' configured pack sizes.
        if (name.contains("carnotaurus")) return 7;
        if (name.contains("spinosaurus")) return 14;
        if (containsAnyPath(name, "utahraptor")) return 5;
        if (containsAnyPath(name, "velociraptor", "veloci", "dakotaraptor")) return 16;
        if (name.contains("serpopard")) return 4;
        if (name.contains("phorusrhac")) return 8;
        if (name.contains("triceratops")) return 12;
        return 0;
    }

    private static int savannaSpeciesWeight(String name) {
        if (name.contains("carnotaurus")) return 20;
        if (name.contains("amargasaurus")) return 22;
        if (name.contains("spinosaurus")) return 12;
        if (containsAnyPath(name, "triceratops", "parasaurolophus", "edmontosaurus",
                "camptosaurus", "gryposaurus", "lambeosaurus", "saurolophus")) return 22;
        if (containsAnyPath(name, "ankylosaurus", "stegosaurus", "iguanodon")) return 18;
        if (containsAnyPath(name, "velociraptor", "veloci", "utahraptor", "dakotaraptor")) return 16;
        return 0;
    }

    private static boolean isConiferousBiome(String path, Holder<Biome> biome) {
        return biome.is(BiomeTags.IS_TAIGA) || path.contains("taiga")
                || path.contains("conifer") || path.contains("spruce") || path.contains("pine");
    }

    /**
     * Cold terrestrial biomes are deliberately treated as a land ecosystem,
     * not as a generic freshwater fish habitat. This includes snowy forests,
     * taiga, grove and frozen land biomes, but never ocean biomes.
     */
    private static boolean isColdLandBiome(Holder<Biome> biome, String path) {
        boolean ocean = biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)
                || path.contains("ocean") || path.contains("deep_sea");
        boolean cold = path.contains("snow") || path.contains("frozen")
                || path.contains("ice") || path.contains("grove")
                || isConiferousBiome(path, biome)
                || biome.value().getBaseTemperature() <= 0.2F;
        return cold && !ocean;
    }

    /**
     * Registry-path weights for the cold-forest roster supplied by the user.
     * They are deliberately much stronger than the old low source weights.
     */
    private static int coldForestSpeciesWeight(String name) {
        if (name.contains("yutyrannus")) return 18;
        if (name.contains("mammoth")) return 12;
        if (name.contains("antarctopelta")) return 16;
        if (name.contains("hwachavenator")) return 14;
        if (containsAnyPath(name, "beipiaosaurus", "changyuraptor", "dilong",
                "dongbeititan", "liaoningosaurus", "psittacosaurus",
                "zhenyuanlong", "repenomamus", "sinosauropteryx")) return 22;
        if (name.contains("smilodon")) return 15;
        return 0;
    }

    private static int forestSpeciesWeight(String name) {
        if (name.contains("tyrannosaurus") || name.equals("rex")) return 6;
        if (name.contains("triceratops")) return 20;
        if (containsAnyPath(name, "ankylosaurus", "stegosaurus", "iguanodon")) return 18;
        if (containsAnyPath(name, "parasaurolophus", "edmontosaurus", "gryposaurus",
                "lambeosaurus", "saurolophus")) return 22;
        if (name.contains("brachiosaurus")) return 10;
        // Forests get a visible mix of small pack hunters, medium theropods,
        // and a rare apex instead of being dominated by herbivore herds.
        if (containsAnyPath(name, "allosaurus", "ceratosaurus", "torvosaurus", "sinraptor",
                "carnotaurus", "dilophosaurus", "hwachavenator", "majunga",
                "ulughbegsaurus")) return 12;
        if (containsAnyPath(name, "dakotaraptor", "utahraptor", "velociraptor", "veloci",
                "austroraptor", "coelophysis", "megapnosaurus", "kayentavenator",
                "tanycolagreus")) return 18;
        if (containsAnyPath(name, "dryosaurus", "camptosaurus", "thescelosaurus",
                "stegosaurus", "pachycephalosaurus", "ornithomimus",
                "gargoyleosaurus", "beipiaosaurus", "psittacosaurus")) return 24;
        if (containsAnyPath(name, "anuro", "anurognathus", "dodo",
                "sinosauropteryx", "incisivosaurus", "tanycolagreus")) return 20;
        return 0;
    }

    private static boolean isForestBiome(Holder<Biome> biome, String path) {
        return biome.is(BiomeTags.IS_FOREST) || isConiferousBiome(path, biome)
                || path.contains("forest") || path.contains("woodland")
                || path.contains("wooded") || path.contains("birch");
    }

    private static boolean isSmallInsectPath(String name) {
        boolean ant = name.equals("ant") || name.equals("ants") || name.startsWith("ant_")
                || name.endsWith("_ant") || name.endsWith("_ants")
                || name.contains("_ant_") || name.contains("_ants_");
        boolean bee = name.equals("bee") || name.startsWith("bee_")
                || name.endsWith("_bee") || name.contains("_bee_") || name.endsWith("bumblebee");
        boolean fly = name.equals("fly") || name.contains("_fly") || name.endsWith("flies");
        return ant || bee || fly || containsAnyPath(name, "cockroach", "centipede",
                "leafcutter_ant", "tarantula_hawk", "mosquito", "beetle",
                "wasp", "hornet", "grasshopper", "locust", "moth", "dragonfly",
                "firefly", "mantis");
    }

    private static boolean isSmallWildlifePath(String name) {
        return containsAnyPath(name, "coelophysis", "megapnosaurus", "kayentavenator",
                "tanycolagreus", "ornithomimus", "anzu", "dryosaurus",
                "psittacosaurus", "incisivosaurus", "beipiaosaurus",
                "sinosauropteryx", "dodo", "hesperornithoides", "macelognathus",
                "dilong", "byronosaurus", "microraptor", "compsognathus",
                "ornitholestes", "repenomamus", "scutellosaurus", "scelidosaurus",
                "thescelosaurus", "pachycephalosaurus", "protoceratops");
    }

    private static boolean isFlyingWildlifePath(String name) {
        // Keep flightless terror birds out of this group. Match known pterosaur
        // families by registry path so newly installed expansion species are
        // included without hard dependencies or fabricated EntityType IDs.
        return containsAnyPath(name, "anuro", "dimorphodon", "pteranodon", "harpy",
                "pterodaustro", "pterosaur", "pterodactyl", "quetzalcoatlus",
                "rhamphorhynch", "tapejara", "ornithocheir", "anhanguera",
                "azhdarch", "nyctosaurus", "eudimorphodon", "dsungaripterus",
                "germanodactylus");
    }

    private static int flyingSpeciesWeight(String name) {
        if (containsAnyPath(name, "harpy", "quetzalcoatlus", "azhdarch")) return 6;
        if (name.contains("pteranodon")) return 10;
        if (containsAnyPath(name, "dimorphodon", "pterodaustro")) return 12;
        return 14;
    }

    private static boolean journalHabitatMatches(ResourceLocation id, String path,
                                                  boolean forest, boolean jungle,
                                                  boolean savanna, boolean desert,
                                                  boolean plains, boolean cold,
                                                  boolean swamp, boolean river,
                                                  boolean beach, boolean ocean,
                                                  boolean mountain) {
        JournalData.Species species = cachedJournalSpecies(id.toString());
        if (species == null) return true;
        String habitat = species.habitat().toLowerCase(java.util.Locale.ROOT);
        boolean described = false;
        boolean matches = false;
        if (containsAnyPath(habitat, "лес", "редколес", "можжевел", "woodland", "forest")) {
            described = true;
            matches |= forest || jungle;
        }
        if (containsAnyPath(habitat, "джунг")) {
            described = true;
            matches |= jungle || forest;
        }
        if (containsAnyPath(habitat, "равнин", "луг", "степ", "саванн",
                "поля", "долин", "открыт", "прер")) {
            described = true;
            matches |= plains || savanna;
        }
        if (containsAnyPath(habitat, "пустын", "каньон", "сух", "засуш")) {
            described = true;
            matches |= desert || savanna || (mountain && path.contains("badlands"));
        }
        if (containsAnyPath(habitat, "холод", "снеж", "снег", "таёж")) {
            described = true;
            matches |= cold;
        }
        if (containsAnyPath(habitat, "болот", "топ", "мангр", "заболоч")) {
            described = true;
            matches |= swamp || river;
        }
        if (containsAnyPath(habitat, "рек", "озёр", "озер", "ручь")) {
            described = true;
            matches |= river || swamp;
        }
        if (containsAnyPath(habitat, "пляж", "побереж", "прибреж", "берег")) {
            described = true;
            matches |= beach || ocean || river || swamp;
        }
        if (containsAnyPath(habitat, "гор", "пик", "скал")) {
            described = true;
            matches |= mountain || (forest && !plains);
        }
        return !described || matches;
    }

    private static boolean habitatMatches(ResourceLocation id, MobCategory category,
                                          Holder<Biome> biome, String path) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        boolean swamp = path.contains("swamp") || path.contains("mangrove")
                || path.contains("marsh") || path.contains("wetland") || path.contains("pebas");
        boolean desert = isAridBiome(biome, path);
        boolean coniferousForest = isConiferousBiome(path, biome);
        boolean cold = path.contains("snow") || path.contains("ice") || path.contains("frozen")
                || path.contains("grove") || coniferousForest;
        boolean forest = biome.is(BiomeTags.IS_FOREST) || coniferousForest || path.contains("forest")
                || path.contains("woodland") || path.contains("wooded") || path.contains("birch");
        boolean jungle = biome.is(BiomeTags.IS_JUNGLE) || path.contains("jungle");
        boolean savanna = isSavannaBiome(biome, path);
        boolean beach = biome.is(BiomeTags.IS_BEACH) || path.contains("beach") || path.contains("shore");
        boolean river = biome.is(BiomeTags.IS_RIVER) || path.contains("river");
        boolean mountain = biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(BiomeTags.IS_HILL)
                || path.contains("peak") || path.contains("mountain") || path.contains("highland");
        boolean ocean = biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)
                || path.contains("ocean") || path.contains("deep_sea");
        boolean plains = path.contains("plain") || path.contains("meadow") || path.contains("prairie")
                || path.contains("grassland") || path.contains("steppe") || path.contains("lowland");
        boolean landCommon = forest || jungle || savanna || plains || cold || desert || mountain || beach;
        boolean coldOcean = ocean && (path.contains("cold") || path.contains("frozen")
                || path.contains("ice") || biome.value().getBaseTemperature() <= 0.2F);
        boolean lukewarmOcean = ocean && !coldOcean;

        boolean coldLand = isColdLandBiome(biome, path);

        // Fish / marine life can be registered as CREATURE by the source mod.
        // They are not candidates in snowy forests, taiga, frozen rivers or
        // other cold land biomes; retain their normal ocean / warm-water habitats.
        if (isAquaticPath(name)) {
            if (coldLand) return false;
            if (isCrocodilianPath(name)) return jungle || river || swamp;
            if (name.contains("megalodon") || name.contains("livyatan")
                    || name.contains("shark") || name.contains("whale") || name.contains("orca")
                    || name.contains("cachalot") || name.contains("seal")
                    || name.contains("giant_squid") || name.contains("giant_octopus")) return ocean;
            if (name.contains("dunk") || name.contains("dunkleosteus")) return coldOcean;
            if (name.contains("jaekelopterus")) return lukewarmOcean;
            if (name.contains("opabinia")) return ocean;
            if (name.contains("anomalocaris")) return ocean && !coldOcean;
            if (isFreshwaterAquaticPath(name)) return !ocean;
            if (name.contains("leedsichthys") || name.contains("protosphyraena")
                    || name.contains("stethacanthus") || name.contains("tartuosteus")
                    || name.contains("hippocampus") || name.contains("ammon")) return ocean;
            return ocean || river || swamp;
        }

        if (isAquaticCategory(category)) {
            if (coldLand) return false;
            if (isCrocodilianPath(name) || name.contains("purussaurus")) return jungle || swamp || river;
            if (name.contains("megalodon") || name.contains("livyatan")
                    || name.contains("shark") || name.contains("whale") || name.contains("orca")
                    || name.contains("cachalot") || name.contains("seal")
                    || name.contains("giant_squid") || name.contains("giant_octopus")) return ocean;
            if (name.contains("spinosaurus")) return swamp || river || desert;
            if (name.contains("dunk") || name.contains("dunkleosteus")) return coldOcean;
            if (name.contains("jaekelopterus")) return lukewarmOcean;
            if (name.contains("opabinia")) return ocean;
            if (name.contains("anomalocaris")) return ocean && !coldOcean;
            if (name.contains("hyneria") || name.contains("scau") || name.contains("eryon")
                    || name.contains("ophiodon")) return swamp || river;
            if (name.contains("leedsichthys") || name.contains("protosphyraena")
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

        // Hadrosaurids are adaptable large herbivores: allow them throughout
        // terrestrial Overworld habitats instead of limiting them to plains /
        // savanna / forest. Aquatic species have already been filtered above.
        if (isHadrosauridPath(name)) return !ocean;

        if (name.contains("ammit")) return desert;
        if (name.contains("serpopard")) return desert || savanna;
        if (name.contains("dodo")) return coniferousForest || path.contains("juniper");
        // Pterosaurs and other confirmed flying species should not disappear
        // outside one narrow biome. Let them use the full Overworld land roster,
        // including wetlands, river valleys, deserts, cold forests and coasts.
        if (isFlyingWildlifePath(name)) return !ocean && (landCommon || swamp || river);
        // Small terrestrial dinosaurs should also populate more than woodland
        // edges: retain Dodo's specific conifer rule above, but allow the other
        // compact species to use all major land habitat families.
        if (isSmallWildlifePath(name)) return !ocean && (landCommon || swamp || river);
        if (name.contains("anurognathus")) return forest || jungle;
        if (name.contains("pteranodon")) return jungle;
        if (name.contains("therizino")) return forest || jungle;
        if (name.contains("phorusrhacidae") || name.contains("phorusrhacos")) {
            return plains || savanna;
        }
        if (name.contains("utahraptor")) return plains || forest || savanna || desert;
        if (name.contains("velociraptor") || name.contains("dakotaraptor")) {
            return plains || savanna || forest || jungle || desert;
        }
        if (name.contains("carnotaurus")) return desert || savanna || plains || (forest && !cold);
        if (name.contains("amargasaurus")) return savanna;
        if (name.contains("smilodon")) return cold || forest || plains;
        if (isCrocodilianPath(name) || name.contains("purussaurus")) return jungle || swamp || river;
        if (name.contains("titanoboa")) return jungle || swamp;
        if (name.contains("dimetrodon")) return swamp || river;
        if (name.contains("spinosaurus")) return swamp || river || desert;
        if (name.contains("barinasuchus") || name.contains("kaprosuchus")
                || name.contains("beelz") || name.contains("sludge")
                || name.contains("calsoyasuchus") || name.contains("brachychampsa")
                || name.contains("placerias") || name.contains("hynerpeton")) {
            return swamp || river || savanna;
        }
        if (name.contains("diplocaulus")) return swamp || river || beach;
        if (isRiverPredator(id)) return river || swamp;
        if (name.contains("mammoth") || name.contains("yutyrannus")
                || name.contains("antarctopelta") || name.contains("smilodon")
                || name.contains("iceberg")) return cold;
        if (name.contains("gigantopith")) return jungle || forest;
        if (name.contains("psittacosaurus"))
            return jungle || forest || plains || savanna || desert;
        if (name.contains("veloci") && id.getNamespace().equals(UNUSUAL))
            return jungle || forest || plains || savanna || desert;
        if (name.contains("trike") || name.contains("triceratops")) {
            return plains || savanna || forest || desert;
        }
        if (name.contains("edmontosaurus") || name.contains("camptosaurus")) {
            return plains || savanna || forest;
        }
        if (containsAnyPath(name, "ankylosaurus", "stegosaurus", "iguanodon")) {
            return plains || savanna || forest || desert;
        }
        if (name.contains("anuro") || name.contains("dodo") || name.contains("anurognathus")) {
            return forest || jungle;
        }
        if (name.contains("dimorphodon")) return beach;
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
        if (name.contains("tyrannosaurus") || name.equals("rex")) {
            // T. rex can naturally occur in ordinary forests as well as open
            // plains and savanna; it remains a rare, solitary spawn.
            return forest || jungle || plains || savanna || desert || mountain;
        }
        if (name.contains("allosaurus") || name.contains("ceratosaurus")
                || name.contains("torvosaurus") || name.contains("ulughbegsaurus")
                || name.contains("majunga") || name.contains("hwachavenator")
                || name.contains("yangchuanosaurus") || name.contains("sinraptor")) {
            return forest || jungle || plains || savanna || desert || mountain;
        }

        // Use the journal's own habitat notes for curated species before applying
        // the broad fallback for dynamically discovered optional creatures.
        if (journalHabitatMatches(id, path, forest, jungle, savanna, desert,
                plains, cold, swamp, river, beach, ocean, mountain)) {
            return isSupportedPopulationNamespace(id) && !ocean;
        }
        if (cachedJournalSpecies(id.toString()) != null) return false;
        if (isSupportedPopulationNamespace(id)) return !ocean;

        return landCommon || biome.is(BiomeTags.IS_BADLANDS)
                || biome.is(BiomeTags.IS_TAIGA) || (!ocean && !swamp && !river);
    }

    private static boolean isRareApex(ResourceLocation id) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return RARE_APEX.contains(id.toString()) || name.contains("ammit")
                || name.equals("rex") || name.contains("tyrannosaurus")
                || name.contains("titanoboa");
    }

    private static boolean isLargeTerritorialPredator(ResourceLocation id) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        JournalData.Species species = JournalData.species(id.toString());
        if (species != null && species.threat() >= 8) {
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            if (group.contains("хищ") || group.contains("опасн")) return true;
        }
        return RARE_APEX.contains(id.toString()) || isOceanApex(name)
                || name.contains("purussaurus") || name.contains("spinosaurus")
                || name.contains("titanoboa") || isCrocodilianPath(name);
    }

    private static int territoryDomain(ResourceLocation id) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (isOceanApex(name)) return 3;
        // Crocodilians form visible local groups, especially ProjectGator / Caiman
        // groups in mangroves. Do not cancel their nearby same-species members.
        if (isCrocodilianPath(name)) return 0;
        if (isRiverPredator(id) || name.contains("spinosaurus")) return 2;
        return isLargeTerritorialPredator(id) ? 1 : 0;
    }

    private static int baseWeight(ResourceLocation id, MobCategory category,
                                   String biomePath, Holder<Biome> biome) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        boolean coniferous = isConiferousBiome(biomePath, biome);
        boolean desert = isAridBiome(biome, biomePath);
        boolean savanna = isSavannaBiome(biome, biomePath);
        if (desert) {
            int aridWeight = aridSpeciesWeight(name);
            if (aridWeight > 0) return aridWeight;
        }
        if (savanna) {
            int savannaWeight = savannaSpeciesWeight(name);
            if (savannaWeight > 0) return savannaWeight;
        }
        if (isPlainsBiome(biomePath)) {
            int plainsWeight = plainsSpeciesWeight(name);
            if (plainsWeight > 0) return plainsWeight;
        }
        boolean cold = biomePath.contains("snow") || biomePath.contains("ice")
                || biomePath.contains("frozen") || biomePath.contains("grove")
                || biome.value().getBaseTemperature() <= 0.2F || coniferous;

        if (cold) {
            int coldRosterWeight = coldForestSpeciesWeight(name);
            if (coldRosterWeight > 0) return coldRosterWeight;
        }
        if (name.contains("yutyrannus")) return cold ? 18 : 1;
        if (name.contains("ammit") && desert) return 2;
        if (name.contains("serpopard")) return 8;
        if (name.contains("titanoboa")) return 4;
        if (name.contains("tyrannosaurus") || name.equals("rex")) return 8;
        if (isRareApex(id)) return 1;

        if (cold && containsAnyPath(name, "changyuraptor", "dilong", "sinosauropteryx",
                "zhenyuanlong", "repenomamus")) return 22;
        if (name.contains("spinosaurus")) return 10;
        if (isCrocodilianPath(name)) {
            if (name.contains("albino")) return 1;
            return id.getNamespace().equals(ALEXSMOBS) && name.contains("caiman") ? 9 : 4;
        }
        if (isRiverPredator(id)) {
            JournalData.Species riverSpecies = JournalData.species(id.toString());
            int threat = riverSpecies == null ? 5 : riverSpecies.threat();
            return threat >= 9 ? 7 : threat >= 8 ? 10 : threat >= 6 ? 16 : 18;
        }
        if (isOceanApex(name)) {
            if (name.contains("megalodon") || name.contains("livyatan")) return 26;
            if (name.contains("dunk")) return 20;
            return 16;
        }
        // Keep tiny fish from taking the aquatic spawn pool while leaving
        // prehistoric fish, marine hunters and large aquatic species eligible.
        if (isSmallAquaticPath(name)) return 4;
        if (isAquaticCategory(category) || isAquaticPath(name)) {
            return isFreshwaterAquaticPath(name) ? 8 : 12;
        }

        if (isSmallInsectPath(name)) return name.contains("cockroach") ? 3 : 2;
        if (isFlyingWildlifePath(name)) return flyingSpeciesWeight(name);
        if (isForestBiome(biome, biomePath)) {
            int forestWeight = forestSpeciesWeight(name);
            if (forestWeight > 0) return forestWeight;
        }
        if (isSmallWildlifePath(name)) return 18;
        if (name.contains("brachiosaurus")) return savanna ? 22 : 14;
        if (isPackPredatorPath(name)) return 28;
        if (isPredatorPath(name)) return 23;
        if (name.contains("mammoth")) return 12;
        if (isLargeHerbivorePath(name)) return 14;
        if (isHerbivorePath(name)) return 26;

        JournalData.Species species = JournalData.species(id.toString());
        if (species != null) {
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            int threat = species.threat();
            boolean predator = group.contains("хищ") || group.contains("опасн");
            boolean herdAnimal = group.contains("стад") || group.contains("травояд");
            if (predator) return threat >= 9 ? 8 : threat >= 7 ? 23 : threat >= 5 ? 26 : 23;
            if (threat >= 7) return 14;
            if (herdAnimal) return 27;
            return threat >= 4 ? 20 : 24;
        }
        if (category == MobCategory.MONSTER) return 10;
        return 20;
    }

    private static int[] groupSize(ResourceLocation id, MobCategory category) {
        String name = id.getPath().toLowerCase(java.util.Locale.ROOT);
        if (name.contains("yutyrannus")) return new int[]{1, 2};
        if (name.contains("tyrannosaurus") || name.equals("rex")
                || RARE_APEX.contains(id.toString()) || name.contains("ammit")
                || name.contains("titanoboa") || name.contains("spinosaurus") || name.contains("dunkleosteus")
                || name.contains("megalodon") || name.contains("livyatan")
                || name.contains("dunk") || name.contains("protosphyraena")
                || name.contains("jaekelopterus") || name.contains("harpy")) {
            return new int[]{1, 1};
        }
        if (name.contains("pteranodon")) return new int[]{2, 3};
        if (name.contains("dimorphodon")) return new int[]{3, 5};
        if (name.contains("pterodaustro")) return new int[]{3, 6};
        if (name.contains("anuro")) return new int[]{4, 7};
        if (name.contains("phorusrhac")) return new int[]{1, 2};
        if (isFlyingWildlifePath(name)) return new int[]{2, 4};
        if (name.contains("serpopard")) return new int[]{1, 2};
        if (isRiverPredator(id)) {
            JournalData.Species riverSpecies = JournalData.species(id.toString());
            int threat = riverSpecies == null ? 5 : riverSpecies.threat();
            return threat >= 9 ? new int[]{1, 1}
                    : threat >= 8 ? new int[]{1, 2}
                    : threat >= 6 ? new int[]{2, 3} : new int[]{2, 4};
        }
        if (isSmallInsectPath(name)) return new int[]{3, 7};
        if (isPackPredatorPath(name) || PACK_PREDATORS.contains(id.toString())) {
            return new int[]{4, 7};
        }
        if (isPredatorPath(name)) return new int[]{2, 4};
        if (isSmallWildlifePath(name)) return new int[]{3, 6};
        if (name.contains("mammoth")) return new int[]{2, 4};
        if (name.contains("brachiosaurus")) return new int[]{1, 2};
        if (isLargeHerbivorePath(name)) return new int[]{2, 4};
        if (isHerbivorePath(name)) return new int[]{4, 9};
        if (isSmallAquaticPath(name)) return new int[]{2, 3};
        if (isAquaticCategory(category) || isAquaticPath(name)) return new int[]{2, 4};

        JournalData.Species species = JournalData.species(id.toString());
        if (species != null) {
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            int threat = species.threat();
            boolean predator = group.contains("хищ") || group.contains("опасн");
            if (predator) return threat >= 9 ? new int[]{1, 1}
                    : threat >= 6 ? new int[]{2, 4} : new int[]{3, 5};
            if (threat >= 7) return new int[]{2, 5};
            return new int[]{3, 8};
        }
        return new int[]{3, 8};
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType spawnType = event.getSpawnType();
        EntityType<?> type = event.getEntity().getType();
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);

        // Never allow cinematic Mowzie boss encounters to appear through natural,
        // structure or other world-generated spawn paths. Commands, eggs and
        // spawners remain available for players who explicitly want them.
        boolean explicitPlayerSpawn = spawnType == MobSpawnType.SPAWN_EGG
                || spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWNER;
        if (id != null && isExcludedBossNaturalSpawn(id) && !explicitPlayerSpawn) {
            event.setSpawnCancelled(true);
            return;
        }
        if (spawnType != MobSpawnType.NATURAL
                && spawnType != MobSpawnType.CHUNK_GENERATION) return;
        boolean disableAlexMobsMonster = PrehistoricSurvival.isAlexMobsMonstersNaturalSpawnsDisabled()
                && id != null && isAlexMobsNaturalMonster(id, type);
        boolean disableSlime = PrehistoricSurvival.isVanillaSlimeNaturalSpawnsDisabled()
                && type == EntityType.SLIME;
        boolean disableUndead = PrehistoricSurvival.isVanillaUndeadNaturalSpawnsDisabled()
                && (type == EntityType.ZOMBIE || type == EntityType.HUSK
                || type == EntityType.ZOMBIE_VILLAGER || type == EntityType.ZOMBIFIED_PIGLIN
                || type == EntityType.SKELETON || type == EntityType.STRAY
                || type == EntityType.WITHER_SKELETON || type == EntityType.DROWNED
                || type == EntityType.PHANTOM);
        boolean disableBat = PrehistoricSurvival.isVanillaBatNaturalSpawnsDisabled()
                && type == EntityType.BAT;
        String spawnPath = id == null ? "" : id.getPath().toLowerCase(java.util.Locale.ROOT);
        boolean disableHippocampus = id != null && spawnPath.contains("hippocampus");
        boolean disableFishOrSquid = isFishOrSquid(id)
                || type == EntityType.SQUID || type == EntityType.GLOW_SQUID;
        boolean tyrannosaurSpawn = spawnPath.contains("tyrannosaurus") || spawnPath.equals("rex");
        float rareApexSpawnChance = spawnPath.contains("titanoboa") ? 0.40F
                : spawnPath.contains("yutyrannus") ? 0.62F
                : tyrannosaurSpawn ? 0.52F : 0.28F;
        boolean rareApexRejected = id != null && isRareApex(id)
                && event.getEntity().getRandom().nextFloat() >= rareApexSpawnChance;
        boolean reduceCreeper = PrehistoricSurvival.isVanillaCreeperNaturalSpawnsReduced()
                && type == EntityType.CREEPER
                && event.getEntity().getRandom().nextFloat() >= 0.20F;
        boolean disableColdAquatic = false;
        boolean disableColdMowzieNaga = false;
        boolean aquaticCrowded = false;
        if (event.getEntity().level() instanceof ServerLevel spawnLevel) {
            Holder<Biome> spawnBiome = spawnLevel.getBiome(event.getEntity().blockPosition());
            ResourceLocation spawnBiomeId = spawnBiome.unwrapKey()
                    .map(key -> key.location()).orElse(null);
            String spawnBiomePath = spawnBiomeId == null ? ""
                    : spawnBiomeId.getPath().toLowerCase(java.util.Locale.ROOT);
            boolean aquaticEntity = isAquaticCategory(type.getCategory())
                    || (id != null && isAquaticPath(spawnPath));
            disableColdAquatic = aquaticEntity && isColdLandBiome(spawnBiome, spawnBiomePath);
            disableColdMowzieNaga = id != null && id.getNamespace().equals("mowziesmobs")
                    && spawnPath.equals("naga") && isColdLandBiome(spawnBiome, spawnBiomePath);
            if (aquaticEntity && !isOceanApex(spawnPath)) {
                AABB localWaterArea = event.getEntity().getBoundingBox().inflate(32.0D, 16.0D, 32.0D);
                aquaticCrowded = spawnLevel.getEntitiesOfClass(Mob.class, localWaterArea, mob -> {
                    ResourceLocation nearbyId = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
                    return isAquaticCategory(mob.getType().getCategory())
                            || (nearbyId != null && isAquaticPath(nearbyId.getPath()));
                }).size() >= 14;
            }
        }

        if (disableSlime || disableUndead || disableBat || disableAlexMobsMonster
                || disableFishOrSquid || disableHippocampus || rareApexRejected
                || reduceCreeper || disableColdAquatic || disableColdMowzieNaga || aquaticCrowded) {
            // Forge's FinalizeSpawn.setSpawnCancelled prevents the mob from
            // joining the world. Eggs, commands and spawners remain untouched.
            event.setSpawnCancelled(true);
            return;
        }

        // Keep only the largest apex predators territorially separated. Mid-
        // sized and small hunters remain common; this prevents giant threats
        // from stacking together around the same river bend or clearing.
        int domain = id == null ? 0 : territoryDomain(id);
        if (domain != 0 && event.getEntity().level() instanceof ServerLevel level) {
            AABB territory = event.getEntity().getBoundingBox().inflate(72.0D, 24.0D, 72.0D);
            boolean occupied = level.getEntitiesOfClass(Mob.class, territory,
                    other -> {
                        if (other == event.getEntity() || !other.isAlive()) return false;
                        ResourceLocation otherId = ForgeRegistries.ENTITY_TYPES.getKey(other.getType());
                        return id.equals(otherId) && territoryDomain(otherId) == domain;
                    }).size() > 0;
            if (occupied) event.setSpawnCancelled(true);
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
        Map<String, Integer> landTierCounts = new TreeMap<>();
        int predatorCount = 0;
        for (Mob mob : nearby) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null) continue;
            String namespace = id.getNamespace();
            String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
            boolean optionalWetlandPredator = isCrocodilianPath(path)
                    || isKnownOptionalWildlifePath(path);
            if (!namespace.equals(FAUNA) && !namespace.equals(UNUSUAL) && !namespace.equals(SHINEAL)
                    && !namespace.equals("alexsmobs") && !namespace.equals(UNEARTHED)
                    && !optionalWetlandPredator) continue;
            byMod.merge(namespace, 1, Integer::sum);
            species.merge(id.toString(), 1, Integer::sum);
            JournalData.Species entry = JournalData.species(id.toString());
            if (entry != null && entry.threat() >= 5) predatorCount++;
        }

        List<MobSpawnSettings.SpawnerData> basePrehistoricEntries = new ArrayList<>();
        List<MobSpawnSettings.SpawnerData> populationDirectorEntries = new ArrayList<>();
        Set<String> uniqueBiomeSpecies = new HashSet<>();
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
                uniqueBiomeSpecies.add(id.toString());
                baseWeight += entry.getWeight().asInt();
            }
            List<MobSpawnSettings.SpawnerData> additions =
                    additionalSpawnEntries(category, biome, biomePath, base);
            populationDirectorEntries.addAll(additions);
            for (MobSpawnSettings.SpawnerData entry : additions) {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entry.type);
                if (id != null) {
                    uniqueBiomeSpecies.add(id.toString());
                    String tier = landPopulationTier(id, entry.type.getCategory());
                    if (!tier.isEmpty()) landTierCounts.merge(tier, 1, Integer::sum);
                }
                addedWeight += entry.getWeight().asInt();
            }
        }
        populationDirectorEntries.sort(Comparator.comparingInt(
                (MobSpawnSettings.SpawnerData entry) -> entry.getWeight().asInt()).reversed());

        source.sendSuccess(() -> Component.literal("§6[Prehistoric Survival] Диагностика экосистемы"), false);
        source.sendSuccess(() -> Component.literal("§7Биом: §f"
                + (biomeId == null ? "unknown" : biomeId.toString())), false);
        final boolean coldLandReport = isColdLandBiome(biome, biomePath);
        source.sendSuccess(() -> Component.literal("§7Холодный наземный профиль: "
                + (coldLandReport ? "§aактивен: динозавры/мамонты усилены, рыбы отключены"
                : "§7не активен")), false);
        source.sendSuccess(() -> Component.literal("§7Профиль плотности: §f"
                + PrehistoricSurvival.getPopulationDensityProfile()), false);
        final boolean aridReport = isAridBiome(biome, biomePath);
        final boolean savannaReport = isSavannaBiome(biome, biomePath);
        source.sendSuccess(() -> Component.literal("§7Профиль биома: §f"
                + (aridReport ? "пустыня / бэдлендс" : savannaReport ? "саванна"
                : isForestBiome(biome, biomePath) ? "лес" : "обычный / иной")), false);
        source.sendSuccess(() -> Component.literal("§7Усиленные виды для региона: §f"
                + (aridReport ? "мегалания · карнотавр · велоцираптор · протоцератопс · спинозавр"
                : savannaReport ? "трицератопс · паразауролоф · карнотавр · амаргазавр · анкилозавр"
                : isForestBiome(biome, biomePath) ? "трицератопс · анкилозавр · стегозавр · гадрозавры · лесные хищники"
                : "ростер по заметкам полевого журнала")), false);
        source.sendSuccess(() -> Component.literal("§7Кандидаты спавна кэшируются по биому и категории; наземная фауна Alex's Mobs не получает динозавровый множитель."), false);
        source.sendSuccess(() -> Component.literal("§7Ванильные слизни: "
                + (PrehistoricSurvival.isVanillaSlimeNaturalSpawnsDisabled()
                ? "§cестественный спавн отключён" : "§aестественный спавн разрешён")), false);
        source.sendSuccess(() -> Component.literal("§7Ванильная нежить (зомби, скелеты, утопленники): "
                + (PrehistoricSurvival.isVanillaUndeadNaturalSpawnsDisabled()
                ? "§cестественный спавн отключён" : "§aестественный спавн разрешён")), false);
        source.sendSuccess(() -> Component.literal("§7Ванильные летучие мыши: "
                + (PrehistoricSurvival.isVanillaBatNaturalSpawnsDisabled()
                ? "§cестественный спавн отключён" : "§aестественный спавн разрешён")), false);
        source.sendSuccess(() -> Component.literal("§7Ванильные криперы: "
                + (PrehistoricSurvival.isVanillaCreeperNaturalSpawnsReduced()
                ? "§eестественный спавн снижен на 80%" : "§aестественный спавн обычный")), false);
        source.sendSuccess(() -> Component.literal("§7Монстры Alex's Mobs (акулы и водная фауна сохранены): "
                + (PrehistoricSurvival.isAlexMobsMonstersNaturalSpawnsDisabled()
                ? "§cестественный спавн отключён" : "§aестественный спавн разрешён")), false);
        source.sendSuccess(() -> Component.literal("§7Лимиты дикой природы: §fMONSTER 128 · CREATURE 128 · AMBIENT 56 · WATER_CREATURE 14 · WATER_AMBIENT 8 · рядом не более 14 водных мобов"), false);
        source.sendSuccess(() -> Component.literal("§7Водный баланс: §fобычная водная фауна снижена и локально ограничена · редкие морские апексы сохранены · в холодных наземных биомах водная фауна запрещена"), false);

        Map<String, Integer> rosterByMod = new TreeMap<>();
        Map<String, Integer> rosterByCategory = new TreeMap<>();
        int smallWildlifeCount = 0;
        int flyingWildlifeCount = 0;
        int insectCount = 0;
        int alexWildlifeCount = 0;
        for (EntityType<?> candidate : optionalTypes()) {
            ResourceLocation candidateId = ForgeRegistries.ENTITY_TYPES.getKey(candidate);
            if (candidateId == null) continue;
            String candidatePath = candidateId.getPath().toLowerCase(java.util.Locale.ROOT);
            rosterByMod.merge(candidateId.getNamespace(), 1, Integer::sum);
            rosterByCategory.merge(candidate.getCategory().name(), 1, Integer::sum);
            if (isSmallInsectPath(candidatePath)) insectCount++;
            if (isSmallWildlifePath(candidatePath)) smallWildlifeCount++;
            if (isFlyingWildlifePath(candidatePath)) flyingWildlifeCount++;
            if (candidateId.getNamespace().equals(ALEXSMOBS)) alexWildlifeCount++;
        }
        String rosterSummary = rosterByMod.entrySet().stream()
                .map(entry -> entry.getKey() + " " + entry.getValue())
                .reduce((first, second) -> first + " · " + second).orElse("нет");
        String categorySummary = rosterByCategory.entrySet().stream()
                .map(entry -> entry.getKey() + " " + entry.getValue())
                .reduce((first, second) -> first + " · " + second).orElse("нет");
        source.sendSuccess(() -> Component.literal("§7Зарегистрированный ростер: §f"
                + optionalTypes().size() + " §7видов (§f" + rosterSummary + "§7)"), false);
        source.sendSuccess(() -> Component.literal("§7Категории ростера: §f" + categorySummary), false);
        final int smallWildlifeReport = smallWildlifeCount;
        final int flyingWildlifeReport = flyingWildlifeCount;
        final int insectReport = insectCount;
        final int alexWildlifeReport = alexWildlifeCount;
        source.sendSuccess(() -> Component.literal("§7Мелкая фауна: §f" + smallWildlifeReport
                + " §7· летающие виды: §f" + flyingWildlifeReport
                + " §7· насекомые Alex's Mobs: §f" + insectReport
                + " §7· безопасная фауна Alex's Mobs: §f" + alexWildlifeReport), false);

        final int predatorCountReport = predatorCount;
        source.sendSuccess(() -> Component.literal("§7Существа в радиусе 64 блоков: §f"
                + nearby.size() + " §7(доисторические хищники threat 5+: §c"
                + predatorCountReport + "§7)"), false);
        source.sendSuccess(() -> Component.literal("§6Ночные охотники — диагностика"), false);
        for (String line : NightHuntManager.diagnosticSummary(player)) {
            source.sendSuccess(() -> Component.literal("§7" + line), false);
        }
        for (Map.Entry<String, Integer> entry : byMod.entrySet()) {
            source.sendSuccess(() -> Component.literal("§8• §7" + entry.getKey() + ": §f" + entry.getValue()), false);
        }

        final int baseCountReport = basePrehistoricEntries.size();
        final int baseWeightReport = baseWeight;
        final int addedCountReport = populationDirectorEntries.size();
        final int addedWeightReport = addedWeight;
        final int uniqueSpeciesReport = uniqueBiomeSpecies.size();
        String speciesPoolStatus = uniqueSpeciesReport >= 15
                ? "§aцель 15+ по пулу достигнута"
                : "§eпул пока меньше 15";
        source.sendSuccess(() -> Component.literal("§7Уникальные доисторические виды, доступные в пуле биома: §f"
                + uniqueSpeciesReport + " §8(" + speciesPoolStatus + "§8)"), false);
        source.sendSuccess(() -> Component.literal("§7Виды в исходных таблицах всех категорий: §f"
                + baseCountReport + " §7(суммарный вес: §f" + baseWeightReport + "§7)"), false);
        source.sendSuccess(() -> Component.literal("§7Дополнительные записи Population Director для этого биома: §a"
                + addedCountReport + " §7(суммарный вес: §f" + addedWeightReport + "§7)"), false);
        String landTierSummary = List.of("мелкие травоядные", "средние травоядные",
                        "крупные травоядные", "мелкие хищники", "средние хищники", "крупные хищники")
                .stream().map(tier -> tier + " " + landTierCounts.getOrDefault(tier, 0))
                .reduce((first, second) -> first + " · " + second).orElse("нет");
        source.sendSuccess(() -> Component.literal("§7Наземные размерные группы в пуле: §f"
                + landTierSummary), false);

        if (populationDirectorEntries.isEmpty()) {
            source.sendSuccess(() -> Component.literal(
                    "§cНовых подходящих записей нет. Проверьте установленные моды и категорию биома."), false);
        } else {
            source.sendSuccess(() -> Component.literal("§7Самые весомые добавления (первые 16):"), false);
            for (MobSpawnSettings.SpawnerData entry : populationDirectorEntries.stream().limit(16).toList()) {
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
