package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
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

/** Defensive bone stakes hurt players, hostile monsters and dangerous prehistoric wildlife. */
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
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        damageCrossingEntity(level, pos, entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        damageCrossingEntity(level, pos, entity);
        super.entityInside(state, level, pos, entity);
    }

    private void damageCrossingEntity(Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !entity.isAlive() || !entity.onGround()) return;
        boolean player = entity instanceof Player;
        boolean hostileMonster = entity instanceof Mob mob
                && mob.getType().getCategory() == MobCategory.MONSTER;
        boolean dangerousWildlife = false;
        if (entity instanceof Mob mob) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            JournalData.Species species = id == null ? null : JournalData.species(id.toString());
            dangerousWildlife = species != null && species.threat() >= 3;
        }
        if (!player && !hostileMonster && !dangerousWildlife) return;

        long now = level.getGameTime();
        if (entity.getPersistentData().getLong(NEXT_HIT) > now) return;
        entity.getPersistentData().putLong(NEXT_HIT, now + 20L);
        if (!entity.hurt(level.damageSources().generic(), player ? 1.0F : 2.5F)) return;

        level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7F, 0.65F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + 0.15D, entity.getZ(),
                    4, 0.18D, 0.05D, 0.18D, 0.02D);
        }
    }
}
