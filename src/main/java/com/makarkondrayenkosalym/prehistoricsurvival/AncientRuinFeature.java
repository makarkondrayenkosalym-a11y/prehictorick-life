package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Small, hand-built ruin fragment with a readable inscription and a loot chest. */
public final class AncientRuinFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation LOOT =
            new ResourceLocation(PrehistoricSurvival.MOD_ID, "chests/ancient_ruin_cache");

    public AncientRuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,
                origin.getX(), origin.getZ());
        if (surfaceY <= level.getMinBuildHeight() + 2 || surfaceY >= level.getMaxBuildHeight() - 8) return false;

        BlockPos ground = new BlockPos(origin.getX(), surfaceY - 1, origin.getZ());
        BlockState groundState = level.getBlockState(ground);
        if (!groundState.isSolidRender(level, ground) || !level.canSeeSky(ground.above())) return false;
        if (groundState.is(Blocks.SNOW_BLOCK) || groundState.is(Blocks.ICE)
                || groundState.is(Blocks.PACKED_ICE) || groundState.is(Blocks.BLUE_ICE)) return false;

        boolean alongX = random.nextBoolean();
        int placed = 0;
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 3 && Math.abs(z) == 2 && random.nextFloat() < 0.35F) continue;
                if (random.nextFloat() < 0.12F) continue;
                BlockState floor = random.nextFloat() < 0.26F ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                        : random.nextFloat() < 0.30F ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                        : Blocks.STONE_BRICKS.defaultBlockState();
                level.setBlock(local(origin, alongX, x, surfaceY, z), floor, 3);
                placed++;
            }
        }

        // Two broken side walls and a partial entrance arch make the silhouette readable.
        for (int z = -2; z <= 2; z++) {
            int height = 1 + random.nextInt(3);
            for (int y = 1; y <= height; y++) {
                setRuined(level, local(origin, alongX, -3, surfaceY + y, z), random);
                if (random.nextFloat() > 0.20F) {
                    setRuined(level, local(origin, alongX, 3, surfaceY + y, z), random);
                }
            }
        }
        for (int x : new int[]{-2, 2}) {
            for (int y = 1; y <= 3; y++) {
                setRuined(level, local(origin, alongX, x, surfaceY + y, -2), random);
            }
        }
        for (int x = -2; x <= 2; x++) {
            if (random.nextFloat() > 0.15F) {
                setRuined(level, local(origin, alongX, x, surfaceY + 4, -2), random);
            }
        }

        BlockPos marker = local(origin, alongX, 0, surfaceY + 1, 0);
        level.setBlock(marker, ArchaeologyExpansion.ANCIENT_RUIN_MARKER.get().defaultBlockState(), 3);
        BlockPos chestPos = local(origin, alongX, 2, surfaceY + 1, 0);
        Direction chestFacing = alongX ? Direction.WEST : Direction.NORTH;
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, chestFacing), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(LOOT, random.nextLong());
        }

        // Broken inner pillars and scattered rubble complete the half-buried look.
        for (int[] pillar : new int[][]{{-2, 1}, {2, 1}, {-2, -1}, {2, -1}}) {
            int height = 1 + random.nextInt(3);
            for (int y = 1; y <= height; y++) {
                setRuined(level, local(origin, alongX, pillar[0], surfaceY + y, pillar[1]), random);
            }
        }
        return placed > 10;
    }

    private static BlockPos local(BlockPos origin, boolean alongX, int x, int y, int z) {
        return alongX ? origin.offset(x, y - origin.getY(), z)
                : origin.offset(z, y - origin.getY(), x);
    }

    private static void setRuined(WorldGenLevel level, BlockPos pos, RandomSource random) {
        BlockState state = random.nextFloat() < 0.42F
                ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                : random.nextFloat() < 0.38F ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                : Blocks.COBBLESTONE.defaultBlockState();
        level.setBlock(pos, state, 3);
    }
}
