# Prehistoric Survival 1.10.42 — fire starting and primitive survival

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.42`

## New: two-stage campfire ignition

- The player crafts an unlit `prehistoric_survival:campfire_base` from 3 logs, 3 dry branches and 1 bark cord.
- The base is a low, crossed-log 3D block with a dedicated item/block model and loot table.
- Right-clicking the base with either the mod's knapped flint shard or vanilla flint consumes exactly one flint item per attempt (creative mode does not consume items).
- Each attempt independently rolls a fixed 20% chance to ignite. There is no accumulated guarantee or pity counter: five tries are only the statistical average, not a guaranteed success.
- A failed attempt leaves the base in place, plays a spark sound, emits a small smoke puff and displays a translated message.
- A successful attempt replaces the base with a normal lit vanilla campfire, with flame/smoke particles and feedback. Vanilla cooking and campfire behavior are retained after ignition.
- Direct crafting of the ready-made vanilla campfire is disabled so the staged fire-starting mechanic cannot be bypassed. The previous charcoal-to-campfire and flint-spark recipes are also disabled.
- The old `flint_spark` item registry entry remains for save compatibility, but it is no longer craftable or shown in the creative ingredients tab.

## Previously added in 1.10.41

### Primitive tools
- Flint hatchet and flint pickaxe are deliberately slow; the flint pickaxe mines natural stone for rough-stone flakes.
- Four rough-stone flakes + flint hatchet -> stone axe head; four flakes + flint pickaxe -> stone pickaxe head. The appropriate flint tool is returned after knapping.
- Cobblestone must be smelted into `minecraft:stone`.
- Stone hatchet / pickaxe and vanilla stone shovel / hoe require the matching head, smelted stone, bark cord and branches.
- Natural trees can be felled from their lowest log, with natural-soil, leaf-canopy and maximum-tree-size guards.

### Surface coal
- Rare loose coal-fragment patches generate in selected forests, taiga, snowy taiga, groves and windswept forests.
- Three coal fragments craft charcoal; the resource patches regenerate after harvesting.
- New resource patches only appear in newly generated chunks.

### Wildlife and performance
- Yutyrannus snowy-biome weight and acceptance chance were increased, including snowy taiga.
- Natural Mowzie boss encounters (Frostmaw, Ferrous Wroughtnaut, Umvuthi, Barako, Tongbi IDs) are blocked; Mowzie's Naga is excluded from cold land biomes. Spawn eggs, commands and spawners remain usable.
- Common aquatic population pressure and water-category caps were reduced; local crowding limits common aquatic mobs while rare ocean apexes bypass that local cap.
- Existing loaded mobs are not forcibly deleted.

### Cold survival and interface
- Five minutes of genuine cold exposure begins a movement penalty; after ten minutes the penalty becomes stronger.
- Torches / lanterns reduce cold exposure, while campfires warm more strongly.
- `H` toggles the hydration, stamina and temperature HUD; `J` opens the field journal.
- The Guide tab is paginated and now explains the two-stage campfire process.

## Validation and remaining manual tests

- Parse the newly added recipe, blockstate, item/block model, loot-table and language JSON resources.
- GitHub Actions must pass Java 17 compilation and JAR packaging for the 1.10.42 branch head.
- In-game testing remains necessary for placement on different solid surfaces, one-flint-per-click consumption, exact 20% random attempts, correct server/client behavior in multiplayer, lit-campfire block entity creation, vanilla cooking, break/drop behavior, and whether the smoke / sound feedback is legible.
- Also recheck the 1.10.41 systems: hand-held tool alignment, tree-felling edge cases, stone-head crafting remainders, coal regrowth after chunk reload, cold timing, HUD hotkey, snowy-taiga Yutyrannus frequency, boss suppression and aquatic TPS.

## Next ideas (not implemented)

1. Fuel duration: dry branches burn briefly; logs keep the fire going longer; add fuel by interacting with the lit campfire.
2. Weather protection: exposed fires struggle or go out in heavy rain, while a simple roof protects them.
3. Smoke and scent: an unattended campfire leaves a detectable scent trail that can attract nearby predators at night, creating a trade-off between warmth and safety.

Main has not been edited directly. All changes remain on the feature branch and PR #19; do not merge without reviewing the final CI result and in-game tests.
