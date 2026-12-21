package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

public final class SawhorseBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 4, 10, 4),
            Block.box(12, 0, 2, 14, 10, 4),
            Block.box(2, 0, 12, 4, 10, 14),
            Block.box(12, 0, 12, 14, 10, 14),
            Block.box(2, 10, 2, 14, 12, 14),
            Block.box(4, 5, 3, 12, 6, 4),
            Block.box(4, 5, 12, 12, 6, 13)
    );

    public SawhorseBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.SPRUCE_PLANKS)
                .strength(1.7F).sound(SoundType.WOOD).noOcclusion());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        // The saw and log can be anywhere in the player's inventory. Holding either
        // item is optional; this makes the station usable without awkward offhand juggling.
        int sawSlot = -1;
        int logSlot = -1;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (sawSlot < 0 && stack.getItem() instanceof HandSawItem) sawSlot = slot;
            else if (logSlot < 0 && isSupportedLog(stack)) logSlot = slot;
            if (sawSlot >= 0 && logSlot >= 0) break;
        }

        if (sawSlot < 0) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.need_saw"), true);
            return InteractionResult.CONSUME;
        }
        if (logSlot < 0) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.need_log"), true);
            return InteractionResult.CONSUME;
        }

        ItemStack saw = player.getInventory().getItem(sawSlot);
        ItemStack log = player.getInventory().getItem(logSlot);
        Item planks = planksFor(log);
        if (planks == Items.AIR) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.sawhorse.unsupported_wood"), true);
            return InteractionResult.CONSUME;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean creative = player.getAbilities().instabuild;
        if (!creative) {
            log.shrink(1);
            EquipmentSlot breakSlot = saw == player.getOffhandItem()
                    ? EquipmentSlot.OFFHAND
                    : sawSlot == player.getInventory().selected
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.MAINHAND;
            saw.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(breakSlot));
            player.getInventory().setChanged();
        }

        ItemStack output = new ItemStack(planks, 4);
        if (!player.getInventory().add(output)) player.drop(output, false);
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.sawhorse.cut"), true);
        level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.85F, 0.8F);
        return InteractionResult.CONSUME;
    }

    private static boolean isSupportedLog(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ItemTags.LOGS)) return true;
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) return false;
        String path = key.getPath().replaceFirst("^stripped_", "");
        return path.endsWith("_log") || path.endsWith("_wood") || path.endsWith("_stem")
                || path.endsWith("_hyphae") || path.equals("bamboo_block");
    }

    private static Item planksFor(ItemStack stack) {
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) return Items.AIR;
        String path = key.getPath().replaceFirst("^stripped_", "");
        if (path.equals("bamboo_block")) return Items.BAMBOO_PLANKS;
        if (path.contains("crimson")) return Items.CRIMSON_PLANKS;
        if (path.contains("warped")) return Items.WARPED_PLANKS;
        if (path.endsWith("_log")) path = path.substring(0, path.length() - 4);
        else if (path.endsWith("_wood")) path = path.substring(0, path.length() - 5);
        else if (path.endsWith("_stem")) path = path.substring(0, path.length() - 5);
        else if (path.endsWith("_hyphae")) path = path.substring(0, path.length() - 7);
        return switch (path) {
            case "oak" -> Items.OAK_PLANKS;
            case "spruce" -> Items.SPRUCE_PLANKS;
            case "birch" -> Items.BIRCH_PLANKS;
            case "jungle" -> Items.JUNGLE_PLANKS;
            case "acacia" -> Items.ACACIA_PLANKS;
            case "dark_oak" -> Items.DARK_OAK_PLANKS;
            case "mangrove" -> Items.MANGROVE_PLANKS;
            case "cherry" -> Items.CHERRY_PLANKS;
            default -> Items.AIR;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                               BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                        BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
