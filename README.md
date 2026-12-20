# Prehistoric Survival

Forge addon and modpack foundation for a dangerous prehistoric survival world.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Core creature mods:** Prehistoric Fauna 2.3.3 + Unearthed Journey 2.2.3  
**Selected world generation:** Terralith 2.5.1 + Swampier Swamps 4.0.0 (both Forge 1.20.1 files)

Install the same gameplay mod set on the server and every client. See [DEPENDENCIES.md](DEPENDENCIES.md) for the selected versions and compatibility caveats.

## Development snapshot: 0.4.0

### Echoing wilderness, deep nights and ancient canopy
- Distant predator calls play from the animal's position. Species-matched sounds are selected from the creature mods when available; deep vanilla creature calls are fallbacks.
- Two delayed, quieter positional repetitions create an outdoor echo impression. Calls are rare and stop when the predator has already selected the player.
- Moving predators make heavy, low-pitched footsteps. When a predator is hunting the player, steps are deliberately muffled; close breathing and idle sounds stay subtle.
- Movement through dense leaves, vines and tall grass creates occasional rustling. In daytime dense biomes, nearby wildlife can trigger a brief burst of bird-flight sounds.
- The addon suppresses its own distant calls and bird cues for a short silence window when an apex predator closes in.
- Night visibility is sharply reduced, especially in jungle, forest and swamp biomes; rain makes the atmosphere denser. Underwater, lava and powder-snow fog remain vanilla.
- Rare giant old-growth tree features are added to jungle, swamp and forest biome tags. They affect newly generated chunks only.
- No extra mandatory mods or external sound pack are introduced.



### Server-wide storms, local player flood zones
- One long rainstorm event is announced server-wide. When it triggers, the mod searches near every alive online player for a suitable **already-loaded natural waterway**.
- Players at different locations can receive separate local flood zones at the same time. Players close to each other share one overlapping zone rather than duplicating the same flood.
- The default maximum is 4 simultaneous zones (configurable up to 12). No suitable natural water source near a player means no artificial flood for that player.
- Source search radius is 24 blocks; source elevation is at or slightly below player level.
- Each zone independently rolls severity: **80% normal rise (1–3 blocks)**, **17% severe (5–9 blocks)**, **3% catastrophic (12–20 blocks)**. Twenty blocks is the ceiling, not the normal result.
- The global storm trigger chance is 35% after a qualifying prolonged rainstorm. The severity roll applies separately to each local player zone. For example, with two distant players the chance of at least one catastrophic zone, given that the storm triggered, is about 5.9%.
- Each local flood is bounded by a 28-block radius and 6,000 changed blocks. The combined world cap is 24,000 journaled blocks. All active zones share one global budget of 12 block changes per server tick.
- Water spreads through connected open spaces and can enter houses through openings. Wooden doors, trapdoors and fence gates may be temporarily opened; solid plank walls, iron doors and blocks with block entities are not replaced.
- In catastrophic floods over 10 blocks, wooden fences have a 25% chance to break temporarily. They are journaled and restored if the player has not changed them.
- Flood state, queues and original/expected block states are persisted in Overworld SavedData. Older single-zone 0.3.1 world data is migrated into the new zone format.
- When an event ends, temporary water and changed plants are restored gradually. The system skips blocks the player breaks, places, interacts with or changes using a bucket; it does not overwrite the player's later work.
- Unloaded chunks are never force-loaded. Restoration waits until an affected chunk is naturally loaded again.

### Animal migration and crocodilians
- Configured herbivores inside the active flood zone receive a flee goal and try to reach safe ground outside the rising-water area.
- After the flood front finishes building, a rare 25% chance creates a small displaced herbivore group near the outer edge.
- In wetland, river and swamp zones there is a separate 40% chance for 1–2 crocodilian predators to appear near the bank. Defaults use verified Prehistoric Fauna IDs: `brachychampsa`, `thoracosaurus` and `calsoyasuchus`.
- Existing configured predators receive recurring rushing-water noise points and can investigate the flooded area. No mob is spawned by the attraction mechanic and predators already attacking are not diverted.
- Aquatic/crocodilian profiles receive a stronger 1.55 follow-range multiplier while close to an active flood zone.

