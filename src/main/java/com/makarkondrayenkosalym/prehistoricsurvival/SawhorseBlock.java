package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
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
        super(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.OAK_PLANKS)
                .strength(1.7F).sound(SoundType.WOOD).noOcclusion());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack other = player.getItemInHand(otherHand);

        ItemStack saw = held.getItem() instanceof HandSawItem ? held
                : other.getItem() instanceof HandSawItem ? other : ItemStack.EMPTY;
        ItemStack log = saw == held ? other : held;
        if (saw.isEmpty() || !isSupportedLog(log)) return InteractionResult.PASS;

        Item planks = planksFor(log);
        if (planks == Items.AIR) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean creative = player.getAbilities().instabuild;
        if (!creative) log.shrink(1);
        if (!creative && player instanceof ServerPlayer serverPlayer) {
            InteractionHand sawHand = saw == held ? hand : otherHand;
            saw.hurtAndBreak(1, serverPlayer,
                    user -> user.broadcastBreakEvent(sawHand));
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
        return stack.is(ItemTags.LOGS) || stack.is(Items.BAMBOO_BLOCK)
                || stack.is(Items.STRIPPED_BAMBOO_BLOCK)
                || stack.is(Items.CRIMSON_HYPHAE) || stack.is(Items.STRIPPED_CRIMSON_HYPHAE)
                || stack.is(Items.WARPED_HYPHAE) || stack.is(Items.STRIPPED_WARPED_HYPHAE);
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
