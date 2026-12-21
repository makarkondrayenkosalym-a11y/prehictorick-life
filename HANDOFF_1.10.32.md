# Prehistoric Survival 1.10.32 — combined audit and compatibility handoff

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.26-survival-immersion`
- Base: `feature/1.10.10-ecosystem-overhaul`
- Minecraft: `1.20.1`
- Forge build target: `47.4.23` (matches the runtime version recorded in the latest startup-crash report)
- Java: `17`

## Included work

### Size-aware animal tracks
- Six original transparent 32×32 textures: small / medium / large herbivores and predators.
- Herbivore prints use distinct hoof / broad-foot silhouettes; predator prints use size-specific clawed footprints.
- Track generation uses `WildlifeBodyProfile.sizeTier(mob)`: tiers 1–2 small, tier 3 medium, tiers 4–5 large.
- Each track saves its size tier. Older SavedData without `SizeTier` is read using a bounded legacy body-width estimate.
- Blood tracks remain a separate particle; the nearby display cap is 24.
- Inspection reports the size class.

### Prehistoric Fauna retaliation compatibility
- Retained the 1.10.31 startup-crash correction from the base branch.
- `TargetGoalAccessor` targets Minecraft 1.20.1's actual `net.minecraft.world.entity.ai.goal.target.TargetGoal` class and reads its inherited `targetMob` field.
- The accessor is registered before `PrehistoricFaunaRetaliationGoalMixin` in the mixin config.
- The invalid inherited-field `@Shadow` was removed from the Prehistoric Fauna subclass mixin.
- This addresses the logged `InvalidMixinException: @Shadow field targetMob was not located` failure.

## Modpack compatibility
- Core creature set in the selected pack: Prehistoric Fauna 2.3.3, Unearthed Journey 2.2.3, Alex's Mobs 1.22.9 + Citadel 2.6.3.
- Optional expansions: Unusual Prehistory 1.5.0.3 and ShineaL's Prehistoric Expansion 1.5.2.
- GeckoLib 4.8.6 is needed by Unearthed Journey 2.2.3. ShineaL's Prehistoric Expansion 1.5.2 does not require GeckoLib.
- Unearthed Journey is discontinued upstream; retain a backup of the modpack and world.
- Optional integration mods remain optional in `mods.toml`; the addon itself still targets Forge 1.20.1.
- Minecraft compatibility range is narrowed to 1.20.1 only; Forge target matches the user's recorded 47.4.23 runtime.

## Validation
- The previous 1.10.31 track build passed CI and its JAR contained all six textures, six particle JSON definitions and tracking classes.
- This combined 1.10.32 source must pass a fresh GitHub Actions build after the branch sync.
- CI compilation/resource packaging does not prove that the full modpack starts or that all creatures spawn correctly.
- Manual runtime checks still required: load with Forge 47.4.23 + Prehistoric Fauna 2.3.3; enter a world; test retaliation; verify six track classes, old-world spoor loading, direction/fade, surfaces, and performance.
- Keep PR #13 in draft until runtime testing is complete. Do not merge to `main`.

## Known validation boundary
The 1.10.32 branch is a combined source update. No claim is made that the complete modpack has been launched or playtested in this session.
