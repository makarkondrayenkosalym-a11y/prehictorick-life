package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Lightweight, server-authoritative animal spoor and territory system.
 * Footprints are saved as world data and rendered only for nearby clients as
 * short-lived particles; no real blocks are placed or replaced.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WildlifeTracking {
    private static final String DATA_ID = "prehistoric_survival_wildlife_tracking";
    private static final String LAST_X = "prehistoric_survival_track_last_x";
    private static final String LAST_Z = "prehistoric_survival_track_last_z";
    private static final String LAST_POS_SET = "prehistoric_survival_track_pos_set";
    private static final String CURRENT_TERRITORY = "prehistoric_survival_current_territory";
    private static final String LAST_HUNT_ALERT = "prehistoric_survival_last_hunt_alert";
    private static final String PACK_TARGET_MARKER = "prehistoric_survival_pack_shared_target";
    private static final String NEXT_GENERIC_HUNT_ALERT = "prehistoric_survival_next_generic_hunt_alert";

    private static final long TRACK_LIFETIME_TICKS = 24_000L;
    private static final long FRESH_TRACK_TICKS = 1_200L;
    private static final long RECENT_TRACK_TICKS = 6_000L;
    private static final double TRACK_STEP_DISTANCE_SQR = 5.76D;
    private static final int MAX_TRACKS_PER_DIMENSION = 512;
    private static final int MAX_TERRITORIES_PER_DIMENSION = 64;
    private static final int PARTICLE_REFRESH_TICKS = 10;
    private static final int MAX_VISIBLE_TRACKS_PER_PLAYER = 10;

    private static final Set<String> APEX_SPECIES = Set.of(
            "prehistoricfauna:tyrannosaurus",
            "prehistoricfauna:yutyrannus"
    );
    private static final Set<String> PACK_SPECIES = Set.of(
            "prehistoricfauna:allosaurus",
            "prehistoricfauna:ceratosaurus",
            "prehistoricfauna:torvosaurus",
            "prehistoricfauna:sinraptor",
            "prehistoricfauna:yangchuanosaurus",
            "prehistoricfauna:herrerasaurus",
            "prehistoricfauna:postosuchus",
            "prehistoricfauna:saurosuchus",
            "prehistoricfauna:poposaurus",
            "prehistoricfauna:dakotaraptor",
            "prehistoricfauna:velociraptor",
            "prehistoricfauna:byronosaurus",
            "prehistoricfauna:dilong",
            "prehistoricfauna:halszkaraptor",
            "shineals_prehistoric_expansion:utahraptor",
            "shineals_prehistoric_expansion:phorusrhacidae",
            "shineals_prehistoric_expansion:carnotaurus",
            "unusualprehistory:veloci",
            "unusualprehistory:austroraptor"
    );
    private static final Set<String> COORDINATED_PACK_SPECIES = Set.of(
            "prehistoricfauna:dakotaraptor",
            "prehistoricfauna:velociraptor",
            "prehistoricfauna:coelophysis",
            "prehistoricfauna:megapnosaurus",
            "prehistoricfauna:sinraptor",
            "shineals_prehistoric_expansion:utahraptor",
            "unusualprehistory:veloci",
            "unusualprehistory:austroraptor"
    );
    private static final Set<String> SHORELINE_SPECIES = Set.of(
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "alexsmobs:caiman",
            "prehistoricfauna:brachychampsa",
            "prehistoricfauna:calsoyasuchus",
            "shineals_prehistoric_expansion:spinosaurus",
            "unusualprehistory:barinasuchus",
            "unusualprehistory:kaprosuchus",
            "unusualprehistory:hyneria",
            "unusualprehistory:palaeophis",
            "unusualprehistory:ophiodon_ozymandias",
            "unusualprehistory:beelz"
    );
    private static final Set<String> SMALL_SPECIES = Set.of(
            "prehistoricfauna:coelophysis",
            "prehistoricfauna:megapnosaurus",
            "prehistoricfauna:kayentavenator",
            "prehistoricfauna:hesperornithoides",
            "prehistoricfauna:tanycolagreus",
            "prehistoricfauna:macelognathus",
            "prehistoricfauna:dilophosaurus",
            "prehistoricfauna:byronosaurus",
            "prehistoricfauna:dilong"
    );
    private static final Set<String> AQUATIC_SPECIES = Set.of(
            "prehistoricfauna:brachychampsa",
            "prehistoricfauna:calsoyasuchus",
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "alexsmobs:caiman",
            "unearthed_journey:megalodon",
            "unearthed_journey:livyatan"
    );

    private static final Map<String, String> SPECIES_NAMES = Map.ofEntries(
            Map.entry("tyrannosaurus", "Тираннозавр"),
            Map.entry("yutyrannus", "Ютираннус"),
            Map.entry("purussaurus", "Пурусзавр"),
            Map.entry("allosaurus", "Аллозавр"),
            Map.entry("ceratosaurus", "Цератозавр"),
            Map.entry("torvosaurus", "Торвозавр"),
            Map.entry("sinraptor", "Синраптор"),
            Map.entry("yangchuanosaurus", "Янчуанозавр"),
            Map.entry("herrerasaurus", "Эрреразавр"),
            Map.entry("postosuchus", "Постозух"),
            Map.entry("saurosuchus", "Саурозух"),
            Map.entry("poposaurus", "Попозавр"),
            Map.entry("dakotaraptor", "Дакотараптор"),
            Map.entry("velociraptor", "Велоцираптор"),
            Map.entry("alligator", "Аллигатор"),
            Map.entry("caiman", "Кайман"),
            Map.entry("coelophysis", "Целофизис"),
            Map.entry("megapnosaurus", "Мегапнозавр"),
            Map.entry("kayentavenator", "Кайентавенатор"),
            Map.entry("hesperornithoides", "Гесперорнитоид"),
            Map.entry("tanycolagreus", "Таниколагреус"),
            Map.entry("macelognathus", "Мацелогнат"),
            Map.entry("dilophosaurus", "Дилофозавр"),
            Map.entry("brachychampsa", "Брахихампса"),
            Map.entry("calsoyasuchus", "Калсоязух"),
            Map.entry("spinosaurus", "Спинозавр"),
            Map.entry("utahraptor", "Ютараптор"),
            Map.entry("carnotaurus", "Карнотавр"),
            Map.entry("dunkleosteus", "Дунклеостей"),
            Map.entry("barinasuchus", "Бариназух"),
            Map.entry("kaprosuchus", "Капрозух"),
            Map.entry("megalania", "Мегалания"),
            Map.entry("phorusrhacidae", "Фороракос"),
            Map.entry("hyneria", "Гинерия"),
            Map.entry("palaeophis", "Палеофис"),
            Map.entry("austroraptor", "Австрораптор"),
            Map.entry("sludge", "Болотная слизь")
    );

    private static final String[] DIRECTIONS = {
            "на север", "на северо-восток", "на восток", "на юго-восток",
            "на юг", "на юго-запад", "на запад", "на северо-запад"
    };

    private static final Set<Mob> HUNT_GOALS_INSTALLED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private WildlifeTracking() {
    }

    private static String registryId(Mob mob) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return id == null ? "" : id.toString();
    }

    private static boolean isTrackedPredator(String id) {
        if (APEX_SPECIES.contains(id) || PACK_SPECIES.contains(id)
                || SMALL_SPECIES.contains(id) || AQUATIC_SPECIES.contains(id)) return true;
        JournalData.Species species = JournalData.species(id);
        return species != null && species.threat() >= 5;
    }

    private static boolean isCoordinatedPackSpecies(String id) {
        if (COORDINATED_PACK_SPECIES.contains(id)) return true;
        JournalData.Species species = JournalData.species(id);
        if (species == null || species.threat() < 5) return false;
        String path = id.substring(id.indexOf(':') + 1).toLowerCase(java.util.Locale.ROOT);
        return species.group().toLowerCase(java.util.Locale.ROOT).contains("стайный")
                || path.contains("raptor") || path.contains("veloci");
    }

    private static boolean isShorelinePredator(String id) {
        if (SHORELINE_SPECIES.contains(id)) return true;
        JournalData.Species species = JournalData.species(id);
        if (species == null || species.threat() < 5) return false;
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        String habitat = species.habitat().toLowerCase(java.util.Locale.ROOT);
        String path = id.substring(id.indexOf(':') + 1).toLowerCase(java.util.Locale.ROOT);
        return group.contains("вод") || group.contains("мор")
                || habitat.contains("океан") || habitat.contains("река")
                || habitat.contains("болот") || path.contains("spinosaurus")
                || path.contains("palaeophis") || path.contains("ophiodon")
                || path.contains("barinasuchus") || path.contains("kaprosuchus");
    }

    private static boolean isOptionalWildlife(String id) {
        return (id.startsWith("unusualprehistory:")
                || id.startsWith("shineals_prehistoric_expansion:"))
                && JournalData.species(id) != null;
    }

    private static boolean isTrackableWildlife(String id) {
        return isTrackedPredator(id) || isOptionalWildlife(id);
    }

    private static String speciesName(String id) {
        String path = id.substring(id.indexOf(':') + 1);
        String known = SPECIES_NAMES.get(path);
        if (known != null) return known;
        String cleaned = path.replace('_', ' ');
        return cleaned.isEmpty() ? "неизвестный хищник"
                : Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
    }

    private static int territoryRadius(String id) {
        if (APEX_SPECIES.contains(id)) return 76;
        if (PACK_SPECIES.contains(id)) return 52;
        if (AQUATIC_SPECIES.contains(id)) return 60;
        JournalData.Species species = JournalData.species(id);
        if (species == null) return 36;
        if (species.threat() >= 9) return 76;
        if (species.group().toLowerCase(java.util.Locale.ROOT).contains("вод")
                || species.group().toLowerCase(java.util.Locale.ROOT).contains("мор")) return 60;
        return species.threat() >= 6 ? 52 : 36;
    }

    private static TrackingData data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                TrackingData::load, TrackingData::new, DATA_ID);
    }

    @SubscribeEvent
    public static void onPredatorJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;

        String id = registryId(mob);
        boolean predator = isTrackedPredator(id);
        if (!predator && !isOptionalWildlife(id)) return;

        if (predator && HUNT_GOALS_INSTALLED.add(mob)) {
            // Keep native attack goals; only add target acquisition to catalogued predators.
            if (isShorelinePredator(id)) {
                mob.targetSelector.addGoal(3, new ShorelinePlayerTargetGoal(mob));
            } else {
                mob.targetSelector.addGoal(3, new PersistentPlayerTargetGoal(mob));
            }
        }

        if (mob.level() instanceof ServerLevel level) {
            if (predator) {
                TrackingData data = data(level);
                data.ensureTerritory(mob.getUUID(), id, mob.blockPosition(), territoryRadius(id), level.getGameTime());
            }
            mob.getPersistentData().putDouble(LAST_X, mob.getX());
            mob.getPersistentData().putDouble(LAST_Z, mob.getZ());
            mob.getPersistentData().putBoolean(LAST_POS_SET, true);
        }
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || mob.tickCount % 10 != 0 || !mob.isAlive()) return;

        String id = registryId(mob);
        if (!isTrackableWildlife(id) || !(mob.level() instanceof ServerLevel level)) return;
        if (mob.isNoAi() || mob.isPassenger() || mob.isInWaterOrBubble()) return;

        CompoundTag persistent = mob.getPersistentData();
        if (!persistent.getBoolean(LAST_POS_SET)) {
            persistent.putDouble(LAST_X, mob.getX());
            persistent.putDouble(LAST_Z, mob.getZ());
            persistent.putBoolean(LAST_POS_SET, true);
            return;
        }

        double dx = mob.getX() - persistent.getDouble(LAST_X);
        double dz = mob.getZ() - persistent.getDouble(LAST_Z);
        if (dx * dx + dz * dz < TRACK_STEP_DISTANCE_SQR) return;

        BlockPos feet = findGroundPosition(level, mob);
        if (feet != null) {
            int direction = directionIndex(dx, dz);
            data(level).addTrack(new AnimalTrack(
                    mob.getUUID(), id, feet, level.getGameTime(), direction));
        }

        persistent.putDouble(LAST_X, mob.getX());
        persistent.putDouble(LAST_Z, mob.getZ());
    }

    private static BlockPos findGroundPosition(ServerLevel level, Mob mob) {
        BlockPos feet = BlockPos.containing(mob.getX(), mob.getY(), mob.getZ());
        for (int drop = 0; drop <= 3; drop++) {
            BlockPos candidate = feet.below(drop);
            BlockPos ground = candidate.below();
            if (!level.hasChunkAt(ground)) return null;
            BlockState groundState = level.getBlockState(ground);
            if (groundState.getFluidState().isEmpty()
                    && groundState.isFaceSturdy(level, ground, Direction.UP)) {
                return candidate.immutable();
            }
        }
        return null;
    }

    private static int directionIndex(double dx, double dz) {
        double angle = Math.atan2(dx, -dz);
        return Math.floorMod((int) Math.round(angle / (Math.PI / 4.0D)), 8);
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()
                || player.tickCount % 20 != 0 || !(player.level() instanceof ServerLevel level)) return;

        TrackingData data = data(level);
        String previousId = player.getPersistentData().getString(CURRENT_TERRITORY);
        Territory previous = data.territoryById(previousId);
        Territory current = previous != null && previous.contains(player.blockPosition())
                ? previous : data.territoryAt(player.blockPosition());

        if (current == null) {
            player.getPersistentData().remove(CURRENT_TERRITORY);
            return;
        }

        // Saved territory records can outlive an unloaded / despawned mob.
        // Never tell the player a predator is guarding the area unless its owner
        // is actually loaded, alive and within the territory's immediate vicinity.
        if (!(level.getEntity(current.ownerId) instanceof Mob owner)
                || !owner.isAlive() || owner.level() != level
                || owner.distanceToSqr(player) > (current.radius + 12.0D) * (current.radius + 12.0D)) {
            player.getPersistentData().remove(CURRENT_TERRITORY);
            return;
        }

        String currentId = current.ownerId.toString();
        if (currentId.equals(previousId)) return;

        player.getPersistentData().putString(CURRENT_TERRITORY, currentId);
        player.sendSystemMessage(Component.literal(
                "Поблизости держится " + speciesName(registryId(owner))
                        + ". Следите за звуками, следами и направлением ветра."));
        player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.AMBIENT, 0.45F, 0.75F);
    }

    @SubscribeEvent
    public static void onHuntTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !(event.getNewTarget() instanceof Player player)
                || player.isCreative() || player.isSpectator()) return;

        String id = registryId(mob);
        if (!isTrackedPredator(id) || !(mob.level() instanceof ServerLevel level)) return;

        CompoundTag persistent = mob.getPersistentData();
        if (persistent.getBoolean(PACK_TARGET_MARKER)) {
            persistent.remove(PACK_TARGET_MARKER);
            return;
        }

        String targetId = player.getUUID().toString();
        if (targetId.equals(persistent.getString(LAST_HUNT_ALERT))) return;
        persistent.putString(LAST_HUNT_ALERT, targetId);

        if (isCoordinatedPackSpecies(id)) {
            alertNearbyPackMembers(mob, player, id, level);
        }

        long now = level.getGameTime();
        long nextAlert = player.getPersistentData().getLong(NEXT_GENERIC_HUNT_ALERT);
        if (now >= nextAlert) {
            player.getPersistentData().putLong(NEXT_GENERIC_HUNT_ALERT, now + 2_400L);
            if (level.random.nextInt(100) < 25) {
                player.sendSystemMessage(Component.literal("На вас начали охоту..."));
            }
        }
    }

    private static void alertNearbyPackMembers(Mob hunter, Player player, String speciesId, ServerLevel level) {
        String targetId = player.getUUID().toString();
        AABB searchArea = hunter.getBoundingBox().inflate(34.0D);
        int alerted = 0;

        for (Mob packMember : level.getEntitiesOfClass(Mob.class, searchArea,
                candidate -> candidate != hunter && candidate.isAlive()
                        && speciesId.equals(registryId(candidate))
                        && candidate.getTarget() == null)) {
            CompoundTag memberData = packMember.getPersistentData();
            if (targetId.equals(memberData.getString(LAST_HUNT_ALERT))) continue;

            memberData.putString(LAST_HUNT_ALERT, targetId);
            memberData.putBoolean(PACK_TARGET_MARKER, true);
            packMember.setTarget(player);
            if (++alerted >= 3) break;
        }
    }

    @SubscribeEvent
    public static void onPredatorDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !(mob.level() instanceof ServerLevel level)) return;
        if (!isTrackedPredator(registryId(mob))) return;
        data(level).removeTerritory(mob.getUUID());
    }

    @SubscribeEvent
    public static void inspectTracks(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown()
                || !(event.getEntity().level() instanceof ServerLevel level)) return;

        TrackingData data = data(level);
        int trackingLevel = event.getEntity() instanceof ServerPlayer serverPlayer
                ? JournalData.skillLevel(serverPlayer, "TrackingExperience") : 1;
        double inspectionRadius = 2.5D + Math.min(3.0D, Math.max(0, trackingLevel - 1) * 0.25D);
        AnimalTrack track = data.nearestTrack(event.getPos(), level.getGameTime(), inspectionRadius);
        if (track == null) return;
        if (event.getEntity() instanceof ServerPlayer journalPlayer) {
            JournalData.registerTrackInspection(journalPlayer);
        }

        long age = Math.max(0L, level.getGameTime() - track.createdAt);
        String ageText = age < FRESH_TRACK_TICKS ? "очень свежие"
                : age < RECENT_TRACK_TICKS ? "свежие" : "старые";
        long minutesAgo = Math.max(1L, age / 1_200L);

        event.getEntity().sendSystemMessage(Component.literal(
                "Следы: " + speciesName(track.speciesId)));
        event.getEntity().sendSystemMessage(Component.literal(
                "Возраст: " + ageText + " (примерно " + minutesAgo + " мин. назад)."));
        event.getEntity().sendSystemMessage(Component.literal(
                "Направление движения: " + DIRECTIONS[Math.floorMod(track.direction, 8)] + "."));

        Territory territory = data.territoryById(track.ownerId.toString());
        if (territory != null && territory.contains(event.getPos())) {
            event.getEntity().sendSystemMessage(Component.literal(
                    "Вы находитесь внутри территории этого хищника. Радиус опасной зоны около "
                            + territory.radius + " блоков."));
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        TrackingData data = data(level);

        if (now % 200L == 0L) data.prune(now);
        if (now % PARTICLE_REFRESH_TICKS == 0L) renderNearbyTracks(level, data, now);
    }

    private static void renderNearbyTracks(ServerLevel level, TrackingData data, long now) {
        List<AnimalTrack> tracks = data.tracks;
        if (tracks.isEmpty()) return;

        for (ServerPlayer player : level.players()) {
            int shown = 0;
            for (int i = tracks.size() - 1; i >= 0 && shown < MAX_VISIBLE_TRACKS_PER_PLAYER; i--) {
                AnimalTrack track = tracks.get(i);
                if (now - track.createdAt >= TRACK_LIFETIME_TICKS) continue;

                double x = track.position.getX() + 0.5D;
                double y = track.position.getY() + 0.035D;
                double z = track.position.getZ() + 0.5D;
                double dx = x - player.getX();
                double dz = z - player.getZ();
                if (dx * dx + dz * dz > 40.0D * 40.0D) continue;

                long age = now - track.createdAt;
                DustParticleOptions dust = age < RECENT_TRACK_TICKS
                        ? new DustParticleOptions(new Vector3f(0.48F, 0.24F, 0.13F), 0.62F)
                        : new DustParticleOptions(new Vector3f(0.30F, 0.27F, 0.22F), 0.48F);

                double angle = track.direction * (Math.PI / 4.0D);
                double sideX = Math.cos(angle) * 0.16D;
                double sideZ = Math.sin(angle) * 0.16D;
                double forwardX = Math.sin(angle) * 0.11D;
                double forwardZ = -Math.cos(angle) * 0.11D;

                level.sendParticles(player, dust, false, x - sideX, y, z - sideZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                level.sendParticles(player, dust, false, x + sideX, y, z + sideZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                level.sendParticles(player, dust, false, x + forwardX, y, z + forwardZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                shown++;
            }
        }
    }

    private static boolean isNearWater(Level level, BlockPos center, int radius) {
        BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
        int step = 4;
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                if (dx * dx + dz * dz > radius * radius) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    sample.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.hasChunkAt(sample) && level.getFluidState(sample).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static final class ShorelinePlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final Mob predator;
        private int unseenTicks;
        private int nextWaterCheckTick = Integer.MIN_VALUE;
        private boolean targetNearWater;
        private boolean predatorNearWater;

        private ShorelinePlayerTargetGoal(Mob predator) {
            super(predator, Player.class, 10, true, false,
                    entity -> entity instanceof Player target
                            && !target.isCreative() && !target.isSpectator()
                            && isNearWater(target.level(), target.blockPosition(), 16)
                            && isNearWater(predator.level(), predator.blockPosition(), 22));
            this.predator = predator;
        }

        @Override
        public boolean canUse() {
            unseenTicks = 0;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (!(predator.getTarget() instanceof Player target)
                    || !target.isAlive() || target.isCreative() || target.isSpectator()
                    || target.level() != predator.level()) return false;
            if (predator.distanceToSqr(target) > 40.0D * 40.0D) return false;
            if (predator.tickCount >= nextWaterCheckTick) {
                targetNearWater = isNearWater(target.level(), target.blockPosition(), 18);
                predatorNearWater = isNearWater(predator.level(), predator.blockPosition(), 24);
                nextWaterCheckTick = predator.tickCount + 10;
            }
            if (!targetNearWater || !predatorNearWater) return false;

            if (predator.hasLineOfSight(target)) unseenTicks = 0;
            else unseenTicks++;
            return unseenTicks <= 100;
        }

        @Override
        public void stop() {
            super.stop();
            unseenTicks = 0;
            nextWaterCheckTick = Integer.MIN_VALUE;
        }
    }

    private static final class PersistentPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final Mob predator;
        private int unseenTicks;

        private PersistentPlayerTargetGoal(Mob predator) {
            super(predator, Player.class, 10, true, false,
                    entity -> entity instanceof Player target
                            && !target.isCreative() && !target.isSpectator());
            this.predator = predator;
        }

        @Override
        public boolean canUse() {
            unseenTicks = 0;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (!(predator.getTarget() instanceof Player target)
                    || !target.isAlive() || target.isCreative() || target.isSpectator()
                    || target.level() != predator.level()) return false;

            if (predator.hasLineOfSight(target)) {
                unseenTicks = 0;
            } else {
                unseenTicks++;
            }

            double followRange = predator.getAttributeValue(Attributes.FOLLOW_RANGE);
            boolean coordinatedPack = COORDINATED_PACK_SPECIES.contains(registryId(predator));
            double memoryDistance = coordinatedPack
                    ? Math.min(80.0D, Math.max(28.0D, followRange * 1.35D))
                    : Math.min(68.0D, Math.max(24.0D, followRange * 1.30D));
            int memoryTicks = coordinatedPack ? 220 : 170;
            return unseenTicks <= memoryTicks
                    && predator.distanceToSqr(target) <= memoryDistance * memoryDistance;
        }

        @Override
        public void stop() {
            super.stop();
            unseenTicks = 0;
        }
    }

    private static final class AnimalTrack {
        private final UUID ownerId;
        private final String speciesId;
        private final BlockPos position;
        private final long createdAt;
        private final int direction;

        private AnimalTrack(UUID ownerId, String speciesId, BlockPos position, long createdAt, int direction) {
            this.ownerId = ownerId;
            this.speciesId = speciesId;
            this.position = position.immutable();
            this.createdAt = createdAt;
            this.direction = direction;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Owner", ownerId);
            tag.putString("Species", speciesId);
            tag.putLong("Pos", position.asLong());
            tag.putLong("CreatedAt", createdAt);
            tag.putInt("Direction", direction);
            return tag;
        }

        private static AnimalTrack load(CompoundTag tag) {
            return new AnimalTrack(tag.getUUID("Owner"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Pos")), tag.getLong("CreatedAt"),
                    Math.floorMod(tag.getInt("Direction"), 8));
        }
    }

    private static final class Territory {
        private final UUID ownerId;
        private final String speciesId;
        private final BlockPos center;
        private final int radius;
        private final long createdAt;

        private Territory(UUID ownerId, String speciesId, BlockPos center, int radius, long createdAt) {
            this.ownerId = ownerId;
            this.speciesId = speciesId;
            this.center = center.immutable();
            this.radius = radius;
            this.createdAt = createdAt;
        }

        private boolean contains(BlockPos pos) {
            long dx = (long) pos.getX() - center.getX();
            long dz = (long) pos.getZ() - center.getZ();
            return dx * dx + dz * dz <= (long) radius * radius
                    && Math.abs(pos.getY() - center.getY()) <= 48;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Owner", ownerId);
            tag.putString("Species", speciesId);
            tag.putLong("Center", center.asLong());
            tag.putInt("Radius", radius);
            tag.putLong("CreatedAt", createdAt);
            return tag;
        }

        private static Territory load(CompoundTag tag) {
            return new Territory(tag.getUUID("Owner"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Center")), Math.max(16, tag.getInt("Radius")),
                    tag.getLong("CreatedAt"));
        }
    }

    private static final class TrackingData extends SavedData {
        private final List<AnimalTrack> tracks = new ArrayList<>();
        private final List<Territory> territories = new ArrayList<>();

        private static TrackingData load(CompoundTag tag) {
            TrackingData data = new TrackingData();
            if (tag.contains("Tracks", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Tracks", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag item = list.getCompound(i);
                    if (item.hasUUID("Owner") && item.contains("Species", Tag.TAG_STRING)) {
                        data.tracks.add(AnimalTrack.load(item));
                    }
                }
            }
            if (tag.contains("Territories", Tag.TAG_LIST)) {
                ListTag list = tag.getList("Territories", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag item = list.getCompound(i);
                    if (item.hasUUID("Owner") && item.contains("Species", Tag.TAG_STRING)) {
                        data.territories.add(Territory.load(item));
                    }
                }
            }
            while (data.tracks.size() > MAX_TRACKS_PER_DIMENSION) data.tracks.remove(0);
            while (data.territories.size() > MAX_TERRITORIES_PER_DIMENSION) data.territories.remove(0);
            return data;
        }

        private void ensureTerritory(UUID ownerId, String speciesId, BlockPos center, int radius, long now) {
            if (territoryById(ownerId.toString()) != null) return;
            territories.add(new Territory(ownerId, speciesId, center, radius, now));
            while (territories.size() > MAX_TERRITORIES_PER_DIMENSION) territories.remove(0);
            setDirty();
        }

        private void addTrack(AnimalTrack track) {
            for (int i = tracks.size() - 1; i >= 0; i--) {
                AnimalTrack old = tracks.get(i);
                if (old.ownerId.equals(track.ownerId)
                        && track.createdAt - old.createdAt < 600L
                        && old.position.distSqr(track.position) < 9.0D) return;
            }
            tracks.add(track);
            while (tracks.size() > MAX_TRACKS_PER_DIMENSION) tracks.remove(0);
            setDirty();
        }

        private AnimalTrack nearestTrack(BlockPos clicked, long now, double inspectionRadius) {
            AnimalTrack best = null;
            double bestDistance = inspectionRadius * inspectionRadius;
            for (int i = tracks.size() - 1; i >= 0; i--) {
                AnimalTrack track = tracks.get(i);
                if (now - track.createdAt >= TRACK_LIFETIME_TICKS
                        || Math.abs(track.position.getY() - clicked.getY()) > 2) continue;
                double dx = track.position.getX() - clicked.getX();
                double dz = track.position.getZ() - clicked.getZ();
                double distance = dx * dx + dz * dz;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = track;
                }
            }
            return best;
        }

        private Territory territoryById(String ownerId) {
            if (ownerId == null || ownerId.isEmpty()) return null;
            for (Territory territory : territories) {
                if (territory.ownerId.toString().equals(ownerId)) return territory;
            }
            return null;
        }

        private Territory territoryAt(BlockPos pos) {
            Territory best = null;
            double bestDistance = Double.MAX_VALUE;
            for (Territory territory : territories) {
                if (!territory.contains(pos)) continue;
                double dx = pos.getX() - territory.center.getX();
                double dz = pos.getZ() - territory.center.getZ();
                double distance = dx * dx + dz * dz;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = territory;
                }
            }
            return best;
        }

        private void removeTerritory(UUID ownerId) {
            if (territories.removeIf(territory -> territory.ownerId.equals(ownerId))) setDirty();
        }

        private void prune(long now) {
            boolean changed = tracks.removeIf(track -> now - track.createdAt >= TRACK_LIFETIME_TICKS);
            if (changed) setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag trackList = new ListTag();
            for (AnimalTrack track : tracks) trackList.add(track.save());
            tag.put("Tracks", trackList);

            ListTag territoryList = new ListTag();
            for (Territory territory : territories) territoryList.add(territory.save());
            tag.put("Territories", territoryList);
            return tag;
        }
    }
}
