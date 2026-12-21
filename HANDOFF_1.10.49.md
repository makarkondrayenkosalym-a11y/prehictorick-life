# Prehistoric Survival 1.10.49

Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Texture recovery — reliable vanilla atlases
The camp equipment block models no longer depend on the recently added custom texture PNGs that displayed as missing or failed to load on some clients.
- Drying rack restored to the original spruce-log / spruce-plank model materials used in the early working version.
- Bedroll halves now use vanilla brown wool, light-gray wool and brown concrete materials. The two-block sleeping bed interaction is unchanged.
- Sawhorse uses vanilla spruce log, stripped spruce log and spruce plank materials. Mounted log and hand saw rendering/processing are unchanged.
- Rain collector uses vanilla spruce materials and a light-blue concrete water fill at the stored-water levels. Water state and three visible fill levels remain.
- Scarecrow uses vanilla spruce wood, brown wool, hay and dark-oak materials. Small-predator protection is unchanged.
- Item models for drying rack, bedroll, sawhorse, rain collector and scarecrow inherit their block models so the inventory display uses the same known-good textures.

## Functionality retained
- Sawhorse: right-click with a log to load, right-click with a hand saw to mount, empty-hand right-click to cut 4 planks; Shift + empty-hand right-click removes the saw first or the log.
- Drying rack: six slots; under a roof, clothing dries in 2 minutes and food in 10 minutes.
- Bedroll: two-block bed, allows sleeping at night / in thunderstorms even in dangerous surroundings, no respawn point.
- Rain collector: fills one waterskin charge every 2 minutes while exposed in rain, maximum 3.
- Scarecrow repels the supported small prehistoric predators.
- Campfire base ignition mechanic unchanged.

## Validation
- This release specifically restores the early spruce-textured drying-rack appearance and switches all five camp equipment models to stable vanilla texture atlas resources to eliminate dependencies on problematic custom PNGs.
- Build verification will be recorded after the 1.10.49 Actions run.
- In-game testing remains necessary for final rendering and interactions.
