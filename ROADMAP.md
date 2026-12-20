# Prehistoric Survival — development roadmap

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.  
Creature foundation: Prehistoric Fauna + Unearthed Journey + Alex's Mobs.  
World generation: Terralith + Tectonic + Swampier Swamps.

Design: densely populated but regionally plausible prehistoric wilderness; species-specific behaviour; living herds; dangerous, readable encounters; expedition gameplay; meaningful survival pressure; complete co-op support.

The long-term progression is intentionally slow: early players should study small or accessible wildlife, make primitive equipment, establish a camp and learn animal behaviour. Large-game hunts must require preparation, suitable gear and several hours of meaningful progression rather than an easy first-day activity.

## 0.9.0 — Survival needs foundation

- Add server-persisted hydration, stamina and body temperature.
- Drain hydration over time and faster when sprinting, overheated or burning.
- Spend stamina while sprinting and recover while resting; exhaustion disables sprint and slows work.
- Model temperature from biome climate, night, rain, water, fire, shelter and leather armour.
- Add a reusable three-portion Leather Waterskin. Refill it at a source water block while crouching; drink from it in the normal use action.
- Add compact live HUD bars and a Survival tab in the Field Journal.
- Keep all values server-authoritative and persist them across reconnects / respawn.
- Provide separate common-config toggles and multipliers so the needs can coexist with optional survival mods.

## 0.8.0 — Daily herd routines and ecology performance budget

- Occasional grazing / rest pauses on natural ground.
- Periodic water-bank seeking for selected herbivores and Alex's Mobs bison.
- Avoid water searches when the animal has a target, a nearby predator or an active herd alarm.
- Stagger decisions and cap expensive searches per dimension per tick.
- All searches are local and loaded-only. Native creature AI remains installed.

## 0.7.1 — Cooperative expedition board

- Fifth Field Journal tab for server-wide expedition objectives.
- Overworld SavedData holds team discoveries, hunts, track inspections, aggregate player-survival time, contributors and completed objectives.
- Shared goals: discover 10 species, hunt 5 catalogued creatures, inspect 10 tracks and accumulate five player-days.
- XP goes to contributors; offline rewards are pending until their next login.

## 0.7.0 — Herd cohesion and alarm response

- Species-matched cohesion for selected herbivores and Alex's Mobs bison.
- Same-species alarm propagation when one herd member is hurt.
- Affected herd members flee from the remembered threat position.

## 0.6.0 — Field Journal and progression foundation

- J-key journal with Bestiary, Quests, Skills and Expedition Guide.
- Curated animal catalogue, per-player discoveries, global XP and action-based skills.
- Five introductory quests, track-inspection rewards and survival-time progression.
- Increased prehistoric spawn weights and natural group sizes across key habitat families.
- Bison spawn supplements for plains and meadows.

## 1.0.0 — Injuries and food preservation (implemented)

- Bleeding after some creature hits; sprains after heavy falls.
- Bandages stop bleeding; splints treat sprains.
- Injury effects are gradual and have a cooldown to avoid repeated stacking.
- Raw meat / fish and cooked meat spoil at different rates while carried in a player's inventory.
- Spoiled carried food becomes rotten flesh.
- Smoked Meat is crafted from seven raw meat / fish types using a smoker or campfire and does not spoil.
- Food spoilage and injuries have separate config switches.
- Food in chests / barrels is not tracked yet; water purification and true food storage are future work.

## 1.1.x — Hunting progression and harvest

- Primitive weapons, traps, decoys and tracking tools.
- Gate large-animal hunting through research, equipment and preparation rather than artificial level walls.
- Species-based harvest quality, meat / hide / bone yields and trophy records.
- Blood / scent trails and carcass attraction.
- Apex hunting should be a late-game expedition, not a first-day activity.

## 1.2.x — Family herds, migration and dynamic world

- Grazing, watering, age-aware family groups and parent defence.
- Saved seasonal clock and biome-specific migrations.
- Drought, wildfire, ash storms, floods and severe weather.
- Expedition sites, abandoned camps, scientific outposts, fossil layers and nests.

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
