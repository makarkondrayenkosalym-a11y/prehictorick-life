# Prehistoric Survival — technical roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey.  
Selected world generation: Terralith 2.5.1 + Swampier Swamps 4.0.0.

The agreed direction is a dangerous, fairly realistic prehistoric world: all major natural zones, mixed swamp distribution, combined difficulty progression, detailed animal AI, mixed primitive/modern equipment, expedition sites, terrifying nights, seasons, hunting, injuries and fossils.

## 0.3.x — World events and atmosphere

### 0.3.0 — storm warning foundation (implemented)
- Sustained-rain detection, warning phase, persistent event state and predator pressure.

### 0.3.1 — localized reversible floods + first atmosphere pass (implementation added; gameplay test still required)
- Flood source selected from a natural loaded waterway within 24 horizontal blocks of a player, at or slightly below their elevation. No suitable source means no artificial flood.
- Flood rise distribution: 80% normal 1–3 blocks, 17% severe 5–9 blocks, 3% catastrophic 12–20 blocks.
- 20 blocks is the hard ceiling, not an ordinary event.
- 28-block radius, 12,000-block event journal cap and 12 block changes per server tick.
- BFS flood front restricted by horizontal radius and vertical limits; no force-loading.
- Journal original states for replaced air/vegetation, waterlogged blocks and fluid-flow placements.
- Temporarily open wooden doors, trapdoors and fence gates to let water enter built spaces; do not replace solid walls, iron doors or block entities.
- Restore recorded states gradually after the danger period. Skip player-touched blocks and preserve player edits.
- Persist queues, event phase, original/expected block states and restoration progress via Overworld SavedData.
- During an active flood, recurring water-noise points can attract nearby configured predators to investigate; no mobs are spawned and an active attacker is not redirected.
- Client-only fog tint/visibility for rainy nights and dense biomes; do not override submersion fog.

### 0.3.2 — flood and weather hardening (next)
- Test the 0.3.1 event in a dedicated server and single-player world with vanilla and modded houses, farms, leaves, tall plants, panes, fences, waterlogged blocks and cave entrances.
- Validate saving/restarting during build-up, active flooding and restoration.
- Profile NBT size and tick cost at the 12,000-block cap.
- Test player bucket interactions, block breaking/placing, chunk unload/reload and nearby natural rivers.
- Verify that water-noise investigation creates a believable number of approaching predators without mob spawning or excessive pathfinding load.
- Add storm ambience and directional distant thunder only after client-side sound behavior and other-mod compatibility are verified.
- Tune warnings, event rarity and predator movement after playtests.
- Verify worldgen composition for Terralith + Swampier Swamps in fresh worlds; avoid claiming full compatibility before this.

## 0.4.x — Animal ecology and intelligence
- Habitat registry mapping each known creature to climate/biome family, elevation, water proximity and time of day.
- Separate sensory model: line of sight, hearing/noise investigation and a later scent/track layer.
- Track persistence and decay, with different clues for heavy and small animals.
- Pack coordination for selected species, not every predator.
- Territory, nest areas and parent defense around young.
- Ambush behavior for large aquatic predators near banks.
- Limited wooden barrier destruction for apex predators; stone damage is a separate balance decision.
- Keep companion-mod attack goals wherever possible; add behavior instead of replacing existing AI.

## 0.5.x — Seasons, hunting and injuries
- Saved world-time season clock with configurable season length.
- Seasonal weather pressure and habitat-dependent activity.
- Hunting loop: tracking, clean harvest, meat yield, hide/bone/trophy materials and preservation.
- Meat spoilage and simple storage/smoking/salting progression.
- Injuries from falls, bites and severe encounters: bleeding, movement penalties and infection risk.
- Field treatment and recovery with server-safe synchronization and config options.

## 0.6.x — Fossils and expeditions
- Fossil-bearing strata/blocks and excavation tools.
- Fossil sites in appropriate geological/biome contexts.
- Abandoned camps, supply caches, expedition ruins and scientific stations.
- Useful but limited loot; environmental storytelling and local danger.
- Prefer data-driven structure templates/pools.
- No Fossils and Archaeology dependency.

## 0.7.x — Equipment and progression
- Primitive core: bone spear, clubs, bows, snares, traps, nets, decoys and repairable tools.
- Mixed progression: rare modern/scientific gear through expedition loot and crafting.
- Optional firearm-mod integration rather than mandatory dependency.
- Durability, ammunition/consumable costs and clear item descriptions.
- Equipment helps without making apex predators trivial.

## 0.8.x — Night atmosphere
- Region-based fog and visibility changes where technically safe.
- Ambient calls, distant footsteps, foliage movement and storm audio cues.
- More active nocturnal hunters and rare night encounters.
- Build tension through warning clues and sound direction rather than constant jump-scares.
- Server and client performance controls.

## 0.9.x — Balance and release hardening
- Fresh-world generation test matrix for Terralith, Swampier Swamps, Prehistoric Fauna and Unearthed Journey.
- Dedicated-server and multiplayer tests.
- Config migration tests across upgrades.
- Spawn-rate, entity-count and tick-time profiling.
- Verify companion entity registry IDs against exact released JARs.
- Produce release JAR, modpack profile and installation guide.

## Engineering rules
1. Keep Forge 1.20.1 / Forge 47.2.0 / Java 17 unless migration is deliberate.
2. Do not modify `main` directly; keep development on the feature branch.
3. Persist long-running world systems through SavedData; do not rely on static maps for event state.
4. Every temporary world-changing event must have an original-state journal and player-change protection.
5. Never force-load chunks for world events.
6. Compile success is required but not a substitute for in-game client/server validation.
7. Keep optional world-generation and firearm integrations out of mandatory code dependencies wherever possible.
