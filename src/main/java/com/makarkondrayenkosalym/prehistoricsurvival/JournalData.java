package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Server-authoritative field journal, discovery, quest and skill progress.
 * All player progress is stored in the player's persistent NBT.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalData {
    private static final String ROOT = "prehistoric_survival_field_journal";
    private static final long QUEST_SURVIVAL_TICKS = 24_000L;
    private static final long SURVIVAL_REWARD_INTERVAL = 1_200L;
    private static final int CAMPAIGN_CHAPTERS = 5;
    private static final int DAILY_HUNT = 0;
    private static final int DAILY_TRACK = 1;
    private static final int DAILY_SURVIVAL = 2;
    private static final int DAILY_CONTRACT_COUNT = 3;
    private static final int DAILY_CONTRACT_SURVIVAL_TICKS = 12_000;

    private static final List<Species> SPECIES = List.of(
            new Species("prehistoricfauna:coelophysis", "Целофизис", "Мелкий хищник", "Лесные опушки, редколесье", "Быстрый охотник, может держаться небольшой группой.", 2),
            new Species("prehistoricfauna:megapnosaurus", "Мегапнозавр", "Мелкий хищник", "Сухие леса, каньоны, долины", "Подвижный хищник; опаснее, когда их несколько.", 2),
            new Species("prehistoricfauna:kayentavenator", "Кайентавенатор", "Мелкий хищник", "Сухие леса и скалистые области", "Небольшой активный охотник.", 2),
            new Species("prehistoricfauna:dilophosaurus", "Дилофозавр", "Хищник", "Тёплые леса и долины", "Охотится на небольшую добычу, держи дистанцию.", 3),
            new Species("prehistoricfauna:velociraptor", "Велоцираптор", "Стайный хищник", "Засушливые равнины, леса и окраины пустынь", "Быстрый охотник; особенно опасен в группе.", 4),
            new Species("prehistoricfauna:dakotaraptor", "Дакотараптор", "Стайный хищник", "Открытые редколесья и лесные долины", "Крупный раптор, способен преследовать добычу стаей.", 4),
            new Species("prehistoricfauna:allosaurus", "Аллозавр", "Крупный хищник", "Леса, открытые долины и равнины", "Мощный хищник, охотится на крупную добычу.", 5),
            new Species("prehistoricfauna:ceratosaurus", "Цератозавр", "Крупный хищник", "Леса и влажные низины", "Опасен на короткой дистанции.", 4),
            new Species("prehistoricfauna:sinraptor", "Синраптор", "Стайный хищник", "Лесные равнины и холмы", "Может координировать преследование с сородичами.", 4),
            new Species("prehistoricfauna:tyrannosaurus", "Тираннозавр", "Верховный хищник", "Большие леса и широкие речные долины", "Редкий и чрезвычайно опасный одиночный охотник.", 10),
            new Species("prehistoricfauna:yutyrannus", "Ютираннус", "Верховный хищник", "Холодные леса и снежные регионы", "Крупный хищник холодных местностей.", 8),
            new Species("prehistoricfauna:edmontosaurus", "Эдмонтозавр", "Травоядное стадо", "Равнины, луга и речные долины", "Крупные стада, способные быстро уходить от опасности.", 1),
            new Species("prehistoricfauna:triceratops", "Трицератопс", "Травоядное", "Лесные поляны и равнины", "Может защищать стадо и детёнышей.", 3),
            new Species("prehistoricfauna:ankylosaurus", "Анкилозавр", "Травоядное", "Лесистые равнины и редколесья", "Крепко защищён; лучше не провоцировать.", 3),
            new Species("prehistoricfauna:camptosaurus", "Камптозавр", "Травоядное стадо", "Лесные поляны и саванны", "Пугливое животное, часто встречается группами.", 1),
            new Species("prehistoricfauna:dryosaurus", "Дриозавр", "Травоядное стадо", "Леса и заросшие поляны", "Небольшой травоядный, полагается на скорость.", 1),
            new Species("prehistoricfauna:protoceratops", "Протоцератопс", "Травоядное", "Пустыни, песчаные равнины и сухие долины", "Держится группами и защищается при угрозе.", 2),
            new Species("prehistoricfauna:psittacosaurus", "Пситтакозавр", "Травоядное", "Тёплые леса и заросли", "Небольшие группы, предпочитает укрытия.", 1),
            new Species("prehistoricfauna:placerias", "Плацериас", "Травоядное стадо", "Болотистые долины и лесные низины", "Крупное стадное животное.", 2),
            new Species("prehistoricfauna:plesiohadros", "Плезиогадрос", "Травоядное стадо", "Открытые сухие равнины", "Пасётся небольшими стадами.", 1),
            new Species("prehistoricfauna:ischigualastia", "Ишигуаластия", "Крупное травоядное", "Тёплые леса и открытые низины", "Массивное животное, способное дать отпор.", 3),
            new Species("prehistoricfauna:brachychampsa", "Брахихампса", "Водный хищник", "Реки, болота и берега", "Засадный хищник у воды; атакует у кромки берега.", 6),
            new Species("prehistoricfauna:calsoyasuchus", "Калсоязух", "Водный хищник", "Реки, заболоченные берега", "Полуводный хищник, скрывается среди мелководья и зарослей.", 6),
            new Species("unearthed_journey:purussaurus", "Пурусзавр", "Водный хищник", "Тёплые реки, болота и лагуны", "Гигантский крокодиловый хищник; не подходи к берегу без осторожности.", 9),
            new Species("unearthed_journey:alligator", "Аллигатор", "Водный хищник", "Болота и тихие водоёмы", "Скрывается у воды и атакует внезапно.", 6),
            new Species("unearthed_journey:megalodon", "Мегалодон", "Морской хищник", "Глубокие океаны", "Морской хищник, опасен в открытой воде.", 10),
            new Species("unearthed_journey:livyatan", "Ливьятан", "Морской хищник", "Открытые океаны", "Крупный морской хищник.", 9),
            new Species("alexsmobs:bison", "Бизон", "Крупное современное травоядное", "Луга, равнины и снежные равнины", "Крупное животное. Может атаковать, если подойти слишком близко.", 2),
            new Species("alexsmobs:caiman", "Кайман", "Болотный хищник", "Мангровые болота, тёплые реки и мелководье", "Засадный крокодиловый хищник. Может резко атаковать у кромки воды; держись подальше от берега.", 6),
            new Species("alexsmobs:catfish", "Сом", "Водная рыба", "Реки, болота и мангровые заросли", "Донная рыба. В болотах встречаются особенно крупные особи.", 1)
    );

    private static final Map<String, Species> OPTIONAL_SPECIES = Map.ofEntries(
            Map.entry("shineals_prehistoric_expansion:spinosaurus",
                    new Species("shineals_prehistoric_expansion:spinosaurus", "Спинозавр", "Полуводный хищник", "Болота и мангровые заросли", "Охотится на рыбу у воды; опасен возле берега.", 8)),
            Map.entry("shineals_prehistoric_expansion:utahraptor",
                    new Species("shineals_prehistoric_expansion:utahraptor", "Ютараптор", "Стайный хищник", "Равнины и открытые редколесья", "Чем больше стая, тем смелее и опаснее охота.", 7)),
            Map.entry("shineals_prehistoric_expansion:carnotaurus",
                    new Species("shineals_prehistoric_expansion:carnotaurus", "Карнотавр", "Крупный хищник", "Саванны, равнины и сухие леса", "Быстрый агрессивный теропод.", 7)),
            Map.entry("shineals_prehistoric_expansion:ammit",
                    new Species("shineals_prehistoric_expansion:ammit", "Аммит", "Верховный хищник", "Пустыни", "Очень редкий и смертельно опасный монстр пустыни.", 10)),
            Map.entry("shineals_prehistoric_expansion:amargasaurus",
                    new Species("shineals_prehistoric_expansion:amargasaurus", "Амаргазавр", "Крупное травоядное", "Саванны", "Крупный травоядный, объедает листву с деревьев.", 3)),
            Map.entry("shineals_prehistoric_expansion:anurognathus",
                    new Species("shineals_prehistoric_expansion:anurognathus", "Анурогнат", "Маленький летун", "Леса", "Небольшой летающий птерозавр, питается насекомыми.", 1)),
            Map.entry("shineals_prehistoric_expansion:dimorphodon",
                    new Species("shineals_prehistoric_expansion:dimorphodon", "Диморфодон", "Прибрежный летун", "Пляжи и каменистые берега", "Летает над водой и охотится на рыбу.", 2)),
            Map.entry("shineals_prehistoric_expansion:diplocaulus",
                    new Species("shineals_prehistoric_expansion:diplocaulus", "Диплокаул", "Полуводное животное", "Болота, реки и пляжи", "Хорошо чувствует себя и на суше, и в воде.", 2)),
            Map.entry("shineals_prehistoric_expansion:dodo",
                    new Species("shineals_prehistoric_expansion:dodo", "Додо", "Птица", "Можжевеловые леса", "Нелетающая птица, держится небольшими группами.", 1)),
            Map.entry("shineals_prehistoric_expansion:dunkleosteus",
                    new Species("shineals_prehistoric_expansion:dunkleosteus", "Дунклеостей", "Морская рыба-хищник", "Холодные и глубокие океаны", "Крупная опасная рыба с мощной атакой.", 9)),
            Map.entry("shineals_prehistoric_expansion:harpy",
                    new Species("shineals_prehistoric_expansion:harpy", "Гарпия", "Летающий хищник", "Горные пики", "Нападает сверху и преследует тех, кто подходит близко.", 7)),
            Map.entry("shineals_prehistoric_expansion:hippocampus",
                    new Species("shineals_prehistoric_expansion:hippocampus", "Гиппокамп", "Водное животное", "Тёплые океаны и побережья", "Редкое морское существо, которое можно приручить.", 2)),
            Map.entry("shineals_prehistoric_expansion:jaekelopterus",
                    new Species("shineals_prehistoric_expansion:jaekelopterus", "Йекелоптерус", "Морской хищник", "Тёплые океаны", "Крупный древний морской скорпион.", 6)),
            Map.entry("shineals_prehistoric_expansion:mammoth",
                    new Species("shineals_prehistoric_expansion:mammoth", "Мамонт", "Стадное травоядное", "Холодные и снежные биомы", "Медленный, но сильный; обычно появляется большими группами.", 4)),
            Map.entry("shineals_prehistoric_expansion:opabinia",
                    new Species("shineals_prehistoric_expansion:opabinia", "Опабиния", "Морское животное", "Холодные и умеренно тёплые океаны", "Мирный древний обитатель открытой воды.", 1)),
            Map.entry("shineals_prehistoric_expansion:phorusrhacidae",
                    new Species("shineals_prehistoric_expansion:phorusrhacidae", "Фороракос", "Быстрый хищник", "Саванны и равнины", "Очень быстрая хищная птица, охотится на животных.", 6)),
            Map.entry("shineals_prehistoric_expansion:pteranodon",
                    new Species("shineals_prehistoric_expansion:pteranodon", "Птеранодон", "Летающий хищник", "Джунгли", "Крупный летающий птерозавр.", 3)),
            Map.entry("shineals_prehistoric_expansion:serpopard",
                    new Species("shineals_prehistoric_expansion:serpopard", "Серпопард", "Пустынный хищник", "Пустыни", "Редкий хищник с опасной атакой.", 7)),
            Map.entry("shineals_prehistoric_expansion:therizinosaurus",
                    new Species("shineals_prehistoric_expansion:therizinosaurus", "Теризинозавр", "Крупное опасное животное", "Джунгли", "Быстрый и сильный; не провоцируй без подготовки.", 7)),
            Map.entry("shineals_prehistoric_expansion:triceratops",
                    new Species("shineals_prehistoric_expansion:triceratops", "Трицератопс", "Крупное травоядное", "Равнины", "Может защищаться и быть опасным при нападении.", 4)),
            Map.entry("unusualprehistory:barinasuchus",
                    new Species("unusualprehistory:barinasuchus", "Бариназух", "Наземный крокодиловый хищник", "Болота, реки и тёплые низины", "Сильный засадный хищник.", 8)),
            Map.entry("unusualprehistory:kaprosuchus",
                    new Species("unusualprehistory:kaprosuchus", "Капрозух", "Полуводный хищник", "Болота, саванны и берега", "Крупный крокодиловый охотник.", 7)),
            Map.entry("unusualprehistory:megalania",
                    new Species("unusualprehistory:megalania", "Мегалания", "Крупный хищник", "Саванны и сухие биомы", "Гигантская хищная ящерица.", 7)),
            Map.entry("unusualprehistory:dunk",
                    new Species("unusualprehistory:dunk", "Дунклеостей", "Морская рыба-хищник", "Холодные океаны", "Древняя бронированная рыба, опасна для пловца.", 9)),
            Map.entry("unusualprehistory:hyneria",
                    new Species("unusualprehistory:hyneria", "Гинерия", "Хищная пресноводная рыба", "Реки и озёра", "Крупная хищная рыба пресных вод.", 6)),
            Map.entry("unusualprehistory:palaeophis",
                    new Species("unusualprehistory:palaeophis", "Палеофис", "Водный хищник", "Тёплые реки, болота и побережья", "Длинная древняя водная змея.", 7)),
            Map.entry("unusualprehistory:leedsichthys",
                    new Species("unusualprehistory:leedsichthys", "Лидсихтис", "Гигантская морская рыба", "Открытые океаны", "Огромный обитатель открытой воды.", 2)),
            Map.entry("unusualprehistory:protosphyraena",
                    new Species("unusualprehistory:protosphyraena", "Протосфирена", "Морская рыба-хищник", "Океаны", "Быстрая рыба древних морей.", 5)),
            Map.entry("unusualprehistory:ophiodon_ozymandias",
                    new Species("unusualprehistory:ophiodon_ozymandias", "Офиодон", "Речная рыба-хищник", "Реки и болота", "Хищник мелководья.", 6)),
            Map.entry("unusualprehistory:smilodon",
                    new Species("unusualprehistory:smilodon", "Смилодон", "Крупный хищник", "Холодные леса и равнины", "Саблезубый хищник, опасен на близкой дистанции.", 7)),
            Map.entry("unusualprehistory:veloci",
                    new Species("unusualprehistory:veloci", "Велоцираптор", "Стайный хищник", "Леса, джунгли и равнины", "Быстрый охотник, особенно опасен группой.", 6)),
            Map.entry("unusualprehistory:rex",
                    new Species("unusualprehistory:rex", "Тираннозавр", "Верховный хищник", "Леса, равнины и саванны", "Редкий хищник вершины пищевой цепи.", 10)),
            Map.entry("unusualprehistory:ulughbegsaurus",
                    new Species("unusualprehistory:ulughbegsaurus", "Улугбегзавр", "Крупный хищник", "Саванны и открытые леса", "Крупный активный теропод.", 7)),
            Map.entry("unusualprehistory:mammoth",
                    new Species("unusualprehistory:mammoth", "Мамонт", "Стадное травоядное", "Холодные и снежные биомы", "Мощное стадное животное.", 4)),
            Map.entry("unusualprehistory:megatherium",
                    new Species("unusualprehistory:megatherium", "Мегатерий", "Крупное травоядное", "Леса и равнины", "Гигантский наземный ленивец.", 3)),
            Map.entry("unusualprehistory:paraceratherium",
                    new Species("unusualprehistory:paraceratherium", "Парацератерий", "Крупное травоядное", "Саванны и открытые леса", "Огромное мирное животное.", 3)),
            Map.entry("unusualprehistory:gigantopithicus",
                    new Species("unusualprehistory:gigantopithicus", "Гигантопитек", "Крупное животное", "Джунгли и густые леса", "Крупный примат, держится лесных районов.", 3)),
            Map.entry("unusualprehistory:anuro",
                    new Species("unusualprehistory:anuro", "Анурогнат", "Маленький летун", "Леса и опушки", "Мелкий летающий птерозавр.", 1)),
            Map.entry("unusualprehistory:trike",
                    new Species("unusualprehistory:trike", "Трицератопс", "Крупное травоядное", "Равнины и саванны", "Может дать отпор хищнику.", 4)),
            Map.entry("unusualprehistory:beelz",
                    new Species("unusualprehistory:beelz", "Бельзебуфо", "Болотный хищник", "Болота и мангровые заросли", "Крупная засадная амфибия; опасна на короткой дистанции.", 6)),
            Map.entry("unusualprehistory:sludge",
                    new Species("unusualprehistory:sludge", "Болотная слизь", "Болотный монстр", "Топи и заболоченные пещеры", "Редкая опасная аномалия.", 7)),
            Map.entry("unusualprehistory:encrusted",
                    new Species("unusualprehistory:encrusted", "Энкрустед", "Опасный болотный монстр", "Болота и затопленные пещеры", "Редкая хищная аномалия, не подходи без подготовки.", 7)),
            Map.entry("unusualprehistory:austroraptor",
                    new Species("unusualprehistory:austroraptor", "Австрораптор", "Стайный хищник", "Леса и открытые равнины", "Подвижный раптор, опаснее в группе.", 6)),
            Map.entry("unusualprehistory:hwachavenator",
                    new Species("unusualprehistory:hwachavenator", "Хвачавенатор", "Крупный хищник", "Леса и равнины", "Агрессивный теропод, держи дистанцию.", 7)),
            Map.entry("unusualprehistory:majunga",
                    new Species("unusualprehistory:majunga", "Маджунгазавр", "Крупный хищник", "Тёплые леса и равнины", "Активный хищник средних размеров.", 6))
    );
    private static volatile List<Species> extendedSpeciesCache;

    private JournalData() {
    }

    /**
     * Includes the curated core roster and every registered living creature from
     * Prehistoric Fauna, Unearthed Journey, Unusual Prehistory, ShineaL's
     * expansion, Alex's Mobs and vanilla non-hostile wildlife. MISC entities,
     * vanilla monsters and
     * excluded swamp slime anomalies are not catalogued as wildlife.
     */
    public static List<Species> species() {
        List<Species> cached = extendedSpeciesCache;
        if (cached != null) return cached;

        List<Species> all = new ArrayList<>(SPECIES);
        Set<String> known = new HashSet<>();
        for (Species entry : all) known.add(entry.id());

        for (var type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || type.getCategory() == MobCategory.MISC) continue;
            String namespace = id.getNamespace();
            String key = id.toString();
            String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
            boolean supportedNamespace = namespace.equals("prehistoricfauna")
                    || namespace.equals("unearthed_journey")
                    || namespace.equals("unusualprehistory")
                    || namespace.equals("shineals_prehistoric_expansion")
                    || namespace.equals("alexsmobs")
                    || namespace.equals("minecraft");
            boolean crocodilian = containsAny(path, "alligator", "caiman", "crocodile",
                    "gharial", "gator");
            boolean optionalWildlife = containsAny(path, "titanoboa", "baryonyx", "suchomimus",
                    "irritator", "guanlong", "monolophosaurus", "acrocanthosaurus",
                    "concavenator", "gorgosaurus", "tyrannotitan", "nigersaurus",
                    "edmontonia", "ajnabia", "dimetrodon", "oviraptor", "tapejara",
                    "protoceratops", "shunosaurus", "spinosaurus");
            if (!supportedNamespace && !crocodilian && !optionalWildlife) continue;
            if (key.equals("unusualprehistory:iceberg_mammoth")
                    || key.equals("unusualprehistory:iceberg_smilodon")
                    || path.endsWith("_skeleton") || path.endsWith("_skull")
                    || path.contains("sentinel")
                    || path.contains("slime") || path.contains("sludge")
                    || path.equals("encrusted")
                    || (namespace.equals("minecraft") && type.getCategory() == MobCategory.MONSTER)
                    || !known.add(key)) continue;

            Species curated = OPTIONAL_SPECIES.get(key);
            all.add(curated != null ? curated : dynamicSpecies(id, type.getCategory()));
        }

        extendedSpeciesCache = List.copyOf(all);
        return extendedSpeciesCache;
    }

    private static boolean isFlyingSpeciesPath(String path) {
        return containsAny(path, "anuro", "dimorphodon", "pteranodon", "harpy",
                "pterodaustro", "pterosaur", "pterodactyl", "quetzalcoatlus",
                "rhamphorhynch", "tapejara", "ornithocheir", "anhanguera",
                "azhdarch", "nyctosaurus", "eudimorphodon", "dsungaripterus",
                "germanodactylus");
    }

    private static Species dynamicSpecies(ResourceLocation id, MobCategory category) {
        String path = id.getPath();
        String name = java.util.Arrays.stream(path.split("_"))
                .filter(part -> !part.isBlank())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .reduce((first, second) -> first + " " + second).orElse(path);
        boolean fish = category == MobCategory.WATER_AMBIENT || category == MobCategory.AXOLOTLS
                || path.contains("fish") || path.contains("dunk") || path.contains("hyneria")
                || path.contains("leedsichthys") || path.contains("protosphyraena")
                || path.contains("opabinia") || path.contains("scau") || path.contains("stethacanthus")
                || path.contains("tartuosteus") || path.contains("hippocampus");
        boolean crocodilian = containsAny(path, "alligator", "caiman", "crocodile", "gharial", "gator");
        boolean titanoboa = path.contains("titanoboa");
        boolean herbivore = containsAny(path, "nigersaurus", "edmontonia", "ajnabia",
                "shunosaurus", "protoceratops");
        boolean semiAquaticPredator = path.contains("spinosaurus");
        boolean aquatic = fish || category == MobCategory.WATER_CREATURE
                || category == MobCategory.UNDERGROUND_WATER_CREATURE
                || path.contains("purussaurus") || crocodilian;
        boolean flying = isFlyingSpeciesPath(path);
        boolean hostile = category == MobCategory.MONSTER;
        int threat = threatFor(path, category);
        boolean dangerous = threat >= 5;
        String group = titanoboa ? "Крупный наземный хищник"
                : semiAquaticPredator ? "Полуводный хищник"
                : herbivore ? "Травоядное стадо"
                : fish ? (dangerous ? "Доисторическая хищная рыба" : "Доисторическая рыба")
                : aquatic ? (dangerous ? "Водный хищник" : "Водное животное")
                : flying ? (dangerous ? "Летающий хищник" : "Летающее животное")
                : dangerous || hostile ? "Опасный хищник" : "Доисторическое животное";
        String habitat = titanoboa ? "Джунгли и влажные тропические низины"
                : semiAquaticPredator ? "Болота, реки и мелководье"
                : herbivore ? "Леса, джунгли, равнины и открытые луга"
                : crocodilian ? "Джунгли, мангровые заросли, болота и берега рек"
                : aquatic ? "Океаны, реки и водоёмы — зависит от вида"
                : flying ? "Леса, равнины, горы, влажные низины и побережья"
                : "Подходящие леса, равнины и открытые биомы";
        String behaviour = titanoboa
                ? "Крупная засадная змея тропических зарослей. Не подходи без подготовки."
                : semiAquaticPredator
                ? "Охотится у воды и в заболоченных низинах. Берег может быть опасен."
                : herbivore ? "Стадное травоядное. При угрозе может защищаться и уходить группой."
                : crocodilian
                ? "Полуводный засадный хищник. Следи за кромкой воды и густыми зарослями."
                : aquatic ? "Изучай с берега или на безопасной глубине."
                : flying ? "Летающий вид. Наблюдай за ним на открытом участке и не подходи слишком близко."
                : dangerous ? "Опасный вид. Не приближайся без подготовки; сначала изучи поведение."
                : "Новый обитатель экосистемы. Сначала изучи его поведение.";
        return new Species(id.toString(), name, group, habitat, behaviour, threat);
    }

    private static int threatFor(String path, MobCategory category) {
        // Registry names are not standardized across creature packs, so keep a
        // conservative taxonomy for common carnivore families as a fallback.
        // Curated entries above still take precedence over this generic matcher.
        if (path.contains("titanoboa")) return 8;
        if (containsAny(path, "dimetrodon")) return 7;
        if (containsAny(path, "oviraptor", "nigersaurus", "edmontonia", "ajnabia",
                "tapejara", "protoceratops", "shunosaurus")) return 2;
        if (containsAny(path, "ammit", "tyrannosaurus", "rex", "dunk",
                "spinosaurus", "megalodon", "livyatan")) return 10;

        if (containsAny(path, "utahraptor", "velociraptor", "veloci", "austroraptor",
                "carnotaurus", "allosaurus", "ceratosaurus", "torvosaurus",
                "giganotosaurus", "carcharodontosaurus", "mapusaurus", "megaraptor",
                "smilodon", "serpopard", "therizino", "barinasuchus", "kaprosuchus",
                "purussaurus", "alligator", "caiman", "crocodile", "gharial", "gator",
                "palaeophis", "jaekelopterus",
                "phorusrhacidae", "hwachavenator", "majunga", "hyneria", "ophiodon",
                "stethacanthus", "protosphyraena", "encrusted", "sludge",
                "saurosuchus", "postosuchus", "herrerasaurus", "sinraptor",
                "yangchuanosaurus", "poposaurus", "byronosaurus", "dilong",
                "halszkaraptor", "baryonyx", "suchomimus", "irritator", "guanlong",
                "monolophosaurus", "acrocanthosaurus", "concavenator", "gorgosaurus",
                "tyrannotitan", "dimetrodon")) return 7;

        if (containsAny(path, "dilophosaurus", "coelophysis", "megapnosaurus",
                "kayentavenator", "hesperornithoides", "tanycolagreus",
                "macelognathus")) return 5;

        if (category == MobCategory.MONSTER) return 7;
        if (category == MobCategory.WATER_CREATURE) return 3;
        return 2;
    }

    private static boolean containsAny(String value, String... fragments) {
        for (String fragment : fragments) {
            if (value.contains(fragment)) return true;
        }
        return false;
    }

    public static Species species(String id) {
        for (Species species : species()) {
            if (species.id().equals(id)) return species;
        }
        return null;
    }

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        return persistent.getCompound(ROOT);
    }

    /** Skill levels are server-authoritative and persist with the journal NBT. */
    public static int skillLevel(ServerPlayer player, String skillKey) {
        return 1 + Math.max(0, data(player).getInt(skillKey)) / 100;
    }

    /** True when the player has independently identified this species in the field journal. */
    public static boolean hasDiscovered(ServerPlayer player, String speciesId) {
        if (speciesId == null || speciesId.isBlank()) return false;
        return contains(data(player).getList("Discovered", Tag.TAG_STRING), speciesId);
    }

    public static int skillProgress(ServerPlayer player, String skillKey) {
        return Math.floorMod(Math.max(0, data(player).getInt(skillKey)), 100);
    }

    private static boolean contains(ListTag list, String value) {
        for (int i = 0; i < list.size(); i++) {
            if (list.getString(i).equals(value)) return true;
        }
        return false;
    }

    private static void addExperience(CompoundTag data, int global, int skill, String skillKey) {
        data.putInt("Experience", data.getInt("Experience") + global);
        data.putInt(skillKey, data.getInt(skillKey) + skill);
    }

    private static void completeQuest(ServerPlayer player, CompoundTag data,
                                      String id, String title, int reward) {
        ListTag completed = data.getList("CompletedQuests", Tag.TAG_STRING);
        if (contains(completed, id)) return;
        completed.add(StringTag.valueOf(id));
        data.put("CompletedQuests", completed);
        data.putInt("Experience", data.getInt("Experience") + reward);
        player.sendSystemMessage(Component.literal("Задание выполнено: " + title + " (+" + reward + " опыта)"));
    }

    private static void ensureDailyContract(ServerPlayer player, CompoundTag data) {
        long day = Math.floorDiv(player.level().getDayTime(), 24_000L);
        if (data.contains("DailyContractDay", Tag.TAG_LONG)
                && data.getLong("DailyContractDay") == day) return;

        int type = (int) Math.floorMod(day + player.getUUID().hashCode(), DAILY_CONTRACT_COUNT);
        data.putLong("DailyContractDay", day);
        data.putInt("DailyContractType", type);
        data.putInt("DailyContractProgress", 0);
        data.putBoolean("DailyContractComplete", false);
    }

    private static int dailyContractGoal(int type) {
        return type == DAILY_SURVIVAL ? DAILY_CONTRACT_SURVIVAL_TICKS : DAILY_CONTRACT_COUNT;
    }

    private static void addDailyContractProgress(ServerPlayer player, CompoundTag data,
                                                 int type, int amount) {
        if (amount <= 0) return;
        ensureDailyContract(player, data);
        if (data.getBoolean("DailyContractComplete")
                || data.getInt("DailyContractType") != type) return;

        int goal = dailyContractGoal(type);
        int progress = Math.min(goal, Math.max(0, data.getInt("DailyContractProgress")) + amount);
        data.putInt("DailyContractProgress", progress);
        if (progress < goal) return;

        data.putBoolean("DailyContractComplete", true);
        String skill = switch (type) {
            case DAILY_HUNT -> "HuntingExperience";
            case DAILY_TRACK -> "TrackingExperience";
            default -> "SurvivalExperience";
        };
        addExperience(data, 75, 30, skill);
        player.sendSystemMessage(Component.literal("Контракт дня выполнен: +75 общего опыта и +30 опыта навыка."));
    }

    private static boolean hasApexDiscovery(CompoundTag data) {
        ListTag discovered = data.getList("Discovered", Tag.TAG_STRING);
        for (int i = 0; i < discovered.size(); i++) {
            Species entry = species(discovered.getString(i));
            if (entry != null && entry.threat() >= 8) return true;
        }
        return false;
    }

    private static void updateCampaign(ServerPlayer player, CompoundTag data) {
        int stage = Math.max(0, Math.min(CAMPAIGN_CHAPTERS, data.getInt("CampaignStage")));
        if (stage >= CAMPAIGN_CHAPTERS) return;

        int discoveries = data.getInt("Discoveries");
        int hunts = data.getInt("Hunts");
        int tracks = data.getInt("TracksInspected");
        int fossils = data.getInt("FossilFinds");
        int ruins = data.getList("DiscoveredRuins", Tag.TAG_STRING).size();
        int surveys = data.getList("SurveyedBiomes", Tag.TAG_STRING).size();
        long survival = data.getLong("SurvivalTicks");
        int specimens = data.getInt("SpecimensRestored");
        int tyrannosaurTrophies = data.getList("TyrannosaurTrophies", Tag.TAG_STRING).size();

        boolean complete = switch (stage) {
            case 0 -> discoveries >= 3 && tracks >= 3;
            case 1 -> surveys >= 5 && survival >= 48_000L;
            case 2 -> fossils >= 10 && ruins >= 1;
            case 3 -> discoveries >= 15 && hunts >= 12 && hasApexDiscovery(data) && specimens >= 1;
            case 4 -> tyrannosaurTrophies >= 1 && surveys >= 10;
            default -> false;
        };
        if (!complete) return;

        String[] chapterNames = {
                "Следы древнего мира", "Карта неизведанных земель",
                "Тайна окаменелостей", "Вершина пищевой цепи",
                "Король древнего мира"
        };
        int[] rewards = {250, 350, 500, 700, 1_500};
        int reward = rewards[stage];
        data.putInt("CampaignStage", stage + 1);
        addExperience(data, reward, Math.max(1, reward / 4), "ResearchExperience");
        player.sendSystemMessage(Component.literal("Глава экспедиции завершена: "
                + chapterNames[stage] + " (+" + reward + " опыта)."));
        if (stage + 1 == CAMPAIGN_CHAPTERS) {
            player.sendSystemMessage(Component.literal("Главная цель выполнена: ты добыл доказательство встречи с королём древнего мира."));
        }
    }

    private static void registerTyrannosaurTrophy(CompoundTag data, String speciesId) {
        if (speciesId == null) return;
        ResourceLocation id = ResourceLocation.tryParse(speciesId);
        if (id == null) return;
        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (!path.contains("tyrannosaurus") && !path.equals("rex")) return;

        ListTag trophies = data.getList("TyrannosaurTrophies", Tag.TAG_STRING);
        if (!contains(trophies, speciesId)) {
            trophies.add(StringTag.valueOf(speciesId));
            data.put("TyrannosaurTrophies", trophies);
        }
    }

    private static void updateQuests(ServerPlayer player, CompoundTag data) {
        int discoveries = data.getInt("Discoveries");
        int hunts = data.getInt("Hunts");
        int tracks = data.getInt("TracksInspected");
        int fossils = data.getInt("FossilFinds");
        int ruins = data.getList("DiscoveredRuins", Tag.TAG_STRING).size();
        int specimens = data.getInt("SpecimensRestored");
        int biomeSurveys = data.getList("SurveyedBiomes", Tag.TAG_STRING).size();
        long survival = data.getLong("SurvivalTicks");

        if (discoveries >= 1) completeQuest(player, data, "first_observation", "Первое наблюдение", 25);
        if (discoveries >= 5) completeQuest(player, data, "five_species", "Каталог исследователя", 60);
        if (hunts >= 1) completeQuest(player, data, "first_hunt", "Первый трофей", 35);
        if (hunts >= 5) completeQuest(player, data, "seasoned_hunter", "Опытный охотник", 90);
        if (hunts >= 12) completeQuest(player, data, "veteran_hunter", "Ветеран охоты", 180);
        if (hunts >= 24) completeQuest(player, data, "master_hunter", "Мастер охоты", 500);
        if (hunts >= 50) completeQuest(player, data, "legendary_hunter", "Легендарный охотник", 500);
        if (discoveries >= 20) completeQuest(player, data, "world_explorer", "Исследователь древнего мира", 500);
        if (tracks >= 25) completeQuest(player, data, "master_tracker", "Мастер следопыт", 500);
        if (fossils >= 10) completeQuest(player, data, "fossil_collector", "Собиратель окаменелостей", 250);
        if (fossils >= 30) completeQuest(player, data, "fossil_expert", "Знаток древних костей", 500);
        if (ruins >= 1) completeQuest(player, data, "first_ruin", "Забытые руины", 200);
        if (ruins >= 3) completeQuest(player, data, "ruin_explorer", "Исследователь руин", 500);
        if (specimens >= 3) completeQuest(player, data, "paleontologist", "Палеонтолог", 500);
        if (biomeSurveys >= 5) completeQuest(player, data, "survey_five", "Первые маршруты", 120);
        if (biomeSurveys >= 10) completeQuest(player, data, "survey_ten", "Картограф затерянного мира", 350);
        if (biomeSurveys >= 15) completeQuest(player, data, "survey_fifteen", "Полевой картограф", 500);
        if (biomeSurveys >= 25) completeQuest(player, data, "survey_twentyfive", "Мастер картографии", 900);
        if (tracks >= 3) completeQuest(player, data, "three_tracks", "Следопыт", 40);
        if (survival >= QUEST_SURVIVAL_TICKS) completeQuest(player, data, "one_day", "Первые сутки в дикой природе", 50);
        updateCampaign(player, data);
    }

    private static void awardDiscoveryAdvancement(ServerPlayer player, String path) {
        if (player.getServer() == null) return;
        var advancement = player.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(PrehistoricSurvival.MOD_ID, "story/" + path));
        if (advancement != null) player.getAdvancements().award(advancement, "discovered");
    }

    private static void awardDiscoveryMilestones(ServerPlayer player, Species species, int discoveries) {
        if (discoveries == 1) awardDiscoveryAdvancement(player, "discovery_first");
        if (discoveries >= 5) awardDiscoveryAdvancement(player, "discovery_five");
        if (discoveries >= 10) awardDiscoveryAdvancement(player, "discovery_ten");
        if (discoveries >= 25) awardDiscoveryAdvancement(player, "discovery_twentyfive");

        if (species.threat() >= 8) awardDiscoveryAdvancement(player, "discovery_apex");
        String group = species.group().toLowerCase(Locale.ROOT);
        if (group.contains("вод") || group.contains("мор") || group.contains("рыб")) {
            awardDiscoveryAdvancement(player, "discovery_water");
        }
        if (group.contains("лет") || group.contains("птерозавр") || group.contains("птиц")) {
            awardDiscoveryAdvancement(player, "discovery_flyer");
        }
        if (group.contains("травояд") || group.contains("стад")) {
            awardDiscoveryAdvancement(player, "discovery_herbivore");
        }
    }

    private static void discover(ServerPlayer player, String id) {
        Species species = species(id);
        if (species == null) return;
        CompoundTag data = data(player);
        ListTag discovered = data.getList("Discovered", Tag.TAG_STRING);
        if (contains(discovered, id)) return;

        ExpeditionData.recordDiscovery(player, id);
        discovered.add(StringTag.valueOf(id));
        data.put("Discovered", discovered);
        data.putInt("Discoveries", data.getInt("Discoveries") + 1);
        int discoveries = data.getInt("Discoveries");
        addExperience(data, 20, 30, "ResearchExperience");
        player.sendSystemMessage(Component.literal("Новая запись в полевом журнале: " + species.name()));
        JournalNetwork.sendDiscoveryToast(player, species.name(), species.group(), species.habitat());
        updateQuests(player, data);
        awardDiscoveryMilestones(player, species, discoveries);
    }

    public static void registerTrackInspection(ServerPlayer player, String speciesId) {
        CompoundTag data = data(player);
        if (speciesId != null && species(speciesId) != null) {
            ListTag evidence = data.getList("TrackEvidence", Tag.TAG_STRING);
            if (!contains(evidence, speciesId)) {
                evidence.add(StringTag.valueOf(speciesId));
                data.put("TrackEvidence", evidence);
            }
        }

        long now = player.level().getGameTime();
        long lastReward = data.getLong("LastTrackExperienceTick");
        if (now - lastReward < 100L) return;
        data.putLong("LastTrackExperienceTick", now);
        data.putInt("TracksInspected", data.getInt("TracksInspected") + 1);
        addExperience(data, 5, 15, "TrackingExperience");
        addDailyContractProgress(player, data, DAILY_TRACK, 1);
        updateQuests(player, data);
        ExpeditionData.recordTrackInspection(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0
                || !player.isAlive() || player.isCreative() || player.isSpectator()) return;
        CompoundTag data = data(player);
        long previous = data.getLong("SurvivalTicks");
        long next = previous + 20L;
        data.putLong("SurvivalTicks", next);

        if (next / SURVIVAL_REWARD_INTERVAL > previous / SURVIVAL_REWARD_INTERVAL) {
            addExperience(data, 2, 3, "SurvivalExperience");
        }
        addDailyContractProgress(player, data, DAILY_SURVIVAL, 20);
        updateQuests(player, data);
        ExpeditionData.recordSurvival(player, 20L);
    }

    private static int observationRange(ServerPlayer player) {
        return 22 + Math.min(8, Math.max(0, (skillLevel(player, "ResearchExperience") - 1) / 2));
    }

    private static Mob findStudyTarget(ServerPlayer player, CompoundTag journal) {
        int range = observationRange(player);
        Vec3 look = player.getLookAngle();
        Mob best = null;
        double bestScore = -Double.MAX_VALUE;

        for (Mob mob : player.serverLevel().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(range),
                candidate -> candidate.isAlive() && candidate.isPickable()
                        && candidate.distanceToSqr(player) <= (double) range * range)) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (id == null || species(id.toString()) == null) continue;
            if (contains(journal.getList("Discovered", Tag.TAG_STRING), id.toString())) continue;
            if (!player.hasLineOfSight(mob)) continue;

            Vec3 toMob = mob.getBoundingBox().getCenter().subtract(player.getEyePosition());
            if (toMob.lengthSqr() < 0.001D) continue;
            double dot = look.dot(toMob.normalize());
            if (dot < 0.985D) continue; // approximately a 10-degree cone around the crosshair

            double score = dot * 2.0D - mob.distanceToSqr(player) / ((double) range * range) * 0.25D;
            if (score > bestScore) {
                bestScore = score;
                best = mob;
            }
        }
        return best;
    }

    private static void clearStudy(ServerPlayer player, CompoundTag journal) {
        boolean wasStudying = !journal.getString("StudyTarget").isEmpty()
                || journal.getInt("StudyTicks") > 0;
        journal.remove("StudyTarget");
        journal.remove("StudySpecies");
        journal.remove("StudyTicks");
        journal.remove("StudyLastSync");
        if (wasStudying) JournalNetwork.sendStudyProgress(player, "", 0, false);
    }

    @SubscribeEvent
    public static void onStudyTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)) return;

        CompoundTag journal = data(player);
        if (!player.isAlive() || player.isSpectator()) {
            clearStudy(player, journal);
            return;
        }

        Mob target = findStudyTarget(player, journal);
        if (target == null) {
            clearStudy(player, journal);
            return;
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        Species entry = id == null ? null : species(id.toString());
        if (entry == null) {
            clearStudy(player, journal);
            return;
        }

        String targetUuid = target.getUUID().toString();
        if (!targetUuid.equals(journal.getString("StudyTarget"))) {
            journal.putString("StudyTarget", targetUuid);
            journal.putString("StudySpecies", entry.id());
            journal.putInt("StudyTicks", 0);
        }

        int ticks = journal.getInt("StudyTicks") + 1;
        journal.putInt("StudyTicks", ticks);
        long now = player.serverLevel().getGameTime();
        long lastSync = journal.getLong("StudyLastSync");
        if (now - lastSync >= 2L || ticks >= 60) {
            journal.putLong("StudyLastSync", now);
            JournalNetwork.sendStudyProgress(player, entry.name(), Math.min(100, ticks * 100 / 60), true);
        }

        if (ticks >= 60) {
            discover(player, entry.id());
            clearStudy(player, journal);
        }
    }

    @SubscribeEvent
    public static void onCreatureKilled(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()) return;
        ServerPlayer player = HuntingProgression.responsiblePlayer(event.getSource());
        if (player == null) return;

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        Species species = id == null ? null : species(id.toString());
        if (species == null) return;

        CompoundTag data = data(player);
        data.putInt("Hunts", data.getInt("Hunts") + 1);
        registerTyrannosaurTrophy(data, id.toString());
        addDailyContractProgress(player, data, DAILY_HUNT, 1);
        int reward = 8 + species.threat() * 2;
        addExperience(data, reward, 20 + species.threat() * 4, "HuntingExperience");
        updateQuests(player, data);
        ExpeditionData.recordHunt(player);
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

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ExpeditionData.deliverPendingRewards(player);
        }
    }

    /** Reward a careful excavation while keeping fossil hunting separate from species discovery. */
    public static void registerFossilExcavation(ServerPlayer player, int recoveredPieces, boolean rareFind) {
        if (player == null || player.isCreative() || player.isSpectator()) return;
        CompoundTag journal = data(player);
        int pieces = Math.max(0, Math.min(8, recoveredPieces));
        if (pieces > 0) {
            journal.putInt("FossilFinds", journal.getInt("FossilFinds") + pieces);
            ExpeditionData.recordFossilExcavation(player, pieces);
        }
        int globalReward = 5 + pieces * 3 + (rareFind ? 10 : 0);
        int researchReward = 8 + pieces * 4 + (rareFind ? 15 : 0);
        addExperience(journal, globalReward, researchReward, "ResearchExperience");
        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.archaeology.fossil_xp",
                pieces, globalReward, researchReward));
        updateQuests(player, journal);
    }

    /** Amber seams are rare research finds, not fossil fragments. */
    public static void registerAmberExcavation(ServerPlayer player, int bonusFossilFragments) {
        if (player == null || player.isCreative() || player.isSpectator()) return;
        CompoundTag journal = data(player);
        int pieces = Math.max(0, Math.min(1, bonusFossilFragments));
        if (pieces > 0) {
            journal.putInt("FossilFinds", journal.getInt("FossilFinds") + pieces);
            ExpeditionData.recordFossilExcavation(player, pieces);
        }
        int globalReward = 18 + pieces * 3;
        int researchReward = 24 + pieces * 4;
        addExperience(journal, globalReward, researchReward, "ResearchExperience");
        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.archaeology.amber_xp",
                globalReward, researchReward));
        updateQuests(player, journal);
    }

    /** Register a generated ruin once for each player, independent of server-wide site counts. */
    public static boolean registerRuinDiscovery(ServerPlayer player, String siteId) {
        if (player == null || player.isCreative() || player.isSpectator()) return false;
        CompoundTag journal = data(player);
        ListTag ruins = journal.getList("DiscoveredRuins", Tag.TAG_STRING);
        for (int i = 0; i < ruins.size(); i++) {
            if (ruins.getString(i).equals(siteId)) return false;
        }
        ruins.add(StringTag.valueOf(siteId));
        journal.put("DiscoveredRuins", ruins);
        addExperience(journal, 65, 80, "ResearchExperience");
        ExpeditionData.recordRuinDiscovery(player, siteId);
        updateQuests(player, journal);
        return true;
    }

    /** Records each player's first surveyed location for a biome, preserving legacy biome IDs. */
    public static boolean registerBiomeSurvey(ServerPlayer player, String biomeId,
                                              String dimensionId, BlockPos surveyPos) {
        if (player == null || player.isCreative() || player.isSpectator()
                || biomeId == null || biomeId.isBlank()) return false;
        CompoundTag journal = data(player);
        ListTag surveyed = journal.getList("SurveyedBiomes", Tag.TAG_STRING);
        if (contains(surveyed, biomeId)) return false;

        surveyed.add(StringTag.valueOf(biomeId));
        journal.put("SurveyedBiomes", surveyed);

        if (surveyPos != null && dimensionId != null && !dimensionId.isBlank()) {
            ListTag locations = journal.getList("SurveyedBiomeLocations", Tag.TAG_COMPOUND);
            CompoundTag location = new CompoundTag();
            location.putString("Biome", biomeId);
            location.putString("Dimension", dimensionId);
            location.putInt("X", surveyPos.getX());
            location.putInt("Y", surveyPos.getY());
            location.putInt("Z", surveyPos.getZ());
            locations.add(location);
            journal.put("SurveyedBiomeLocations", locations);
        }

        int count = surveyed.size();
        addExperience(journal, count == 1 ? 35 : 18, count == 1 ? 45 : 24, "ResearchExperience");
        ExpeditionData.recordBiomeSurvey(player, biomeId);
        updateQuests(player, journal);
        return true;
    }

    public static void registerSpecimenRestored(ServerPlayer player) {
        if (player == null || player.isCreative() || player.isSpectator()) return;
        CompoundTag journal = data(player);
        journal.putInt("SpecimensRestored", journal.getInt("SpecimensRestored") + 1);
        addExperience(journal, 75, 90, "ResearchExperience");
        ExpeditionData.recordSpecimenRestored(player);
        updateQuests(player, journal);
        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.archaeology.specimen_xp", 75));
    }

    /** First successful carcass dressing rewards a second path into hunting progression. */
    public static void registerButchery(ServerPlayer player, int threat) {
        if (player == null || player.isCreative() || player.isSpectator()) return;
        CompoundTag journal = data(player);
        int boundedThreat = Math.max(0, Math.min(10, threat));
        int skillReward = 10 + boundedThreat * 5;
        int globalReward = 8 + boundedThreat * 2;
        addExperience(journal, globalReward, skillReward, "HuntingExperience");
        player.sendSystemMessage(Component.literal("Аккуратная разделка: +" + skillReward
                + " опыта охотника и +" + globalReward + " общего опыта."));
        updateQuests(player, journal);
    }

    public static void grantExpeditionExperience(ServerPlayer player, int amount) {
        if (amount <= 0) return;
        CompoundTag data = data(player);
        addExperience(data, amount, Math.max(1, amount / 3), "ResearchExperience");
        player.sendSystemMessage(Component.literal(
                "Награда общей экспедиции: +" + amount + " опыта."));
    }

    public static Snapshot snapshot(ServerPlayer player) {
        CompoundTag data = data(player);
        ensureDailyContract(player, data);
        List<String> discovered = strings(data.getList("Discovered", Tag.TAG_STRING));
        List<String> trackEvidence = strings(data.getList("TrackEvidence", Tag.TAG_STRING));
        List<String> surveyedBiomes = strings(data.getList("SurveyedBiomes", Tag.TAG_STRING));
        List<SurveyedBiomeLocation> surveyedBiomeLocations =
                surveyLocations(data.getList("SurveyedBiomeLocations", Tag.TAG_COMPOUND));
        List<String> completed = strings(data.getList("CompletedQuests", Tag.TAG_STRING));
        ExpeditionData.Snapshot expedition = ExpeditionData.snapshot(player);
        SurvivalNeeds.Stats needs = SurvivalNeeds.snapshot(player);
        int experience = data.getInt("Experience");
        return new Snapshot(
                1 + experience / 100,
                experience % 100,
                experience,
                data.getInt("Discoveries"),
                species().size(),
                data.getInt("Hunts"),
                data.getInt("TracksInspected"),
                data.getLong("SurvivalTicks"),
                1 + data.getInt("ResearchExperience") / 100,
                1 + data.getInt("TrackingExperience") / 100,
                1 + data.getInt("HuntingExperience") / 100,
                1 + data.getInt("SurvivalExperience") / 100,
                Math.floorMod(Math.max(0, data.getInt("ResearchExperience")), 100),
                Math.floorMod(Math.max(0, data.getInt("TrackingExperience")), 100),
                Math.floorMod(Math.max(0, data.getInt("HuntingExperience")), 100),
                Math.floorMod(Math.max(0, data.getInt("SurvivalExperience")), 100),
                discovered,
                trackEvidence,
                completed,
                expedition,
                data.getInt("FossilFinds"),
                data.getList("DiscoveredRuins", Tag.TAG_STRING).size(),
                data.getInt("SpecimensRestored"),
                data.getList("SurveyedBiomes", Tag.TAG_STRING).size(),
                surveyedBiomes,
                surveyedBiomeLocations,
                needs.hydration(),
                needs.stamina(),
                needs.temperature(),
                Math.max(0, Math.min(CAMPAIGN_CHAPTERS, data.getInt("CampaignStage"))),
                data.getList("TyrannosaurTrophies", Tag.TAG_STRING).size(),
                data.getInt("DailyContractType"),
                data.getInt("DailyContractProgress"),
                data.getBoolean("DailyContractComplete")
        );
    }

    private static List<String> strings(ListTag tag) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < tag.size(); i++) result.add(tag.getString(i));
        return result;
    }

    private static List<SurveyedBiomeLocation> surveyLocations(ListTag tag) {
        List<SurveyedBiomeLocation> result = new ArrayList<>();
        for (int i = 0; i < tag.size(); i++) {
            CompoundTag entry = tag.getCompound(i);
            String biomeId = entry.getString("Biome");
            String dimensionId = entry.getString("Dimension");
            if (biomeId.isBlank() || dimensionId.isBlank()) continue;
            result.add(new SurveyedBiomeLocation(
                    biomeId, dimensionId,
                    entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z")));
        }
        return result;
    }

    public record SurveyedBiomeLocation(String biomeId, String dimensionId,
                                        int x, int y, int z) {
    }

    public record Species(String id, String name, String group, String habitat, String behaviour, int threat) {
    }

    public record Snapshot(int level, int xpProgress, int totalExperience, int discoveries,
                           int totalSpecies, int hunts, int tracksInspected, long survivalTicks,
                           int researchLevel, int trackingLevel, int huntingLevel, int survivalLevel,
                           int researchXpProgress, int trackingXpProgress, int huntingXpProgress,
                           int survivalXpProgress, List<String> discoveredIds, List<String> trackEvidenceIds,
                           List<String> completedQuests, ExpeditionData.Snapshot expedition,
                           int fossilFinds, int ruinDiscoveries, int specimensRestored,
                           int biomeSurveys, List<String> surveyedBiomes,
                           List<SurveyedBiomeLocation> surveyedBiomeLocations,
                           int hydration, int stamina, int bodyTemperature,
                           int campaignStage, int tyrannosaurTrophies,
                           int dailyContractType, int dailyContractProgress,
                           boolean dailyContractComplete) {
        public Snapshot {
            discoveredIds = List.copyOf(discoveredIds);
            trackEvidenceIds = List.copyOf(trackEvidenceIds);
            completedQuests = List.copyOf(completedQuests);
            surveyedBiomes = List.copyOf(surveyedBiomes);
            surveyedBiomeLocations = List.copyOf(surveyedBiomeLocations);
        }
    }
}
