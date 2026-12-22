# Crash fix handoff — 2026-12-21

## Prehistoric Survival 1.10.28

- Branch: `fix/1.10.28-pf-retaliation-null-guard`
- Base: `feature/1.10.10-ecosystem-overhaul` at 1.10.27
- Target: Minecraft 1.20.1 / Forge 47.2.x / Java 17
- Affected dependency observed in the supplied crash: Prehistoric Fauna 2.3.3
- The main branch is unchanged.

## Crash evidence

The supplied log reports a server-side `ReportedException: Ticking entity` at
2026-12-21 14:44:44. The ticking entity was `prehistoricfauna`'s Dilong.
The root exception was:

```
NullPointerException: Cannot invoke LivingEntity.getUUID()
because this.f_26137_ is null
at DinosaurHurtByTargetGoal.start(DinosaurHurtByTargetGoal.java:24)
```

The implicated Prehistoric Fauna source method calls `super.start()`, then
dereferences the inherited `TargetGoal.targetMob` field to check / remove a
trusted attacker. The field can be null after target selection is rejected.
Prehistoric Survival has target-policy handling in `PredatorHuntingAI` which
can reject a target while the native target goal is starting; this interaction
is the likely trigger. The log proves the null dereference in Prehistoric Fauna;
it does not prove which target-policy branch produced the null value.

## Fix in this branch

- Added `PrehistoricFaunaRetaliationGoalMixin`, a compatibility guard against
  the exact unsafe `targetMob.getUUID()` call in Prehistoric Fauna's goal.
- Immediately before the UUID call, the mixin checks whether `targetMob` is null.
  If it is null, only that invalid retaliation-goal start is cancelled.
- If a valid target exists, the original Prehistoric Fauna method continues
  unchanged. Dinosaurs, normal prey selection, night hunters, noise attraction,
  foliage clearing, and other AI are not disabled.
- The mixin is marked pseudo so the add-on can still load when that optional
  target class is absent.
- Bumped the add-on version from 1.10.27 to 1.10.28.

## Validation boundary

- GitHub Actions compilation / packaging is required for this branch.
- CI compilation alone does not reproduce the runtime interaction.
- In-game regression test still required with Prehistoric Fauna 2.3.3:
  provoke a dinosaur, let target policy reject or clear a target, repeat the
  night-noise hunt, and confirm the server continues ticking. Also verify that
  dinosaurs with valid attackers still retaliate normally.
- No claim of a runtime test or a crash-free session is made until that test is
  performed in the complete modpack.
