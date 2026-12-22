package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Comparator;

/** Reusable floor snare with separate herbivore and small-predator bait. */
public final class HuntingSnareBlock extends Block {
    public static final BooleanProperty BAITED = BooleanProperty.create("baited");
    public static final BooleanProperty MEAT_BAITED = BooleanProperty.create("meat_baited");
    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 2.0D, 14.0D);

    public HuntingSnareBlock() {
        super(Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(0.25F));
        registerDefaultState(defaultBlockState()
                .setValue(BAITED, false)
                .setValue(MEAT_BAITED, false)
                .setValue(ARMED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BAITED, MEAT_BAITED, ARMED);
    }

    private static boolean isMeatBait(ItemStack stack) {
        return stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON)
                || stack.is(Items.RABBIT) || stack.is(Items.CHICKEN)
                || stack.is(PrehistoricSurvival.RAW_GAME_MEAT.get())
                || stack.is(PrehistoricSurvival.SMALL_GAME_MEAT.get())
                || stack.is(PrehistoricSurvival.LARGE_GAME_MEAT.get());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean forageBait = held.is(PrehistoricSurvival.FORAGE_BAIT.get());
        boolean meatBait = isMeatBait(held);
        if (!forageBait && !meatBait) return InteractionResult.PASS;

        if (!state.getValue(ARMED)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.snare.cooldown"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getValue(BAITED)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.snare.already_baited"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!player.getAbilities().instabuild) held.shrink(1);
        level.setBlock(pos, state.setValue(BAITED, true).setValue(MEAT_BAITED, meatBait), 3);
        level.scheduleTick(pos, this, 20);
        player.displayClientMessage(Component.translatable(meatBait
                ? "message.prehistoric_survival.snare.meat_baited"
                : "message.prehistoric_survival.snare.baited"), true);
        return InteractionResult.CONSUME;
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

    /** Re-checks the scent field on a slow timer and redirects only unoccupied wildlife. */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.hasChunkAt(pos)) return;
        if (!state.getValue(ARMED)) {
            level.setBlock(pos, state.setValue(ARMED, true), 3);
            return;
        }
        if (!state.getValue(BAITED)) return;

        boolean meatBait = state.getValue(MEAT_BAITED);
        Mob prey = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(meatBait ? 12.0D : 10.0D),
                        mob -> HuntingProgression.isSuitableSnarePrey(mob, true, meatBait)
                                && mob.getTarget() == null)
                .stream()
                .min(Comparator.comparingDouble(mob -> mob.distanceToSqr(
                        pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D)))
                .orElse(null);
        if (prey != null) {
            prey.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    meatBait ? 0.90D : 0.78D);
        }
        level.scheduleTick(pos, this, 40);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && state.getValue(ARMED) && entity instanceof Mob mob) {
            HuntingProgression.tryTriggerSnare(mob, pos);
        }
        super.entityInside(state, level, pos, entity);
    }
}
