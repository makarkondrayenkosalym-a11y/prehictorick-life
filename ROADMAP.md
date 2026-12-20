# Prehistoric Survival — development roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey + Alex's Mobs.  
World generation: Terralith + Tectonic + Swampier Swamps.

Design: densely populated but regionally plausible prehistoric wilderness; species-specific behaviour; living herds; dangerous, readable encounters; expedition gameplay; meaningful survival pressure; complete co-op support.

## 0.6.0 — Field Journal and progression foundation (implemented in source)
- J-key journal screen with Bestiary, Quests, Skills and Expedition Guide tabs.
- 28 curated animal entries, including the Alex's Mobs bison.
- Server-authoritative discovery when a player has line of sight to a catalogued animal within 22 blocks.
- Per-player persistent discovered species, global experience, level and four action-based skills.
- Five introductory quests with reward XP.
- Track inspection grants tracking experience with an anti-farming cooldown.
- Increased prehistoric spawn weights and natural group sizes across key habitat families.
- Added bison spawn supplements for plains and meadows.

## 0.7.x — Living ecology and co-op expedition
- Shared party/expedition quest board with server-authoritative group progress and contribution tracking.
- Herd social memory, grazing/resting/watering routines, alarm propagation and juvenile protection.
- Species-specific behaviour profiles: ambush hunters, pursuit hunters, territorial hunters, scavengers and solitary apex predators.
- Dynamic regional population caps and ecology-friendly despawn rules.
- Pack tactics beyond target sharing: flank routes, pressure from multiple angles and disengagement rules.
- More natural migration routes between feeding, water and shelter areas.

## 0.8.x — Hunting and survival systems
- Custom fatigue/stamina, injuries (bleeding, sprains, limping), bandages and recovery.
- Blood/scent trails, carcass attraction and realistic harvesting.
- Balanced crafting, meat preservation and camp food storage.
- Integration guidance for Thirst Was Taken 2, Cold Sweat and Food Spoiling, with duplicate-system conflicts avoided.

## 0.9.x — Seasons and dynamic world
- Saved seasonal clock and biome-specific seasonal changes.
- Migrations, droughts, wildfire, ash storms, floods and severe weather.
- Temporary shelters, camp protection and environmental preparation.
- Performance budgets for large herds and multiplayer servers.

## 1.0.x — Expeditions and exploration
- Abandoned camps, scientific outposts, expedition supply caches, fossil layers and excavation sites.
- Nests, eggs, juvenile animals and species-specific nest defence.
- Region maps, discovered habitat ranges and expedition contracts.
- More journal entries unlocked by tracks, observation, nests and remains.

## 1.1.x — Progression and release hardening
- Skill perks with clear trade-offs rather than large flat damage bonuses.
- Equipment progression: primitive gear, traps, decoys and limited expedition technology.
- Dedicated-server, multiplayer and large-population performance tests.
- Config migration, fresh-world generation matrix and release JAR.

## Engineering rules
1. Keep Forge 1.20.1 / Forge 47.2.0 / Java 17 unless migration is deliberate.
2. Keep development on `feature/ecosystem-foundation`; do not modify `main` or merge PR without explicit permission.
3. Keep player progression and quest state server-authoritative.
4. Preserve third-party creature attack goals unless a species-specific replacement is proven better.
5. Avoid force-loading chunks and unbounded entity searches.
6. CI build success is not a substitute for in-game AI, population and multiplayer validation.
