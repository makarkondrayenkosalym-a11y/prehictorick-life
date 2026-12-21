# Prehistoric Survival 1.10.41 — primitive tools, ecology and cold survival

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.41`

## Primitive tool progression

- Flint hatchet and flint pickaxe are deliberately slow. The flint pickaxe mines natural stone for rough-stone flakes.
- Flint hatchet / flint pickaxe are returned as crafting remainders when used to knap their matching stone head.
- Four rough-stone flakes + flint hatchet -> stone axe head.
- Four rough-stone flakes + flint pickaxe -> stone pickaxe head.
- Cobblestone must be smelted in a furnace into `minecraft:stone`.
- Stone hatchet / pickaxe and vanilla stone shovel / hoe recipes now require smelted stone, the matching knapped head, bark cord and branches. The old universal stone-head recipe is disabled.
- Existing legacy `stone_tool_head` and Stoneworking Manual item IDs remain registered only for old-world inventory compatibility.

## Campfire and surface coal

- Two flint shards craft a single-use flint spark; the vanilla campfire recipe accepts this spark.
- Three rare coal fragments craft one charcoal; an alternate campfire recipe also accepts charcoal.
- A low-frequency loose-charcoal patch generates only in selected forests, taiga, snowy taiga, groves and windswept forests.
- Right-click harvesting gives one coal fragment. The resource patch regenerates using the existing scheduled-tick system.

## Tool visuals and hand placement

- Added dedicated flint-pickaxe, stone-pickaxe, axe-head, pickaxe-head, coal-fragment and flint-spark pixel textures.
- Added explicit first-person and third-person display transforms for flint / stone hand tools to seat them in the player's grip and reduce the tiny floating / vertical appearance.

## Snowy wildlife and aquatic population balance

- Yutyrannus snowy-biome weight increased to 14; the cold-land roster weight increased to 18 and its rare-apex acceptance chance increased to 62%.
- Natural / world-generated Mowzie boss encounters (including Frostmaw, Ferrous Wroughtnaut, Umvuthi, Barako and Tongbi IDs) are blocked. Spawn eggs, commands and spawners remain available.
- Mowzie's Naga is also excluded from cold-land biomes.
- Water category caps were reduced to WATER_CREATURE 14, WATER_AMBIENT 8 and axolotl / underground-water groups 6.
- Common aquatic population multipliers were reduced; rare ocean apex species retain their separate weight handling.
- A local aquatic crowd limit blocks common natural aquatic spawns when 14 aquatic mobs are already nearby; rare ocean apexes bypass this local cap.
- Existing loaded mobs are not forcibly deleted.

## Cold survival

- Cold exposure accumulates only in genuinely cold outdoor conditions; the effect begins after five in-game minutes.
- After five minutes, movement slows mildly; after ten minutes, the penalty becomes stronger.
- Torches, soul torches, wall torches and lanterns reduce exposure. Campfires warm more strongly.
- Heat-source detection scans a bounded area around the player every five seconds; it does not scan every tick.

## HUD and in-game reference

- Press `H` to show / hide the hydration, stamina and temperature HUD. `J` still opens the field journal.
- The in-game Guide tab now has pages with previous / next arrows.
- The guide explains the material chain, coal / spark campfire recipe, cold exposure and HUD controls.
- `/prehistoric progression` reports the expanded axe-head and pickaxe-head steps.

## Validation boundary

- GitHub Actions must pass source compilation and JAR packaging for this commit.
- Recipe, worldgen, blockstate, item-model and language JSON resources should be parsed as part of validation.
- New surface coal and forage nodes only generate in new chunks; existing explored chunks are not retroactively repopulated.
- In-game testing remains required for tool grip in both hands, tree-felling edge cases, crafting remainders, campfire recipes, resource regrowth after chunk reload, five-minute cold timing, HUD hotkey behavior, snowy-taiga Yutyrannus frequency, Mowzie boss suppression and aquatic TPS.
- First-craft advancements / XP rewards are intentionally left for a later progression pass.

Main branch has not been edited directly; all work remains on the feature branch and PR #19.
