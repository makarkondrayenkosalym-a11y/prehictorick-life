package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.function.Supplier;

/** Small, static ground decoration. No entities, block entities or scheduled ticks. */
public final class ForagePatchBlock extends Block {
    private final Supplier<Item> gatheredItem;
    private final int minYield;
    private final int maxYield;
    private final SoundEvent gatherSound;
    private final VoxelShape shape;

    public ForagePatchBlock(Supplier<Item> gatheredItem, int minYield, int maxYield,
                            SoundEvent gatherSound, SoundType blockSound, VoxelShape shape) {
        super(BlockBehaviour.Properties.copy(Blocks.STONE).strength(0.08F, 0.1F)
                .noCollission().noOcclusion().sound(blockSound));
        this.gatheredItem = gatheredItem;
        this.minYield = Math.max(1, minYield);
        this.maxYield = Math.max(this.minYield, maxYield);
        this.gatherSound = gatherSound;
        this.shape = shape;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos supportPos = pos.below();
        BlockState support = level.getBlockState(supportPos);
        boolean naturalGround = support.is(BlockTags.DIRT) || support.is(BlockTags.SAND)
                || support.is(BlockTags.BASE_STONE_OVERWORLD) || support.is(Blocks.GRAVEL)
                || support.is(Blocks.MOSS_BLOCK) || support.is(Blocks.MUD) || support.is(Blocks.CLAY);
        return naturalGround && support.getFluidState().isEmpty()
                && support.isFaceSturdy(level, supportPos, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!this.canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level.isClientSide) {
            int count = minYield + level.random.nextInt(maxYield - minYield + 1);
            if (!player.getAbilities().instabuild) {
                ItemStack stack = new ItemStack(gatheredItem.get(), count);
                if (!player.getInventory().add(stack)) player.drop(stack, false);
            }
            level.playSound(null, pos, gatherSound, SoundSource.BLOCKS,
                    0.55F, 0.92F + level.random.nextFloat() * 0.16F);
            level.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
