# Prehistoric Survival

Forge addon and modpack foundation for a dangerous prehistoric survival world.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Core creature mods:** Prehistoric Fauna 2.3.3 + Unearthed Journey 2.2.3  
**World generation selected for the pack:** Terralith 2.5.1 + Swampier Swamps 4.0.0

Install the same gameplay mod set on the server and every client. See [DEPENDENCIES.md](DEPENDENCIES.md) for the exact target files and compatibility notes.

## Current development snapshot: 0.3.0

### Implemented
- Configurable follow ranges for selected Prehistoric Fauna predators while keeping their original goals and attack logic.
- Sharper predator senses at night and gradual detection-range progression over the first 40 in-game days.
- Snowballs create temporary investigation points. Nearby configured predators without an active target may investigate.
- Swamp, marsh and Unearthed Journey's Pebas wetland water slow horizontal movement; mud-like wetland ground slows movement and blocks sprinting.
- Craftable Bone Spear.
- Apex predators slowly break a single wooden obstacle blocking a nearby player's line of sight, only when `mobGriefing` is enabled.
- Persistent severe-rain warning cycle: sustained rain can trigger a flood warning, followed by a dangerous storm phase. During that phase, configured predators gain increased detection range when near players in low-lying wetlands, rivers, beaches and ocean-side biomes.
- Flood-event state is saved with the Overworld, so a server restart does not simply reset an event.

### Important flood limitation
The 0.3.0 development snapshot implements the **warning and predator-pressure foundation only**. It does **not yet place rising water blocks**. Physical flooding is planned as the next 0.3.x step and will use a reversible block-change journal, chunk-safe processing, and protection for blocks players modify during an event.

## Configuration

After first launch, tune `config/prehistoric_survival-common.toml`. Settings include predator profiles, movement/noise values, rain duration before a warning, chance per storm, warning lead time, event duration, cooldown, and predator-pressure multiplier.

## Planned versions

See [ROADMAP.md](ROADMAP.md) for the agreed development sequence: flood mechanics, animal ecology, seasons/hunting/injuries/fossils, expedition structures, equipment, night atmosphere, and compatibility/balance testing.

## Known limitations
- New swamp biome generation, crocodile grab attacks, stone-block destruction, full pack coordination, tracks/scent/blood systems, seasons, injury simulation, hunting progression and fossil excavation are not implemented yet.
- Unearthed Journey's entity registry IDs have not yet been verified against its exact 2.2.3 JAR; those profile defaults remain provisional.
- Terralith + Swampier Swamps are selected pack components, but their combined world-generation behavior still needs a fresh-world compatibility test.
- A successful CI build is not the same as a tested client/server playtest.
