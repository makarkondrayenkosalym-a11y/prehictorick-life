# Prehistoric Survival 1.10.31 — startup crash hotfix handoff

**Minecraft:** 1.20.1  
**Forge:** 47.4.23 (user runtime)  
**Java:** 17  
**Version:** 1.10.31  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`

## User-reported startup failure in 1.10.30

The uploaded log from 2026-12-21 shows the client failing during mod registration while Prehistoric Fauna 2.3.3 loads its entity registry.

Root cause:
```
InvalidMixinException:
@Shadow field targetMob was not located in the target class
superlord.prehistoricfauna.common.entity.goal.DinosaurHurtByTargetGoal
```

The previous compatibility mixin targeted Prehistoric Fauna's `DinosaurHurtByTargetGoal`, but `targetMob` is inherited from Minecraft's `TargetGoal`. Mixin `@Shadow` resolution for the subclass mixin does not find an inherited field declared only on the superclass. Setting `require = 0` affects injection-point requirements; it does not make a missing shadow field optional. This is the direct cause of the 1.10.30 startup crash.

Unrelated log warnings:
- Embeddium/Oculus workaround and taint notices.
- Missing optional integration target classes.
- Prehistoric Fauna's TitleScreenMixin writes a final panorama field.
They are not the fatal stack in this log.

## 1.10.31 fix

- Removed the invalid `@Shadow targetMob` field from `PrehistoricFaunaRetaliationGoalMixin`.
- Added `TargetGoalAccessor`, a dedicated accessor mixin targeting Minecraft's actual `TargetGoal` class and exposing its declared `targetMob` field.
- The Prehistoric Fauna guard now reads the inherited field through the accessor and cancels only the invalid null-target retaliation start.
- Registered `TargetGoalAccessor` in `prehistoric_survival.mixins.json`.
- Retained `@Pseudo` on the optional Prehistoric Fauna target and retained `require = 0` for the optional injection point. Neither is used as a substitute for the accessor.
- Preserved the existing PopulationDirector defensive-copy fix for Forge's immutable potential-spawn list.
- Preserved the 1.10.29 six-tier ecosystem work and other features.
- No changes to `main`.

## Build validation

- GitHub Actions push run **50776943914** and PR run **50776952789** both succeeded for source commit `3b2569867d086dad452c0c573479c13bb563cd84`.
- Gradle `compileJava`, `build`, and `Upload JAR` completed successfully in both runs.
- Artifact ID: `17426902208`; name: `prehistoric-survival-1.10.31`.
- JAR size: **575,081 bytes**.
- JAR SHA-256: `b1e556d8da67bb38474031ba0b54fd2de84472dafb6d1aac1c6a365b711a81a4`.
- Verified that the JAR contains both `TargetGoalAccessor.class` and `PrehistoricFaunaRetaliationGoalMixin.class`.
- Verified mixin config registers both entries in order: `TargetGoalAccessor` before `PrehistoricFaunaRetaliationGoalMixin`.
- Inspected compiled accessor metadata: its `@Mixin` target is `net/minecraft/world/entity/ai/goal/target/TargetGoal` and its `@Accessor` points to `targetMob`.
- All 188 JSON resources inside the JAR parse successfully.

## Runtime validation boundary

- CI compilation and packaging cannot prove runtime Mixin application.
- The user's exact Forge 47.4.23 + Prehistoric Fauna 2.3.3 startup path must still be tested with 1.10.31.
- After startup succeeds, reproduce the original Dilong retaliation edge case and verify valid retaliation still works.
- No claim of a runtime-tested session is made until the complete modpack is launched successfully.
