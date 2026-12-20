package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-authoritative field journal, discovery, quest and skill progress.
 * All player progress is stored in the player's persistent NBT.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalData {
    private static final String ROOT = "prehistoric_survival_field_journal";
    private static final long QUEST_SURVIVAL_TICKS = 24_000L;
    private static final long SURVIVAL_REWARD_INTERVAL = 1_200L;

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
            new Species("prehistoricfauna:brachychampsa", "Брахихампса", "Водный хищник", "Реки, болота и берега", "Засадный хищник у воды.", 5),
            new Species("prehistoricfauna:calsoyasuchus", "Калсоязух", "Водный хищник", "Реки, заболоченные берега", "Охотится возле воды и укрытий.", 4),
            new Species("unearthed_journey:purussaurus", "Пурусзавр", "Водный хищник", "Тёплые реки, болота и лагуны", "Гигантский крокодиловый хищник; не подходи к берегу без осторожности.", 9),
            new Species("unearthed_journey:alligator", "Аллигатор", "Водный хищник", "Болота и тихие водоёмы", "Скрывается у воды и атакует внезапно.", 4),
            new Species("unearthed_journey:megalodon", "Мегалодон", "Морской хищник", "Глубокие океаны", "Морской хищник, опасен в открытой воде.", 10),
            new Species("unearthed_journey:livyatan", "Ливьятан", "Морской хищник", "Открытые океаны", "Крупный морской хищник.", 9),
            new Species("alexsmobs:bison", "Бизон", "Крупное современное травоядное", "Луга, равнины и снежные равнины", "Крупное животное. Может атаковать, если подойти слишком близко.", 2),
            new Species("alexsmobs:caiman", "Кайман", "Болотный хищник", "Мангровые болота, тёплые реки и мелководье", "Небольшой бронированный крокодил. Не путай спокойствие с безопасностью.", 3),
            new Species("alexsmobs:catfish", "Сом", "Водная рыба", "Реки, болота и мангровые заросли", "Донная рыба. В болотах встречаются особенно крупные особи.", 1)
    );

    private JournalData() {
    }

    public static List<Species> species() {
        return SPECIES;
    }

    public static Species species(String id) {
        for (Species species : SPECIES) {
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

    private static void updateQuests(ServerPlayer player, CompoundTag data) {
        int discoveries = data.getInt("Discoveries");
        int hunts = data.getInt("Hunts");
        int tracks = data.getInt("TracksInspected");
        long survival = data.getLong("SurvivalTicks");

        if (discoveries >= 1) completeQuest(player, data, "first_observation", "Первое наблюдение", 25);
        if (discoveries >= 5) completeQuest(player, data, "five_species", "Каталог исследователя", 60);
        if (hunts >= 1) completeQuest(player, data, "first_hunt", "Первый трофей", 35);
        if (hunts >= 5) completeQuest(player, data, "seasoned_hunter", "Опытный охотник", 90);
        if (hunts >= 12) completeQuest(player, data, "veteran_hunter", "Ветеран охоты", 180);
        if (tracks >= 3) completeQuest(player, data, "three_tracks", "Следопыт", 40);
        if (survival >= QUEST_SURVIVAL_TICKS) completeQuest(player, data, "one_day", "Первые сутки в дикой природе", 50);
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
        addExperience(data, 20, 30, "ResearchExperience");
        player.sendSystemMessage(Component.literal("Новая запись в полевом журнале: " + species.name()));
        JournalNetwork.sendDiscoveryToast(player, species.name(), species.group(), species.habitat());
        updateQuests(player, data);
    }

    public static void registerTrackInspection(ServerPlayer player) {
        CompoundTag data = data(player);
        long now = player.level().getGameTime();
        long lastReward = data.getLong("LastTrackExperienceTick");
        if (now - lastReward < 100L) return;
        data.putLong("LastTrackExperienceTick", now);
        data.putInt("TracksInspected", data.getInt("TracksInspected") + 1);
        addExperience(data, 5, 15, "TrackingExperience");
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
        updateQuests(player, data);
        ExpeditionData.recordSurvival(player, 20L);
    }

    private static int observationRange(ServerPlayer player) {
        return 22 + Math.min(8, Math.max(0, (skillLevel(player, "ResearchExperience") - 1) / 2));
    }

    private static double observationRange(ServerLevel level, Mob mob) {
        // The entity's bounding box only provides the broad-phase search; each
        // player is checked against their own research skill in the predicate.
        return 30.0D;
    }

    @SubscribeEvent
    public static void onObserveCreature(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !mob.isAlive() || mob.tickCount % 40 != 0
                || !(mob.level() instanceof ServerLevel level)) return;

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null || species(id.toString()) == null) return;

        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class,
                mob.getBoundingBox().inflate(observationRange(level, mob)),
                candidate -> candidate.isAlive() && candidate.hasLineOfSight(mob)
                        && candidate.distanceToSqr(mob) <= observationRange(candidate) * observationRange(candidate))) {
            discover(player, id.toString());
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

        if (species.threat() > 4 && !HuntingProgression.hasPermit(player, species)) {
            return;
        }
        CompoundTag data = data(player);
        data.putInt("Hunts", data.getInt("Hunts") + 1);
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

    public static void grantExpeditionExperience(ServerPlayer player, int amount) {
        if (amount <= 0) return;
        CompoundTag data = data(player);
        addExperience(data, amount, Math.max(1, amount / 3), "ResearchExperience");
        player.sendSystemMessage(Component.literal(
                "Награда общей экспедиции: +" + amount + " опыта."));
    }

    public static Snapshot snapshot(ServerPlayer player) {
        CompoundTag data = data(player);
        List<String> discovered = strings(data.getList("Discovered", Tag.TAG_STRING));
        List<String> completed = strings(data.getList("CompletedQuests", Tag.TAG_STRING));
        ExpeditionData.Snapshot expedition = ExpeditionData.snapshot(player);
        SurvivalNeeds.Stats needs = SurvivalNeeds.snapshot(player);
        int experience = data.getInt("Experience");
        return new Snapshot(
                1 + experience / 100,
                experience % 100,
                experience,
                data.getInt("Discoveries"),
                SPECIES.size(),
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
                completed,
                expedition,
                needs.hydration(),
                needs.stamina(),
                needs.temperature()
        );
    }

    private static List<String> strings(ListTag tag) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < tag.size(); i++) result.add(tag.getString(i));
        return result;
    }

    public record Species(String id, String name, String group, String habitat, String behaviour, int threat) {
    }

    public record Snapshot(int level, int xpProgress, int totalExperience, int discoveries,
                           int totalSpecies, int hunts, int tracksInspected, long survivalTicks,
                           int researchLevel, int trackingLevel, int huntingLevel, int survivalLevel,
                           int researchXpProgress, int trackingXpProgress, int huntingXpProgress,
                           int survivalXpProgress, List<String> discoveredIds, List<String> completedQuests,
                           ExpeditionData.Snapshot expedition, int hydration, int stamina,
                           int bodyTemperature) {
        public Snapshot {
            discoveredIds = List.copyOf(discoveredIds);
            completedQuests = List.copyOf(completedQuests);
        }
    }
}
