package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client-side prehistoric soundscape and dark-night visibility.
 *
 * The addon reuses sounds registered by the creature mods where they expose
 * species-specific events. Vanilla sounds are fallbacks, not new dependencies.
 */
@Mod.EventBusSubscriber(
        modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class PrehistoricAtmosphereClient {
    private static final long SCAN_INTERVAL_TICKS = 10L;
    private static final double MAX_SOUND_RADIUS = 112.0D;
    private static final Map<UUID, Long> LAST_STEP = new HashMap<>();
    private static final Map<UUID, Long> LAST_RUSTLE = new HashMap<>();
    private static final Map<UUID, Long> LAST_BREATH = new HashMap<>();
    private static final Map<String, SoundEvent> NATIVE_SOUND_CACHE = new HashMap<>();
    private static final Set<String> NATIVE_SOUND_MISSES = new HashSet<>();
    private static final List<DelayedSound> ECHOES = new ArrayList<>();

    private static ClientLevel lastLevel;
    private static long lastScanTick = Long.MIN_VALUE;
    private static long lastRoarTick = Long.MIN_VALUE / 2L;
    private static long lastBirdFlushTick = Long.MIN_VALUE / 2L;
    private static long quietUntilTick = Long.MIN_VALUE;
    private static double nearestThreatDistanceSqr = Double.POSITIVE_INFINITY;

    private PrehistoricAtmosphereClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) {
            resetWorldState();
            return;
        }

        if (lastLevel != level) {
            resetWorldState();
            lastLevel = level;
        }

        long gameTime = level.getGameTime();
        playDueEchoes(level, gameTime);
        if (gameTime % SCAN_INTERVAL_TICKS != 0L || lastScanTick == gameTime) {
            return;
        }
        lastScanTick = gameTime;

        if (!PrehistoricSurvival.isAtmosphereEnabled()) {
            nearestThreatDistanceSqr = Double.POSITIVE_INFINITY;
            return;
        }

        List<Mob> nearbyMobs = level.getEntitiesOfClass(
                Mob.class,
                player.getBoundingBox().inflate(MAX_SOUND_RADIUS),
                mob -> mob.isAlive() && classify(mob) != null
        );

        nearestThreatDistanceSqr = Double.POSITIVE_INFINITY;
        Mob nearestUnawareMob = null;
        ThreatKind nearestUnawareKind = null;
        double nearestUnawareDistanceSqr = Double.POSITIVE_INFINITY;

        boolean night = isNight(gameTime);
        boolean denseBiome = isDenseBiome(level, player.blockPosition());

        for (Mob mob : nearbyMobs) {
            ThreatKind kind = classify(mob);
            if (kind == null) {
                continue;
            }

            double distanceSqr = mob.distanceToSqr(player);
            double distance = Math.sqrt(distanceSqr);
            nearestThreatDistanceSqr = Math.min(nearestThreatDistanceSqr, distanceSqr);

            boolean huntingPlayer = mob.getTarget() == player;
            if (huntingPlayer && kind.apex && distance < 52.0D) {
                // A close apex predator makes local wildlife fall silent.
                quietUntilTick = Math.max(quietUntilTick, gameTime + 200L);
            }

            if (!huntingPlayer && distance >= 30.0D && distance <= MAX_SOUND_RADIUS
                    && distanceSqr < nearestUnawareDistanceSqr) {
                nearestUnawareMob = mob;
                nearestUnawareKind = kind;
                nearestUnawareDistanceSqr = distanceSqr;
            }

            double horizontalMotionSqr = mob.getDeltaMovement().x * mob.getDeltaMovement().x
                    + mob.getDeltaMovement().z * mob.getDeltaMovement().z;

            if (horizontalMotionSqr > 0.006D && distance >= 9.0D && distance <= 78.0D) {
                playHeavyFootstep(level, mob, kind, distance, huntingPlayer, gameTime);
            }

            if (distance <= 19.0D) {
                playCloseBreathing(level, mob, kind, distance, huntingPlayer, gameTime);
            }

            if (gameTime >= quietUntilTick && distance <= 48.0D && distance >= 11.0D
                    && horizontalMotionSqr > 0.004D && hasDenseFoliage(level, mob.blockPosition())) {
                playFoliageRustle(level, mob, distance, huntingPlayer, gameTime);
            }
        }

        boolean quiet = gameTime < quietUntilTick || nearestThreatDistanceSqr < 15.0D * 15.0D;
        if (!quiet && nearestUnawareMob != null && nearestUnawareKind != null) {
            int roarChance = night ? 170 : 420;
            long roarCooldown = night ? 1800L : 2400L;
            if (gameTime - lastRoarTick >= roarCooldown && level.random.nextInt(roarChance) == 0) {
                playDistantCall(level, nearestUnawareMob, nearestUnawareKind,
                        Math.sqrt(nearestUnawareDistanceSqr), gameTime);
            }
        }

        if (!quiet && denseBiome && !night && nearestUnawareMob != null) {
            double distance = Math.sqrt(nearestUnawareDistanceSqr);
            if (distance >= 14.0D && distance <= 44.0D
                    && gameTime - lastBirdFlushTick >= 800L
                    && level.random.nextInt(90) == 0) {
                playBirdFlush(level, nearestUnawareMob);
                lastBirdFlushTick = gameTime;
            }
        }

        pruneOldEntries(gameTime);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN
                || event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }

        FogProfile profile = currentFogProfile();
        if (profile == null || profile.farDistance >= event.getFarPlaneDistance()) {
            return;
        }

        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(profile.farDistance);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }

        FogProfile profile = currentFogProfile();
        if (profile == null) {
            return;
        }

        event.setRed(lerp(event.getRed(), profile.red, profile.darkness));
        event.setGreen(lerp(event.getGreen(), profile.green, profile.darkness));
        event.setBlue(lerp(event.getBlue(), profile.blue, profile.darkness));
    }

    private static FogProfile currentFogProfile() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null || !PrehistoricSurvival.isAtmosphereEnabled()) {
            return null;
        }

        long time = Math.floorMod(level.getDayTime(), 24000L);
        boolean night = isNight(time);
        boolean dense = isDenseBiome(level, player.blockPosition());
        boolean rain = level.isRaining();

        if (!night && !(dense && rain)) {
            return null;
        }

        // At night the visible horizon is deliberately short; dense canopy is darkest.
        float far = night ? (dense ? 13.0F : 24.0F) : 46.0F;
        if (rain) {
            far *= dense ? 0.72F : 0.86F;
        }
        if (nearestThreatDistanceSqr < 42.0D * 42.0D) {
            far = Math.min(far, dense ? 9.0F : 15.0F);
        }

        float strength = (float) Math.max(0.75D, PrehistoricSurvival.getAtmosphereFogStrength());
        far = Math.max(7.0F, far / strength);

        float darkness = night ? (dense ? 0.90F : 0.76F) : 0.44F;
        if (rain) {
            darkness = Math.min(0.97F, darkness + 0.10F);
        }
        if (nearestThreatDistanceSqr < 34.0D * 34.0D) {
            darkness = Math.min(0.98F, darkness + 0.07F);
        }

        return new FogProfile(
                far,
                0.006F,
                dense ? 0.014F : 0.018F,
                dense ? 0.016F : 0.022F,
                darkness
        );
    }

    private static void playDistantCall(ClientLevel level, Mob mob, ThreatKind kind,
                                        double distance, long gameTime) {
        SoundEvent roar = findNativeSound(mob, SoundRole.ROAR);
        if (roar == null) {
            roar = kind.apex ? SoundEvents.WARDEN_ROAR : SoundEvents.RAVAGER_ROAR;
        }

        float distanceVolume = (float) Math.max(1.35D, Math.min(2.8D, distance / 38.0D));
        float pitch = kind.apex ? 0.66F : (kind.aquatic ? 0.76F : 0.86F);
        pitch += level.random.nextFloat() * 0.06F - 0.03F;

        double x = mob.getX();
        double y = mob.getY() + mob.getBbHeight() * 0.55D;
        double z = mob.getZ();
        level.playLocalSound(x, y, z, roar, SoundSource.AMBIENT, distanceVolume, pitch, true);

        // Delayed, increasingly faint positional repetitions create an outdoor echo illusion.
        ECHOES.add(new DelayedSound(gameTime + 28L, x, y, z,
                roar, distanceVolume * 0.23F, pitch * 0.97F));
        ECHOES.add(new DelayedSound(gameTime + 54L, x, y, z,
                roar, distanceVolume * 0.09F, pitch * 1.025F));
        lastRoarTick = gameTime;
    }

    private static void playHeavyFootstep(ClientLevel level, Mob mob, ThreatKind kind,
                                          double distance, boolean huntingPlayer, long gameTime) {
        long previous = LAST_STEP.getOrDefault(mob.getUUID(), Long.MIN_VALUE / 2L);
        long cooldown = kind.apex ? 26L : 34L;
        if (gameTime - previous < cooldown) {
            return;
        }

        SoundEvent step = findNativeSound(mob, SoundRole.STEP);
        if (step == null) {
            step = kind.apex || kind.aquatic ? SoundEvents.WARDEN_STEP : SoundEvents.RAVAGER_STEP;
        }

        float volume = distance < 19.0D ? 0.22F : (distance < 38.0D ? 0.56F : 0.92F);
        if (kind.apex) {
            volume *= 1.12F;
        }
        if (huntingPlayer) {
            // Once it has found the player, reduce obvious, game-like warning sounds.
            volume *= 0.22F;
        }

        float pitch = kind.apex ? 0.52F : (kind.small ? 0.88F : 0.70F);
        level.playLocalSound(mob.getX(), mob.getY() + 0.08D, mob.getZ(),
                step, SoundSource.AMBIENT, volume, pitch, false);
        LAST_STEP.put(mob.getUUID(), gameTime);
    }

    private static void playCloseBreathing(ClientLevel level, Mob mob, ThreatKind kind,
                                           double distance, boolean huntingPlayer, long gameTime) {
        long previous = LAST_BREATH.getOrDefault(mob.getUUID(), Long.MIN_VALUE / 2L);
        if (gameTime - previous < 180L || level.random.nextInt(4) != 0) {
            return;
        }

        SoundEvent breath = findNativeSound(mob, SoundRole.BREATH);
        if (breath == null) {
            breath = kind.apex ? SoundEvents.WARDEN_SNIFF : SoundEvents.RAVAGER_AMBIENT;
        }

        float volume = distance < 9.0D ? 0.12F : 0.075F;
        if (huntingPlayer) {
            volume *= 0.72F;
        }
        level.playLocalSound(mob.getX(), mob.getY() + mob.getBbHeight() * 0.7D, mob.getZ(),
                breath, SoundSource.AMBIENT, volume, kind.apex ? 0.74F : 0.88F, false);
        LAST_BREATH.put(mob.getUUID(), gameTime);
    }

    private static void playFoliageRustle(ClientLevel level, Mob mob, double distance,
                                          boolean huntingPlayer, long gameTime) {
        long previous = LAST_RUSTLE.getOrDefault(mob.getUUID(), Long.MIN_VALUE / 2L);
        if (gameTime - previous < 70L || level.random.nextInt(3) != 0) {
            return;
        }

        SoundEvent rustle = level.getBiome(mob.blockPosition()).is(BiomeTags.IS_SWAMP)
                ? SoundEvents.WET_GRASS_STEP : SoundEvents.GRASS_STEP;
        float volume = distance < 20.0D ? 0.20F : 0.36F;
        if (huntingPlayer) {
            volume *= 0.65F;
        }
        level.playLocalSound(mob.getX(), mob.getY() + 0.25D, mob.getZ(),
                rustle, SoundSource.AMBIENT, volume,
                0.72F + level.random.nextFloat() * 0.2F, false);
        LAST_RUSTLE.put(mob.getUUID(), gameTime);
    }

    private static void playBirdFlush(ClientLevel level, Mob mob) {
        for (int i = 0; i < 3; i++) {
            double x = mob.getX() + (level.random.nextDouble() - 0.5D) * 13.0D;
            double y = mob.getY() + 3.0D + level.random.nextDouble() * 5.0D;
            double z = mob.getZ() + (level.random.nextDouble() - 0.5D) * 13.0D;
            float volume = 0.28F + level.random.nextFloat() * 0.18F;
            float pitch = 0.78F + level.random.nextFloat() * 0.35F;
            level.playLocalSound(x, y, z, SoundEvents.PARROT_FLY,
                    SoundSource.AMBIENT, volume, pitch, false);
        }
    }

    private static SoundEvent findNativeSound(Mob mob, SoundRole role) {
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (entityId == null) {
            return null;
        }

        String cacheKey = entityId + "#" + role.name();
        SoundEvent cached = NATIVE_SOUND_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        if (NATIVE_SOUND_MISSES.contains(cacheKey)) {
            return null;
        }

        SoundEvent best = null;
        int bestScore = 0;
        String species = entityId.getPath().toLowerCase(Locale.ROOT);
        String namespace = entityId.getNamespace();

        for (SoundEvent candidate : ForgeRegistries.SOUND_EVENTS.getValues()) {
            ResourceLocation soundId = ForgeRegistries.SOUND_EVENTS.getKey(candidate);
            if (soundId == null || !namespace.equals(soundId.getNamespace())) {
                continue;
            }

            String path = soundId.getPath().toLowerCase(Locale.ROOT);
            if (!path.contains(species)) {
                continue;
            }

            int score = soundRoleScore(path, role);
            if (score > bestScore) {
                best = candidate;
                bestScore = score;
            }
        }

        if (best == null) {
            NATIVE_SOUND_MISSES.add(cacheKey);
        } else {
            NATIVE_SOUND_CACHE.put(cacheKey, best);
        }
        return best;
    }

    private static int soundRoleScore(String path, SoundRole role) {
        return switch (role) {
            case ROAR -> path.contains("roar") ? 5 : path.contains("bellow") ? 4
                    : path.contains("call") ? 3 : path.contains("growl") ? 2
                    : path.contains("ambient") ? 1 : 0;
            case STEP -> path.contains("step") ? 5 : path.contains("foot") ? 4
                    : path.contains("walk") ? 3 : 0;
            case BREATH -> path.contains("breath") ? 5 : path.contains("sniff") ? 4
                    : path.contains("idle") ? 3 : path.contains("ambient") ? 2
                    : path.contains("growl") ? 1 : 0;
        };
    }

    private static ThreatKind classify(Mob mob) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (id == null) {
            return null;
        }

        String namespace = id.getNamespace();
        if (!namespace.equals("prehistoricfauna") && !namespace.equals("unearthed_journey")) {
            return null;
        }

        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (containsAny(path, "tyrannosaurus", "yutyrannus", "purussaurus")) {
            return ThreatKind.APEX;
        }
        if (containsAny(path, "brachychampsa", "thoracosaurus", "calsoyasuchus", "alligator")) {
            return ThreatKind.AQUATIC;
        }
        if (containsAny(path, "allosaurus", "ceratosaurus", "torvosaurus", "sinraptor",
                "yangchuanosaurus", "herrerasaurus", "postosuchus", "saurosuchus", "poposaurus")) {
            return ThreatKind.PACK;
        }
        if (containsAny(path, "coelophysis", "megapnosaurus", "kayentavenator",
                "hesperornithoides", "tanycolagreus", "macelognathus", "dilophosaurus")) {
            return ThreatKind.SMALL;
        }
        return null;
    }

    private static boolean containsAny(String value, String... fragments) {
        for (String fragment : fragments) {
            if (value.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDenseBiome(ClientLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(BiomeTags.IS_JUNGLE)
                || biome.is(BiomeTags.IS_SWAMP)
                || biome.is(BiomeTags.IS_FOREST);
    }

    private static boolean hasDenseFoliage(ClientLevel level, BlockPos pos) {
        int foliageBlocks = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sample = pos.relative(direction).above();
            BlockState state = level.getBlockState(sample);
            if (state.is(BlockTags.LEAVES) || state.is(Blocks.VINE)
                    || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                    || state.is(Blocks.LARGE_FERN)) {
                foliageBlocks++;
                if (foliageBlocks >= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isNight(long time) {
        long normalized = Math.floorMod(time, 24000L);
        return normalized >= 13000L && normalized < 23000L;
    }

    private static void playDueEchoes(ClientLevel level, long gameTime) {
        Iterator<DelayedSound> iterator = ECHOES.iterator();
        while (iterator.hasNext()) {
            DelayedSound echo = iterator.next();
            if (gameTime >= echo.dueTick) {
                level.playLocalSound(echo.x, echo.y, echo.z, echo.sound,
                        SoundSource.AMBIENT, echo.volume, echo.pitch, true);
                iterator.remove();
            }
        }
    }

    private static void pruneOldEntries(long gameTime) {
        LAST_STEP.values().removeIf(tick -> gameTime - tick > 2400L);
        LAST_RUSTLE.values().removeIf(tick -> gameTime - tick > 2400L);
        LAST_BREATH.values().removeIf(tick -> gameTime - tick > 2400L);
        if (ECHOES.size() > 24) {
            ECHOES.subList(0, ECHOES.size() - 24).clear();
        }
    }

    private static void resetWorldState() {
        lastLevel = null;
        lastScanTick = Long.MIN_VALUE;
        nearestThreatDistanceSqr = Double.POSITIVE_INFINITY;
        quietUntilTick = Long.MIN_VALUE;
        LAST_STEP.clear();
        LAST_RUSTLE.clear();
        LAST_BREATH.clear();
        ECHOES.clear();
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private enum SoundRole {
        ROAR,
        STEP,
        BREATH
    }

    private enum ThreatKind {
        APEX(true, false),
        AQUATIC(false, false),
        PACK(false, false),
        SMALL(false, true);

        private final boolean apex;
        private final boolean small;

        ThreatKind(boolean apex, boolean small) {
            this.apex = apex;
            this.small = small;
        }
    }

    private record DelayedSound(long dueTick, double x, double y, double z, SoundEvent sound,
                                float volume, float pitch) {
    }

    private record FogProfile(float farDistance, float red, float green, float blue, float darkness) {
    }
}
