package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Scarecrow ward logic: small hunters plus selected medium predators, never apex giants. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ScarecrowProtection {
    private ScarecrowProtection() {}

    public static boolean isWardPredator(Mob mob) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null) return false;
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("velociraptor") || path.contains("dilophosaurus")
                || path.contains("coelophysis") || path.contains("troodon")
                || path.contains("compsognathus") || path.contains("microraptor")
                || path.contains("ornitholestes") || path.equals("compy")
                || path.contains("utahraptor") || path.contains("ceratosaurus");
    }

    @SubscribeEvent
    public static void onTargetChange(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)
                || !(event.getNewTarget() instanceof Player)) return;
        if (mob.level().isClientSide || !isWardPredator(mob)) return;
        if (ScarecrowBlockEntity.isRepelled(mob)) {
            event.setCanceled(true);
        }
    }
}
