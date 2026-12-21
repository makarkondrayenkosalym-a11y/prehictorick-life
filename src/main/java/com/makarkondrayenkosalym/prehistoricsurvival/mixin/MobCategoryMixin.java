package com.makarkondrayenkosalym.prehistoricsurvival.mixin;

import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Raises natural population capacity for the high-density prehistoric ecosystem.
 * The MONSTER limit also affects vanilla entities in that category; it does not
 * bypass biome, light, placement, collision, player-distance or spawn-attempt checks.
 */
@Mixin(MobCategory.class)
public abstract class MobCategoryMixin {
    @Inject(method = "getMaxInstancesPerChunk", at = @At("RETURN"), cancellable = true)
    private void prehistoricSurvival$expandWildlifeCapacity(CallbackInfoReturnable<Integer> cir) {
        MobCategory category = (MobCategory) (Object) this;
        int original = cir.getReturnValue();
        int expanded = original;

        if (category == MobCategory.MONSTER) {
            expanded = Math.max(original, 112);
        } else if (category == MobCategory.CREATURE) {
            expanded = Math.max(original, 64);
        } else if (category == MobCategory.AMBIENT) {
            expanded = Math.max(original, 48);
        } else if (category == MobCategory.WATER_CREATURE) {
            expanded = Math.max(original, 36);
        } else if (category == MobCategory.WATER_AMBIENT) {
            expanded = Math.max(original, 40);
        } else if (category == MobCategory.AXOLOTLS
                || category == MobCategory.UNDERGROUND_WATER_CREATURE) {
            expanded = Math.max(original, 16);
        }

        if (expanded != original) {
            cir.setReturnValue(expanded);
        }
    }
}