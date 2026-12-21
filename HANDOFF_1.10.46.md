# Prehistoric Survival 1.10.46 — camp equipment and field provisions

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.46`

## Changes

- Rebuilt the drying-rack model with a dedicated wooden texture and separated timber geometry. The shelf slats/posts/rails meet at joints without intersecting.
- Drying rack accepts armour and elytra as well as food. Right-clicking with an armour item stores it instead of equipping it; Shift + empty-hand right-click can hang a currently equipped garment. Clothing dries in 2 minutes under a roof; food still takes 10 minutes. Breaking the rack drops all stored contents.
- Added field bedroll: usable at night or during thunderstorms, including wet/cold and monster-threatened areas. It does not set a respawn point. Ordinary beds refuse sleep in deep caves, extreme cold or when the player is soaked; vanilla's nearby-monster restriction is preserved.
- Added camp sawhorse and hand saw. Manual planks crafting gives one plank per log; using a saw on the sawhorse yields four planks and damages the saw.
- Added rain collector: fills one complete flask charge every two minutes of exposed rain; capacity three charges. Stored water is returned as filled flasks if the collector is broken.
- Added freshness tracking and tooltip lines for apples, carrots, potatoes, beetroot, berries and melon slices. Stale produce may cause nausea; very stale produce can poison. Added dried apple, carrot and potato items with long shelf life, produced on the drying rack.
- Added all new items and blocks to the Prehistoric Survival creative tab; updated RU/EN text and field journal.
- Disabled automatic spawns for **Henos** from Prehistoric Fauna (`prehistoricfauna:henos`). It is excluded from Prehistoric Survival's extra population lists and optional spawn-placement compatibility; a final Forge spawn-event guard cancels remaining natural, chunk-generation, structure, patrol and reinforcement spawn attempts. This leaves other Prehistoric Fauna species unaffected. Player-triggered spawn eggs and commands are not targeted.

## Compatibility
- Waterskin refill ray-trace from 1.10.44 is unchanged.
- Two-stage campfire base ignition and independent 20% chance per flint strike are unchanged.
- Existing saved drying-rack food slots are retained by the same block entity and NBT keys.

## Validation
- The initial 1.10.46 source/resource commit passed GitHub Actions build and packaging (run 50836280530).
- The Henos/Genos boss is excluded from Prehistoric Fauna spawn pools by exact namespace and path (`prehistoricfauna:henos` and `prehistoricfauna:genos`), plus the final Forge natural-spawn guard.
- GitHub Actions and a clean launch with the full user modpack must both be verified after this fix. In-game feature checks remain required for clothing placement/collection, bedroll sleeping, rain collection, saw output/wear, produce freshness, rack persistence and boss natural-spawn suppression.