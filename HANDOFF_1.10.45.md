# Prehistoric Survival 1.10.45 — camp equipment and field provisions

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.45`

## Changes
- Fixed the drying-rack model with a dedicated wooden texture and separated timber geometry. The shelf slats/posts/rails touch at their joints but no longer overlap.
- Drying rack now accepts armour and elytra as well as food. Right-click with armour stores it instead of equipping it; Shift + empty-hand right-click can hang a currently equipped garment. Clothing dries in 2 minutes under a roof; food still takes 10 minutes. Breaking the rack drops all stored contents.
- Added field bedroll: usable at night or during thunderstorms, including wet/cold and monster-threatened areas. It does not set a respawn point. Ordinary beds refuse sleep in deep caves, extreme cold or when the player is soaked; vanilla's nearby-monster restriction is preserved.
- Added camp sawhorse and hand saw. Manual planks crafting gives one plank per log; using a saw on the sawhorse yields four planks and damages the saw.
- Added rain collector: fills one complete flask charge every two minutes of exposed rain; capacity three charges. Stored water is returned as filled flasks if the collector is broken.
- Added freshness tracking and tooltip lines for apples, carrots, potatoes, beetroot, berries and melon slices. Stale produce may cause nausea; very stale produce can poison. Added dried apple, carrot and potato items with long shelf life, produced on the drying rack.
- Added all new items and blocks to the Prehistoric Survival creative tab; updated RU/EN text and field journal.

## Compatibility
- Waterskin refill ray-trace from 1.10.44 is unchanged.
- Two-stage campfire base ignition and independent 20% chance per flint strike are unchanged.
- Existing saved drying-rack food slots are retained by the same block entity and NBT keys.

## Validation
- Java compilation and resource packaging are pending GitHub Actions.
- In-game checks are still required for clothing placement/collection, bedroll sleeping with nearby hostiles, sleep rejection in cold caves, rain collection timing, saw wear/output, produce freshness and rack persistence.
