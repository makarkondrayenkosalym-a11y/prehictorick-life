# Prehistoric Survival 1.10.40 — natural primitive progression handoff

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Work branch: `feature/1.10.39-stone-age-progression`
- Target branch: `main` (not modified directly)
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Mod version: `1.10.40`

## Main design change

The artificial 45-minute timer, campfire milestone, first-hunt milestone and Stoneworking Manual unlock were removed from the progression. Advancement now depends only on gathering and crafting materials.

## Primitive progression

1. Gather flint pebbles and dry branches from natural forage patches.
2. Combine two flint pebbles into a knapped flint shard and craft the slow, small flint hatchet.
3. Fell a natural tree with the hatchet. The lowest trunk log fells the connected tree when a leaf canopy and natural soil support are detected. The search is bounded to 48 logs and a small radius; this is intended to avoid breaking player-built log structures. Each felled log yields bark and costs tool durability.
4. Craft bark cord from three tree-bark items.
5. Craft a flint pickaxe from a flint shard, two dry branches and bark cord.
6. Mine natural stone / cobblestone with the flint pickaxe. Each block gives one rough stone flake in addition to its normal drop.
7. Combine three rough stone flakes into a knapped stone tool head.
8. Upgrade the flint hatchet with the stone head and bark cord; craft the stone pickaxe with the head, bark cord and branches. Stone shovel and hoe recipes also require a knapped head and bark cord.

Vanilla wooden pickaxe, axe, shovel and hoe recipes are disabled, and these wooden tools are blocked from block breaking. Vanilla stone axe and pickaxe shortcut recipes are disabled, so the mod's material chain cannot be skipped through the ordinary recipes.

## Resource patch generation and regrowth

- Loose stones and fallen branches generate in plains, meadows, forests, birch forests, taiga, snowy taiga, old-growth taiga, groves and windswept forests.
- Placement density was raised to 8 loose-stone patches and 7 fallen-branch patches per eligible chunk before placement filters.
- Right-clicking a patch harvests it. It becomes temporarily invisible and naturally regrows after 6,000–12,000 ticks (5–10 in-game minutes).
- Harvested patches use scheduled block ticks only; no BlockEntity, entity or per-tick world scan was added.
- Survival breaking of resource patches is blocked so they can be harvested through the regrowth mechanic.

## Visuals and feedback

- Replaced the flint hatchet sprite with a smaller charcoal-black flint head and compact wooden handle.
- Added item models and Russian / English names for bark, bark cord, rough stone, the knapped stone head, flint pickaxe and stone pickaxe.
- `/prehistoric progression` now shows the five material steps rather than a timer.

## Validation

- GitHub Actions run `50816640664` for source commit `8336944173bc78533a9c4ac593619be9f1ad2f5e`: **success** (Java compile, JAR packaging and artifact upload).
- Newly added recipe, biome tag, biome modifier and placed-feature JSON files were parsed successfully.
- In-game testing remains necessary for tree-felling edge cases, tool durability, recipe-book unlock display, resource regrowth after chunk unload/reload and multiplayer behavior.
- Main branch has not been changed directly; the work remains in the feature branch and PR #19.

## Compatibility note

The old Stoneworking Manual item remains registered only so worlds that already contain it can still load. It is no longer part of the progression or creative ingredients list.
