package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.phys.Vec3;

/** Textured, horizontal footprint decals rather than hard-to-see dust dots. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class TrackingParticle extends TextureSheetParticle {
    private final float yaw;

    private TrackingParticle(ClientLevel level, double x, double y, double z,
                             float yaw, float size, float alpha, SpriteSet sprites,
                             float red, float green, float blue) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.yaw = yaw;
        this.quadSize = Mth.clamp(size, 0.55F, 1.8F);
        this.setAlpha(Mth.clamp(alpha, 0.35F, 1.0F));
        this.setColor(red, green, blue);
        this.setLifetime(14);
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        this.pickSprite(sprites);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 cameraPos = camera.getPosition();
        float centerX = (float) (Mth.lerp((double) partialTick, this.xo, this.x) - cameraPos.x);
        float centerY = (float) (Mth.lerp((double) partialTick, this.yo, this.y) - cameraPos.y) + 0.018F;
        float centerZ = (float) (Mth.lerp((double) partialTick, this.zo, this.z) - cameraPos.z);
        float half = this.quadSize * 0.5F;
        float cos = Mth.cos(this.yaw);
        float sin = Mth.sin(this.yaw);

        float[] localX = {-half, -half, half, half};
        float[] localZ = {-half, half, half, -half};
        float[] u = {this.getU0(), this.getU0(), this.getU1(), this.getU1()};
        float[] v = {this.getV1(), this.getV0(), this.getV0(), this.getV1()};
        for (int i = 0; i < 4; i++) {
            float rotatedX = localX[i] * cos - localZ[i] * sin;
            float rotatedZ = localX[i] * sin + localZ[i] * cos;
            buffer.vertex(centerX + rotatedX, centerY, centerZ + rotatedZ)
                    .uv(u[i], v[i])
                    .color(this.rCol, this.gCol, this.bCol, this.alpha)
                    .uv2(0xF000F0)
                    .endVertex();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void register(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(TrackingParticleTypes.TRACK_HOOF.get(),
                    sprites -> new Provider(sprites, 0.74F, 0.58F, 0.38F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_PREDATOR.get(),
                    sprites -> new Provider(sprites, 0.46F, 0.42F, 0.38F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_BLOOD.get(),
                    sprites -> new Provider(sprites, 1.0F, 0.30F, 0.24F));

            // Keep the authored six-texture palette intact; legacy particles retain their tint.
            event.registerSpriteSet(TrackingParticleTypes.TRACK_HERBIVORE_SMALL.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_HERBIVORE_MEDIUM.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_HERBIVORE_LARGE.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_PREDATOR_SMALL.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_PREDATOR_MEDIUM.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
            event.registerSpriteSet(TrackingParticleTypes.TRACK_PREDATOR_LARGE.get(),
                    sprites -> new Provider(sprites, 1.0F, 1.0F, 1.0F));
        }
    }

    private static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final float red;
        private final float green;
        private final float blue;

        private Provider(SpriteSet sprites, float red, float green, float blue) {
            this.sprites = sprites;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        @Override
        public net.minecraft.client.particle.Particle createParticle(SimpleParticleType type, ClientLevel level,
                                                                      double x, double y, double z,
                                                                      double yaw, double size, double alpha) {
            return new TrackingParticle(level, x, y, z, (float) yaw, (float) size, (float) alpha,
                    sprites, red, green, blue);
        }
    }
}
