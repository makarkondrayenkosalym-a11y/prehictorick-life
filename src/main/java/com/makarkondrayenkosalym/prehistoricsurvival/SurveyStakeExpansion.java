package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/** A reusable, placeable field flag that records unique biome surveys. */
public final class SurveyStakeExpansion {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrehistoricSurvival.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);

    public static final RegistryObject<Block> SURVEY_STAKE = BLOCKS.register(
            "survey_stake", SurveyStakeBlock::new);
    public static final RegistryObject<Item> SURVEY_STAKE_ITEM = ITEMS.register(
            "survey_stake", () -> new BlockItem(SURVEY_STAKE.get(), new Item.Properties()));

    private SurveyStakeExpansion() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    public static List<RegistryObject<Item>> blockItemsForCreativeTab() {
        return List.of(SURVEY_STAKE_ITEM);
    }

    public static final class SurveyStakeBlock extends Block {
        private static final VoxelShape SHAPE = Shapes.or(
                Block.box(6, 0, 6, 10, 16, 10),
                Block.box(9, 10, 7, 15, 14, 9));

        public SurveyStakeBlock() {
            super(BlockBehaviour.Properties.copy(Blocks.SPRUCE_PLANKS)
                    .mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion());
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                                   CollisionContext context) {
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
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.CONSUME;

            String biomeId = level.getBiome(pos).unwrapKey()
                    .map(key -> key.location().toString()).orElse("minecraft:unknown");
            String dimensionId = level.dimension().location().toString();
            if (JournalData.registerBiomeSurvey(serverPlayer, biomeId, dimensionId, pos)) {
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE,
                        SoundSource.BLOCKS, 0.55F, 1.35F);
                if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                            6, 0.18D, 0.2D, 0.18D, 0.02D);
                }
                serverPlayer.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.survey.complete", biomeId)
                        .withStyle(ChatFormatting.GREEN), true);
            } else {
                serverPlayer.displayClientMessage(Component.translatable(
                        "message.prehistoric_survival.survey.already")
                        .withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.CONSUME;
        }
    }
}
