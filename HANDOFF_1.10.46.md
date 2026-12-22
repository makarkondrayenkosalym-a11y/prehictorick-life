# Prehistoric Survival 1.10.46 — camp systems and startup crash fix

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge development target: `47.2.0` (the user log runs Forge `47.4.23`, within the declared Forge 47 range)
- Java: `17`
- Version: `1.10.46`

## 1.10.45 camp-survival additions (carried into 1.10.46)
- Rebuilt the drying-rack model with a dedicated wooden texture and separated timber geometry. The shelf slats/posts/rails meet at joints without intersecting.
- Drying rack accepts armour and elytra as well as food. Right-clicking with an armour item stores it instead of equipping it; Shift + empty-hand right-click can hang a currently equipped garment. Clothing dries in 2 minutes under a roof; food still takes 10 minutes. Breaking the rack drops all stored contents.
- Added field bedroll: usable at night or during thunderstorms, including wet/cold and monster-threatened areas. It does not set a respawn point. Ordinary beds refuse sleep in deep caves, extreme cold or when the player is soaked; vanilla's nearby-monster restriction is preserved.
- Added camp sawhorse and hand saw. Manual planks crafting gives one plank per log; using a saw on the sawhorse yields four planks and damages the saw.
- Added rain collector: fills one complete flask charge every two minutes of exposed rain; capacity three charges. Stored water is returned as filled flasks if the collector is broken.
- Added freshness tracking and tooltip lines for apples, carrots, potatoes, beetroot, berries and melon slices. Stale produce may cause nausea; very stale produce can poison. Added dried apple, carrot and potato items with long shelf life, produced on the drying rack.
- Added all new items and blocks to the Prehistoric Survival creative tab; updated RU/EN text and field journal.
- Disabled automatic spawns for Prehistoric Fauna Henos/Genos boss, matching namespace `prehistoricfauna` and registry paths `henos` or `genos`. Excluded it from extra population lists and optional spawn placement; a final Forge spawn-event guard blocks natural, chunk-generation, structure, patrol and reinforcement spawns. Other Prehistoric Fauna creatures are not filtered. Explicit commands and spawn eggs remain available.

## 1.10.46 startup fix from the user's latest crash log
- Root cause: `HandSawItem` constructed its item with `.durability(180).stacksTo(1)`. Minecraft 1.20.1 throws `RuntimeException: Unable to have damage AND stack` when `Item.Properties.stacksTo()` is called after setting durability, even for a requested size of one.
- Fix: removed `.stacksTo(1)`. Damageable items already default to a maximum stack size of one. Durability remains 180.
- The exception occurred during item registry registration in `HandSawItem.<init>`, before the client finished loading mods. This was the startup crash, not a graphics-card, Embeddium or shader-pack crash.
- The log also contains non-fatal integration warnings from optional mixins / missing optional classes and a Prehistoric Fauna title-screen mixin write-access warning. Those are not the exception that stopped startup in this log.

## Compatibility
- Waterskin refill ray-trace from 1.10.44 is unchanged.
- Two-stage campfire base ignition and independent 20% chance per flint strike are unchanged.
- Existing saved drying-rack food slots are retained by the same block entity and NBT keys.

## Validation
- The 1.10.45 code passed GitHub Actions packaging but was not yet safe to launch with the runtime item-registration bug recorded above.
- 1.10.46 removes the bad item-property combination. GitHub Actions completed successfully: run `50841065381` (success), artifact `prehistoric-survival-1.10.46`, artifact ID `17453009768`.
- The packaged JAR was inspected: version `1.10.46` is present in `mods.toml`; 292 JSON resources parse; all eight new PNG assets have valid 16×16 PNG headers; new block/item classes are present; `HandSawItem` bytecode contains durability 180 and no `stacksTo()` call. A clean client launch with the user's full modpack and in-game tests are still required. Test clothing storage/collection, bedroll sleeping, normal-bed environmental restrictions, rain collection, saw output/wear, produce freshness, rack persistence and Henos natural spawning.