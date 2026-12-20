# Prehistoric Survival — development roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey + Alex's Mobs.  
World generation: Terralith + Tectonic + Swampier Swamps.

Design: densely populated but regionally plausible prehistoric wilderness; species-specific behaviour; living herds; dangerous, readable encounters; expedition gameplay; meaningful survival pressure; complete co-op support.

The long-term progression is intentionally slow: early players should study small or accessible wildlife, make primitive equipment, establish a camp and learn animal behaviour. Large-game hunts must require preparation, suitable gear and several hours of meaningful progression rather than an easy first-day activity.

## 1.1.0 — Research-gated hunting foundation (implemented)

- Threat 1–4 species are available for early hunting.
- Threat 5–6 permit requires 200 Hunting XP, 5 discoveries, 3 inspected tracks, 3 previous hunts and a Bone Spear.
- Threat 7–8 permit requires 550 Hunting XP, 10 discoveries, 8 tracks, 6 hunts and a Reinforced Spear.
- Threat 9–10 permit requires 1,000 Hunting XP, 15 discoveries, 12 tracks, 10 hunts and a Reinforced Spear.
- Unprepared attacks are blocked; reduced-damage self-defence remains possible when a dangerous animal is attacking the player.
- Eligible kills drop a unique trophy item with species, threat rating and hunter metadata.
- Primitive snare block catches only small catalogued herbivores within size limits; it is consumed and holds the animal briefly.
- Bone Spear can be upgraded with iron and leather into a Reinforced Spear.
- Added 5-hunt and 12-hunt personal quests.
- Server config controls the progression gate and reduced self-defence damage.

## 1.0.0 — Injuries and food preservation (implemented)

- Bleeding after some creature hits; sprains after heavy falls.
- Bandages stop bleeding; splints treat sprains.
- Injury effects are gradual and have a cooldown to avoid repeated stacking.
- Raw meat / fish and cooked meat spoil at different rates while carried in a player's inventory.
- Spoiled carried food becomes rotten flesh.
- Smoked Meat is crafted from seven raw meat / fish types using a smoker or campfire and does not spoil.
- Food spoilage and injuries have separate config switches.
- Food in chests / barrels is not tracked yet; water purification and true food storage are future work.

## 0.9.0 — Survival needs foundation (implemented)

- Server-persisted hydration, stamina and body temperature.
- Hydration drains faster when sprinting, overheated or burning.
- Stamina drains while sprinting and recovers while resting.
- Body temperature reacts to biome, time, rain, water, fire, shelter and leather armour.
- Reusable three-portion Leather Waterskin, Survival HUD and Field Journal tab.
- Separate common-config controls for thirst, stamina and temperature.

## 0.8.0 — Daily herd routines and ecology performance budget (implemented)

- Occasional grazing / rest pauses on natural ground.
- Periodic water-bank seeking for selected herbivores and Alex's Mobs bison.
- Avoid water searches when the animal has a target, a nearby predator or an active herd alarm.
- Stagger decisions and cap expensive searches per dimension per tick.
- All searches are local and loaded-only. Native creature AI remains installed.

## 0.7.x — Co-op, herds and Field Journal (implemented foundation)

- Shared server-wide expedition objectives with contributors and offline rewards.
- Species-matched cohesion and same-species alarm propagation.
- J-key journal with Bestiary, Quests, Skills, Expedition and Survival tabs.

## 1.2.0 — Species-based field harvest (implemented in this development snapshot)

- Player kills of the 28 catalogued species generate species-scaled raw meat, leather and bones.
- Body-size groups influence yield alongside the existing threat rating; large species such as bison are not treated like small predators.
- A Field Knife improves meat / hide yield when held for the killing blow and loses durability after a successful harvest.
- Raw Game Meat has a quality tooltip, spoils in player inventories, and can be preserved using a campfire or smoker.
- The current knife bonus is kill-based; timed carcass carving remains a later improvement.

## 1.2.1 — Water quality and field purification (implemented in this development snapshot)

