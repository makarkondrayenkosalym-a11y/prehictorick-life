package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

/** Heavy reusable iron trap: injures and slows dangerous wildlife, never players. */
public final class BearTrapBlock extends Block {
    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 3.0D, 15.0D);
    private static final int RESET_TICKS = 100;

    public BearTrapBlock() {
        super(Properties.copy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)
                .sound(SoundType.METAL).noOcclusion());
        registerDefaultState(defaultBlockState().setValue(ARMED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ARMED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !state.getValue(ARMED)
                || !(entity instanceof Mob mob) || !mob.isAlive() || !mob.onGround()
                || mob.isInWaterOrBubble()) {
            super.entityInside(state, level, pos, entity);
            return;
        }

        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null || species.threat() < 3) {
            super.entityInside(state, level, pos, entity);
            return;
        }

        boolean apex = species.threat() >= 8;
        float damage = apex ? 3.0F : 5.0F;
        if (mob.hurt(level.damageSources().generic(), damage)) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                    apex ? 55 : 100, apex ? 0 : 1));
            level.setBlock(pos, state.setValue(ARMED, false), 3);
            level.scheduleTick(pos, this, RESET_TICKS);
            level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON,
                    SoundSource.BLOCKS, 1.0F, 0.55F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT,
                        mob.getX(), mob.getY() + 0.2D, mob.getZ(),
                        9, 0.25D, 0.08D, 0.25D, 0.04D);
            }
            level.players().stream()
                    .filter(player -> player.distanceToSqr(mob) <= 18.0D * 18.0D)
                    .forEach(player -> player.displayClientMessage(
                            Component.translatable("message.prehistoric_survival.bear_trap.triggered",
                                    species.name()), true));
        }
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos,
                     net.minecraft.util.RandomSource random) {
        if (!state.getValue(ARMED)) level.setBlock(pos, state.setValue(ARMED, true), 3);
    }
}
