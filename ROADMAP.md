# Prehistoric Survival — technical roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey + Alex's Mobs.  
Selected world generation: Terralith + Tectonic + Swampier Swamps.

The agreed direction is a frightening, mostly prehistoric ecosystem: realistic animal roles with Minecraft-readable silhouettes and effects, sparse modern fauna, dangerous nights, large landscapes and behavior-driven encounters.

## 0.5.0 — Overworld ecosystem and pack hunts (implemented in source)
- Natural Overworld spawns for selected Prehistoric Fauna herbivores, pack hunters, apex predators and crocodilians, distributed by biome families.
- Reduced common vanilla farm-animal spawn density while keeping small populations across the Overworld.
- Added Dakotaraptor and Velociraptor to the hunter roster.
- Longer-range predator acquisition and a coordinated target-sharing behavior for selected pack species.
- Occasional generic hunt-start chat message that deliberately hides the predator's identity.
- Shoreline target/pursuit constraints for Purussaurus and other configured crocodilians.
- Removed the invalid Prehistoric Fauna Thoracosaurus default entry from this addon's 1.20.1 roster.

## 0.4.0 — Echoing wilderness, deep nights and ancient canopy
- Client-side distance-aware predator soundscape, distant calls, echoes, heavy footsteps, close breathing and vegetation rustles.
- Dark night and storm fog while preserving vanilla fluid fog.
- Rare giant old-growth tree generation in new forest, jungle and swamp chunks.
- Multi-zone flood events, restoration safeguards and animal evacuation.
- Temporary tracks, territory clues and persistent predator target memory.

## 0.6.x — Animal ecology and player counterplay
- Real textured footprints for different species and surfaces, with rain/time fading, drag trails and clearer direction.
- Shared pack awareness beyond target assignment: flanking, encircling, retreat/re-approach and group roles where species behavior supports it.
- Nest sites, eggs, young animals and defensive parent behavior.
- Blood and scent trails, corpse attraction, carcass feeding and scavenger behavior.
- Better swim/shoreline behavior after inspecting the exact entity navigation used by each creature dependency.
- Traps, decoys, primitive weapons and safer ways to break line of sight.

## 0.7.x — Hunting and survival progression
- Tracking and clean-harvest loop, meat, hides, bones and trophies.
- Food preservation, spoilage and storage progression.
- Injuries from falls and bites: bleeding, movement penalties and field treatment.
- Water quality, thirst and temperature pressure balanced against the selected companion mods.

## 0.8.x — Exploration sites and world events
- Abandoned camps, scientific outposts, fossil sites, nests and ruins with restrained useful loot.
- Seasonal migrations, droughts, ash storms and wildfires.
- More complex floods and evacuation behaviors without forcing chunks to load.

## 0.9.x — Release hardening
- Fresh-world biome/population tests with the exact selected pack versions.
- Dedicated-server and multiplayer tests, including separate and overlapping player areas.
- Spawn-rate, entity-count and tick-time profiling.
- Config migration tests, compatibility tests and final release JAR.

## Engineering rules
1. Keep Forge 1.20.1 / Forge 47.2.0 / Java 17 unless migration is deliberate.
2. Do not modify `main` directly; development stays on the feature branch and draft PR.
3. Keep behavior server-authoritative and preserve native creature attack goals wherever possible.
4. Never force-load chunks for world events.
5. Keep optional pack-level integrations out of mandatory Java compile dependencies.
6. A successful CI build is required, but it does not replace in-game client/server validation.
