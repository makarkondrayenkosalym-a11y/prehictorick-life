# Prehistoric Survival 1.10.32 — sleeping predator retaliation crash handoff

**Minecraft:** 1.20.1  
**Forge:** 47.4.23 (user runtime)  
**Java:** 17  
**Version:** 1.10.32  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`

## New crash evidence

The user's 2026-12-21 log reaches the world and then crashes while ticking `prehistoricfauna:dilong` after the user attacks it. It is the same Prehistoric Fauna 2.3.3 NPE:
```
ReportedException: Ticking entity
NullPointerException: LivingEntity.m_20148_() because this.f_26137_ is null
at DinosaurHurtByTargetGoal.m_8056_(DinosaurHurtByTargetGoal.java:24)
```

The runtime stack explicitly shows the retaliation mixin was present, but that alone did not prove its injection ran.

## Why 1.10.31's guard silently missed

- The PF goal mixin is `@Pseudo` because Prehistoric Fauna is not a compile-time dependency.
- The previous injection used deobfuscated names `start` / `LivingEntity.getUUID()`.
- MixinGradle warned for the pseudo mixin that the `start` target would not be obfuscated.
- The injection also used `require = 0`, so a missed callsite did not fail fast.
- The user's crash log confirms the actual runtime SRG names: goal start is `m_8056_`; UUID call is `m_20148_`. The 1.10.32 injection now targets those exact names with `remap = false` and `require = 1`.

## 1.10.32 fix

- Updated the optional PF mixin to explicitly target runtime names `m_8056_` and `LivingEntity.m_20148_()`.
- Set `remap = false` for the pseudo mixin and its injection point.
- Set `require = 1` so Mixin must find the expected callsite instead of silently skipping the guard.
- Retained `TargetGoalAccessor` to read the field declared on Minecraft's `TargetGoal` superclass.
- Changed predator rest policy: it still suppresses proactive hunting of wildlife, but never cancels a player attacker. A player can wake and defend against a resting predator without the rest listener clearing its retaliation target.
- Retained all other AI, population, ecosystem and immutable-spawn-list protections.
- `main` remains untouched.

## Validation boundary

- GitHub Actions build and PR checks must pass.
- Inspect the JAR for both mixins and confirm injection target metadata contains the runtime names.
- Test the exact Forge 47.4.23 + Prehistoric Fauna 2.3.3 environment: launch, hit a resting Dilong, confirm it wakes/retaliates without server tick crash, and verify normal rest still prevents proactive wildlife hunting.
- CI does not execute the full modpack; runtime confirmation is still required.
