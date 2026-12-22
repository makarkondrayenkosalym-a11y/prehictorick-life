package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

/** Primitive camp stakes that injure dangerous catalogued wildlife, never players or ordinary passive animals. */
public final class BoneSpikesBlock extends Block {
    private static final String NEXT_HIT = "prehistoric_survival_bone_spikes_next_hit";
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(2, 2, 2, 4, 10, 4),
            Block.box(12, 2, 2, 14, 10, 4),
            Block.box(2, 2, 12, 4, 10, 14),
            Block.box(12, 2, 12, 14, 10, 14),
            Block.box(3, 2, 7, 13, 4, 9));

    public BoneSpikesBlock() {
        super(Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(0.8F).sound(SoundType.WOOD));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return Block.box(0, 0, 0, 16, 2, 16);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof Mob mob && mob.isAlive() && mob.onGround()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            JournalData.Species species = id == null ? null : JournalData.species(id.toString());
            if (species != null && species.threat() >= 3) {
                long now = level.getGameTime();
                if (mob.getPersistentData().getLong(NEXT_HIT) <= now) {
                    mob.getPersistentData().putLong(NEXT_HIT, now + 20L);
                    if (mob.hurt(level.damageSources().generic(), 2.5F)) {
                        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 0));
                        level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7F, 0.65F);
                        if (level instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + 0.15D, mob.getZ(),
                                    4, 0.18D, 0.05D, 0.18D, 0.02D);
                        }
                    }
                }
            }
        }
        super.entityInside(state, level, pos, entity);
    }
}
