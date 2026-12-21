# Prehistoric Survival 1.10.48

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Camp equipment fixes
- The sawhorse is a physical station: right-click with a log to load it, right-click with a hand saw to mount it, then empty-hand right-click to cut four planks.
- The loaded log and mounted saw render on the station, persist through world saves, sync to clients and drop when the sawhorse is broken.
- Shift + empty-hand right-click retrieves the mounted saw first, then the log.
- Plank output resolves matching `*_planks` items in the log's namespace before vanilla fallback, so compatible modded wood families work too.
- The saw remains available in the dedicated Prehistoric Survival Creative tab and retains its crafting recipe.
- The drying rack, sawhorse, rain collector and scarecrow inventory models now use their proper block models, not missing standalone textures.

## Model and texture repairs
- Added missing bedroll canvas, pillow and leather textures referenced by the two-block bedroll models.
- Added the missing bedroll inventory icon.
- Restored the drying-rack custom texture instead of vanilla placeholder wood.
- Replaced sawhorse, rain collector and scarecrow model texture references with the mod's own crisp 32×32 pixel-art textures.
- Added rain collector water-level block states and three water models so accumulated rain is visible.
- Verified every custom texture reference used by the camp equipment block and item models exists in the JAR.

## Existing mechanics retained
- Bedroll sleeps at night or during thunderstorms and does not set spawn.
- Drying rack retains six slots and roof-dependent drying; clothes take 2 minutes and food takes 10 minutes.
- Rain collector retains its 3-charge capacity and fills at one charge per two minutes of exposed rain.
- Campfire base ignition remains unchanged.

## Build and verification
- GitHub Actions run 50855835730 succeeded for the code and asset correction commit.
- Artifact: `prehistoric-survival-1.10.48` (Actions artifact 17461408205).
- Inspected the packaged JAR: `mods.toml` reports version 1.10.48; sawhorse block entity and renderer classes are present; all 301 JSON resources parse; no custom model texture references are missing.
- In-game testing remains necessary for visual positioning, multiplayer synchronization, sawhorse interactions and the sleep/wake cycle.
