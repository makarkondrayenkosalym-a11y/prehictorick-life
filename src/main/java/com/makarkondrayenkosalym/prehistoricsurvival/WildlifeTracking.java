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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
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
    private static final String LAST_TRACK_TICK = "prehistoric_survival_last_track_tick";
    private static final String BLEEDING_UNTIL = "prehistoric_survival_bleeding_until";
    private static final String CURRENT_TERRITORY = "prehistoric_survival_current_territory";
    private static final String LAST_HUNT_ALERT = "prehistoric_survival_last_hunt_alert";
    private static final String PACK_TARGET_MARKER = "prehistoric_survival_pack_shared_target";
    private static final String NEXT_GENERIC_HUNT_ALERT = "prehistoric_survival_next_generic_hunt_alert";
    private static final String NEXT_NEARBY_GROWL = "prehistoric_survival_next_nearby_growl";
    private static final String PREDATOR_NEXT_GROWL = "prehistoric_survival_predator_next_growl";

    private static final long TRACK_LIFETIME_TICKS = 24_000L;
    private static final long FRESH_TRACK_TICKS = 1_200L;
    private static final long RECENT_TRACK_TICKS = 9_000L;
    private static final long BLEEDING_TRACK_DURATION_TICKS = 1_800L;
    private static final long TRAIL_LOOKBACK_TICKS = 9_000L;
    private static final double TRACK_STEP_DISTANCE_SQR = 2.25D;
    private static final int MAX_TRACKS_PER_DIMENSION = 512;
    private static final int MAX_TERRITORIES_PER_DIMENSION = 64;
    private static final int PARTICLE_REFRESH_TICKS = 10;
    private static final int MAX_VISIBLE_TRACKS_PER_PLAYER = 24;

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

    public static boolean isTrackedPredator(String id) {
        if (APEX_SPECIES.contains(id) || PACK_SPECIES.contains(id)
                || SMALL_SPECIES.contains(id) || AQUATIC_SPECIES.contains(id)) return true;

        // Use the journal's ecological role instead of an arbitrary threat
        // threshold. Otherwise PF predators such as Dilophosaurus, Ceratosaurus
        // and Sinraptor are catalogued but never receive predator tracking,
        // territory warnings or player-acquisition goals.
        JournalData.Species species = JournalData.species(id);
        if (species == null) return false;
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        return group.contains("хищ") || group.contains("опас")
                || group.contains("агрессив") || group.contains("predator")
                || group.contains("carnivore");
    }

    private static boolean isCatalogueSpecies(String id) {
        return JournalData.species(id) != null;
    }

    private static boolean isTrackableWildlife(String id) {
        return isTrackedPredator(id) || isCatalogueSpecies(id);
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
        return 36;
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
        if (!predator && !isCatalogueSpecies(id)) return;

        if (predator && HUNT_GOALS_INSTALLED.add(mob)) {
            // Expand player awareness by threat tier. This also improves the
            // existing prey-selection goal, which uses the same follow-range
            // attribute, without replacing the source mod's native attack AI.
            JournalData.Species record = JournalData.species(id);
            int threat = record == null ? 3 : record.threat();
            double desiredFollowRange = threat >= 9 ? 48.0D
                    : threat >= 7 ? 42.0D
                    : threat >= 5 ? 35.0D : 28.0D;
            var followRange = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (followRange != null) {
                followRange.setBaseValue(Math.max(followRange.getBaseValue(), desiredFollowRange));
            }

            // Unusual Prehistory's Megalania has unreliable native player pursuit; add a direct chase.
            if ("unusualprehistory:megalania".equals(id)) {
                if (followRange != null) followRange.setBaseValue(Math.max(followRange.getBaseValue(), 48.0D));
                mob.targetSelector.addGoal(1, new PersistentPlayerTargetGoal(mob, 5));
                if (mob instanceof PathfinderMob pathfinderMob) {
                    pathfinderMob.goalSelector.addGoal(1, new MeleeAttackGoal(pathfinderMob, 1.18D, false));
                }
            } else if (SHORELINE_SPECIES.contains(id)) {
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
    public static void onWildlifeHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !mob.isAlive() || event.getAmount() < 1.5F
                || !(mob.level() instanceof ServerLevel level)
                || !isTrackableWildlife(registryId(mob))) return;

        if (event.getSource().getEntity() == null && event.getSource().getDirectEntity() == null) return;
        mob.getPersistentData().putLong(BLEEDING_UNTIL,
                level.getGameTime() + BLEEDING_TRACK_DURATION_TICKS);
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || mob.tickCount % 10 != 0 || !mob.isAlive()) return;

        String id = registryId(mob);
        if (!isTrackableWildlife(id) || !(mob.level() instanceof ServerLevel level)) return;
        if (mob.isNoAi() || mob.isPassenger() || mob.isInWaterOrBubble()) return;

        CompoundTag persistent = mob.getPersistentData();
        long now = level.getGameTime();
        if (persistent.contains(LAST_TRACK_TICK)
                && now - persistent.getLong(LAST_TRACK_TICK) < 80L) return;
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
            BlockState ground = level.getBlockState(feet.below());
            int surface = surfaceClass(ground);
            float bodyWidth = (float) Math.max(0.35D, Math.min(3.2D, mob.getBbWidth()));
            int sizeTier = WildlifeBodyProfile.sizeTier(mob);
            // Hard rock rarely preserves a visible footprint. Large animals leave
            // occasional scuffs; small animals usually leave no readable mark.
            boolean readableOnRock = surface != 2
                    || (bodyWidth >= 1.6F
                    ? level.random.nextInt(3) == 0
                    : level.random.nextInt(5) == 0);
            if (readableOnRock) {
                int direction = directionIndex(dx, dz);
                boolean blood = persistent.getLong(BLEEDING_UNTIL) > now;
                if (data(level).addTrack(new AnimalTrack(
                        mob.getUUID(), id, feet, now, direction, bodyWidth, sizeTier, surface, blood))) {
                    persistent.putLong(LAST_TRACK_TICK, now);
                }
            }
        }

        persistent.putDouble(LAST_X, mob.getX());
        persistent.putDouble(LAST_Z, mob.getZ());
    }

    private static BlockPos findGroundPosition(ServerLevel level, Mob mob) {
        BlockPos feet = BlockPos.containing(mob.getX(), mob.getY(), mob.getZ());
        for (int drop = 0; drop <= 3; drop++) {
            BlockPos candidate = feet.below(drop);
            BlockPos ground = candidate.below();
            if (!level.hasChunkAt(candidate) || !level.hasChunkAt(ground)) return null;
            BlockState groundState = level.getBlockState(ground);
            if (groundState.getFluidState().isEmpty()
                    && groundState.isFaceSturdy(level, ground, Direction.UP)) {
                return candidate.immutable();
            }
        }
        return null;
    }

    private static int surfaceClass(BlockState state) {
        if (state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)) return 3;
        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM) || state.is(Blocks.MUD) || state.is(Blocks.CLAY)) {
            return 0;
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.GRANITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE) || state.is(Blocks.DEEPSLATE)) return 2;
        return 1;
    }

    private static String surfaceName(int surface) {
        return switch (surface) {
            case 0 -> "мягкая почва или песок";
            case 2 -> "твёрдый камень";
            case 3 -> "снег";
            default -> "обычный грунт";
        };
    }

    private static String surfaceQuality(int surface) {
        return surface == 2 ? "слабый отпечаток или царапина"
                : surface == 3 || surface == 0 ? "чёткий отпечаток" : "обычный отпечаток";
    }

    private static String sizeName(float width) {
        if (width < 0.85F) return "маленький";
        if (width < 1.65F) return "средний";
        if (width < 2.5F) return "крупный";
        return "очень крупный";
    }

    private static long trackLifetime(AnimalTrack track, ServerLevel level) {
        long lifetime = switch (track.surface) {
            case 2 -> 9_000L;
            case 3 -> 16_000L;
            case 0 -> 20_000L;
            default -> TRACK_LIFETIME_TICKS;
        };
        if (track.surface != 2 && level.isRainingAt(track.position)) lifetime /= 2L;
        return lifetime;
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
        playNearbyPredatorWarning(player, level);
        WildlifeScent.tick(player, level);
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
        // Keep the species unidentified; let positional calls, footsteps and spoor
        // give the player clues instead of printing the predator's name.
        if (level.random.nextInt(100) < 24) {
            String[] clues = {
                    "Птицы внезапно смолкли. В зарослях что-то движется.",
                    "Ветер приносит резкий звериный запах. Стоит осмотреться.",
                    "Где-то рядом хрустят ветки, но источник не виден.",
                    "Из чащи доносится глухой звук. Направление пока неясно."
            };
            player.displayClientMessage(Component.literal(
                    clues[level.random.nextInt(clues.length)]), true);
        }
    }

    /**
     * Nearby predators give an occasional low growl before they are visible or
     * have committed to an attack. The sound comes from a nearby entity position,
     * is rate-limited per player and predator, and never reveals its species.
     */
    private static void playNearbyPredatorWarning(Player player, ServerLevel level) {
        if (player.isCreative() || player.isSpectator()) return;
        long now = level.getGameTime();
        CompoundTag playerData = player.getPersistentData();
        if (now < playerData.getLong(NEXT_NEARBY_GROWL)) return;

        Mob nearest = null;
        double nearestDistance = 26.0D * 26.0D;
        AABB search = player.getBoundingBox().inflate(26.0D, 12.0D, 26.0D);
        for (Mob candidate : level.getEntitiesOfClass(Mob.class, search,
                mob -> mob != null && mob.isAlive() && !mob.isNoAi()
                        && !mob.isInWaterOrBubble() && isTrackedPredator(registryId(mob)))) {
            double distance = candidate.distanceToSqr(player);
            if (distance < 4.0D || distance >= nearestDistance) continue;
            nearest = candidate;
            nearestDistance = distance;
        }
        if (nearest == null) return;

        CompoundTag predatorData = nearest.getPersistentData();
        if (now < predatorData.getLong(PREDATOR_NEXT_GROWL)) {
            playerData.putLong(NEXT_NEARBY_GROWL, now + 60L);
            return;
        }
        if (level.random.nextInt(100) >= 60) {
            playerData.putLong(NEXT_NEARBY_GROWL, now + 80L);
            return;
        }

        JournalData.Species record = JournalData.species(registryId(nearest));
        int threat = record == null ? 3 : record.threat();
        float pitch = threat >= 7
                ? 0.62F + level.random.nextFloat() * 0.16F
                : 0.72F + level.random.nextFloat() * 0.18F;
        if (threat >= 6) {
            level.playSound(null, nearest.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.HOSTILE, 1.35F, pitch);
        } else {
            level.playSound(null, nearest.blockPosition(), SoundEvents.WOLF_GROWL,
                    SoundSource.HOSTILE, 1.30F, pitch);
        }

        predatorData.putLong(PREDATOR_NEXT_GROWL, now + 160L + level.random.nextInt(120));
        playerData.putLong(NEXT_NEARBY_GROWL, now + 220L + level.random.nextInt(180));
        if (level.random.nextInt(100) < 40) {
            player.displayClientMessage(Component.literal(
                    "Неподалёку раздаётся низкое рычание..."), true);
        }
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

        if (COORDINATED_PACK_SPECIES.contains(id)) {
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
        AnimalTrack track = data.nearestTrack(event.getPos(), level, level.getGameTime(), inspectionRadius);
        if (track == null) return;
        if (event.getEntity() instanceof ServerPlayer journalPlayer) {
            JournalData.registerTrackInspection(journalPlayer, track.speciesId);
        }

        long age = Math.max(0L, level.getGameTime() - track.createdAt);
        String ageText = age < FRESH_TRACK_TICKS ? "очень свежие"
                : age < RECENT_TRACK_TICKS ? "свежие" : "старые";
        long minutesAgo = Math.max(1L, age / 1_200L);

        String size = track.sizeTier <= 2 ? "маленький"
                : track.sizeTier == 3 ? "средний" : "крупный";
        int trackingLevel = event.getEntity() instanceof ServerPlayer serverPlayer
                ? JournalData.skillLevel(serverPlayer, "TrackingExperience") : 1;
        String identification = trackIdentification(event.getEntity(), track.speciesId, trackingLevel);
        // Early trackers learn the animal group first; journal knowledge or field
        // experience is needed to identify an unfamiliar species precisely.
        event.getEntity().displayClientMessage(Component.literal(
                "След: " + identification + " • " + ageText
                        + " (около " + minutesAgo + " мин.) • размер: " + size), false);
        event.getEntity().displayClientMessage(Component.literal(
                "Направление: " + DIRECTIONS[Math.floorMod(track.direction, 8)]
                        + " • отпечаток: " + sizeName(track.bodyWidth)), false);
        event.getEntity().displayClientMessage(Component.literal(
                "Поверхность: " + surfaceName(track.surface) + " — "
                        + surfaceQuality(track.surface)), false);
        int trailCount = data.trailCount(track.ownerId, track.position, level.getGameTime(), 28.0D);
        if (trailCount > 1) event.getEntity().displayClientMessage(
                Component.literal("Цепочка следов: " + trailCount), false);
        if (track.blood) event.getEntity().displayClientMessage(
                Component.literal("Кровь: животное ранено."), false);
        Territory territory = data.territoryById(track.ownerId.toString());
        if (territory != null && territory.contains(event.getPos())) {
            event.getEntity().displayClientMessage(Component.literal(
                    "ВНИМАНИЕ: территория хищника, радиус около " + territory.radius + " блоков."), false);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static String trackIdentification(Player player, String speciesId, int trackingLevel) {
        JournalData.Species species = JournalData.species(speciesId);
        if (species == null) return "неизвестное животное";
        if (player instanceof ServerPlayer serverPlayer
                && JournalData.hasDiscovered(serverPlayer, speciesId)) return species.name();
        if (trackingLevel >= 3) return species.name();
        if (trackingLevel >= 2) return species.group();
        return "неизвестное животное";
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        TrackingData data = data(level);

        if (now % 200L == 0L) data.prune(level, now);
        if (now % PARTICLE_REFRESH_TICKS == 0L) renderNearbyTracks(level, data, now);
    }

    private static void renderNearbyTracks(ServerLevel level, TrackingData data, long now) {
        List<AnimalTrack> tracks = data.tracks;
        if (tracks.isEmpty()) return;

        for (ServerPlayer player : level.players()) {
            int shown = 0;
            for (int i = tracks.size() - 1; i >= 0 && shown < MAX_VISIBLE_TRACKS_PER_PLAYER; i--) {
                AnimalTrack track = tracks.get(i);
                if (now - track.createdAt >= trackLifetime(track, level)) continue;

                double x = track.position.getX() + 0.5D;
                double y = track.position.getY() + 0.035D;
                double z = track.position.getZ() + 0.5D;
                double dx = x - player.getX();
                double dz = z - player.getZ();
                if (dx * dx + dz * dz > 64.0D * 64.0D
                        || Math.abs(track.position.getY() - player.blockPosition().getY()) > 22) continue;

                long age = now - track.createdAt;
                double ageFade = age < FRESH_TRACK_TICKS ? 1.0D
                        : age < RECENT_TRACK_TICKS ? 0.92D : 0.78D;
                boolean predator = isTrackedPredator(track.speciesId);
                int sizeBand = track.sizeTier <= 2 ? 0 : track.sizeTier == 3 ? 1 : 2;
                var particle = track.blood ? TrackingParticleTypes.TRACK_BLOOD.get()
                        : predator
                        ? switch (sizeBand) {
                            case 0 -> TrackingParticleTypes.TRACK_PREDATOR_SMALL.get();
                            case 1 -> TrackingParticleTypes.TRACK_PREDATOR_MEDIUM.get();
                            default -> TrackingParticleTypes.TRACK_PREDATOR_LARGE.get();
                        }
                        : switch (sizeBand) {
                            case 0 -> TrackingParticleTypes.TRACK_HERBIVORE_SMALL.get();
                            case 1 -> TrackingParticleTypes.TRACK_HERBIVORE_MEDIUM.get();
                            default -> TrackingParticleTypes.TRACK_HERBIVORE_LARGE.get();
                        };
                double angle = track.direction * (Math.PI / 4.0D);
                double textureScale = switch (sizeBand) {
                    case 0 -> 0.88D;
                    case 1 -> 1.08D;
                    default -> 1.34D;
                };
                level.sendParticles(player, particle, false, x, y, z, 0,
                        angle, textureScale, ageFade, 0.0D);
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
            this(predator, 10);
        }

        private PersistentPlayerTargetGoal(Mob predator, int targetChance) {
            super(predator, Player.class, targetChance, true, false,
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
        private final float bodyWidth;
        private final int sizeTier;
        private final int surface;
        private final boolean blood;

        private AnimalTrack(UUID ownerId, String speciesId, BlockPos position, long createdAt,
                            int direction, float bodyWidth, int sizeTier, int surface, boolean blood) {
            this.ownerId = ownerId;
            this.speciesId = speciesId;
            this.position = position.immutable();
            this.createdAt = createdAt;
            this.direction = Math.floorMod(direction, 8);
            this.bodyWidth = Math.max(0.35F, Math.min(3.2F, bodyWidth));
            this.sizeTier = Math.max(1, Math.min(5, sizeTier));
            this.surface = Math.max(0, Math.min(3, surface));
            this.blood = blood;
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Owner", ownerId);
            tag.putString("Species", speciesId);
            tag.putLong("Pos", position.asLong());
            tag.putLong("CreatedAt", createdAt);
            tag.putInt("Direction", direction);
            tag.putFloat("BodyWidth", bodyWidth);
            tag.putInt("SizeTier", sizeTier);
            tag.putInt("Surface", surface);
            tag.putBoolean("Blood", blood);
            return tag;
        }

        private static int estimateLegacySizeTier(float width) {
            if (width < 0.72F) return 1;
            if (width < 1.0F) return 2;
            if (width < 1.55F) return 3;
            if (width < 2.15F) return 4;
            return 5;
        }

        private static AnimalTrack load(CompoundTag tag) {
            float width = tag.contains("BodyWidth", Tag.TAG_FLOAT) ? tag.getFloat("BodyWidth") : 1.0F;
            int sizeTier = tag.contains("SizeTier", Tag.TAG_INT)
                    ? Math.max(1, Math.min(5, tag.getInt("SizeTier")))
                    : estimateLegacySizeTier(width);
            int surface = tag.contains("Surface", Tag.TAG_INT) ? tag.getInt("Surface") : 1;
            return new AnimalTrack(tag.getUUID("Owner"), tag.getString("Species"),
                    BlockPos.of(tag.getLong("Pos")), tag.getLong("CreatedAt"),
                    Math.floorMod(tag.getInt("Direction"), 8), width, sizeTier, surface,
                    tag.getBoolean("Blood"));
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

        private boolean addTrack(AnimalTrack track) {
            for (int i = tracks.size() - 1; i >= 0; i--) {
                AnimalTrack old = tracks.get(i);
                if (old.ownerId.equals(track.ownerId)
                        && track.createdAt - old.createdAt < 100L
                        && old.position.equals(track.position)) {
                    if (track.blood && !old.blood) {
                        tracks.set(i, track);
                        setDirty();
                        return true;
                    }
                    return false;
                }
            }
            tracks.add(track);
            while (tracks.size() > MAX_TRACKS_PER_DIMENSION) tracks.remove(0);
            setDirty();
            return true;
        }

        private AnimalTrack nearestTrack(BlockPos clicked, ServerLevel level, long now, double inspectionRadius) {
            AnimalTrack best = null;
            double bestDistance = inspectionRadius * inspectionRadius;
            for (int i = tracks.size() - 1; i >= 0; i--) {
                AnimalTrack track = tracks.get(i);
                if (now - track.createdAt >= trackLifetime(track, level)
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

        private int trailCount(UUID ownerId, BlockPos center, long now, double radius) {
            double radiusSqr = radius * radius;
            int count = 0;
            for (int i = tracks.size() - 1; i >= 0; i--) {
                AnimalTrack track = tracks.get(i);
                if (!track.ownerId.equals(ownerId) || now - track.createdAt > TRAIL_LOOKBACK_TICKS) continue;
                if (track.position.distSqr(center) <= radiusSqr) count++;
            }
            return count;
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

        private void prune(ServerLevel level, long now) {
            boolean changed = tracks.removeIf(track -> now - track.createdAt >= trackLifetime(track, level));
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
