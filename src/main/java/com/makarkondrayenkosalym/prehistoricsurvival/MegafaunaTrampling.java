package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Large animals push through wild undergrowth while actively chasing a player.
 * The largest dinosaurs can knock through a naturally generated tree trunk.
 * Mob griefing, loaded-chunk checks and non-persistent natural leaves protect
 * player-built bases from accidental destruction.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MegafaunaTrampling {
    private static final String NEXT_BREAK_TICK = "prehistoric_survival_next_trample_tick";

    private MegafaunaTrampling() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !(mob.level() instanceof ServerLevel level)
                || !(mob.getTarget() instanceof Player target)
                || !mob.isAlive() || mob.isNoAi() || mob.isPassenger()
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || target.distanceToSqr(mob) > 30.0D * 30.0D
                || mob.tickCount % 4 != Math.floorMod(mob.getId(), 4)) return;

        Vec3 motion = mob.getDeltaMovement();
        if (motion.horizontalDistanceSqr() < 0.006D) return;

        long now = level.getGameTime();
        if (now < mob.getPersistentData().getLong(NEXT_BREAK_TICK)) return;

        double length = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        double dx = motion.x / length;
        double dz = motion.z / length;
        double reach = Math.max(1.0D, mob.getBbWidth() * 0.65D + 0.65D);
        BlockPos front = BlockPos.containing(mob.getX() + dx * reach,
                mob.getY() + 0.15D, mob.getZ() + dz * reach);

        int verticalChecks = Math.max(1, Math.min(3, (int) Math.ceil(mob.getBbHeight())));
        for (int y = 0; y < verticalChecks; y++) {
            BlockPos check = front.above(y);
            if (!level.hasChunkAt(check)) return;
            BlockState state = level.getBlockState(check);

            if (isNaturalFoliage(state)) {
                level.destroyBlock(check, true);
                mob.getPersistentData().putLong(NEXT_BREAK_TICK, now + 9L);
                return;
            }

            if (y <= 1 && isMegafauna(mob) && state.is(BlockTags.LOGS)
                    && hasNaturalCanopy(level, check)) {
                int broken = 0;
                for (int trunkY = 0; trunkY < 2; trunkY++) {
                    BlockPos trunk = check.above(trunkY);
                    if (!level.hasChunkAt(trunk)) break;
                    BlockState trunkState = level.getBlockState(trunk);
                    if (!trunkState.is(BlockTags.LOGS)) break;
                    level.destroyBlock(trunk, true);
                    broken++;
                }
                if (broken > 0) {
                    mob.getPersistentData().putLong(NEXT_BREAK_TICK, now + 65L);
                    return;
                }
            }
        }
    }

    private static boolean isNaturalFoliage(BlockState state) {
        if (state.is(BlockTags.LEAVES)) {
            return !state.hasProperty(LeavesBlock.PERSISTENT)
                    || !state.getValue(LeavesBlock.PERSISTENT);
        }
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.VINE);
    }

    private static boolean hasNaturalCanopy(ServerLevel level, BlockPos trunk) {
        for (int y = 3; y <= 8; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos sample = trunk.offset(x, y, z);
                    if (!level.hasChunkAt(sample)) continue;
                    BlockState leaves = level.getBlockState(sample);
                    if (leaves.is(BlockTags.LEAVES)
                            && leaves.hasProperty(LeavesBlock.PERSISTENT)
                            && !leaves.getValue(LeavesBlock.PERSISTENT)) return true;
                }
            }
        }
        return false;
    }

    private static boolean isMegafauna(Mob mob) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (key == null) return false;
        String id = key.toString();
        String path = key.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("tyrannosaurus") || path.equals("rex")
                || path.contains("spinosaurus") || path.contains("brachiosaurus")
                || path.contains("brontosaurus") || path.contains("mamenchisaurus")
                || path.contains("camarasaurus") || path.contains("omeisaurus")
                || path.contains("shunosaurus") || path.contains("suuwassea")
                || path.contains("amargasaurus") || path.contains("edmontosaurus")
                || path.contains("triceratops") || path.contains("ankylosaurus")
                || path.contains("stegosaurus") || path.contains("mammoth")
                || path.contains("paraceratherium") || path.contains("megatherium")
                || path.contains("yutyrannus") || path.contains("ischigualastia")
                || path.contains("ammit") || id.equals("alexsmobs:bison");
    }
}
