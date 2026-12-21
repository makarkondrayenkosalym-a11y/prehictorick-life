# Prehistoric Survival 1.10.48

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Camp equipment fixes
- The sawhorse is a physical station: right-click with a log to load it, right-click with a hand saw to mount it, then empty-hand right-click to cut four planks.
- The loaded log and mounted saw render on the station, persist through world saves, sync to clients and drop when the sawhorse is broken.
- Shift + empty-hand right-click retrieves the mounted saw first, then the log.
- Plank output resolves matching `*_planks` items in the log's namespace before vanilla fallback, so compatible modded wood families work too.
- The saw remains available in the dedicated Prehistoric Survival Creative tab and retains its crafting recipe.
- The item models for the drying rack, sawhorse, rain collector and scarecrow now use their block models; no missing inventory textures.

## Model and texture repairs
- Added missing bedroll canvas, pillow and leather textures referenced by the two-block bedroll models.
- Added the missing bedroll inventory icon.
- Restored the drying-rack custom texture instead of vanilla placeholder wood.
- Replaced sawhorse, rain collector and scarecrow model texture references with the mod's own crisp 32×32 pixel-art textures.
- Added rain collector water-level block states and three water models so accumulated rain is visible.
- Verified custom model texture references; the remaining absent custom item icons belong to older pre-existing content and are outside this camp-equipment fix.

## Existing mechanics retained
- Bedroll sleeps at night or during thunderstorms and does not set spawn.
- Drying rack retains six slots and roof-dependent drying; clothes take 2 minutes and food takes 10 minutes.
- Rain collector retains its 3-charge capacity and fills at one charge per two minutes of exposed rain.
- Campfire base ignition remains unchanged.

## Build and verification
- GitHub Actions run 50854957945 completed successfully for the initial 1.10.48 commit; a follow-up item-model correction is being rebuilt under the same release version.
- Build output was inspected: version metadata, sawmill classes, added bedroll / rack / rain / scarecrow textures and all 301 JSON resources were present/valid in the first packaged artifact.
- In-game testing remains necessary for visual positioning, multiplayer synchronization and the sleep/wake cycle.
