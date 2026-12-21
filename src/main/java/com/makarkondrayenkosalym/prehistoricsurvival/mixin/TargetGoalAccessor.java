package com.makarkondrayenkosalym.prehistoricsurvival.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accesses TargetGoal.targetMob from subclasses whose mixins cannot @Shadow
 * that inherited field directly.
 */
@Mixin(TargetGoal.class)
public interface TargetGoalAccessor {
    @Accessor("targetMob")
    LivingEntity prehistoricSurvival$getTargetMob();
}
