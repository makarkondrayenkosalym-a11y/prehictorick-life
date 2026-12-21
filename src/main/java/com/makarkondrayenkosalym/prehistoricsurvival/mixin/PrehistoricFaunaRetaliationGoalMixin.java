package com.makarkondrayenkosalym.prehistoricsurvival.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Compatibility guard for Prehistoric Fauna's DinosaurHurtByTargetGoal.
 *
 * Prehistoric Fauna 2.3.3 calls super.start() and then dereferences the inherited
 * TargetGoal.targetMob field to check / remove trust. A LivingChangeTargetEvent
 * listener can reject that target while super.start() is running, leaving the
 * field null by the time the add-on goal reaches getUUID().
 *
 * Cancel only this retaliatory-goal start when the target has actually vanished.
 * The dinosaur's normal AI and all valid retaliation targets remain untouched.
 */
@Pseudo
@Mixin(targets = "superlord.prehistoricfauna.common.entity.goal.DinosaurHurtByTargetGoal")
public abstract class PrehistoricFaunaRetaliationGoalMixin {
    @Inject(
            method = "start",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getUUID()Ljava/util/UUID;"
            ),
            cancellable = true,
            // Optional compatibility guard: if a future Prehistoric Fauna release
            // changes this exact call site, do not crash mixin application itself.
            require = 0
    )
    private void prehistoricSurvival$guardMissingRetaliationTarget(CallbackInfo ci) {
        // targetMob is declared on Minecraft's TargetGoal superclass, not on
        // Prehistoric Fauna's DinosaurHurtByTargetGoal. Read it through the
        // dedicated accessor mixin instead of shadowing an inherited field.
        LivingEntity target = ((TargetGoalAccessor) (Object) this)
                .prehistoricSurvival$getTargetMob();
        if (target == null) {
            ci.cancel();
        }
    }
}
