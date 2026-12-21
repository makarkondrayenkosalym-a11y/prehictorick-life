package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * Gives existing crocodilians and aquatic hunters a dangerous presence during
 * river crossings. Tracking skill increases the distance at which movement is
 * noticed; only nearby configured aquatic predators are affected.
 */
public final class RiverAmbushManager {
    private static final String NEXT_WARNING = "prehistoric_survival_next_river_warning";
    private static final Set<String> AQUATIC_HUNTERS = Set.of(
            "prehistoricfauna:brachychampsa",
            "prehistoricfauna:calsoyasuchus",
            "unearthed_journey:purussaurus",
            "unearthed_journey:alligator",
            "unearthed_journey:megalodon",
            "unearthed_journey:livyatan",
            "alexsmobs:caiman",
            "shineals_prehistoric_expansion:spinosaurus",
            "shineals_prehistoric_expansion:dunkleosteus"
    );

    private RiverAmbushManager() {}

    public static void tick(Player source) {
        if (!(source instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || !player.isAlive() || player.isCreative() || player.isSpectator()
                || !player.isInWaterOrBubble()) return;

        int trackingLevel = JournalData.skillLevel(player, "TrackingExperience");
        double warningRange = Math.min(28.0D, 14.0D + Math.max(0, trackingLevel - 1) * 2.0D);
        Mob nearest = level.getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(warningRange),
                        RiverAmbushManager::isAquaticHunter)
                .stream()
                .filter(mob -> mob.isAlive() && (mob.isInWaterOrBubble()
                        || hasNearbyWater(level, mob.blockPosition())))
                .min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)))
                .orElse(null);
        if (nearest == null) return;

        long now = level.getGameTime();
        CompoundTag data = player.getPersistentData();
        if (now >= data.getLong(NEXT_WARNING)
                && nearest.distanceToSqr(player) <= warningRange * warningRange) {
            data.putLong(NEXT_WARNING, now + 160L);
            String warning = trackingLevel >= 4
                    ? "Ты замечаешь тень хищника под водой."
                    : "Вода рядом тревожно колышется...";
            player.displayClientMessage(Component.literal(warning)
                    .withStyle(ChatFormatting.AQUA), true);
        }

        // Aquatic hunters only acquire a swimmer at close range. They never
        // override another target or chase players who are merely walking by.
        if (nearest.getTarget() == null && player.isInWaterOrBubble()
                && nearest.isInWaterOrBubble()
                && nearest.distanceToSqr(player) <= 9.5D * 9.5D) {
            nearest.setTarget(player);
            nearest.getLookControl().setLookAt(player, 25.0F, 25.0F);
        }
    }

    private static boolean isAquaticHunter(Mob mob) {
        var id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return id != null && AQUATIC_HUNTERS.contains(id.toString());
    }

    private static boolean hasNearbyWater(ServerLevel level, BlockPos center) {
        for (int y = -1; y <= 1; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos sample = center.offset(x, y, z);
                    if (!level.hasChunkAt(sample)) continue;
                    if (level.getFluidState(sample).is(FluidTags.WATER)) return true;
                }
            }
        }
        return false;
    }
}
