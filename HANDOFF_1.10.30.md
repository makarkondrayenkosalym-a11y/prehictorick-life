# Prehistoric Survival 1.10.30 — crash hardening handoff

**Minecraft:** 1.20.1  
**Forge:** 47.2.0 (the supplied crash environment was Forge 47.4.23)  
**Java:** 17  
**Version:** 1.10.30  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`

## Crash report analyzed

The separate branch `fix/1.10.28-pf-retaliation-null-guard` / merged PR #14 records the supplied crash:

- Server-side `ReportedException: Ticking entity`.
- Ticking entity: `prehistoricfauna:dilong`.
- Dependency: Prehistoric Fauna 2.3.3.
- Root exception: `NullPointerException` in `DinosaurHurtByTargetGoal.start()` when inherited `targetMob` was null at `targetMob.getUUID()`.
- Prehistoric Survival's `PredatorHuntingAI.onTargetChange` may reject a target synchronously (post-kill rest or predator-vs-predator protection) while the native retaliation goal is starting. This is the likely interaction; the log proves the PF null dereference, not which policy branch cleared that instance.

## Fix retained and hardened

- The targeted `PrehistoricFaunaRetaliationGoalMixin` checks `targetMob == null` immediately before PF's unsafe `LivingEntity.getUUID()` invocation.
- A null target cancels only the invalid retaliation-goal start. A valid attacker continues through PF's unchanged logic.
- The mixin remains `@Pseudo` so Prehistoric Survival loads without the optional PF goal class.
- Added per-injector `require = 0`: if a future PF update moves or removes that exact bytecode callsite, Mixin application will not fail solely because this optional guard's injection point is absent. This is compatibility fallback, not proof the guard still protects an unknown PF implementation.
- No native AI, prey-selection, night-hunt, foliage-clearing or natural-spawn system is globally disabled.

## Older potential-spawn crash also checked

A separate older crash branch / PR #2 records `UnsupportedOperationException` in `PopulationDirector.onPotentialSpawns` from calling `removeIf` on Forge's unmodifiable potential-spawn list. The current code already includes the fix:
- Copies `event.getSpawnerDataList()` into a defensive `ArrayList`.
- Does not mutate Forge's event list.
- Adds only the mod's additional entries through `event.addSpawnerData`.

The current development branch is a descendant of both the old immutable-list fix and the PF retaliation crash fix. Both protections are preserved.

## Build and validation boundary

- GitHub Actions build for 1.10.30 must pass before distributing the JAR.
- CI verifies compilation and packaging. It does not execute the full modpack or reproduce the original runtime crash.
- Required runtime regression: Prehistoric Fauna 2.3.3 + full mod set; cause target rejection / null-clearing during Dilong retaliation, repeat night hunts, verify the server continues ticking, and verify valid attackers still trigger retaliation.
- Also test first natural spawn cycles and confirm no mutation of Forge's spawn list.
- No absolute guarantee against unrelated mod crashes is possible; retain crash logs for any distinct stack trace.
- `main` remains untouched.
