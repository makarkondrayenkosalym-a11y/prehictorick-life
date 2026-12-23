package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.util.RandomSource;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Functional second-generation expedition camp equipment and late-game field tools.
 * All gameplay effects are server-authoritative; no extra block entities or chunk tickets are used.
 */
public final class CampExpansion {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Block> TANNING_RACK =
            BLOCKS.register("tanning_rack", TanningRackBlock::new);
    public static final RegistryObject<Block> WATER_CISTERN =
            BLOCKS.register("water_cistern", WaterCisternBlock::new);
    public static final RegistryObject<Block> ALARM_POST =
            BLOCKS.register("alarm_post", AlarmPostBlock::new);
    public static final RegistryObject<Block> SPIKED_BARRICADE =
            BLOCKS.register("spiked_barricade", SpikedBarricadeBlock::new);
    public static final RegistryObject<Block> REINFORCED_PALISADE =
            BLOCKS.register("reinforced_palisade", ReinforcedPalisadeBlock::new);
    public static final RegistryObject<Block> REINFORCED_GATE =
            BLOCKS.register("reinforced_gate", ReinforcedGateBlock::new);
    public static final RegistryObject<Block> BONE_WORKBENCH =
            BLOCKS.register("bone_workbench", BoneWorkbenchBlock::new);
    public static final RegistryObject<Block> FIELD_CLINIC =
            BLOCKS.register("field_clinic", FieldClinicBlock::new);
    public static final RegistryObject<Block> HUNTING_BLIND =
            BLOCKS.register("hunting_blind", HuntingBlindBlock::new);
    public static final RegistryObject<Block> WATCHTOWER =
            BLOCKS.register("watchtower", WatchtowerBlock::new);
    public static final RegistryObject<Block> FLETCHING_RACK =
            BLOCKS.register("fletching_rack", FletchingRackBlock::new);
    /** Temporary, player-harvestable remains. It has no BlockItem and is never placed by players. */
    public static final RegistryObject<Block> CARCASS =
            BLOCKS.register("carcass", CarcassBlock::new);
    public static final RegistryObject<Block> CAMP_HEARTH =
            BLOCKS.register("camp_hearth", CampHearthBlock::new);

    public static final RegistryObject<Item> TANNING_RACK_ITEM = blockItem("tanning_rack", TANNING_RACK);
    public static final RegistryObject<Item> WATER_CISTERN_ITEM = blockItem("water_cistern", WATER_CISTERN);
    public static final RegistryObject<Item> ALARM_POST_ITEM = blockItem("alarm_post", ALARM_POST);
    public static final RegistryObject<Item> SPIKED_BARRICADE_ITEM = blockItem("spiked_barricade", SPIKED_BARRICADE);
    public static final RegistryObject<Item> REINFORCED_PALISADE_ITEM =
            blockItem("reinforced_palisade", REINFORCED_PALISADE);
    public static final RegistryObject<Item> REINFORCED_GATE_ITEM = blockItem("reinforced_gate", REINFORCED_GATE);
    public static final RegistryObject<Item> BONE_WORKBENCH_ITEM = blockItem("bone_workbench", BONE_WORKBENCH);
    public static final RegistryObject<Item> FIELD_CLINIC_ITEM = blockItem("field_clinic", FIELD_CLINIC);
    public static final RegistryObject<Item> HUNTING_BLIND_ITEM = blockItem("hunting_blind", HUNTING_BLIND);
    public static final RegistryObject<Item> WATCHTOWER_ITEM = blockItem("watchtower", WATCHTOWER);
    public static final RegistryObject<Item> FLETCHING_RACK_ITEM = blockItem("fletching_rack", FLETCHING_RACK);
    public static final RegistryObject<Item> CAMP_HEARTH_ITEM = blockItem("camp_hearth", CAMP_HEARTH);

