package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Small, loaded-chunk-only scan for a practical expedition camp. */
public final class ExpeditionCamp {
    private ExpeditionCamp() {}

    public static CampState scan(ServerPlayer player) {
        var level = player.level();
        BlockPos center = player.blockPosition();
        boolean roofed = !level.canSeeSky(center);
        boolean nearFire = false;
        boolean anchor = false;

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-4, -2, -4), center.offset(4, 3, 4))) {
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CampfireBlock
                    && state.hasProperty(CampfireBlock.LIT)
                    && state.getValue(CampfireBlock.LIT)) {
                nearFire = true;
            }
            if (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)
                    || state.is(Blocks.BARREL) || state.getBlock() instanceof BedBlock
                    || level.getBlockEntity(pos) instanceof CampCacheBlockEntity) {
                anchor = true;
            }
            if (nearFire && anchor) break;
        }

        return new CampState(roofed, nearFire, anchor, roofed && nearFire && anchor);
    }

    public record CampState(boolean roofed, boolean nearFire, boolean hasAnchor, boolean comfortable) {}
}
