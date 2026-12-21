# Prehistoric Survival 1.10.48

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Camp equipment fixes
- The sawhorse is now a physical station: load one log, mount a hand saw, then right-click with an empty hand to cut four planks.
- The loaded log and mounted saw are visible on the sawhorse and persist through world saves.
- Shift + empty-hand right-click retrieves the mounted saw first, then the log. Breaking the sawhorse drops stored contents.
- Plank output resolves matching `*_planks` items in the log's namespace before vanilla fallback, so compatible modded wood types work too.

## Texture and model repairs
- Added missing bedroll canvas, pillow and leather textures referenced by the two-block bedroll models.
- Added the missing bedroll inventory icon.
- Switched drying rack, sawhorse, rain collector and scarecrow models from vanilla placeholder textures to custom 32×32 pixel-art textures.
- Added rain collector water-level block states and three water models so accumulated rain is visible.

## Existing mechanics retained
- Bedroll remains a two-block bed for night/thunderstorm sleeping and does not set spawn.
- Drying rack retains six slots, roof-dependent drying, 2-minute clothing drying and 10-minute food drying.
- Rain collector retains one flask charge every two minutes of exposed rain and a capacity of three charges.
- Campfire base ignition remains unchanged.

## Verification notes
- GitHub Actions build for this revision is the source of the downloadable JAR.
- In-game testing is still needed for render positioning, multiplayer synchronization and the sleep/wake cycle.
