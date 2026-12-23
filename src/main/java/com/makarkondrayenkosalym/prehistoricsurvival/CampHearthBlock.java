package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;


/**
 * Persistent camp progression anchor. Its blockstate stores the upgrade tier,
 * so no second camp registry or extra block entity is required.
 */
public final class CampHearthBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);

    private static final VoxelShape BASE_SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 3, 14),
            Block.box(4, 3, 4, 12, 6, 12),
            Block.box(6, 6, 6, 10, 9, 10),
            Block.box(3, 2, 3, 5, 5, 5),
            Block.box(11, 2, 3, 13, 5, 5),
            Block.box(3, 2, 11, 5, 5, 13),
            Block.box(11, 2, 11, 13, 5, 13)
    );
    private static final VoxelShape LEVEL_ONE_SHAPE = Shapes.or(BASE_SHAPE,
            Block.box(3, 5, 3, 5, 10, 5), Block.box(11, 5, 3, 13, 10, 5),
            Block.box(3, 5, 11, 5, 10, 13), Block.box(11, 5, 11, 13, 10, 13));
    private static final VoxelShape LEVEL_TWO_SHAPE = Shapes.or(LEVEL_ONE_SHAPE,
            Block.box(2, 6, 2, 14, 7, 3), Block.box(2, 6, 13, 14, 7, 14));
    private static final VoxelShape LEVEL_THREE_SHAPE = Shapes.or(LEVEL_TWO_SHAPE,
            Block.box(7, 5, 7, 9, 14, 9), Block.box(5, 14, 7, 11, 16, 9));

    public CampHearthBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0F, 5.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(LEVEL) == 3 ? 5 : 0)
                .noOcclusion());
        registerDefaultState(defaultBlockState().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                               BlockPos pos, CollisionContext context) {
        return switch (state.getValue(LEVEL)) {
            case 1 -> LEVEL_ONE_SHAPE;
            case 2 -> LEVEL_TWO_SHAPE;
            case 3 -> LEVEL_THREE_SHAPE;
            default -> BASE_SHAPE;
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        int tier = state.getValue(LEVEL);
        if (player.isCrouching()) {
            upgrade(level, pos, state, player);
        } else {
            int radius = ScarecrowBlockEntity.RADIUS + tier * 2;
            ExpeditionCamp.CampState camp = ExpeditionCamp.scan(level, pos);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.camp_hearth.status", tier, radius,
                    camp.workstations(), camp.defenses(), camp.storageCount(),
                    Component.translatable(camp.roofed()
                            ? "message.prehistoric_survival.camp_hearth.roofed"
                            : "message.prehistoric_survival.camp_hearth.open"),
                    Component.translatable(camp.nearFire()
                            ? "message.prehistoric_survival.camp_hearth.fire_lit"
                            : "message.prehistoric_survival.camp_hearth.fire_out"),
                    Component.translatable(camp.comfortable()
                            ? "message.prehistoric_survival.camp_hearth.rest_ready"
                            : "message.prehistoric_survival.camp_hearth.rest_poor"),
                    Component.translatable(camp.nearDryingRack()
                            ? "message.prehistoric_survival.camp_hearth.drying_yes"
                            : "message.prehistoric_survival.camp_hearth.drying_no"))
                    .withStyle(net.minecraft.ChatFormatting.GOLD), false);
            double thirstReduction = 100.0D * (1.0D - 0.82D * (1.0D - tier * 0.035D));
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.camp_hearth.current_benefits",
                    radius, String.format(java.util.Locale.ROOT, "%.1f", thirstReduction),
                    String.format(java.util.Locale.ROOT, "%.2f", 0.30D + tier * 0.08D),
                    String.format(java.util.Locale.ROOT, "%.2f", tier * 1.25D),
                    Component.translatable(camp.comfortable()
                            ? "message.prehistoric_survival.camp_hearth.active"
                            : "message.prehistoric_survival.camp_hearth.inactive"))
                    .withStyle(net.minecraft.ChatFormatting.AQUA), false);
            if (tier < 3) {
                int nextTier = tier + 1;
                double nextThirstReduction = 100.0D * (1.0D - 0.82D * (1.0D - nextTier * 0.035D));
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.camp_hearth.next_benefits",
                        nextTier, 10 + nextTier * 2,
                        String.format(java.util.Locale.ROOT, "%.1f", nextThirstReduction),
                        String.format(java.util.Locale.ROOT, "%.2f", 0.30D + nextTier * 0.08D),
                        String.format(java.util.Locale.ROOT, "%.2f", nextTier * 1.25D),
                        costDescription(tier))
                        .withStyle(net.minecraft.ChatFormatting.YELLOW), false);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.camp_hearth.max")
                        .withStyle(net.minecraft.ChatFormatting.GREEN), false);
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.camp_hearth.hint"), false);
        }
        return InteractionResult.CONSUME;
    }

    private static void upgrade(Level level, BlockPos pos, BlockState state, Player player) {
        int tier = state.getValue(LEVEL);
        if (tier >= 3) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.camp_hearth.max").withStyle(net.minecraft.ChatFormatting.GREEN), true);
            return;
        }

        Item[] items;
        int[] amounts;
        switch (tier) {
            case 0 -> {
                items = new Item[]{Items.COBBLESTONE, Items.STICK, Items.LEATHER};
                amounts = new int[]{12, 8, 4};
            }
            case 1 -> {
                items = new Item[]{Items.BONE, CampExpansion.TANNED_HIDE.get(), Items.IRON_NUGGET};
                amounts = new int[]{8, 4, 4};
            }
            default -> {
                items = new Item[]{Items.STONE_BRICKS, CampExpansion.TANNED_HIDE.get(),
                        Items.STRING, Items.IRON_INGOT};
                amounts = new int[]{12, 8, 8, 4};
            }
        }

        if (!player.getAbilities().instabuild) {
            for (int i = 0; i < items.length; i++) {
                if (count(player, items[i]) < amounts[i]) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.camp_hearth.materials",
                            costDescription(tier)).withStyle(net.minecraft.ChatFormatting.RED), true);
                    return;
                }
            }
            for (int i = 0; i < items.length; i++) consume(player, items[i], amounts[i]);
        }

        int next = tier + 1;
        level.setBlock(pos, state.setValue(LEVEL, next), 3);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS,
                0.8F, 0.9F + next * 0.08F);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.45F, 1.3F);
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    8 + next * 3, 0.35D, 0.25D, 0.35D, 0.025D);
        }
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.camp_hearth.upgraded", next)
                .withStyle(net.minecraft.ChatFormatting.GREEN), true);
    }

    private static Component costDescription(int tier) {
        String key = switch (tier) {
            case 0 -> "message.prehistoric_survival.camp_hearth.cost.level_1";
            case 1 -> "message.prehistoric_survival.camp_hearth.cost.level_2";
            default -> "message.prehistoric_survival.camp_hearth.cost.level_3";
        };
        return Component.translatable(key);
    }

    private static int count(Player player, Item item) {
        int amount = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) amount += stack.getCount();
        }
        return amount;
    }

    private static void consume(Player player, Item item, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
    }

    public static int findLevel(Level level, BlockPos center, int radius) {
        int best = -1;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -4, -radius),
                center.offset(radius, 4, radius))) {
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.is(CampExpansion.CAMP_HEARTH.get())) {
                best = Math.max(best, state.getValue(LEVEL));
            }
        }
        return best;
    }
}
