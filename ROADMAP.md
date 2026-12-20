# Prehistoric Survival — development roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey + Alex's Mobs.  
World generation: Terralith + Tectonic + Swampier Swamps.

Design: densely populated but regionally plausible prehistoric wilderness; species-specific behaviour; living herds; dangerous, readable encounters; expedition gameplay; meaningful survival pressure; complete co-op support.

The long-term progression is intentionally slow: early players should study small or accessible wildlife, make primitive equipment, establish a camp and learn animal behaviour. Large-game hunts must require preparation, suitable gear and several hours of meaningful progression rather than an easy first-day activity.

## 0.7.1 — Cooperative expedition board (implemented in source)
- Fifth Field Journal tab for server-wide expedition objectives.
- Overworld SavedData holds team discoveries, hunts, track inspections, aggregate player-survival time, contributors and completed objectives.
- Shared goals: discover 10 unique species, hunt 5 catalogued creatures, inspect 10 tracks and accumulate 120,000 player-ticks (five player-days).
- XP is granted to every recorded contributor when an objective completes.
- Offline contributors receive a pending reward on their next login.
- Personal bestiary, quests and skills remain individually stored.

## 0.7.0 — Herd cohesion and alarm response (implemented in source)
- Species-matched cohesion for selected herbivore species and Alex's Mobs bison. Stragglers path back toward nearby same-species groups.
- Same-species alarm propagation when one herd member is hurt by an entity.
- Affected herd members flee from the remembered threat position for a short duration.
- Panic has high movement priority only while active; native creature AI and attack goals are not replaced.
- Loaded-entity-only searches and bounded nearby group sizes; no chunk forcing.

## 0.6.0 — Field Journal and progression foundation (implemented in source)
- J-key journal screen with Bestiary, Quests, Skills and Expedition Guide tabs.
- 28 curated animal entries, including the Alex's Mobs bison.
- Server-authoritative discovery within 22 blocks and clear line of sight.
- Per-player persistent discoveries, global experience, level and four action-based skills.
- Five introductory quests, track-inspection rewards and survival-time progression.
- Increased prehistoric spawn weights and natural group sizes across key habitat families.
- Added bison spawn supplements for plains and meadows.

## 0.8.x — Grazing, watering and family herds
- Add low-frequency grazing / resting states with visible, species-appropriate movement and no hard lock to fixed positions.
- Add water-seeking behaviour for selected herbivores, with safe-path checks and no forced chunk loads.
- Improve alarm calls and herd flight direction so groups do not all choose identical paths or scatter randomly.
- Add age-aware family groups and parent defence for species with suitable native combat behaviours.
- Add configurable local population budgets to keep high animal density from overwhelming server tick time.

## 0.9.x — Hunting and survival systems
- Gate dangerous hunts through knowledge, tools and preparation rather than arbitrary level walls.
- Add primitive hunting tools, traps, decoys, careful shots and clean-harvest quality.
- Add blood / scent trails, carcass attraction and realistic harvesting.
- Add custom fatigue/stamina, moderate injuries, bandages and recovery.
- Add balanced thirst, temperature and food preservation without duplicating installed survival mods.
- Build camp progression: shelter, storage, fire, cooking, drying / smoking and expedition supplies.

## 0.10.x — Seasons and dynamic world
- Saved seasonal clock and biome-specific seasonal changes.
- Migrations, drought, wildfire, ash storms, floods and severe weather.
- Temporary shelters, camp protection and environmental preparation.
- Performance budgets for large herds and multiplayer servers.

## 0.11.x — Expeditions and exploration
- Abandoned camps, scientific outposts, expedition supply caches, fossil layers and excavation sites.
- Nests, eggs, juvenile animals and species-specific nest defence.
- Region maps, discovered habitat ranges and expedition contracts.
- More journal entries unlocked by tracks, observation, nests and remains.

## 1.0.x — Release hardening
- Dedicated-server, multiplayer and large-population performance tests.
- Config migration, fresh-world generation matrix and compatibility tests.
- Verify every catalogue entity ID against the exact dependency builds.
- Publish release JAR and installation / server notes only after gameplay validation.

## Engineering rules
1. Keep Forge 1.20.1 / Forge 47.2.0 / Java 17 unless migration is deliberate.
2. Keep development on feature/ecosystem-foundation; do not modify main or merge PR without explicit permission.
3. Keep player progression and quest state server-authoritative.
4. Preserve third-party creature attack goals unless a species-specific replacement is proven better.
5. Avoid force-loading chunks and unbounded entity searches.
6. CI build success is not a substitute for in-game AI, population and multiplayer validation.