### Atmosphere
- Client-only fog tint and shorter terrain visibility during rainy weather and at night in dense forests, jungles, swamps, marshes, taiga and Pebas-like wetlands.
- The strongest stormy nights can reduce the terrain far-plane distance to about 18% of the normal value. Fog strength is configurable.
- Vanilla underwater, lava and powder-snow fog is left alone. Atmosphere does not change server world state.

### Animal tracks, territories and active hunting
- Selected Prehistoric Fauna and Unearthed Journey predators leave temporary, world-saved spoor as they move across solid ground. The marks are rendered nearby as small dust prints; no real block is placed, replaced or left behind.
- Tracks last up to 24,000 game ticks (about one Minecraft day). Shift + right-click near a mark to inspect the species, approximate age and direction of travel.
- Tracked apex predators, pack hunters and aquatic hunters establish persistent territories. Entering one gives a single warning; inspecting a track inside the territory also reports the approximate danger radius.
- The configured predator roster receives a player-target acquisition goal while retaining each creature's existing attack and movement goals. When a predator selects a player, that player gets a warning that the hunt has begun.
- Track storage is bounded to 512 marks and 64 territories per dimension. Only nearby tracks are rendered, with a per-player visual cap.

### Existing survival systems
- Configurable follow ranges for selected Prehistoric Fauna predators while keeping their original goals and attack logic.
- Sharper predator senses at night and gradual detection-range progression over the first 40 in-game days.
- Snowballs create temporary investigation points for nearby configured predators without active targets.
- Swamp and wetland water slow horizontal movement; muddy ground slows movement and blocks sprinting.
- Craftable Bone Spear.
- Apex predators slowly break a single wooden obstacle blocking a nearby player's line of sight, only when `mobGriefing` is enabled.

## Configuration

After first launch, tune `config/prehistoric_survival-common.toml`. Main flood options include:
- `floodEventsEnabled`, `rainTicksBeforeFloodWarning`, `floodWarningChancePercent`
- `maximumFloodRiseBlocks`, `catastrophicFloodChancePercent`, `severeFloodChancePercent`
- `maximumSimultaneousPlayerFloodZones`
- `maximumFloodChangedBlocksPerPlayerZone`, `maximumFloodChangedBlocksTotal`
- `floodBlockChangesPerTick`, `floodRadiusBlocks`
- `catastrophicFloodWoodenFenceBreakChancePercent`
- `floodAttractsNearbyWildlife`, `floodEdgeHerbivoreGroupChancePercent`
- `floodEdgeCrocodilianGroupChancePercent`, `floodCrocodilianFollowRangeMultiplier`
- `nightAndStormFogStrength`, `atmosphereFogEnabled`

Back up important worlds before testing a development build with physical flooding. The feature is designed to restore recorded changes, but a real modded world still needs in-game testing across blocks and mods.

## Planned versions

See [ROADMAP.md](ROADMAP.md) for compatibility hardening, audio/visual atmosphere, deeper animal ecology, seasons, hunting, injuries, fossils and expedition structures.

## Known limitations
- Physical flood behavior has compiled but still needs in-game testing with real houses, farms, vegetation, waterlogged blocks, modded blocks, multiplayer, restarts and unloaded chunks.
- Floods are intentionally bounded; a full 20-block rise can hit a per-zone or global block cap before every connected space fills.
- Rare edge wildlife spawning depends on the configured entity IDs being present in the installed creature mods and on a safe loaded shoreline/land spawn position.
- Terralith + Swampier Swamps are selected pack components, but their combined world-generation behavior still needs a fresh-world playtest.
- Tracks are currently a first-pass visual clue system, not a fully simulated scent or blood trail. Pack members do not yet coordinate flanking attacks; nests, young-defense behavior, seasons, injuries, hunting progression and fossil excavation remain planned.
- A successful CI build is not the same as a tested client/server playtest. New track particles, territory warnings and target selection still need single-player and dedicated-server playtesting.
