package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Physical camp sawhorse: load a log, mount a hand saw, then cut with an empty hand. */
public final class SawhorseBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 4, 10, 4), Block.box(12, 0, 2, 14, 10, 4),
            Block.box(2, 0, 12, 4, 10, 14), Block.box(12, 0, 12, 14, 10, 14),
            Block.box(1, 10, 1, 15, 12, 15), Block.box(3, 5, 3, 5, 7, 13),
            Block.box(11, 5, 3, 13, 7, 13), Block.box(5, 7, 3, 11, 9, 5),
            Block.box(5, 7, 11, 11, 9, 13));

    public SawhorseBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.SPRUCE_PLANKS)
                .strength(1.7F).sound(SoundType.WOOD).noOcclusion());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SawhorseBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SawhorseBlockEntity station)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) {
            return held.isEmpty() || held.getItem() instanceof HandSawItem || isSupportedLog(held)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        boolean creative = player.getAbilities().instabuild;
        if (held.getItem() instanceof HandSawItem) {
            if (station.hasSaw()) {
                giveOrDrop(player, station.takeSaw());
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.saw_removed"), true);
            } else if (station.insertSaw(held, creative)) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.saw_inserted"), true);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.saw_slot_full"), true);
            }
            return InteractionResult.CONSUME;
        }

        if (isSupportedLog(held)) {
            if (station.insertLog(held, creative)) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.log_inserted"), true);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.log_slot_full"), true);
            }
            return InteractionResult.CONSUME;
        }

        if (!held.isEmpty()) return InteractionResult.PASS;
        if (player.isCrouching()) {
            ItemStack returned = station.takeSaw();
            if (returned.isEmpty()) returned = station.takeLog();
            if (returned.isEmpty()) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.empty"), true);
            } else {
                giveOrDrop(player, returned);
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.sawhorse.removed"), true);
            }
            return InteractionResult.CONSUME;
        }

        if (!station.hasLog()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.need_log"), true);
            return InteractionResult.CONSUME;
        }
        if (!station.hasSaw()) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.need_saw"), true);
            return InteractionResult.CONSUME;
        }
        Item planks = planksFor(station.getLog());
        if (planks == Items.AIR) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.unsupported_wood"), true);
            return InteractionResult.CONSUME;
        }

        station.takeLog();
        station.damageSaw(player);
        giveOrDrop(player, new ItemStack(planks, 4 + CampBlockUpgrades.level(level, pos)));
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.sawhorse.cut"), true);
        level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.85F, 0.8F);
        return InteractionResult.CONSUME;
    }

    public static boolean isSupportedLog(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(net.minecraft.tags.ItemTags.LOGS)) return true;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) return false;
        String path = key.getPath();
        if (path.startsWith("stripped_")) path = path.substring("stripped_".length());
        return path.endsWith("_log") || path.endsWith("_wood") || path.endsWith("_stem")
                || path.endsWith("_hyphae") || path.equals("bamboo_block");
    }

    /** Resolves custom wood types first, then falls back to vanilla naming conventions. */
    public static Item planksFor(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) return Items.AIR;
        String path = key.getPath();
        if (path.startsWith("stripped_")) path = path.substring("stripped_".length());
        if (path.equals("bamboo_block")) path = "bamboo";
        else if (path.endsWith("_log")) path = path.substring(0, path.length() - 4);
        else if (path.endsWith("_wood")) path = path.substring(0, path.length() - 5);
        else if (path.endsWith("_stem")) path = path.substring(0, path.length() - 5);
        else if (path.endsWith("_hyphae")) path = path.substring(0, path.length() - 7);
        Item matching = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key.getNamespace(), path + "_planks"));
        if (matching != null && matching != Items.AIR) return matching;
        return switch (path) {
            case "oak" -> Items.OAK_PLANKS;
            case "spruce" -> Items.SPRUCE_PLANKS;
            case "birch" -> Items.BIRCH_PLANKS;
            case "jungle" -> Items.JUNGLE_PLANKS;
            case "acacia" -> Items.ACACIA_PLANKS;
            case "dark_oak" -> Items.DARK_OAK_PLANKS;
            case "mangrove" -> Items.MANGROVE_PLANKS;
            case "cherry" -> Items.CHERRY_PLANKS;
            case "crimson" -> Items.CRIMSON_PLANKS;
            case "warped" -> Items.WARPED_PLANKS;
            default -> Items.AIR;
        };
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) player.drop(stack, false);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SawhorseBlockEntity station) {
            for (ItemStack stack : station.removeAll()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
}