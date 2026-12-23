# Prehistoric Survival 1.22.0 — Field Survey Network

Target: Minecraft 1.20.1, Forge 47.2.0, Java 17.

## New field-survey loop
- Craft two Survey Stakes from dry branches, a feather and bark cord.
- Place the small vanilla-textured field flag; right-click it to record the biome at its position.
- A player can receive survey credit for each biome ID only once. Returning to a known biome gives a message but no repeat XP.
- Each unique biome adds research and general XP; first survey gives a larger introductory reward.
- Server-wide survey map persists in Overworld SavedData and counts each biome only once globally.
- Personal journal adds 5- and 10-biome milestones.
- Shared expedition objective: survey 5 distinct biomes.
- Lost World Archive finale now also requires 15 distinct biomes (six total criteria).

## Integration
- Survey counts included in journal snapshots and packet protocol 6.
- Marker is listed in the Survival Blocks creative tab.
- Russian and English translations, blockstate/model, shaped recipe and self-drop loot table included.
- 1.21.0 archaeology, camp improvements, survival systems and prior journal progress remain intact; old worlds load with zero surveyed biomes until new surveys are made.

## Validation status
- CI build and resource validation are required before considering the update ready.
- Client rendering, marker interaction, biome uniqueness, multiplayer shared progress and world persistence still require in-game playtesting.
- This is a stacked Draft PR based on 1.21.0. Do not merge without explicit approval.
