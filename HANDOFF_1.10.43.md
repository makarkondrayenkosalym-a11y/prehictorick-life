# Prehistoric Survival 1.10.43 — campfire fuel, drying rack and Methuselah spawn filter

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.43`

## New in 1.10.43

### Campfire fuel and weather
- The existing two-stage 20% flint ignition mechanic is preserved. The campfire base recipe, placement and click-to-ignite logic are not redesigned.
- On successful ignition of the primitive campfire base, a persistent fuel reserve of 10 minutes is created.
- Maximum stored fuel is 40 minutes.
- Added fuel values:
  - Dry branch: 1 minute.
  - Stick: 20 seconds.
  - Coal fragment: 30 seconds.
  - Log: 4 minutes.
  - Charcoal: 6 minutes.
  - Coal: 8 minutes.
- Add fuel by right-clicking a lit or extinguished campfire with an accepted fuel item. When extinguished, add fuel first and use flint to relight; this retains the same independent 20% chance per strike.
- Exposed campfires consume fuel at double speed while it is raining and the position has sky access. A roof protects the fire from the rain multiplier.
- When fuel reaches zero, the campfire turns off but remains in place. It can be refuelled and relit.
- Fuel state is saved in per-dimension SavedData. The tick handler checks only tracked fires once per second and never force-loads unloaded chunks. Fuel countdown pauses while the owning chunk is unloaded.

### Drying rack and wet clothing
- Added a craftable Drying Rack made from four dry branches and one bark cord.
- Rack has a custom 3D model, blockstate, item model and block loot table.
- The existing wetness value now dries faster near a burning campfire, or near a rack while under a roof.
- Wet clothes increase sprint stamina consumption, slow stamina recovery and make cold exposure accumulate faster.
- Existing environment scanning runs every 100 game ticks; the rack uses the same bounded loaded-chunk scan as camp comfort. No new per-tick world scan or BlockEntity was added.

### Methuselah
- Natural spawn filters now reject any entity registry path containing `methuselah` in both the population director and optional prehistoric spawn compatibility.
- The filter applies to natural and chunk-generation spawns. Explicit spawn eggs, commands and spawners remain available.
- Existing loaded Methuselah entities are not forcibly removed.

## Validation

- New Java files: `CampfireFuelSystem.java`, `DryingRackBlock.java`.
- Updated classes: `CampfireBaseBlock.java`, `PrimitiveForaging.java`, `ExpeditionCamp.java`, `SurvivalNeeds.java`, `PopulationDirector.java`, `OptionalPrehistoricSpawnCompatibility.java`, `FieldJournalScreen.java`.
- Added recipe, blockstate, block/item model and loot-table resources for the drying rack; RU/EN translations were updated.
- GitHub Actions compile and JAR packaging must pass for the final 1.10.43 commit.
- In-game checks remain necessary for fuel countdown after saving/reloading, rain vs roof burn rate, refuelling and relighting, rack range and drying under a roof, wetness effects, and Methuselah suppression for every optional spawn source.
- The existing 20% ignition mechanic is intentionally unchanged.

Main has not been edited directly. All changes remain on the feature branch and PR #19.
