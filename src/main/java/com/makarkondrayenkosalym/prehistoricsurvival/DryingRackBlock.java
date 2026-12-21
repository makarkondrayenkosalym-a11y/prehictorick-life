package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** Primitive timber drying frame for food, armour and wet clothes. */
public final class DryingRackBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 4, 12, 4),
            Block.box(12, 0, 2, 14, 12, 4),
            Block.box(2, 0, 12, 4, 12, 14),
            Block.box(12, 0, 12, 14, 12, 14),
            Block.box(4, 12, 2, 12, 14, 4),
            Block.box(4, 12, 12, 12, 14, 14),
            Block.box(2, 12, 4, 4, 14, 12),
            Block.box(12, 12, 4, 14, 14, 12),
            Block.box(4, 7, 4, 6, 8, 12),
            Block.box(7, 7, 4, 9, 8, 12),
            Block.box(10, 7, 4, 12, 8, 12)
    );

    public DryingRackBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)
                .strength(1.2F, 2.0F).sound(SoundType.WOOD).noOcclusion());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DryingRackBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type,
                PrimitiveForaging.DRYING_RACK_BLOCK_ENTITY.get(), DryingRackBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (held.isEmpty()) {
            if (level.isClientSide) return InteractionResult.SUCCESS;

            // Shift + empty hand takes one equipped garment off and hangs it on the rack.
            if (player.isCrouching() && player instanceof ServerPlayer serverPlayer) {
                EquipmentSlot wornSlot = firstWornGarment(serverPlayer);
                if (wornSlot != null) {
                    ItemStack worn = serverPlayer.getItemBySlot(wornSlot);
                    if (rack.addClothing(worn, false) > 0) {
                        serverPlayer.setItemSlot(wornSlot, ItemStack.EMPTY);
                        serverPlayer.displayClientMessage(Component.translatable(
                                "message.prehistoric_survival.drying_rack.clothes_hung")
                                .withStyle(ChatFormatting.AQUA), true);
                        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER,
                                SoundSource.BLOCKS, 0.65F, 1.05F);
                        return InteractionResult.CONSUME;
                    }
                    serverPlayer.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.drying_rack.full")
                            .withStyle(ChatFormatting.RED), true);
                    return InteractionResult.CONSUME;
                }
            }

            List<ItemStack> collected = rack.takeReady(player.isCrouching()
                    ? DryingRackBlockEntity.SLOT_COUNT : 1);
            if (collected.isEmpty()) {
                if (rack.occupiedCount() == 0) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.drying_rack.empty").withStyle(ChatFormatting.GRAY), true);
                } else {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.drying_rack.waiting",
                            rack.occupiedCount(), rack.readyCount()).withStyle(ChatFormatting.GOLD), true);
                }
                return InteractionResult.CONSUME;
            }

            int garments = 0;
            for (ItemStack item : collected) {
                if (isClothing(item)) garments++;
                if (!player.getInventory().add(item)) player.drop(item, false);
            }
            if (garments > 0 && player instanceof ServerPlayer serverPlayer) {
                SurvivalNeeds.dryPlayer(serverPlayer, garments * 25.0D);
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.drying_rack.collected", collected.size())
                    .withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.55F, 0.85F);
            return InteractionResult.CONSUME;
        }

        // Armour is deliberately handled here: returning CONSUME prevents the vanilla
        // Item.useOn/auto-equip path from putting the garment straight back on the player.
        if (isClothing(held)) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (level.canSeeSky(pos.above())) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.drying_rack.cover_required").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            if (rack.addClothing(held, player.getAbilities().instabuild) <= 0) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.drying_rack.full").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.drying_rack.clothes_hung").withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER,
                    SoundSource.BLOCKS, 0.65F, 1.05F);
            return InteractionResult.CONSUME;
        }

        if (MeatRegistry.driedVariant(held).isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.canSeeSky(pos.above())) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.drying_rack.cover_required").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }

        int inserted = rack.addFood(held,
                player.isCrouching() ? DryingRackBlockEntity.SLOT_COUNT : 1,
                player.getAbilities().instabuild);
        if (inserted <= 0) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.drying_rack.full").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.drying_rack.inserted", inserted, rack.occupiedCount())
                .withStyle(ChatFormatting.AQUA), true);
        level.playSound(null, pos, SoundType.WOOD.getPlaceSound(), SoundSource.BLOCKS, 0.65F, 0.95F);
        return InteractionResult.CONSUME;
    }

    private static EquipmentSlot firstWornGarment(ServerPlayer player) {
        EquipmentSlot[] order = {EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.HEAD, EquipmentSlot.FEET};
        for (EquipmentSlot slot : order) {
            if (isClothing(player.getItemBySlot(slot))) return slot;
        }
        return null;
    }

    public static boolean isClothing(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof ArmorItem
                || stack.getItem() instanceof ElytraItem);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack) {
            for (ItemStack stack : rack.removeAll()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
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
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