- Waterskins store both portion count and cleanliness in item NBT.
- Water collected in swamp / jungle biomes is marked contaminated.
- Drinking contaminated water restores less hydration and causes brief hunger / nausea.
- A reusable Charcoal Water Filter in the off hand purifies an entire three-portion refill and loses one durability point.
- Crouch + right-click a lit campfire with a filled contaminated waterskin to boil its remaining contents.
- Old filled waterskins without a quality tag are interpreted as clean to avoid breaking older worlds.

## 1.2.2 — Camp food storage (implemented in this development snapshot)

- Added a craftable Camp Cache block with a persistent 27-slot inventory and a standard chest-style menu.
- Perishable raw meat, fish and cooked meat age at 25% of the normal rate while stored in the dedicated cache.
- Per-stack ageing timestamps follow food between player inventory and cache storage; offline elapsed time is applied when a cache chunk is loaded again.
- The system only ticks its own loaded block entities. Ordinary chests / barrels are unchanged and no chunks are force-loaded.


## 1.3.0 — Family herds and seasonal migration (implemented in this development snapshot)

- Juvenile AgeableMob herd members seek and follow the nearest nearby adult of the same species.
- When a juvenile is hurt, up to two nearby adults move toward an intercept position between the threat and the young animal; other herd members retain the existing panic behaviour.
- Four-season Overworld calendar: each season spans 24 in-game days, and herds choose a species-phased local waypoint on season change.
- Waypoints use safe loaded ground, require navigation reachability, are persisted in entity data and resume after reload.
- Config toggles control family behaviour / seasonal migration; waypoint distance is configurable from 24 to 96 blocks.
- Searches share the existing per-level spatial budget; no chunk forcing, teleportation or artificial offspring spawning.

## 1.4.0 — Seasonal forage and local drought (implemented in this development snapshot)

- Persistent local drought events in warm grassland / open-woodland areas after a configurable dry-spell threshold.
- Warning phase, bounded radius, multi-day duration and cooldown; event state survives world reloads.
- Outdoor hydration loss increases inside the active region; herd water-seeking checks become more frequent.
- A biome / season / temperature / rainfall / drought forage score influences grazing pauses and seasonal migration waypoint selection.
- All climate calculations are local and bounded. No global weather changes, forced chunk loads, block destruction or artificial mob spawns.

## Next 1.5.x — Wildfire and deeper ecology

- Fire-front warnings and bounded natural-fire interactions with safe restoration rules.
- Plant biomass / forage regeneration and longer-range migration between suitable loaded regions.
- Ashfall, severe storms and expedition sites.



## Release hardening

- Dedicated-server, multiplayer and large-population performance tests.
- Config migration, fresh-world generation matrix and compatibility tests.
- Verify every catalogue entity ID against exact dependency builds.
- Publish a release JAR only after gameplay validation.

## Engineering rules

1. Keep Forge 1.20.1 / Forge 47.2.0 / Java 17 unless migration is deliberate.
2. Keep development on `feature/ecosystem-foundation`; do not modify `main` or merge PR without explicit permission.
3. Keep player progression and survival values server-authoritative.
4. Preserve third-party creature AI unless a species-specific replacement is proven better.
5. Avoid force-loading chunks and unbounded entity searches.
6. CI build success is not a substitute for in-game AI, balance, performance and multiplayer validation.


## 1.5.0 — Wildfire and recovery

- [x] Add a rare drought-linked warning and controlled brushfire front.
- [x] Bound block operations and restrict removal to small surface vegetation.
- [x] Keep buildings, logs, containers and block entities outside the fire system; do not place vanilla fire.
- [x] Add herd escape behaviour and temporary scorched-ground forage penalty.
- [ ] Validate warning cadence, navigation and recovery in a real multiplayer world.

## Next: 1.6.0 — Ecological regrowth

- Gradual return of ground cover after fire and drought without forcing chunks or replacing modded vegetation.
- Herds should prefer recovered forage patches and avoid recently scorched ground when a healthy local route is available.
- Add optional visual assets only after the mechanics prove useful; no model or texture is required for 1.5.0.
