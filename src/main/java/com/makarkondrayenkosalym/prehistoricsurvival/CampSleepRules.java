package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cold caves and soaked clothes make an ordinary bed unsuitable; the bedroll is the field alternative. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CampSleepRules {
    private CampSleepRules() {}

    @SubscribeEvent
    public static void onSleepInNormalBed(PlayerSleepInBedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        BlockPos pos = event.getPos();
        if (player.level().getBlockState(pos).is(PrimitiveForaging.BEDROLL.get())) return;

        int wetness = SurvivalNeeds.wetnessPercent(player);
        int bodyTemperature = SurvivalNeeds.bodyTemperature(player);
        double biomeTemperature = player.level().getBiome(pos).value().getBaseTemperature();
        boolean deepCave = pos.getY() < player.level().getSeaLevel() - 10
                && !player.level().canSeeSky(pos);
        boolean cold = bodyTemperature <= 30 || biomeTemperature <= 0.10D;
        boolean soaked = wetness >= 55 || player.level().isRainingAt(pos) && player.level().canSeeSky(pos);

        if (!cold && !soaked && !deepCave) return;
        event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);

        String reason = soaked ? "message.prehistoric_survival.sleep.bed_wet"
                : cold ? "message.prehistoric_survival.sleep.bed_cold"
                : "message.prehistoric_survival.sleep.bed_cave";
        player.displayClientMessage(Component.translatable(reason), true);
    }
}
