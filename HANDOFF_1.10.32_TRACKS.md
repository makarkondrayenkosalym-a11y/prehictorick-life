# Prehistoric Survival 1.10.32 — size-aware tracks integration handoff

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Work branch: `feature/1.10.26-survival-immersion`
- Base: `feature/1.10.10-ecosystem-overhaul`
- Minecraft: `1.20.1`
- Forge target: `47.4.23`
- Java: `17`

## Track implementation
- Six original transparent 32×32 textures: small / medium / large herbivores and predators.
- Herbivore prints distinguish a split hoof, broad three-toed foot and massive megaherbivore footprint.
- Predator prints use three size-specific clawed silhouettes with different toe spacing and pad shapes.
- Track generation uses `WildlifeBodyProfile.sizeTier(mob)`: size tiers 1–2 small, 3 medium, 4–5 large.
- Each track saves its size tier in SavedData. Older entries without `SizeTier` load using the stored body-width estimate; no world wipe is required.
- Blood prints remain a separate particle and texture.
- Nearby visible track cap is 24; particle refresh remains bounded.
- Track inspection reports the small / medium / large class.

## Compatibility fixes retained from the current ecosystem base
- The Minecraft 1.20.1 `TargetGoalAccessor` targets the declaring `net.minecraft.world.entity.ai.goal.target.TargetGoal` class.
- The Prehistoric Fauna 2.3.3 compatibility mixin uses the actual runtime SRG method and invocation names (`m_8056_` and `m_20148_`), `remap = false` and `require = 1`. This prevents silently missing the guard in the obfuscated runtime.
- The mixin config registers `TargetGoalAccessor` and the optional Prehistoric Fauna goal mixin.
- Resting predators can still retaliate against a player who attacks them; they do not proactively resume hunting wildlife during the rest window.
- The latest base's immutable spawn-list defensive-copy fix and ecosystem updates are retained.

## Selected modpack profile
- Prehistoric Fauna 2.3.3.
- Unearthed Journey 2.2.3 (discontinued upstream; keep backups).
- Alex's Mobs 1.22.9 + Citadel 2.6.3.
- Optional: Unusual Prehistory 1.5.0.3; ShineaL's Prehistoric Expansion 1.5.2.
- GeckoLib 4.8.6 is required by Unearthed Journey 2.2.3. ShineaL's Prehistoric Expansion 1.5.2 does not require GeckoLib.
- Optional creature mods are not hard compile dependencies of the addon; the same gameplay mod JARs must be installed server-side and client-side.
- Declared Minecraft range is limited to 1.20.1. Forge build target matches the user's recorded 47.4.23 runtime.

## Validation boundary
- A fresh GitHub Actions build for the final merged commit must pass before distribution.
- Inspect the final JAR for all six textures / particle definitions, the track classes, both mixin classes and the registered accessor.
- CI validates compile and packaging only. It does not launch the full modpack or prove mixin application at runtime.
- Manual tests remain: launch the full Forge 47.4.23 + Prehistoric Fauna 2.3.3 pack; attack a resting Dilong and verify it retaliates without a crash; check track scale, surfaces, old-world load, direction, fade and performance.
- Keep PR #13 in draft until runtime testing is completed. Do not merge to `main`.
