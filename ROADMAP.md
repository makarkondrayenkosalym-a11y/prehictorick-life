# Prehistoric Survival — technical roadmap

Target baseline: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey.  
Selected world generation: Terralith 2.5.1 + Swampier Swamps 4.0.0.

This roadmap reflects the selected design: mixed swamp generation, all major natural zones, combined difficulty progression, full animal-AI ambitions, mixed primitive/modern equipment, all expedition-site categories, terrifying nights, and seasons/hunting/injuries/fossils enabled.

## 0.3.x — World events and flood system

### 0.3.0 — storm warning foundation
- Detect sustained rain in the Overworld.
- Roll a configurable chance once per qualifying rainstorm.
- Persist warning/event/cooldown state through world saves and server restarts.
- Announce warning lead time and dangerous phase.
- Increase configured predator detection around players in low-lying wetlands, rivers, beaches and ocean-side biomes.
- Expose rain threshold, event chance, warning time, duration, cooldown and danger multiplier in the common config.

### 0.3.1 — reversible physical flooding
- Select local flood areas around loaded players; never force-load chunks.
- Prefer low terrain and water-connected lowlands. Avoid arbitrary high-altitude flooding.
- Raise water locally by one or two blocks in controlled steps.
- Record every original block state changed by the event, including positions filled by flowing floodwater.
- Protect player-placed/replaced blocks from automatic restoration.
- Restore only blocks that still contain event water; spread cleanup over multiple ticks to avoid server lag.
- Save the restoration journal so crashes/restarts cannot permanently strand temporary floodwater.
- Start with small event radii and a strict block-count budget; make radius, rise and duration configurable.
- Test rivers, swamps, houses, caves, unloaded chunks, multiplayer and player bucket interactions before enabling the feature by default.

## 0.4.x — Animal ecology and intelligence
- Habitat registry mapping each known creature to climate/biome families, elevation, water proximity and time of day.
- Distinct sensory model: line of sight, hearing/noise investigation and a later scent/track layer.
- Track persistence and decay, with different clues for heavy and small animals.
- Pack coordination for selected species, not every predator.
- Territory, nest areas and parent defense around young.
- Ambush behavior for large aquatic predators near banks.
- Limited wooden barrier destruction for apex predators; stone damage remains a separate balance decision.
- Keep original companion-mod attack goals wherever possible; add behavior rather than replacing working creature AI.

## 0.5.x — Seasons, hunting and injuries
- World-time season clock with configurable season length and saved per-world state.
- Seasonal temperature/weather pressure and habitat-dependent activity.
- Hunting loop: tracking, clean harvest, meat yield, hide/bone/trophy materials and preservation.
- Meat spoilage and simple storage/smoking/salting progression.
- Injuries from falls, bites and severe encounters: bleeding, movement penalties and infection risk.
- Field treatment and recovery; difficulty settings must be configurable and multiplayer-safe.

## 0.6.x — Fossils and expeditions
- Fossil-bearing strata/blocks and excavation tools.
- Fossil sites in appropriate geological/biome contexts.
- Abandoned camps, supply caches, expedition ruins and scientific stations.
- Loot is useful but limited; structures should tell a story and attract danger.
- Prefer data-driven structure templates/pools so content can be adjusted without hardcoding every layout.
- No Fossils and Archaeology dependency.

## 0.7.x — Equipment and progression
- Primitive core: bone spear, clubs, bows, snares, traps, nets, decoys and repairable tools.
- Mixed progression: rare modern/scientific gear through expedition loot and crafting.
- Optional integration with external firearm mods rather than mandatory dependency.
- Durability, ammunition/consumable costs and clear item descriptions.
- Equipment must help without making apex predators trivial.

## 0.8.x — Night atmosphere
- Region-based fog and visibility changes where technically safe.
- Ambient calls, distant footsteps, foliage movement and storm audio cues.
- More active nocturnal hunters and rare night encounters.
- Reduce repetitive jump-scares; use warning clues and sound direction to build tension.
- Performance controls for servers and lower-end clients.

## 0.9.x — Balance and release hardening
- Fresh-world generation test matrix for Terralith, Swampier Swamps, Prehistoric Fauna and Unearthed Journey.
- Dedicated-server and multiplayer tests.
- Config migration tests across upgrades.
- Spawn-rate, entity-count and tick-time profiling.
- Verify every companion entity registry ID against the exact released JAR before shipping defaults.
- Produce a clean JAR artifact and installation guide for the selected modpack.

## Engineering rules

1. Keep the addon on Forge 1.20.1 / Forge 47.2.0 / Java 17 unless a deliberate migration is planned.
2. Do not modify `main` directly; build features on the active feature branch and keep the PR reviewable.
3. Persist long-running world systems through SavedData; do not rely on static maps for event state.
4. Every world-changing temporary event needs a reversible journal and player-change protection.
5. Never force-load chunks for world events.
6. Compile success is necessary but not a substitute for in-game client/server validation.
7. Keep optional world-generation and firearm integrations out of mandatory code dependencies wherever possible.
