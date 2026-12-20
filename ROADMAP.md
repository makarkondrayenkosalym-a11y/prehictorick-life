# Prehistoric Survival — technical roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey.  
Selected world generation: Terralith 2.5.1 + Swampier Swamps 4.0.0.

The agreed direction is a dangerous, fairly realistic prehistoric world: all major natural zones, mixed swamp distribution, combined difficulty progression, detailed animal AI, mixed primitive/modern equipment, expedition sites, terrifying nights, seasons, hunting, injuries and fossils.

## 0.4.0 — Echoing wilderness, deep nights and ancient canopy
- Client-side distance-aware predator soundscape using species-matched registered sounds where available, with deep fallback calls and delayed positional echo layers.
- Heavy, low-pitched footsteps; muffled steps after a predator targets the player; subtle close breathing and rustling vegetation.
- Occasional bird-flight cues in dense biomes, plus a short ambient silence window around nearby apex predators.
- Dark, short-range night and storm fog, preserving vanilla fog in fluids and powder snow.
- Rare giant old-growth tree generation in jungle, swamp and forest biome tags for new chunks.

## 0.3.x — World events and atmosphere

### 0.3.0 — storm warning foundation (implemented)
- Sustained-rain detection, warning phase, persistent event state and predator pressure.

### 0.3.1 — first localized reversible flood + atmosphere pass (implemented)
- One local flood zone, persistent block journal and restoration; basic client fog.

### 0.3.2 — server-wide storm with per-player local floods (implementation added; gameplay test still required)
- One server-wide storm trigger; create a separate local flood zone near each online player with a nearby loaded natural waterway.
- Merge overlapping player zones; default 4 simultaneous zones, configurable up to 12.
- No force-loading. Search only already-loaded chunks around players.
- Flood severity is rolled independently per local zone: 80% normal 1–3 blocks, 17% severe 5–9, 3% catastrophic 12–20.
- 28-block radius, 6,000-block per-zone journal cap, 24,000-block global journal cap and a shared global 12 block changes per server tick.
- Persist global weather state and every zone's queues, event phase, original/expected block states and restoration progress via Overworld SavedData.
- Migrate older 0.3.1 single-zone SavedData to the new zone structure.
- Restore recorded states gradually; preserve player edits and do not load chunks forcibly.
- Temporarily open wooden doors, trapdoors and fence gates; catastrophic floods over 10 blocks can temporarily break some wooden fences. Solid plank walls are not deliberately destroyed.
- Add first-pass flood evacuation goals for selected herbivores. Rare edge herds may appear after the flood front is built.
- Wetland flood zones can spawn a rare group of crocodilian predators from registered Prehistoric Fauna entity IDs; existing predators are also attracted by recurring noise.
- Stronger aquatic predator detection range during floods.
- Stronger client-only night/rain fog, without overriding water/lava/powder-snow fog.

### 0.3.3 — predator tracks, territories and hunting (implementation added; gameplay test still required)
- Test two and four players in separated locations; verify zones are independent and overlapping areas merge.
- Test restart/save while multiple zones are building, active and restoring.
- Test block journals on fences, doors, crops, tall plants, leaves, waterlogged blocks, modded plants, farms, houses, caves and flowing water.
- Verify that restoration never overrides a block changed by the player and never force-loads chunks.
- Confirm that crocodilians spawn only in safe loaded shoreline positions and herbivore groups evacuate instead of being stranded.
- Profile worst-case 4-zone and 12-zone server tick cost, pathfinding and SavedData size.
- Validate strong fog on client and ensure client-only classes never load on a dedicated server.
- Run a fresh-world compatibility matrix for Terralith + Swampier Swamps + both creature mods.
- Confirm Shift + right-click track inspection, particle visibility, saved-data reload and expiration after one Minecraft day.
- Confirm territory warning only fires once per entry, is removed when its owner dies, and does not spam when territories overlap.
- Confirm every configured predator can acquire a non-creative player and still uses its companion mod's own attack behavior.
- Check target-goal priority and pathfinding for each species; a target selection alone does not prove that every creature has a working melee attack goal.

## 0.4.x — Deeper animal ecology and intelligence
- Habitat registry mapping each known creature to climate/biome family, elevation, water proximity and time of day.
- Separate sensory model: line of sight, hearing/noise investigation, scent and blood trails that can be followed after line of sight is lost.
- Better physical track shapes and different persistence/clarity for heavy, small, aquatic and muddy-ground species.
- Pack coordination for selected species, including circling/flanking and shared target memory, not every predator.
- Dynamic territory patrols, nest areas and parent defense around young; current persistent territory circles are only a first pass.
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