    public static final RegistryObject<Item> TANNED_HIDE =
            ITEMS.register("tanned_hide", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ANIMAL_SINEW =
            ITEMS.register("animal_sinew", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BONE_ARMOR_PLATE =
            ITEMS.register("bone_armor_plate", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_ROPE =
            ITEMS.register("reinforced_rope", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FIELD_POULTICE =
            ITEMS.register("field_poultice", FieldPoulticeItem::new);
    public static final RegistryObject<Item> HUNTER_HORN =
            ITEMS.register("hunter_horn", HunterHornItem::new);
    public static final RegistryObject<Item> FIELD_REPAIR_KIT =
            ITEMS.register("field_repair_kit", FieldRepairKitItem::new);
    public static final RegistryObject<Item> ANTISEPTIC_DRESSING =
            ITEMS.register("antiseptic_dressing", AntisepticDressingItem::new);
    public static final RegistryObject<Item> FUR_HOOD =
            ITEMS.register("fur_hood", () -> new FurArmorItem(net.minecraft.world.item.ArmorItem.Type.HELMET));
    public static final RegistryObject<Item> FUR_COAT =
            ITEMS.register("fur_coat", () -> new FurArmorItem(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<Item> FUR_LEGGINGS =
            ITEMS.register("fur_leggings", () -> new FurArmorItem(net.minecraft.world.item.ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<Item> FUR_BOOTS =
            ITEMS.register("fur_boots", () -> new FurArmorItem(net.minecraft.world.item.ArmorItem.Type.BOOTS));
    public static final RegistryObject<Item> SIGNAL_FLARE =
            ITEMS.register("signal_flare", SignalFlareItem::new);
    public static final RegistryObject<Item> FILTER_CARTRIDGE =
            ITEMS.register("filter_cartridge", FilterCartridgeItem::new);
    public static final RegistryObject<Item> TRAIL_RATIONS =
            ITEMS.register("trail_rations", () -> new MeatFoodItem(11, 1.00F, true, 1_800_000L, true));
    public static final RegistryObject<Item> STEEL_SPEAR =
            ITEMS.register("steel_spear", () -> new ReachSpearItem(Tiers.DIAMOND, 5, -2.35F,
                    new Item.Properties().durability(1_500), 1.35D, "steel_spear"));

    private CampExpansion() {}

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new CampEquipmentBlockItem(block.get(),
                "tooltip.prehistoric_survival.block." + name));
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    /** Non-block supplies and equipment for the Items creative tab. */
    public static List<RegistryObject<Item>> itemsForCreativeTab() {
        return List.of(TANNED_HIDE, ANIMAL_SINEW, BONE_ARMOR_PLATE, REINFORCED_ROPE,
                FIELD_POULTICE, HUNTER_HORN, FIELD_REPAIR_KIT, ANTISEPTIC_DRESSING,
                FUR_HOOD, FUR_COAT, FUR_LEGGINGS, FUR_BOOTS,
                SIGNAL_FLARE, FILTER_CARTRIDGE, STEEL_SPEAR);
    }

    /** Camp building blocks are deliberately listed separately from loose items. */
    public static List<RegistryObject<Item>> blockItemsForCreativeTab() {
        return List.of(TANNING_RACK_ITEM, WATER_CISTERN_ITEM, ALARM_POST_ITEM, SPIKED_BARRICADE_ITEM,
                REINFORCED_PALISADE_ITEM, REINFORCED_GATE_ITEM, BONE_WORKBENCH_ITEM,
                FIELD_CLINIC_ITEM, HUNTING_BLIND_ITEM, WATCHTOWER_ITEM, FLETCHING_RACK_ITEM,
                CAMP_HEARTH_ITEM);
    }

    public static List<RegistryObject<Item>> foodForCreativeTab() {
        return List.of(TRAIL_RATIONS);
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static boolean consume(Player player, Item item, int amount) {
        if (player.getAbilities().instabuild) return true;
        if (count(player, item) < amount) return false;
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        return remaining == 0;
    }

    private static JournalData.Species species(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? null : JournalData.species(key.toString());
    }

    /**
     * A compact field station for making primitive arrows. One flint shard, two dry
     * branches and a feather become four arrows; a cutting tool is required and worn.
     */
    public static final class FletchingRackBlock extends Block {
        public FletchingRackBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.1F, 3.2F).sound(SoundType.WOOD).noOcclusion());
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack tool = player.getItemInHand(hand);
            if (level.isClientSide) return InteractionResult.sidedSuccess(true);

            boolean hasCuttingTool = tool.is(PrimitiveForaging.FLINT_HATCHET.get())
                    || tool.is(PrimitiveForaging.STONE_HATCHET.get())
                    || tool.is(PrehistoricSurvival.FIELD_KNIFE.get())
                    || tool.is(PrehistoricSurvival.MACHETE.get());
            if (!hasCuttingTool) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.fletching.need_tool").withStyle(ChatFormatting.GOLD), true);
                return InteractionResult.CONSUME;
            }

            boolean creative = player.getAbilities().instabuild;
            if (!creative && (count(player, PrimitiveForaging.FLINT_SHARD.get()) < 1
                    || count(player, PrimitiveForaging.DRY_BRANCH.get()) < 2
                    || count(player, Items.FEATHER) < 1)) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.fletching.need_materials").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }

            if (!creative) {
                consume(player, PrimitiveForaging.FLINT_SHARD.get(), 1);
                consume(player, PrimitiveForaging.DRY_BRANCH.get(), 2);
                consume(player, Items.FEATHER, 1);
                if (tool.isDamageableItem()) {
                    tool.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
                }
            }

            int arrowOutput = 4 + CampBlockUpgrades.level(level, pos);
            giveOrDrop(player, new ItemStack(Items.ARROW, arrowOutput));
            level.playSound(null, pos, SoundEvents.ARROW_SHOOT, SoundSource.BLOCKS, 0.65F, 0.9F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT,
                        pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                        5, 0.18D, 0.08D, 0.18D, 0.02D);
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.fletching.crafted").withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.CONSUME;
        }
    }

    /** Turns a vanilla leather drop into a durable crafting hide at a dedicated camp station. */
    public static final class TanningRackBlock extends Block {
        private static final VoxelShape SHAPE = Shapes.or(
                Block.box(2, 0, 2, 4, 9, 4), Block.box(12, 0, 2, 14, 9, 4),
                Block.box(2, 0, 12, 4, 9, 14), Block.box(12, 0, 12, 14, 9, 14),
                Block.box(1, 8, 1, 15, 10, 15), Block.box(3, 10, 3, 4, 16, 13),
                Block.box(12, 10, 3, 13, 16, 13), Block.box(3, 14, 3, 13, 16, 13));

        public TanningRackBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.0F).sound(SoundType.WOOD).noOcclusion());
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
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(Items.LEATHER)) {
                if (!level.isClientSide && held.isEmpty()) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.tanning.need_hide"), true);
                }
                return held.isEmpty() ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
            }
            if (level.isClientSide) return InteractionResult.SUCCESS;
            int upgradeTier = CampBlockUpgrades.level(level, pos);
            boolean needsSinew = upgradeTier >= 2;
            if (!player.getAbilities().instabuild && count(player, PrimitiveForaging.BARK_CORD.get()) < 1) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.tanning.need_cord"), true);
                return InteractionResult.CONSUME;
            }
            if (needsSinew && !player.getAbilities().instabuild
                    && count(player, ANIMAL_SINEW.get()) < 1) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.tanning.need_sinew"), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
                consume(player, PrimitiveForaging.BARK_CORD.get(), 1);
                if (needsSinew) consume(player, ANIMAL_SINEW.get(), 1);
            }
            giveOrDrop(player, new ItemStack(TANNED_HIDE.get(), 1 + upgradeTier));
            level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.8F, 0.9F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.tanning.finished"), true);
            return InteractionResult.CONSUME;
        }
    }

    /** Stores rainwater in eight measured portions and refills a completely empty waterskin. */
    public static final class WaterCisternBlock extends Block {
        public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 8);

        public WaterCisternBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.4F)
                    .sound(SoundType.WOOD));
            registerDefaultState(defaultBlockState().setValue(LEVEL, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LEVEL);
        }

        @Override
        public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
            super.onPlace(state, level, pos, oldState, moved);
            if (!level.isClientSide && !oldState.is(this)) level.scheduleTick(pos, this, 1_200);
        }

        @Override
        public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(LEVEL) < 8 && level.isRainingAt(pos.above()) && level.canSeeSky(pos.above())) {
                level.setBlock(pos, state.setValue(LEVEL, state.getValue(LEVEL) + 1), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL,
                        SoundSource.BLOCKS, 0.18F, 0.95F + random.nextFloat() * 0.1F);
            }
            if (level.getBlockState(pos).is(this)) level.scheduleTick(pos, this,
                    CampBlockUpgrades.cisternInterval(level, pos));
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack held = player.getItemInHand(hand);
            if (level.isClientSide) return held.getItem() instanceof WaterskinItem
                    ? InteractionResult.SUCCESS : InteractionResult.sidedSuccess(true);
            if (held.getItem() instanceof WaterskinItem) {
                if (WaterskinItem.waterUnits(held) > 0) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.cistern.empty_flask"), true);
                    return InteractionResult.CONSUME;
                }
                int stored = state.getValue(LEVEL);
                if (stored < 3) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.cistern.not_enough"), true);
                    return InteractionResult.CONSUME;
                }
                WaterskinItem.refillRainwater(held);
                level.setBlock(pos, state.setValue(LEVEL, stored - 3), 3);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.cistern.filled", stored - 3), true);
                return InteractionResult.CONSUME;
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.cistern.status", state.getValue(LEVEL), 8), true);
            return InteractionResult.CONSUME;
        }
    }

    /** A manually operated camp alarm that briefly highlights catalogued predators nearby. */
    public static final class AlarmPostBlock extends Block {
        private static final String COOLDOWN = "prehistoric_survival_alarm_cooldown";
        private static final VoxelShape SHAPE = Shapes.or(
                Block.box(5, 0, 5, 11, 2, 11),
                Block.box(7, 2, 7, 9, 14, 9),
                Block.box(2, 12, 7, 7, 14, 9),
                Block.box(9, 12, 7, 14, 14, 9),
                Block.box(6, 14, 6, 10, 16, 10));

        public AlarmPostBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.8F).sound(SoundType.WOOD).noOcclusion());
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
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            long now = level.getGameTime();
            int upgradeTier = CampBlockUpgrades.level(level, pos);
            long alarmCooldown = Math.max(40L, 100L - upgradeTier * 20L);
            if (player.getPersistentData().getLong(COOLDOWN) > now) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.alarm.cooldown"), true);
                return InteractionResult.CONSUME;
            }
            player.getPersistentData().putLong(COOLDOWN, now + alarmCooldown);
            level.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.35F, 0.85F);
            int marked = 0;
            AABB area = new AABB(pos).inflate(32.0D + upgradeTier * 8.0D,
                    12.0D, 32.0D + upgradeTier * 8.0D);
            for (Mob mob : level.getEntitiesOfClass(Mob.class, area, Mob::isAlive)) {
                JournalData.Species entry = species(mob);
                if (entry == null || entry.threat() < 2) continue;
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false));
                marked++;
            }
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.alarm.marked", marked).withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }
    }

    /** A defensive ground spike strip; only dangerous catalogued wildlife triggers it. */
    public static final class SpikedBarricadeBlock extends Block {
        private static final String NEXT_HIT = "prehistoric_survival_spiked_barricade_next_hit";

        public SpikedBarricadeBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(3.0F, 5.0F).sound(SoundType.WOOD).noOcclusion());
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level.isClientSide || !(entity instanceof Mob mob) || !mob.isAlive()) {
                super.stepOn(level, pos, state, entity);
                return;
            }
            JournalData.Species entry = species(mob);
            long now = level.getGameTime();
            if (entry != null && entry.threat() >= 3
                    && mob.getPersistentData().getLong(NEXT_HIT) <= now) {
                mob.getPersistentData().putLong(NEXT_HIT, now + 30L);
                int barricadeTier = CampBlockUpgrades.level(level, pos);
                mob.hurt(level.damageSources().generic(), entry.threat() >= 8
                        ? 1.0F + barricadeTier * 0.5F : 2.5F + barricadeTier * 0.75F);
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0, true, false));
                level.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.55F, 0.8F);
            }
            super.stepOn(level, pos, state, entity);
        }
    }

    /** A much harder outer wall intended for late-game camp perimeters. */
    public static final class ReinforcedPalisadeBlock extends Block {
        private static final VoxelShape WALL = Block.box(1, 0, 2, 15, 16, 14);

        public ReinforcedPalisadeBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(8.0F, 14.0F).sound(SoundType.WOOD)
                    .noOcclusion().requiresCorrectToolForDrops());
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return WALL;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
            return WALL;
        }
    }

    /** Heavy gate with the same familiar right-click operation as the first palisade gate. */
    public static final class ReinforcedGateBlock extends Block {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
        private static final VoxelShape CLOSED_NS = Block.box(1, 0, 5, 15, 16, 11);
        private static final VoxelShape CLOSED_EW = Block.box(5, 0, 1, 11, 16, 15);
        private static final VoxelShape OPEN_N = Block.box(1, 0, 1, 4, 16, 15);
        private static final VoxelShape OPEN_E = Block.box(1, 0, 12, 15, 16, 15);
        private static final VoxelShape OPEN_S = Block.box(12, 0, 1, 15, 16, 15);
        private static final VoxelShape OPEN_W = Block.box(1, 0, 1, 15, 16, 4);

        public ReinforcedGateBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(7.5F, 13.0F).sound(SoundType.METAL).noOcclusion());
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, OPEN);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(OPEN, false);
        }

        @Override
        public BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        public BlockState mirror(BlockState state, Mirror mirror) {
            return state.rotate(mirror.getRotation(state.getValue(FACING)));
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) {
                BlockState changed = state.cycle(OPEN);
                level.setBlock(pos, changed, 3);
                level.playSound(null, pos,
                        changed.getValue(OPEN) ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
                        SoundSource.BLOCKS, 0.9F, 0.8F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        private VoxelShape shape(BlockState state) {
            if (state.getValue(OPEN)) {
                return switch (state.getValue(FACING)) {
                    case NORTH -> OPEN_N;
                    case EAST -> OPEN_E;
                    case SOUTH -> OPEN_S;
                    case WEST -> OPEN_W;
                    default -> CLOSED_NS;
                };
            }
            return state.getValue(FACING).getAxis() == Direction.Axis.Z ? CLOSED_NS : CLOSED_EW;
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape(state);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
            return shape(state);
        }
    }

    /** Converts bones and hide into a plate component used by advanced equipment recipes. */
    public static final class BoneWorkbenchBlock extends Block {
        private static final VoxelShape SHAPE = Shapes.or(
                Block.box(1, 0, 1, 15, 2, 15),
                Block.box(2, 2, 2, 4, 9, 4), Block.box(12, 2, 2, 14, 9, 4),
                Block.box(2, 2, 12, 4, 9, 14), Block.box(12, 2, 12, 14, 9, 14),
                Block.box(1, 9, 1, 15, 12, 15),
                Block.box(3, 12, 3, 13, 13, 13), Block.box(6, 12, 6, 10, 14, 10));

        public BoneWorkbenchBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(3.0F).sound(SoundType.WOOD).noOcclusion());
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
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(ArchaeologyExpansion.FOSSIL_FRAGMENT.get())) {
                if (level.isClientSide) return InteractionResult.SUCCESS;
                if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.CONSUME;
                int fragments = count(player, ArchaeologyExpansion.FOSSIL_FRAGMENT.get());
                int teeth = count(player, ArchaeologyExpansion.FOSSIL_TOOTH.get());
                int amber = count(player, ArchaeologyExpansion.AMBER.get());
                int resin = count(player, ArchaeologyExpansion.ANCIENT_RESIN.get());
                int paper = count(player, Items.PAPER);
                if (fragments < 4 || teeth < 1 || amber < 1 || resin < 1 || paper < 1) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.bone_bench.specimen_recipe"), true);
                    return InteractionResult.CONSUME;
                }
                if (!player.getAbilities().instabuild) {
                    consume(player, ArchaeologyExpansion.FOSSIL_FRAGMENT.get(), 4);
                    consume(player, ArchaeologyExpansion.FOSSIL_TOOTH.get(), 1);
                    consume(player, ArchaeologyExpansion.AMBER.get(), 1);
                    consume(player, ArchaeologyExpansion.ANCIENT_RESIN.get(), 1);
                    consume(player, Items.PAPER, 1);
                }
                giveOrDrop(player, new ItemStack(ArchaeologyExpansion.ANCIENT_SPECIMEN.get()));
                JournalData.registerSpecimenRestored(serverPlayer);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 1.3F);
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.bone_bench.specimen_finished"), true);
                return InteractionResult.CONSUME;
            }
            if (!held.isEmpty()) return InteractionResult.PASS;
            if (level.isClientSide) return InteractionResult.SUCCESS;
            int upgradeTier = CampBlockUpgrades.level(level, pos);
            int requiredBones = upgradeTier == 1 ? 2 : 3;
            if (count(player, Items.BONE) < requiredBones || count(player, Items.LEATHER) < 1) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.bone_bench.recipe"), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) {
                consume(player, Items.BONE, requiredBones);
                consume(player, Items.LEATHER, 1);
            }
            int plateOutput = upgradeTier >= 2 ? 2 : 1;
            giveOrDrop(player, new ItemStack(BONE_ARMOR_PLATE.get(), plateOutput));
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7F, 1.15F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.bone_bench.finished"), true);
            return InteractionResult.CONSUME;
        }
    }

    /** A dedicated treatment station; expensive poultices cure infections and bandages/splints work normally. */
    public static final class FieldClinicBlock extends Block {
        public FieldClinicBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.5F).sound(SoundType.WOOD).noOcclusion());
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            ItemStack held = player.getItemInHand(hand);
            if (level.isClientSide) {
                return held.is(FIELD_POULTICE.get()) || held.is(PrehistoricSurvival.BANDAGE.get())
                        || held.is(PrehistoricSurvival.SPLINT.get())
                        ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            int clinicTier = CampBlockUpgrades.level(level, pos);
            boolean treated = false;
            if (held.is(FIELD_POULTICE.get())) {
                if (SurvivalIllnesses.hasIllness(serverPlayer)) {
                    treated = SurvivalIllnesses.treat(serverPlayer);
                } else {
                    treated = SurvivalInjuries.treat(serverPlayer, false, clinicTier)
                            || SurvivalInjuries.treat(serverPlayer, true, clinicTier);
                }
            } else if (held.is(PrehistoricSurvival.BANDAGE.get())) {
                treated = SurvivalInjuries.treat(serverPlayer, false, clinicTier);
            } else if (held.is(PrehistoricSurvival.SPLINT.get())) {
                treated = SurvivalInjuries.treat(serverPlayer, true, clinicTier);
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.clinic.use_supplies"), true);
                return InteractionResult.CONSUME;
            }
            if (treated && !player.getAbilities().instabuild) held.shrink(1);
            return InteractionResult.CONSUME;
        }
    }

    /** A camouflaged blind: crouch at the entrance to briefly hide from sight-based hunters. */
    public static final class HuntingBlindBlock extends Block {
        private static final String COOLDOWN = "prehistoric_survival_blind_cooldown";

        public HuntingBlindBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.2F).sound(SoundType.WOOD).noOcclusion());
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (!player.isCrouching()) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.blind.crouch"), true);
                return InteractionResult.CONSUME;
            }
            long now = level.getGameTime();
            if (player.getPersistentData().getLong(COOLDOWN) > now) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.blind.cooldown"), true);
                return InteractionResult.CONSUME;
            }
            player.getPersistentData().putLong(COOLDOWN, now + 500L);
            for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(9.0D), Mob::isAlive)) {
                if (mob.getTarget() == player) {
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                }
            }
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, true, false));
            level.playSound(null, pos, SoundEvents.GRASS_STEP, SoundSource.BLOCKS, 0.7F, 0.75F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.blind.hidden"), true);
            return InteractionResult.CONSUME;
        }
    }

    /** Elevated lookout that briefly marks nearby catalogued animals for the whole party. */
    public static final class WatchtowerBlock extends Block {
        private static final String COOLDOWN = "prehistoric_survival_watchtower_cooldown";

        private static final VoxelShape PLATFORM = Shapes.or(
                Block.box(1, 0, 1, 3, 16, 3), Block.box(13, 0, 1, 15, 16, 3),
                Block.box(1, 0, 13, 3, 16, 15), Block.box(13, 0, 13, 15, 16, 15),
                Block.box(0, 9, 0, 16, 11, 16),
                Block.box(0, 11, 0, 2, 16, 16), Block.box(14, 11, 0, 16, 16, 16));

        public WatchtowerBlock() {
            super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(3.5F).sound(SoundType.WOOD).noOcclusion().requiresCorrectToolForDrops());
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return PLATFORM;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                            CollisionContext context) {
            return PLATFORM;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                     InteractionHand hand, BlockHitResult hit) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            long now = level.getGameTime();
            int upgradeTier = CampBlockUpgrades.level(level, pos);
            if (player.getPersistentData().getLong(COOLDOWN) > now) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.watchtower.cooldown"), true);
                return InteractionResult.CONSUME;
            }
            player.getPersistentData().putLong(COOLDOWN,
                    now + Math.max(400L, 1_200L - upgradeTier * 200L));
            int marked = 0;
            AABB area = new AABB(pos).inflate(48.0D + upgradeTier * 12.0D,
                    20.0D + upgradeTier * 4.0D, 48.0D + upgradeTier * 12.0D);
            for (Mob mob : level.getEntitiesOfClass(Mob.class, area, Mob::isAlive)) {
                JournalData.Species entry = species(mob);
                if (entry == null) continue;
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,
                        120 + upgradeTier * 40, 0, true, false));
                marked++;
            }
            level.playSound(null, pos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 0.75F, 0.95F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.watchtower.marked", marked), true);
            return InteractionResult.CONSUME;
        }
    }

    public static final class FieldPoulticeItem extends Item {
        public FieldPoulticeItem() {
            super(new Item.Properties().stacksTo(8));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) return InteractionResultHolder.success(stack);
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.pass(stack);
            boolean treated = SurvivalIllnesses.treat(serverPlayer);
            if (treated && !player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
    }

    /** A risky loud signal: lesser hunters hesitate, but apex predators are drawn toward the caller. */
    public static final class HunterHornItem extends Item {
        public HunterHornItem() {
            super(new Item.Properties().stacksTo(1));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) return InteractionResultHolder.success(stack);
            if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE,
                    SoundSource.PLAYERS, 1.6F, 0.72F);
            int drivenOff = 0;
            int drawnIn = 0;
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(26.0D),
                    Mob::isAlive)) {
                JournalData.Species entry = species(mob);
                if (entry == null || entry.threat() < 2) continue;
                if (entry.threat() >= 8) {
                    mob.setTarget(player);
                    drawnIn++;
                } else if (entry.threat() <= 5 && mob.getTarget() == player) {
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, true, false));
                    drivenOff++;
                }
            }
            player.getCooldowns().addCooldown(this, 600);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.horn.result", drivenOff, drawnIn)
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.consume(stack);
        }
    }

    /** Repairs one damaged tool or weapon in the opposite hand; cannot repair armour or itself. */
    public static final class FieldRepairKitItem extends Item {
        public FieldRepairKitItem() {
            super(new Item.Properties().stacksTo(8));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack kit = player.getItemInHand(hand);
            ItemStack target = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (level.isClientSide) return InteractionResultHolder.success(kit);
            if (!target.isDamageableItem() || target.getItem() instanceof net.minecraft.world.item.ArmorItem
                    || target.getDamageValue() <= 0) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.repair_kit.no_target"), true);
                return InteractionResultHolder.fail(kit);
            }
            int repair = Math.max(1, Math.min(240, target.getMaxDamage() / 3));
            target.setDamageValue(Math.max(0, target.getDamageValue() - repair));
            if (!player.getAbilities().instabuild) kit.shrink(1);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.repair_kit.repaired", repair), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE,
                    SoundSource.PLAYERS, 0.7F, 1.2F);
            return InteractionResultHolder.consume(kit);
        }
    }

    /** A costly flare briefly outlines known wildlife, useful for finding threats before nightfall. */
    public static final class SignalFlareItem extends Item {
        public SignalFlareItem() {
            super(new Item.Properties().stacksTo(8));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) return InteractionResultHolder.success(stack);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        player.getX(), player.getY() + 1.2D, player.getZ(), 30,
                        0.35D, 0.55D, 0.35D, 0.025D);
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        player.getX(), player.getY() + 1.4D, player.getZ(), 18,
                        0.25D, 0.45D, 0.25D, 0.01D);
                int marked = 0;
                for (Mob mob : level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(40.0D, 18.0D, 40.0D), Mob::isAlive)) {
                    if (species(mob) == null) continue;
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 180, 0, true, false));
                    marked++;
                }
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.signal_flare.marked", marked), true);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundSource.PLAYERS, 1.1F, 0.85F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.getCooldowns().addCooldown(this, 200);
            return InteractionResultHolder.consume(stack);
        }
    }

    /** Restores eight durability points to the reusable charcoal water filter. */
    public static final class FilterCartridgeItem extends Item {
        public FilterCartridgeItem() {
            super(new Item.Properties().stacksTo(16));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack cartridge = player.getItemInHand(hand);
            ItemStack filter = player.getItemInHand(hand == InteractionHand.MAIN_HAND
                    ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (level.isClientSide) return InteractionResultHolder.success(cartridge);
            if (!(filter.getItem() instanceof WaterFilterItem) || filter.getDamageValue() <= 0) {
                player.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.filter_cartridge.no_filter"), true);
                return InteractionResultHolder.fail(cartridge);
            }
            filter.setDamageValue(Math.max(0, filter.getDamageValue() - 8));
            if (!player.getAbilities().instabuild) cartridge.shrink(1);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.filter_cartridge.refilled"), true);
            return InteractionResultHolder.consume(cartridge);
        }
    }
}
