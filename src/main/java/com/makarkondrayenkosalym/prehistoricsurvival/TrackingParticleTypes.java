package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registry for textured animal spoor decals. */
public final class TrackingParticleTypes {
    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<SimpleParticleType> TRACK_HOOF =
            PARTICLES.register("track_hoof", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_PREDATOR =
            PARTICLES.register("track_predator", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_BLOOD =
            PARTICLES.register("track_blood", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> TRACK_HERBIVORE_SMALL =
            PARTICLES.register("track_herbivore_small", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_HERBIVORE_MEDIUM =
            PARTICLES.register("track_herbivore_medium", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_HERBIVORE_LARGE =
            PARTICLES.register("track_herbivore_large", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> TRACK_PREDATOR_SMALL =
            PARTICLES.register("track_predator_small", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_PREDATOR_MEDIUM =
            PARTICLES.register("track_predator_medium", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TRACK_PREDATOR_LARGE =
            PARTICLES.register("track_predator_large", () -> new SimpleParticleType(false));

    private TrackingParticleTypes() {}

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
