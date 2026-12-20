# Prehistoric Survival

Forge addon and modpack foundation for a dangerous prehistoric survival world.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Core creature mods:** Prehistoric Fauna 2.3.3 + Unearthed Journey 2.2.3  
**Selected world generation:** Terralith 2.5.1 + Swampier Swamps 4.0.0 (both Forge 1.20.1 files)

Install the same gameplay mod set on the server and every client. See [DEPENDENCIES.md](DEPENDENCIES.md) for the selected versions and compatibility caveats.

## Development snapshot: 0.3.1

### Floods and storms
- A prolonged rainstorm can trigger a flood event after a warning period.
- A flood uses a nearby loaded natural water source within 24 blocks of a player, at or slightly below their elevation. If no suitable river/lake/waterway is found, the event is skipped instead of making water appear from nowhere.
- The usual flood rise is **1–3 blocks** (80% of flood events).
- A severe flood rises **5–9 blocks** (17% of events).
- A rare catastrophic flood rises **12–20 blocks** (3% of events). Twenty blocks is the configured ceiling, not the normal result.
- With the default 35% storm trigger chance, the chance of any flood after a qualifying long rainstorm is 35%; the chance of a catastrophic flood is about 1.05% per qualifying storm; exactly 20 blocks is rarer still.
- The flood front is bounded by a 28-block radius, a 12,000 changed-block cap and a 12-block-per-tick processing budget.
- Water spreads through connected open spaces and can enter houses through openings. Wooden doors, trapdoors and fence gates may be temporarily opened by the flood; solid walls, iron doors and blocks with block entities are not replaced.
- Flood state and a journal of original block states are persisted in Overworld SavedData.
- When the event ends, temporary water and changed plants are restored gradually. The system skips blocks the player breaks, places, interacts with or changes using a bucket; it does not overwrite the player's later work.
- Unloaded chunks are never force-loaded. Restoration waits until an affected chunk is naturally loaded again.
- During an active flood, recurring rushing-water noise points attract nearby configured predators to investigate the flooded area. This only redirects eligible idle animals; it does not spawn mobs or interrupt a mob already attacking a player.
- Nearby configured predators receive increased detection range while the flood is active.

### Atmosphere
- Client-only fog tint and shorter terrain visibility during rainy weather and at night in dense forests, jungles, swamps, marshes, taiga and Pebas-like wetlands.
- Vanilla underwater, lava and powder-snow fog is left alone.
- The atmosphere feature does not change server world state.

### Existing survival systems
- Configurable follow ranges for selected Prehistoric Fauna predators while keeping their original goals and attack logic.
- Sharper predator senses at night and gradual detection-range progression over the first 40 in-game days.
- Snowballs create temporary investigation points for nearby configured predators without active targets.
- Swamp and wetland water slow horizontal movement; muddy ground slows movement and blocks sprinting.
- Craftable Bone Spear.
- Apex predators slowly break a single wooden obstacle blocking a nearby player's line of sight, only when `mobGriefing` is enabled.

## Configuration

After first launch, tune `config/prehistoric_survival-common.toml`. Flood options include:
- `floodEventsEnabled`
- `rainTicksBeforeFloodWarning`
- `floodWarningChancePercent`
- `floodWarningLeadTimeTicks`
- `minimumFloodDangerDays` / `maximumFloodDangerDays`
- `maximumFloodRiseBlocks`
- `catastrophicFloodChancePercent` / `severeFloodChancePercent`
- `floodRadiusBlocks`
- `maximumFloodChangedBlocks`
- `floodBlockChangesPerTick`
- `floodAttractsNearbyWildlife`
- `floodWildlifeAttractionRadius`
- `floodWildlifeAttractionIntervalTicks`
- `maxWildlifeInvestigatorsPerFloodNoise`
- `atmosphereFogEnabled`

Back up important worlds before testing a development build with physical flooding. The feature is designed to restore recorded changes, but a real modded world still needs in-game testing across blocks and mods.

## Planned versions

See [ROADMAP.md](ROADMAP.md) for the next work: dedicated compatibility hardening, richer storm audio/visual atmosphere, animal ecology, seasons, hunting, injuries, fossils and expedition structures.

## Known limitations
- Physical flood behavior has compiled but still needs in-game testing with real houses, vegetation, waterlogged blocks, modded blocks, multiplayer, restarts and unloaded chunks.
- Floods are intentionally bounded; a full 20-block rise can hit the block budget before it fills every possible space.
- Terralith + Swampier Swamps are selected pack components, but their combined world-generation behavior still needs a fresh-world playtest.
- Unearthed Journey entity registry IDs have not yet been verified against its exact 2.2.3 JAR; those profile defaults remain provisional.
- No full scent/blood/footprint system, coordinated pack hunting, seasons, injury simulation, hunting progression or fossil excavation is implemented yet.
- A successful CI build is not the same as a tested client/server playtest.
