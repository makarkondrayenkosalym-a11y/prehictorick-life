# Development handoff — Prehistoric Survival 1.9.0

- Branch: feature/ecosystem-foundation
- Base commit before this milestone: cfa2cdbf8c9959ac30552cb0693050607b2858cd
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.6.0 — verified build.
- Main remains unchanged. PR #1 stays open / Draft and must not be merged without explicit user approval.

## 1.6.0 implementation

### Dinosaur population
- Reworked ten Overworld Forge biome modifiers for Prehistoric Fauna with higher natural spawn weights and larger group sizes in forests, jungle, plains, deserts, savanna, swamp, rivers, badlands and taiga.
- Apex tyrannosaur remains rare; ordinary herbivores and smaller / mid predators are more common.
- Added DinosaurSpawnCompatibility, a logical-server Forge spawn-placement listener. It applies only to explicit supported Prehistoric Fauna land-dinosaur registry IDs, MobSpawnType.NATURAL and the Overworld.
- It only relaxes the source mod's default ground predicate when that predicate fails and the candidate position is safe: loaded chunk, exposed natural solid ground, clear feet / head space, empty fluids and the source mod's original light threshold. No forced entity spawning, chunk loads or bypass of natural biome spawner / mob-cap logic.
- Expanded selected Prehistoric Fauna species in the herd, predator and spoor lists so the new spawns can use existing behaviour where applicable.

### Territory warning correction
- Saved territory records can remain after a predator unloads or despawns. The player alert now checks that the recorded owner is a live loaded Mob nearby before displaying a territory warning.

### Arena-derived weapons
- Ported Arena model geometry and textures for bat / club, machete and spear into the Prehistoric Survival namespace.
- Registered Wooden Club, Machete and Hunting Spear with adapted damage, attack speed and durability.
- Added recipes and Russian / English names. These are native items; Arena is not a runtime dependency. Arena-specific bleed / reach abilities are not included in this stage.

### Missing item visuals
- Added item models and PNG textures for Smoked Meat, Bandage, Splint and Waterskin.
- The model files use generated-item presentation for inventory icons. Weapon models use the ported Arena geometry.

### Damage response
- Added a subtle red edge vignette while the vanilla player hurt-time animation is active. It is client-side and uses GUI fills rather than a new texture.

### Portal structures
- Added data overrides for Prehistoric Fauna portal_chamber and time_temple structure sets, increasing spacing and separation to 180 / 120 from their upstream defaults. This only influences new chunks and may be superseded by a higher-priority datapack.

## Settings / limits
- New common config flag: dinosaurSpawnCompatibilityEnabled (true).
- Natural spawn density remains subject to natural mob caps, biome eligibility, player distance, light, collision, mod versions and other spawn modifiers.
- The spawn bridge is deliberately limited to a curated explicit registry-ID set. It does not create missing species or add cross-version compatibility.
- The spawn compatibility should be tested in a newly generated world with the exact Prehistoric Fauna 2.3.3, Tectonic 3.0.6, Terralith 2.5.1 and other listed dependencies.
- Structure overrides affect new chunks only and resource priority must be verified with the assembled modpack.
- Visuals must be checked in-game; CI validates that files compile / package and JSON parses but cannot judge icon appearance or first-person model orientation.

## Verified 1.6.0 build

- Source / gameplay implementation commit: `f399dc5a68ed13969ccff08185a0515cc3a10054`.
- Load-order / metadata follow-up commit: `e83743c7325acad44f8be1ea6135d1f3ee25c27a`.
- Final branch head at build time: `e83743c7325acad44f8be1ea6135d1f3ee25c27a`.
- Push CI run: [50643313070](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50643313070) — SUCCESS; compile / build / Upload JAR completed.
- Pull-request CI run: [50643319970](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50643319970) — SUCCESS; compile / build / Upload JAR completed.
- Push artifact ID: `17372399535`; artifact ZIP size: 245,049 bytes; digest: `sha256:3795d36292e6c622ac18d77b64b250d85dc6a6323263611e230468db32dce7cc`.
- JAR: `prehistoric_survival-1.6.0.jar`, 277,070 bytes.
- JAR SHA-256: `b3f10aff62a01d85e6fa09473566af6d6b7113c22e09156ac1ddc103eddd82fd`.
- Artifact ZIP integrity and JAR ZIP integrity passed; `META-INF/mods.toml` reports version `1.6.0`.
- `mods.toml` includes an optional dependency ordering Prehistoric Survival after Prehistoric Fauna 2.3.3 when it is installed.
- Verified packaged classes: `DinosaurSpawnCompatibility`, `DamageScreenOverlay`, `HerdEcology` and `WildlifeTracking`.
- Verified all seven new / restored item PNGs, all referenced item-model textures, all three weapon models and recipes, and both Prehistoric Fauna structure-set overrides.
- 64 relevant JSON resources parsed successfully with zero syntax errors; no referenced textures are missing. The biome modifier set contains 84 spawn entries across 13 modifiers with spawner lists.
- Main remains unchanged at `b56849f68ea64397277554369b0250fb48dcedc0`. PR #1 remains open / Draft.

### 1.6.0 validation boundaries

- CI certifies compile / build / packaging and JSON syntax. It does not simulate natural spawn density or prove every third-party biome / datapack interaction.
- In-game testing in a new world is still required for actual dinosaur encounter frequency, herd group formation, portal override priority, first-person weapon orientation and multiplayer performance.
- Existing terrain / old structures are not regenerated by these worldgen overrides. The natural spawn compatibility applies at runtime on eligible Overworld ground; it does not force-spawn any entity.

## Next milestone
1.7.0: population director and diagnostics: configurable density profiles, nearby loaded-creature counts, mob-cap pressure reports and modern wildlife balance. Avoid force-spawning mobs or unbounded world scans.

---

# Verified milestone — Prehistoric Survival 1.5.0

- Branch: `feature/ecosystem-foundation`
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Code commit: `2e5b788982b33dcd68705f32f74aba232eafe20b`
- PR #1: open and Draft; not merged.
- Main branch remains unchanged at `b56849f68ea64397277554369b0250fb48dcedc0`.

## 1.5.0 mechanics

- Rare wildfire warnings are evaluated only for online players currently inside an active local drought and in eligible dry wooded / grassland biome families.
- Fire ignition requires `mobGriefing=true`. No vanilla fire blocks are placed and no uncontrolled fire spread is possible.
- The front performs a capped number of surface checks per step and removes only selected small surface plants: grass, ferns, flowers, dead bushes and vines. Logs, crops, leaves, containers and block entities are excluded.
- Event state and progress are stored in Overworld SavedData: warning, active front, recovery, cooldown and ring cursor.
- Selected herd species flee an active front via loaded local navigation destinations. No chunk forcing.
- A temporary forage penalty applies in the scorched radius while the fire burns and during the configured recovery window.
- New messages have Russian and English translations. No custom model or texture is needed; the effect uses vanilla flame and smoke particles.

## 1.5.0 configuration

All settings are under common config section `climate_ecology`:
- `wildfireEventsEnabled` (true)
- `wildfireChancePercentPerDroughtDay` (8)
- `wildfireWarningLeadTimeTicks` (1200)
- `wildfireCooldownDays` (18)
- `wildfireMaximumRadiusBlocks` (18)
- `wildfireMaximumBurnedBlocks` (110)
- `wildfireSurfaceBlocksPerStep` (4)
- `wildfireSoilRecoveryDays` (3)
- `wildfireHerdFleeRadius` (40)

## Verified 1.5.0 build

- Push CI run: [50639986765](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50639986765) — SUCCESS.
- Pull-request CI run: [50639992388](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50639992388) — SUCCESS.
- Push artifact ID: `17371244527`; artifact ZIP size: 232,039 bytes; digest: `sha256:deabfd28922f487dc0eb3fc8e09508d0505e65007014a50d0da10bb27d64f781`.
- JAR: `prehistoric_survival-1.5.0.jar`, 259,808 bytes.
- JAR SHA-256: `aecbc3e85a94eeb04deec07633417ca3483811f392053c41d0172850ac345ea9`.
- JAR ZIP integrity passed; `META-INF/mods.toml` reports version `1.5.0`.
- Verified packaged classes: `WildfireEcology`, `WildfireEcology$FireData`, `HerdEcology$HerdWildfireEscapeGoal`, `ClimateEcology` and `PrehistoricSurvival`.
- RU / EN translation JSON files parse successfully.

## Honest limits and next checks

- The fire is a controlled low brushfire simulation, not full tree / log combustion. It removes only the allowed small plant blocks and never damages structures or creates real flame blocks.
- Biome eligibility uses registry-name heuristics. Modded biome paths may need tuning.
- The forage penalty represents a local recovery window, not real ash blocks, soil chemistry or vegetation regrowth.
- CI certifies compilation and packaging. Wildfire frequency, visible particle effect, herd navigation, long-session server performance and multiplayer behaviour still need in-game testing.
- Next: 1.6.0 ecological regrowth, using existing vanilla vegetation first. Only request visual assets when a real item / block needs them.

---

# Prehistoric Survival — handoff

Updated: Stage 1.4.0 — Seasonal forage and local drought.

## 1.4.0 — Seasonal forage and local drought

- Added `ClimateEcology`, a server-side climate layer with Overworld `SavedData` persistence.
- Drought candidates are online non-creative players in warm, non-raining plains / savanna / steppe / grassland / meadow / open forest biomes. Swamp, jungle, desert, badlands and snowy biome IDs are excluded.
- Three consecutive eligible dry-day checks are required by default; each later qualifying dry day has an 18% chance to initiate one local event.
- Default drought lifecycle: 2,400-tick warning, one 80-block radius, 2–4 active days, 12-day cooldown. Only one drought zone is active in the dimension at once.
- During an active drought, outdoor players inside the zone lose hydration faster (default multiplier 1.30; stronger events scale the penalty). Underground and in-water players do not receive the outdoor penalty.
- Herd water-seeking intervals are shortened inside the affected zone. The existing spatial-search budget and local loaded-only route checks remain in place.
- Added a forage-quality heuristic using biome registry path, season (24-day season length), base temperature, local rain and drought severity. It changes grazing pause duration / visibility and makes seasonal waypoint selection compare a maximum of five reachable local paths.
- Config section `climate_ecology`: `droughtEventsEnabled`, `droughtChancePercentPerDryDay`, `dryDaysBeforeDrought`, `minimumDroughtDurationDays`, `maximumDroughtDurationDays`, `droughtWarningLeadTimeTicks`, `droughtCooldownDays`, `droughtRadiusBlocks`, `droughtOutdoorThirstMultiplier`.

### 1.4.0 boundaries

- Drought is a local gameplay pressure, not a change to vanilla global weather. It does not remove water, wither crops, destroy blocks, or spawn / teleport wildlife.
- Forage quality is a heuristic score, not a block-by-block plant biomass or nutritional system. Third-party biome registry names may need additional classification markers.
- Drought is checked around currently online eligible players; it does not simulate unseen remote regions or force-load chunks. One zone is active at a time.
- CI compilation / packaging must pass before publishing the build. Live drought pacing, water-seeking AI, navigation and multiplayer behaviour still require in-game testing.

### Verified 1.4.0 build record

- Code commit: `e6bb7cd05a8dcec37f0cb7e25f5e2628f444705f`.
- Push CI run: [50638931992](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50638931992) — SUCCESS; `compileJava`, `build` and `Upload JAR` completed.
- Pull-request CI run: [50638936555](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50638936555) — SUCCESS; `compileJava`, `build` and `Upload JAR` completed.
- Push artifact ID: `17370533472`; artifact ZIP digest: `16bbe443fb31e97bc80324d78b80fcf5c0f0d51f10f2d91164f6b09ccd189c88`.
- JAR: `prehistoric_survival-1.4.0.jar`, 247,890 bytes.
- JAR SHA-256: `10f9811ce0c6368013c7f07034f587a35b1d2e5e9d7db8cfd9f8954722756681`.
- Artifact ZIP integrity and JAR ZIP integrity passed; `META-INF/mods.toml` reports mod version `1.4.0`.
- Verified classes: `ClimateEcology`, `ClimateEcology$ClimateData`, `HerdEcology` and `SurvivalNeeds`.
- Existing Camp Cache, hunting progression, field harvest and family-herd classes remain packaged.
- CI certifies compilation and packaging. It does NOT certify live drought pacing, third-party biome classification, animal pathing, or multiplayer balance.

---

## 1.3.0 — Family herds and seasonal migration

- Added bounded family behaviour for selected herd species that already implement Minecraft `AgeableMob`.
- Juveniles search for the nearest same-species adult within a 26-block local radius at staggered intervals and follow it when more than five blocks away. They stop following when close, threatened, in water, or when their normal AI needs priority.
- When a juvenile is hurt, up to two nearby adults (same species, already AgeableMob, not babies) receive a 140-tick defence response and move toward an intercept point on the threat-facing side of the young animal. Other herd members retain the existing alarm / flee response.
- Existing age / growth mechanics and third-party baby models are preserved. No new baby entities are spawned and no entity models are replaced.
- Added a four-season Overworld calendar. Each season lasts 24 in-game days; a species-phased waypoint direction changes at each seasonal transition.
- Seasonal waypoint distance defaults to 56 blocks and is configurable from 24 to 96. A bounded local search checks a small candidate set for loaded chunks, safe ground, headroom and reachable paths.
- Migration waypoints and season progress are stored in entity persistent NBT. If a route is interrupted by a nearby threat or entity/chunk reload, the same destination can resume when it is loaded again.
- Added common config switches `herdFamilyBehaviorEnabled`, `seasonalHerdMigrationEnabled` and distance setting `herdMigrationDistance`.
- Family searches and seasonal destination searches share the existing per-level search budget (raised from 3 to 4 because each new system is staggered). No force-loaded chunks, teleportation or artificial offspring spawning.

### 1.3.0 boundaries

- Family follow / parent response only applies when a listed herd entity already implements Minecraft `AgeableMob`. The add-on does not create juvenile variants for species whose base mod has no ageable offspring.
- Seasonal migration is a modest local waypoint circuit, not a world-scale climate simulation or a true migration between distant biomes. It only chooses positions in already loaded terrain and preserves the native creature goal set when its higher-priority actions are active.
- The system was verified by CI compilation and packaging. In-game AI, actual third-party ageable entity coverage, herd stability and multiplayer performance still need a live test.

### Verified 1.3.0 build record

- Final source commit: `f49e985037c0dcd14dafe2294e12d9b1bd3e9114`.
- Push CI run: [50638094573](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50638094573) — SUCCESS; `Build mod` and `Upload JAR` completed.
- Pull-request CI run: [50638099530](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50638099530) — SUCCESS; `Build mod` and `Upload JAR` completed.
- Push artifact ID: `17370797611`; artifact ZIP digest: `ba5d90100033567d19571615463632101ac93f2b802ca58e6564cb11a6e826ac`.
- JAR: `prehistoric_survival-1.3.0.jar`, 239,413 bytes.
- JAR SHA-256: `202ebbccf6c7f6cb00434eb65ef90e953b9a1c542c2decc64d27d3f89ae0ae97`.
- Artifact ZIP integrity and JAR ZIP integrity passed; `META-INF/mods.toml` reports mod version `1.3.0`.
- Verified packaged classes: `HerdEcology`, `HerdParentDefenseGoal`, `HerdJuvenileFollowGoal` and `SeasonalHerdMigrationGoal`.
- Existing Camp Cache resources remain packaged.
- CI certifies compilation and packaging. It does NOT certify live third-party ageable entity support, parent behaviour, path stability, seasonal balance, or multiplayer performance. Those still need an in-game test.

---

## 1.2.2 — Camp food storage

- Added a craftable Camp Cache block with a persistent 27-slot inventory and the standard three-row chest menu.
- Recipe: a vanilla barrel, leather and string. Added RU / EN names, blockstate, barrel-textured block/item models, recipe and block loot table.
- Perishable raw game meat, raw fish, vanilla raw meats and cooked meats age at 25% of the normal spoilage rate while inside the Camp Cache.
- Each food stack stores its last spoilage timestamp in `PrehistoricLastSpoilageTime`. That timestamp moves with the stack, preventing the same elapsed interval from being counted once in a player inventory and again in storage.
- For older food without a per-stack timestamp, the existing player-wide `LastSpoilageTime` is used as a fallback when carried by a player.
- The cache advances stored food server-side while its chunk is loaded, and when opened, saved or removed. It uses Overworld game time consistently with player inventory spoilage.
- No chunk forcing or scans of arbitrary chest / barrel inventories are used. Ordinary containers are unchanged; Smoked Meat remains non-perishable.

### 1.2.2 boundaries

- Only the dedicated Camp Cache slows spoilage. Existing vanilla chests and barrels do not receive this behaviour.
- The perishable-food catalogue remains the types explicitly handled by `FoodPreservation`; arbitrary third-party food items are not automatically perishable.
- The cache uses a vanilla chest-style menu; no custom client-only screen was added.
- GitHub Actions verifies compilation and packaged resources. Live client/server, multiplayer, shift-click edge cases, and spoilage balance still require in-game testing.

### Verified 1.2.2 build record

- Source commit: `ccf54cdff1c2dc5487a7f3f3ce8171bbd2bf89ba`.
- Push CI run: [50637122369](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50637122369) — SUCCESS; Build mod and Upload JAR succeeded.
- Pull-request CI run: [50637125630](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50637125630) — SUCCESS; Build mod and Upload JAR succeeded.
- Push artifact ID: `17370557645`; artifact ZIP digest: `fb4a84b2aa3340786746f539ca9a95b84efc01d4008496af56f6290417132438`.
- JAR: `prehistoric_survival-1.2.2.jar`, 227,563 bytes.
- JAR SHA-256: `1c3e2cd68611258c8c6ffb4e9427523e5cf694a79f21226fac783ec20b5dad28`.
- Artifact ZIP integrity and JAR ZIP integrity passed; `META-INF/mods.toml` reports mod version `1.2.2`.
- Verified classes: `CampCacheRegistry`, `CampCacheBlock`, `CampCacheBlockEntity`, `FoodPreservation`.
- Verified packaged resources: Camp Cache blockstate, block/item model, recipe, loot table and RU / EN translations. Camp Cache JSON resources parsed successfully.
- These checks certify the compiled and packaged build, not a live playtest.

---

## 1.2.1 — Water quality and field purification

- Waterskins now store quality (clean / contaminated) alongside remaining portions.
- Filling in biome IDs whose registry paths identify swamp, mangrove, marsh, bog, fen, jungle or Pebas wetlands marks water contaminated.
- Drinking contaminated water restores 16 hydration instead of 35 and applies brief Hunger / Nausea.
- Added a reusable Charcoal Water Filter (32 durability). Hold it in the off hand while filling a waterskin to purify all three portions at a cost of one durability.
- Crouch + right-click a lit campfire while holding a waterskin with contaminated water to boil and purify its remaining portions.
- Existing waterskins with no cleanliness NBT are treated as clean for backward compatibility.
- Added RU / EN translation, tool creative-tab entry and recipe/model resource.

### 1.2.1 boundaries

- Contamination currently checks common biome registry-path markers (`swamp`, `mangrove`, `marsh`, `bog`, `fen`, `jungle`, `pebas`). Some unusual modded wetland IDs may need to be added; this is a gameplay heuristic, not exhaustive water chemistry.
- Campfire boiling works on an already-filled dirty waterskin; it does not consume fuel or water portions.
- In-game testing across third-party biomes and multiplayer still required.

### Verified 1.2.1 build record

- Final source commit: `2cb0febfbe72cf28025150e148e97b9ed87c8321`.
- Push CI run: [50635992374](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50635992374) — SUCCESS.
- Pull-request CI run: [50635995834](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50635995834) — SUCCESS.
- Push artifact ID: `17370396013`.
- JAR: `prehistoric_survival-1.2.1.jar`, 218,336 bytes.
- JAR SHA-256: `d300a619967c34d51c974576c009bf2dc857292a585d36ebe977901e6956bced`.
- ZIP archive integrity passed; JAR `testzip` passed; `META-INF/mods.toml` reports mod version `1.2.1`.
- Verified packaged classes: `WaterFilterItem`, `WaterskinItem`, `SurvivalNeeds`.
- Verified packaged resources: water-filter recipe, item model and RU / EN translations.
- JSON resources for both translations, recipe and model parse successfully.
- The first 1.2.1 compile exposed that Forge 1.20.1 does not define `BiomeTags.IS_SWAMP`; this was replaced with biome registry-path matching for common wetland IDs. Final push and PR builds passed.
- CI verifies compilation and packaging. It does NOT certify in-game water balance, every third-party biome, or dedicated-server gameplay.




## 1.2.0 — Species-based field harvest

- Added FieldHarvesting, limited to player kills of the 28 species in the Field Journal catalogue.
- Raw meat, leather and bones are awarded using a yield tier based on threat and body-size group; explicitly large species such as Alex's Mobs bison receive a size adjustment.
- Added a durable Field Knife. Holding it for the final blow improves meat and hide yield; one durability point is spent per successful harvest.
- Added Raw Game Meat with a harvest-quality tooltip and integration with existing inventory spoilage.
- Added campfire / smoker recipes to preserve Raw Game Meat as the existing Smoked Meat item.
- Added RU / EN names, item models, creative-tab entries and a flint-knife recipe.

### 1.2.0 boundaries

- Harvest yields only apply to the existing journal catalogue; unlisted third-party creatures keep their own drops.
- The current knife bonus is checked at the killing blow. A separate timed carving interaction on a corpse is not implemented yet.
- Raw Game Meat uses the existing food-age system while carried; safe chest / barrel storage and water purification remain future work.
- CI compilation and resource packaging still do not replace in-game or dedicated-server testing.



## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: `feature/ecosystem-foundation`
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify `main`; continue on `feature/ecosystem-foundation`.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## User-approved direction

- Dense fauna in most regions, with realistic neighbouring habitats for each species.
- Herd sizes vary by species; dinosaurs and Alex's Mobs bison belong in the ecosystem.
- Predators appear regularly, apex predators remain rare.
- Species-specific predator AI; dynamic pack sizes; herbivore grazing, drinking, migration, threat response and juvenile defence.
- Sparse modern wildlife (bison, crocodilians and limited small fauna).
- Field journal, bestiary, quests, custom skills, difficult survival and true multiplayer co-op.
- Slow progression: early players study accessible wildlife, craft primitive equipment and establish a camp. Large-animal hunting should require preparation and meaningful progression.

## 1.1.0 — Research-gated hunting foundation

### Hunting permits
Hunting requirements are based on the existing per-player Field Journal NBT:
- Threat 1–4: no special permit.
- Threat 5–6: 200 Hunting XP, 5 species discoveries, 3 track inspections, 3 previous successful hunts, Bone Spear or better in the main hand.
- Threat 7–8: 550 Hunting XP, 10 discoveries, 8 tracks, 6 previous hunts, Reinforced Spear in the main hand.
- Threat 9–10: 1,000 Hunting XP, 15 discoveries, 12 tracks, 10 previous hunts, Reinforced Spear in the main hand.
- If the permit is missing, ordinary attacks on dangerous catalogued species are cancelled. If the creature is actively attacking the player / was last hurt by the player, self-defence attacks still deal reduced damage.
- Config: `huntingProgressionEnabled`, `unpreparedSelfDefenceDamageMultiplier`.

### Weapons, traps and trophies
- Added `reinforced_spear` (Iron-tier sword item) recipe: Bone Spear + iron ingot + leather.
- Added `hunting_snare` block / BlockItem. Primitive one-use snare is consumed when triggered.
- Snare only catches catalogued herbivores with threat <=2 and actual bounding dimensions <=1.25 blocks wide / <=1.55 blocks tall. This prevents large low-threat herbivores and bison being trapped.
- Triggered animal has AI disabled for 120 game ticks (~6 seconds), then is released. It is not automatically killed or harvested.
- Added `hunt_trophy` stack with per-kill NBT fields: species registry ID, species name, threat and hunter.
- Trophy is added to drops only for player kills of catalogued species, and only when dangerous-hunt permits are met.
- Added personal hunting quests at 5 and 12 successful tracked hunts.
- Journal Skills page and Guide explain permit tiers and equipment.

## 1.0.0 — Injuries, treatment and food preservation

- Creature hits can cause bleeding; heavy falls can cause sprains. Injury chances have a cooldown.
- Bandage stops bleeding; Splint treats a sprain.
- Injury state is in player persistent NBT and copied on respawn.
- Raw meat/fish and cooked meats spoil at different rates while in player inventory; spoilage is based on Overworld game time; spoiled food becomes rotten flesh.
- Smoked Meat is preserved and can be crafted from seven raw meat / fish types in smoker or campfire.
- Chests, barrels and dropped items are not tracked by current spoilage system.

## 0.9.0 — Survival needs

- Server-persisted hydration, stamina and body temperature.
- Reusable three-portion Leather Waterskin, client HUD and Survival tab in Field Journal.
- Independent config toggles and tuning multipliers.

## Previous systems preserved

- 0.8.0: grazing pauses, safe-bank water seeking and a per-dimension spatial-search budget.
- 0.7.1: shared server-wide expedition board and offline contributor rewards.
- 0.7.0: herd cohesion and same-species alarm / flee response.
- 0.6.0: J-key Field Journal, curated bestiary, personal quests and action-based progression.
- Earlier ecosystem: regional prehistoric spawns, bison supplements, predator targeting, atmosphere, floods, tracks and sound cues.

## Known limitations / items to test

- Hunting permits only affect the 28 catalogued species; other modded entities are not gated.
- Tier thresholds are a first balance pass. Need test time-to-unlock, including whether Hunting XP is earned at a reasonable pace from small prey.
- Damage gate currently applies to player-caused damage when the hurt source's entity is a ServerPlayer; test melee and ranged weapon behaviour.
- Self-defence check uses the mob's current target / last attacker. Check whether third-party mobs update those fields consistently.
- Trophies are metadata records, not harvest materials. Meat / hide / bone yield quality and butchering are not yet implemented.
- Snares are one-use traps for very small catalogue herbivores; no bait attraction and no trap harvesting yet. Test bounding boxes and collision triggers with actual Prehistoric Fauna entity sizes.
- Trap temporarily calls `setNoAi(true)`; ensure it releases correctly after six seconds and when chunk unloads / reloads.
- Creative tab entry and block / item model need visual in-game testing.
- CI compilation does not replace dedicated-server and multiplayer testing.

## Next stage recommendation: 1.2.x

1. Add a field butchering interaction / knife with species-based yields (meat, hide, bones) and quality influenced by weapon / method.
2. Let camp storage slow or pause food spoilage; track item age in chests / barrels safely.
3. Add water purification.
4. Add trophy records / wall display.
5. Improve traps with scent bait but bound search cost and never force-load chunks.

## Per-stage workflow

1. Fetch latest branch and PR HEAD before edits.
2. Do not modify `main` or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and version.
6. Update this HANDOFF.md with current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.


## Verified 1.1.0 build record

- Final source / resource commit: `278bf067ec68ede95d86509666b8765b52f7a20c`.
- Push CI run: [50632583021](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50632583021) — SUCCESS.
- Pull-request CI run: [50632587455](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50632587455) — SUCCESS.
- Push artifact ID: `17368886225`.
- Extracted JAR: `prehistoric_survival-1.1.0.jar`, 206,787 bytes.
- JAR SHA-256: `48d3ceb6a88a4a58d66bb61c243ed735757e23e8d66d368c8951368aab2828ec`.
- ZIP and JAR integrity checks passed; `META-INF/mods.toml` reports mod version `1.1.0`.
- Verified compiled classes: `HuntingProgression`, `HuntingSnareBlock`, `HuntTrophyItem`.
- Verified packed resources: hunting snare blockstate/model/item model, reinforced spear and snare recipes, snare block loot table, RU/EN translations.
- All 10 new 1.1 JSON resources parse successfully.
- CI confirms compilation and packaging. It does NOT certify in-game hunt balance, trap collision/size filtering, trophy drop behavior or dedicated-server gameplay.




## 1.7.0 — Population director and Allosaurus field behaviour (current development snapshot)

Target remains Minecraft 1.20.1 / Forge 47.2.0 / Java 17. Development remains on `feature/ecosystem-foundation`; do not modify `main` or merge PR #1 without explicit user approval.

### Implemented in source for this snapshot
- Three common-config natural population profiles: `balanced`, `abundant` (default) and `very_abundant`. A Forge `LevelEvent.PotentialSpawns` listener adds unique weighted entries to the existing Prehistoric Fauna CREATURE list. It does not call entity constructors, force-spawn mobs, bypass spawn placement, ignore biome lists or override the natural mob cap. Tyrannosaurus and Yutyrannus are excluded from the density multiplier.
- Read-only `/prehistoric diagnose`: current biome ID, nearby loaded Prehistoric Fauna count, predator count, species breakdown, and current biome's base creature spawn weights / pack sizes. The local 64-block snapshot is not the global mob cap.
- Modestly raised selected pack / small predator weights in forest, jungle, plains, desert, savanna and badlands spawn modifiers. Apex weights remain unchanged.
- Allosaurus receives configurable target range (default 72), night range multiplier (1.38) and attack-damage multiplier (1.15). Its native Prehistoric Fauna goals are not replaced.
- While targeting a player within 24 blocks, Allosaurus can clear foliage / small plant obstruction on the eye-to-player ray. It requires `mobGriefing`, removes no logs / trunks / doors / fences / solid blocks, and creates no drops.
- Supplied user artwork is converted into Minecraft-ready 16×16 RGBA PNGs: Bandage and Leather Waterskin. Splint uses a new original matching pixel icon rather than copying another mod's art.

### Must validate before calling this release-tested
- CI compilation and artifact packaging.
- Fresh-world natural spawn tests with all modpack dependencies and density profiles.
- Verify Allosaurus does not destroy modded decorative foliage unexpectedly, and that line-of-sight / navigation remain sensible.
- Check 16×16 item icons in inventory, hotbar, JEI and creative tab.
- Dedicated-server and multiplayer checks; no full gameplay test has been performed by the coding environment.

### Next work
1. Inspect CI result and fix compile issues before preparing a JAR.
2. In-game compare Balanced / Abundant / Very Abundant in several biome families using `/prehistoric diagnose`.
3. Continue 1.8.0 predator ecology: pack coordination, ambush spacing, prey selection, retreat, and species-specific tuning.
4. Only then add deeper prey / herd behaviours and refine biome-by-biome species distribution from the user's observations.


## 1.7.0 build verification record

- Source commit: `7e95be2205e37ae95e9be63fe351450b383115b9`.
- Push CI run: [50649871178](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50649871178) — SUCCESS.
- Pull-request CI run: [50649875553](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50649875553) — SUCCESS.
- Push artifact ID: `17374944869` (ZIP digest `sha256:264a0379e9c600304c87527e8eabbd554f1aa6e8c359bd3ceb97215e9c294e63`, 254,015 bytes).
- Extracted JAR: `prehistoric_survival-1.7.0.jar`, 286,320 bytes.
- JAR SHA-256: `d91a6cafff3bfb9373eb0c22497c95a0dd2f765742bfdb76f6298571279513d1`.
- Verified `META-INF/mods.toml` reports mod version `1.7.0`.
- Verified compiled classes include `PopulationDirector` and `PrehistoricSurvival`.
- Verified all three item textures are 16×16 RGBA PNGs and all 17 biome modifier JSON resources parse successfully.
- Build and packaging are verified by both CI runs. No live Minecraft runtime / multiplayer gameplay test was performed.
- PR #1 remains open and Draft, targeting `main`. `main` was not modified.

### Immediate next step
Test the JAR in the full 1.20.1 / Forge 47.2.0 modpack, run `/prehistoric diagnose` in representative biomes, compare the three density profiles and confirm Allosaurus foliage clearing does not affect decorative modded plants unexpectedly.



## 1.8.0 — Journal, hunting skills, water items and river life (development snapshot)

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17. Continue development on `feature/ecosystem-foundation`; do not modify `main` or merge PR #1 without explicit user approval.

### Changes in source
- Journal clone handler copies the `prehistoric_survival_field_journal` compound to the replacement ServerPlayer on respawn. This covers discoveries, skill experience, completed quests, hunt counters and personal journal stats.
- New protocol 3 discovery-toast packet. On first discovery, client receives species name / group / habitat and renders a slide-in, timed notification.
- Bestiary pagination arrows hide outside the Bestiary tab. Skills tab now shows progress toward the next level and documents the actual effects.
- Skill effects: Research extends automatic observation radius by 1 block per two levels (up to +8); Tracking extends footprint inspection radius (up to +3 blocks); Hunting grants +1 meat / fish per three skill levels (capped at +3); Survival reduces hydration and sprint-stamina costs by 2% per level after level 1 (capped at 18%).
- Added `alexsmobs:caiman` and `alexsmobs:catfish` to the personal catalogue. Catfish is treated as fish for field-harvest drops; it does not receive land-animal leather / bone drops.
- Swamp and river biome modifiers now add more Alex's Mobs Caiman and Catfish entries. This only supplements natural spawn tables; it does not force mobs or bypass natural spawn caps.
- Water Filter, Waterskin, Bandage, Splint and Smoked Meat now explain their exact usage in tooltips. Filter durability is spent only on a contaminated refill; dirty water can also be boiled at a lit campfire.
- Added dedicated `SmokedMeatItem` class; it preserves existing 6 nutrition / 0.65 saturation and remains excluded from the spoilage lifetime list, so it is shelf-stable. New 16×16 smoked-meat texture is an original pixel sprite.

### External mod research
- Basic Spinosaurus has a Forge 1.20.1 file named `spinoremodel.jar` (CurseForge page lists Mar 13, 2026); the author describes a rare, neutral, semi-aquatic river-spawning Spinosaurus. It requires GeckoLib. Registry ID and in-pack AI still need confirmation before adding it to our journal or hunt gates.
- Exline's Fishing lists 1.20.1 and Forge support and adds numerous fish including river fish and Giant Catfish. Optional only.
- Existing Alex's Mobs 1.22.9 contains Caiman and Catfish, so no additional crocodile mod is required for the first water-ecology pass.

### Must verify before calling gameplay-tested
- CI compilation and packaged JAR.
- Die / respawn and verify all catalogue, quest, XP and skill values remain.
- First discovery slide appears once; reconnect and multiplayer checks.
- Track inspection range and observation range at several skill levels.
- Hunt yield bonus and Catfish fish-only harvest.
- Caiman and Catfish natural populations in rivers, vanilla swamps and mangrove swamps.
- Filter offhand use, durability, boiling at a lit campfire, dirty-water effects and clean-water refill.
- Item icons / tooltips in inventory, hotbar, JEI and creative tabs.
- No live Minecraft gameplay test has been performed by the coding environment.

### Next milestone
1.9.0 Predator ecology: pack coordination, ambush approach, prey-size selection, broken pursuit / retreat behaviour, risk communication through sounds and fresh tracks. Preserve source-mod native attack goals unless a specific replacement is proven better.


## Verified 1.8.0 build record

- Final source commit: `bd4731fe34ee695c63070e205cc31436496eccfd`.
- Push CI run: [50652512127](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50652512127) — SUCCESS after correcting the Snapshot packet decoder argument count.
- Extracted JAR: `prehistoric_survival-1.8.0.jar`, 294,806 bytes.
- JAR SHA-256: `2916358ba7bf275ee29d961dca2804525f13f99b697713140efc44cd7b46b41b`.
- Push artifact ID: `17376469121`; ZIP size 262,317 bytes; digest `sha256:b779e3b5fe946bbae1e5d1a749fb07e4717c25f532d3bbb587a56b6b17d2a706`.
- JAR integrity test passed. `META-INF/mods.toml` reports `1.8.0`.
- Verified compiled classes include `PopulationDirector`, `SmokedMeatItem`, `JournalData`, `JournalNetwork$DiscoveryToast` and `HuntingProgression`.
- Verified 17 biome modifier JSON resources parse successfully.
- Verified dried meat, bandage, splint and waterskin icons are all RGBA 16×16 PNGs.
- No live Minecraft runtime / dedicated-server / multiplayer gameplay test was performed.
- PR #1 remains open and Draft, targeting `main`. Main branch head remains `b56849f68ea64397277554369b0250fb48dcedc0` and was not modified.

### Immediate playtest checklist
1. Observe a new species, close / reopen the journal, die and respawn; the discovery and skill XP should remain.
2. Watch for the slide-in "НОВАЯ ЗАПИСЬ" panel on the first observation only.
3. Test J journal tabs and Bestiary page arrows.
4. Inspect tracks at Tracking levels 1, 4 and 7; compare observation distance at Research levels 1 and 5.
5. Hunt with a bow / TACZ projectile, verify the shooter receives XP and a trophy, and confirm permit gating still applies.
6. Kill Catfish and verify fish drops; test Caiman / Catfish populations in rivers, swamp and mangrove biomes.
7. Test a contaminated waterskin refill with the filter in offhand, clean-water refill without filter, and boiling dirty water at a lit campfire.


## 1.9.0 — Expanded ecosystems and gaze study (development snapshot)

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17. Branch remains feature/ecosystem-foundation. Never alter main or merge PR #1 without explicit user approval.

### Runtime integration
- Optional mod IDs: unusualprehistory (selected Forge 1.20.1 release 1.5.0.3) and shineals_prehistoric_expansion (selected Forge 1.20.1 release 1.5.2). They are optional dependencies in mods.toml, loaded after the addon where present. GeckoLib is required by the creature packs.
- JournalData.species() creates a lazy, cached catalogue from all live non-MISC entity types in both namespaces, with curated names / habitats / threat ratings for known species and safe generic fallback for new registered mobs. The two U.P. iceberg display entities are deliberately excluded.
- PopulationDirector applies a population profile to existing PF / U.P. / ShineaL entries and adds each missing optional creature to its matching category in the current biome. Land and aquatic categories stay separate. Profile defaults to very_abundant 2.4×, with abundant 1.8× and balanced 1×.
- Biome matching uses path checks plus confirmed 1.20.1 tags: forests, jungles, savannas, mountains / hills, taiga, beaches, rivers, oceans / deep oceans and named swamp / mangrove / desert / plains paths.
- Special habitats: ShineaL Spinosaurus — wetlands / mangroves; Utahraptor and Phorusrhacidae — packs on open country; Ammit / Serpopard — desert; Harpy — mountain; Mammoth — cold regions; Dunkleosteus — cold / deep ocean; U.P. Barinasuchus / Kaprosuchus / Beelzebufo — swamp / river; U.P. Mammoth / Smilodon — cold; U.P. aquatic line — water. Apex remains rare.
- U.P. own natural-spawn datapack is OFF by default upstream; the addon supplies its own U.P. entries. Recommend leaving that U.P. built-in pack disabled to avoid duplicate / out-of-habitat weights.
- Unearthed Journey adds selected U.J. species into this population director: Megalodon / Livyatan are biased to deep ocean; Purussaurus / Alligator to river / wetland.
- OptionalPrehistoricSpawnCompatibility listens to Forge SpawnPlacementRegisterEvent at LOWEST priority and replaces placement for optional living mob types only. Land requires loaded chunks, safe clear feet/head, natural solid ground, no fluid and brightness >7. Aquatic requires water at current and lower block. Only NATURAL / CHUNK_GENERATION reasons are allowed. Vanilla natural attempts, biome tables and mob caps remain in force.
- WildlifeTracking records spoor for all integrated optional land mobs. Only catalogue threats rated 5+ receive player-target / territory logic; pack species add nearby allies. Aquatic mobs do not leave ground footprints.
- Gaze study: server tick chooses the best undiscovered visible Mob within Research range when the player's look vector is within ~10 degrees of its center. Sixty ticks (about three seconds) unlock a species. Looking away, losing line of sight, changing target or leaving range resets progress. JournalNetwork protocol is 4; packet ID 4 syncs study progress. Client HUD displays a centered meter.
- Existing hunt progression / trophy code now receives these entities through dynamic JournalData.species(id). FieldHarvesting gets fish-specific handling when the catalogue group contains fish; water-ambient creatures are classified as fish. Threat permits still apply to danger ratings above 4.

### Compatibility / balance boundaries
- Do not install Basic Spinosaurus for this design: ShineaL's Prehistoric Expansion supplies the wanted swamp / mangrove Spinosaurus.
- ShineaL / U.P. are optional in the addon code but must be installed on both client and server for their mobs to exist.
- Very abundant alters natural weights only. It cannot exceed category mob caps, create creatures in unsuitable category / fluids, or guarantee a particular animal in every tiny stream.
- No live Minecraft runtime / dedicated-server / multiplayer test has been performed by the coding environment.

### Required validation
1. CI compile and package the JAR.
2. Launch with only core mods, then with ShineaL, then with U.P., then with both.
3. Check no missing-class errors when either optional mod is absent.
4. Verify at least one species from every category is naturally attempted in intended biomes: land CREATURE, MONSTER, WATER_CREATURE and WATER_AMBIENT.
5. Observe the study bar, move / turn / hide behind a block and confirm progress resets; complete a discovery and confirm it persists after death.
6. Hunt optional predators with normal weapons / TACZ projectiles; confirm shooter, permits, drops and trophy metadata.
7. Verify passive species do not attack the player; verify Utahraptor / ShineaL pack members coordinate and croc / Spinosaurus shoreline behaviour stays stable.
8. Test mob caps and server performance in dense Tectonic / Terralith regions using /prehistoric diagnose.

### Next step
1.10.0 should be a focused balance / bug-fix pass based on actual biome observations, followed by predator pack behaviour, prey-size selection and an illustrated expedition notebook redesign.


## Verified Prehistoric Survival 1.9.0 build record

- Source commit: `ce68ada301e94d55389f725ab52f106116855a53`.
- Push CI run: [50660732702](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50660732702) — SUCCESS.
- Pull-request CI run: [50660738444](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50660738444) — SUCCESS.
- Artifact ID: `17380655625`; ZIP size 282,382 bytes; digest `sha256:9cdf0094f3b7c6c18033bb16a336b8d6c5c781538b1dc357cde8e53d03b717ad`.
- Extracted JAR: `prehistoric_survival-1.9.0.jar`, 315,141 bytes.
- JAR SHA-256: `c43360f9b731a5289903057d954b65ced53b2a83d89aa98afd186015221df56f`.
- JAR integrity test passed. `META-INF/mods.toml` reports mod version `1.9.0`.
- Verified optional dependencies `unusualprehistory` and `shineals_prehistoric_expansion` are optional; UJ / ShineaL are not required to launch the addon.
- Verified compiled classes include `PopulationDirector`, `OptionalPrehistoricSpawnCompatibility`, `JournalData`, `JournalNetwork$StudyProgress`, `FieldJournalScreen` and `SmokedMeatItem`.
- All 17 addon biome-modifier JSON resources parse successfully.
- Both push and PR workflows built and uploaded the JAR. No live Minecraft runtime / dedicated-server / multiplayer gameplay test was performed.
- PR #1 remains open and Draft, targeting `main`. Main was not modified.

### Immediate playtest checklist
1. Test the addon with only core dependencies, then ShineaL, then Unusual Prehistory, then both. Confirm no class-loading failure if either optional expansion is absent.
2. Keep Unusual Prehistory's bundled `natural_prehistoric_mob_spawns` data pack disabled on first test so the addon's biome distribution is not doubled.
3. In a new world, sample forests, jungle, savanna, plains, deserts, cold regions, mountains, rivers, mangroves, swamps and deep oceans. Use `/prehistoric diagnose` to check loaded populations and current spawn tables.
4. Aim at an undiscovered animal for about three seconds. Confirm the progress bar fills, and resets after looking away, losing line of sight or moving outside Research range.
5. Confirm discoveries and XP persist after death / reconnect.
6. Hunt optional predators with normal weapons and TACZ projectiles; confirm shooter attribution, permits, trophy metadata and species-specific harvests.
7. Confirm passive species do not acquire player-target AI, dangerous species track the player, and pack species call nearby members.
8. Check deep-ocean Megalodon / Livyatan, river / swamp Purussaurus / Alligator and swamp / mangrove ShineaL Spinosaurus.
9. Test the parchment notebook layout at common GUI scales and screen resolutions.


## Prehistoric Survival 1.9.1 — full roster / dynamic threat development snapshot

- Expanded PopulationDirector's registry sweep to include every registered living `prehistoricfauna` entity in addition to ShineaL's and Unusual Prehistory's optional species. Missing entities are added only to matching mob categories and biome families; existing entries are not duplicated.
- Extended JournalData's dynamic catalogue to the complete Prehistoric Fauna living roster. Previously undiscovered species can be studied with the existing three-second crosshair observation bar.
- Broadened fallback threat recognition for common carnivore families so new registered dinosaurs do not remain classified as harmless merely because they were absent from the curated species table.
- Added threat-based predator profiles for catalogue species: higher detection range and night pressure for apex / pack / aquatic threats, plus automatic target acquisition, territories, pack alerts and shoreline targeting where the catalogue supports it.
- Herd escape logic now recognises catalogue-rated predators from optional expansions and the newly indexed Prehistoric Fauna species.
- DinosaurSpawnCompatibility now handles all Prehistoric Fauna land CREATURE / MONSTER entities when their original NATURAL placement check fails. The override still requires the Overworld, loaded chunks, safe clear space, natural solid ground, no fluid and sufficient light. It does not force-spawn entities.
- Fixed stale gaze-study HUD state by clearing active observation when a server player dies or enters spectator mode.
- Build validation: see the 1.9.1 GitHub Actions run linked from the current branch head. The successful run compiles and packages the mod JAR.
- Not yet verified in a live Minecraft world or dedicated multiplayer server. Specifically test new-world spawn variety across forest, jungle, savanna, plains, desert, cold regions, mountains, wetlands, rivers and deep oceans; study progress; pack pursuit; passive-herd reactions; and performance under full mob caps.
- Population remains subject to Minecraft's natural mob caps. Very Abundant increases spawn weights and species group sizes; it does not guarantee a larger total global mob count when the creature cap is already full.

## Verified Prehistoric Survival 1.9.1 build record

- Source commit: `6df0e7ba33e059f2ac8bae700b0ec660d7f97a5e`.
- Successful GitHub Actions run: [50662386874](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50662386874).
- Artifact ID: `17380508714`; ZIP size 283,492 bytes; digest `sha256:83ce5b85837827e6df26a28774a55d1bb83a016803a35bd55b2fdb64c8a1c147`.
- Extracted JAR: `prehistoric_survival-1.9.1.jar`, 316,339 bytes.
- JAR SHA-256: `7f992a11b548184595bee2b86eaedd018803e9ea491c5a9139dc59d4ee770a1d`.
- ZIP integrity check passed. `META-INF/mods.toml` reports mod version `1.9.1`.
- Checked compiled classes: PopulationDirector, DinosaurSpawnCompatibility, JournalData, WildlifeTracking, HerdEcology, FieldJournalClient and JournalNetwork study-progress packet.
- CI compiled and uploaded the JAR. No live Minecraft runtime, dedicated-server or multiplayer playtest was performed.


# Prehistoric Survival 1.9.2 — stability hotfix

## 1.9.2 — Stability hotfix after 1.9.1 world-entry crash

- Restored the 1.9.0 curated allow-list for Prehistoric Fauna spawn-placement compatibility. The bridge no longer overrides failed placement checks for every registered PF land mob.
- Restored the 1.9.0 population director's separation between the original Prehistoric Fauna biome spawn tables and optional expansion creatures. PF creatures keep their existing natural entries and density multiplier; U.P. / ShineaL / selected Unearthed Journey additions keep the controlled habitat injection.
- Restored the 1.9.0 predator profile, herd-danger and wildlife-tracking handlers while isolating the new dynamic threat expansion from world-entry entity hooks.
- Kept the expanded Prehistoric Fauna bestiary, dynamic species records and three-second gaze research from 1.9.1.
- Kept server-authoritative research progress and the fix that clears the study HUD on death / spectator mode.

**Reason:** 1.9.1 crashed while entering a world in the user's test. The crash report was not attached, so the exact exception is not confirmed. These changes roll back the broadest untested spawn and entity-join hooks while retaining the journal feature.

**Validation boundary:** CI build success only confirms compilation and packaging. A real world-entry test is still required before calling this hotfix confirmed.

- Source code rollback commits: `704de7f`, `c7c3585`, `8691592`, `a1c8844`, `9d14a70`.
- Restored the spawn placement, population injection, entity-join predator profile, herd predator matching and wildlife tracking behaviour from the verified 1.9.0 source baseline (`ce68ada301e94d55389f725ab52f106116855a53`).
- Retained 1.9.1 `JournalData` with the full PF species catalogue, improved dynamic threat names, three-second study progress and study HUD reset on death/spectator.
- CI run and artifact checksum will be appended after successful build and artifact verification.
- The user should test world entry before continuing with additional population changes. If this version still crashes, request `crash-reports/<latest>.txt` or `logs/latest.log` from the exact failed launch.


## Verified Prehistoric Survival 1.9.2 stability hotfix build

- Source commit: `4d59b33a24216560453782395a5332d429a25da0`.
- GitHub Actions push run: [50663095667](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50663095667) — SUCCESS; Java 17 setup, Gradle setup, build and artifact upload all completed.
- Artifact ID: `17380309563`; ZIP size 282,965 bytes; digest `sha256:bdb28b91a2cf077a4dbac3eabdab54a63b1cb0570031ccc68bf198a69bdb2be4`.
- Extracted JAR: `prehistoric_survival-1.9.2.jar`, 315,760 bytes.
- JAR SHA-256: `a8b9c2aac6d094a714f2a803bc1253461c694429fb97e6f687a0b0402cf53bf3`.
- ZIP integrity and JAR integrity checks passed. `META-INF/mods.toml` reports mod ID `prehistoric_survival`, version `1.9.2`, Minecraft 1.20.1 / Forge 47.
- Verified packaged classes: DinosaurSpawnCompatibility, PopulationDirector, JournalData, JournalNetwork$StudyProgress, FieldJournalClient, HerdEcology and WildlifeTracking.
- This build has not yet been tested by the user in a live world. Since the prior report did not include a crash report, the 1.9.2 changes are a conservative regression isolation / hotfix, not a confirmed root-cause diagnosis.
- If the user still crashes on world entry, collect the newest `crash-reports/*.txt` plus `logs/latest.log` from the exact failed launch before further changes.


# Prehistoric Survival 1.9.3 — Duplicate placement crash hotfix

## Crash diagnosis from the user's latest log

- Latest report timestamp: 2026-12-20 23:41:19.
- This is an **initial client resource-reload crash**, before world entry (the report says reload reason `initial`, `Finished: No`, and the overlay is `ForgeLoadingOverlay`).
- Root exceptions in the Forge deferred work queue:
  - `IllegalStateException: Duplicate registration for type unusualprehistory:stethacanthus`.
  - Stack: `SpawnPlacements.register` → `com.peeko32213.unusualprehistory.core.registry.UPEntityPlacement.entityPlacement` → `UnusualPrehistory.commonSetup`.
  - `IllegalStateException: Duplicate registration for type shineals_prehistoric_expansion:mammoth`.
  - Stack: `SpawnPlacements.register` → `net.mcreator.shinealsprehistoricexpansion.entity.MammothEntity.init` → `ShinealsPrehistoricExpansionModEntities`.
- These are the fatal exceptions. Other log noise includes invalid resource-pack metadata and GeckoLib/Molang animation parse warnings; those are not the fatal stack shown by this crash report.
- Source scan of this addon found no calls to `SpawnPlacements.register`; its compatibility hook uses `MobSpawnEvent.SpawnPlacementCheck`, which is a separate runtime event.

## 1.9.3 code change

- Added Mixin config `prehistoric_survival.mixins.json` and build-time Mixin reference-map processing.
- Added `SpawnPlacementsMixin`: for exactly `unusualprehistory:stethacanthus` and `shineals_prehistoric_expansion:mammoth`, if an earlier placement is already present, cancel only the repeat registration.
- The first registered spawn-placement rule remains active. All other entity IDs pass through to vanilla unchanged.
- No mobs, species, catalogue records, natural spawn entries, flood systems, climate systems, or survival features were removed.
- This is a compatibility workaround, not a patch to either third-party jar.

## Required verification

- CI must compile and package version 1.9.3 with the Mixin config/refmap present.
- User must test startup with the same mod list. Confirm the title screen appears, then create/open a test world.
- If the exact two duplicate errors disappear but another crash appears, inspect the new report instead of assuming it is the same failure.
- Achievements and wider new ecosystem features remain next in the roadmap after startup stability is verified.



## Verified Prehistoric Survival 1.9.3 — duplicate placement hotfix build

- Source / documentation branch head: `aee2af3d02dd108e267e6b1c49e93b07f7ea9e55`.
- GitHub Actions run [50665083441](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50665083441) — **SUCCESS**.
- Artifact ID: `17381508213`; artifact ZIP size `284,886` bytes; ZIP SHA-256 `499b57e581f31266514b575e3b3e5a744ac77a096450308672698ed61296131f`.
- Extracted JAR: `prehistoric_survival-1.9.3.jar`, `318,441` bytes.
- JAR SHA-256: `0e519950cc3cc464e2d9225636e2f372548d5c58ac16b32ab432c02c9560e4fa`.
- ZIP and JAR integrity checks passed.
- Inspected packaged `META-INF/mods.toml`: mod ID `prehistoric_survival`, version `1.9.3`, Minecraft 1.20.1 / Forge 47.
- Inspected packaged Mixin integration: `MixinConfigs: prehistoric_survival.mixins.json` in manifest; mixin config and `prehistoric_survival.refmap.json` present; the refmap remaps `SpawnPlacements.register` to `m_21754_`; `SpawnPlacementsMixin.class` present.
- CI verifies compile/package only. Exact startup and world-entry behaviour remains to be verified on the user's full modpack.

# Prehistoric Survival 1.9.4 — startup regression, waterskin and night ecology

## Crash diagnosis and correction

- User's 2026-12-20 23:48:22 crash report shows a NullPointerException inside SpawnPlacementsMixin.prehistoricSurvival$skipKnownDuplicate while SpawnPlacements.<clinit> was running.
- The null value was the mixin-added static DUPLICATE_REGISTRATION_IDS field. A static field declared in a mixin targeting a class with an active static initializer is not safe to read at that point.
- Reworked the mixin to declare no fields. It compares namespace and path inline, and only checks the already-initialized placement map for the two affected IDs. No other registrations are intercepted.
- The new log confirms this failure is caused by Prehistoric Survival 1.9.3's compatibility mixin, not Alex's Mobs. Do not install 1.9.3 again; use 1.9.4 once its CI artifact is available.

## Waterskin interaction correction

- Kept the server-authoritative PlayerInteractEvent.RightClickBlock path.
- Changed the waterskin refill handler to EventPriority.LOWEST with receiveCanceled = true. This lets it see the click even when another mod has already cancelled normal block interaction.
- Shift + right-click a source water block fills all three portions. Ordinary right-click in the air with a filled waterskin starts the drinking animation and consumes one portion.
- A water filter in the hand opposite the waterskin consumes durability when it cleans contaminated wetland water. Lit campfires still purify dirty water when crouching.
- The interaction only fills from source water, not flowing water.

## Sound attraction and population pacing

- Sprinting while not crouching creates periodic noise points. Night sprinting uses a larger radius, longer lifetime and allows more predators to investigate.
- Breaking and placing blocks create action noise; player-caused combat damage creates a stronger sound point.
- Predators with the existing NoiseDiversionGoal investigate these sound points if they do not already have a target. Their normal attack AI, target rules and pathfinding remain in control after they find a target.
- Investigating predators move faster at night. Crouching suppresses movement noise only. Mining and fighting remain loud.
- Changed very_abundant density multiplier from 2.4× to 3.0×. Optional pack-predator groups now use 3–5; selected medium carnivores 1–3; optional non-apex land groups 3–6; rare apex species remain solitary.
- The system does not bypass natural mob caps, force-spawn mobs or load chunks.

## Research controls

- No G key exists or is required for study. Aim the crosshair at an undiscovered catalogued animal and keep it in direct sight for about three seconds.
- J remains the Field Journal key.

## Changed source files

- SpawnPlacementsMixin.java
- WaterskinItem.java
- SurvivalNeeds.java
- PrehistoricSurvival.java
- PopulationDirector.java
- FieldJournalScreen.java
- gradle.properties

## Validation boundary

- CI verifies compilation and JAR packaging, not runtime behaviour in the user's exact mod list.
- Required runtime checks: title screen; load an existing test world; Shift + right-click source river / clean water; Shift + right-click swamp water with and without the filter in the opposite hand; drink from the waterskin; boil dirty water at a lit campfire; sprint at night / crouch / mine / fight and watch whether nearby predators investigate.

# Prehistoric Survival 1.9.5 — general spawn-placement duplicate protection

## Crash report diagnosis

- Latest user log: 2026-12-20 23:59:07, Forge 47.4.23, Minecraft 1.20.1, Java 17, mod prehistoric_survival 1.9.4.
- Fatal deferred-work exceptions are `Duplicate registration for type unusualprehistory:majunga` and `Duplicate registration for type shineals_prehistoric_expansion:dunkleosteus`.
- The stack traces point to `UPEntityPlacement.entityPlacement` in Unusual Prehistory and `DunkleosteusEntity.init` / expansion entity initialization in ShineaL. Both are calls to vanilla `SpawnPlacements.register` after a placement already exists.
- The 1.9.4 Mixin was too narrowly limited to the previous Stethacanthus and Mammoth IDs, so it did not catch these additional entity types.
- A separate Citadel `WebHelper` ClassLoader NPE occurs during its contributor/perks web task, followed by a warning that contributor perks failed to load; it is not the synchronous fatal cause shown in the crash report.
- GeckoLib / MoLang malformed-curve warnings, missing third-party models, and invalid resource-pack metadata appear earlier; they are not the fatal stack causing this crash.

## 1.9.5 change

- `SpawnPlacementsMixin` now checks every entity type. If `SpawnPlacements.getPlacementType(entityType)` is already non-null, it logs the entity registry ID and cancels that repeat registration.
- The first placement rule is preserved for each entity. No entity is removed from the registry, journal, biome lists or mob caps.
- The Mixin retains no static fields and only accesses the placement table after resolving the entity registry ID.
- `mod_version` is 1.9.5.

## Known flood / river implementation already present

- Flood events already exist in `FloodEventManager`: sustained rain accumulation, a warning stage, local flood-zone creation near players and water, bounded water rise / spread, a restoration queue, event cooldown, and wildlife attraction / displacement hooks.
- Existing swamp / river biome modifiers include crocodilians and fish such as Alex's Mobs Caiman and Catfish, plus Prehistoric Fauna crocodilians. Flood zones can spawn additional shoreline wildlife and increase predator pressure.
- These features were present before 1.9.5; their frequency, crocodile ambush behaviour and actual visual water-flow quality have not yet been playtested in the user's world.
- The next feature pass should make river crossing dangerous through species-specific ambush / warning behaviour, improve flood-edge predator events and add achievements. Do not mix those gameplay changes into this startup hotfix.

## Validation

- CI build confirms compilation and packaging, not runtime startup with the complete modpack.
- Required test: launch the exact Forge 47.4.23 pack with only one Prehistoric Survival jar (1.9.5), confirm the title screen and a test world. Inspect any new report for another fatal exception before adding further features.


# Prehistoric Survival 1.9.6 — ecosystem and immersion pass

## Changes
- Natural spawn director now filters optional swamp slime anomalies (sludge, encrusted, and slime/sludge-named optional entities) from natural spawn lists. Registry entries remain intact.
- River spawn modifier no longer directly adds Edmontosaurus, Triceratops or Placerias; Spinosaurus is added as a rare semi-aquatic river/swamp presence. Savanna Tyrannosaurus weight increased from 1 to 2. A meadow ecosystem modifier adds herbivore herds and a low-weight Dakotaraptor presence.
- Optional spawn placement skips excluded slime-like anomaly types. Existing land placement checks still reject fluid spawn positions.
- Journal catalogue now includes Alex's Mobs and vanilla non-hostile wildlife while excluding vanilla monsters and swamp slime anomalies.
- Existing eye-contact research is unchanged; the overlay progressively reveals letters as study progress increases.
- Discovered bestiary entries now open a sliding detail page with a live model preview, threat meter, habitat, behaviour and estimated harvest/food information.
- Quest, expedition and survival panels received darker text / contrast tuning; shortened an overflowing expedition instruction.
- Ambient sound logic now recognizes Unusual Prehistory and ShineaL's Prehistoric Expansion; distant creature calls happen more often and prefer registered species sounds, with vanilla fallback sounds only.
- New MegafaunaTrampling event breaks natural foliage while a mob is actively chasing a nearby player; selected megafauna can damage two trunk blocks only when a naturally generated leaf canopy is detected. Requires mobGriefing and checks loaded chunks.

## Verification boundary
- GitHub Actions build checks compile and JAR packaging, not runtime behaviour.
- In-game checks still needed: slime suppression in fresh chunks, actual water/shoreline placement, bestiary model rendering for several entity namespaces, sound volume and cadence, chase foliage/tree damage, FPS and multiplayer behaviour.


# Prehistoric Survival 1.9.7 — night hunting and river danger

## Changes
- Added NightHuntManager: sprinting, mining, building and combat at night accumulate weighted noise events per player. At threshold, the configured chance may bring a two-creature hunting group.
- Early world days select small predators; later days unlock larger pack hunters. Apex species and aquatic species are excluded from this system.
- Hunt groups spawn only in already-loaded chunks on dark, clear natural surfaces, outside the player's forward view and beyond 20 blocks. A configurable per-player cooldown and maximum local predator count prevent endless mob floods.
- Added RiverAmbushManager: when a player is swimming, existing crocodilians / aquatic predators within range create a warning; tracking levels expand warning range. Close aquatic threats can acquire the swimmer if they have no existing target.
- Tracking skill description now explains its early aquatic-threat detection perk.
- Common config options added for night-hunt enablement, noise threshold/window, cooldown, response chance, local cap and group size.

## Verification boundary
- CI compilation and JAR packaging are not proof of in-game balance. Verify in the full Forge 47.4.23 pack: noise accumulation / cooldown, day-based predator selection, no chunk loads, no spawning in view or water, river warning distances, third-party attack AI and multiplayer per-player caps.


# Prehistoric Survival 1.9.8 — night-hunt progression correction

## Changes
- Fixed the day-1–4 hunting pool. The previous code selected threat-2/3 small predators, then rejected every candidate with a hard-coded threat-5 minimum. Early noise responses could therefore never spawn.
- Added explicit stage bands: threat 2–3 before day 5, threat 4–8 from day 5, and threat 5–8 from day 15. Apex and aquatic exclusions remain active.
- Candidate validation now requires a catalogued land-predator profile. Removed several unprofiled IDs from the night-hunt candidates instead of silently relying on registry-only IDs.
- The local hunting cap now counts catalogued land predators beginning at threat 2, preventing small early packs from bypassing the cap.
- Version bumped to 1.9.8.

## Validation boundary
- CI compilation / packaging confirms source compatibility and JAR creation, not in-game mob registry availability or third-party combat AI.
- Test nights 1–4, 5–14 and 15+ in the full Forge 47.4.23 modpack; confirm a response can appear, the local cap is respected and apex / aquatic predators are not pulled into the land-hunt system.


# Prehistoric Survival 1.9.9 — Field Journal interface overhaul

## Changes
- Increased the journal's maximum layout from 560×270 to 640×300 with adaptive sizing against the current GUI dimensions.
- Reworked the tab strip and added a distinct active-tab highlight.
- Added a level / XP / discovery header and an XP progress strip.
- Added a client-side live search across species name, group, habitat, behaviour and registry ID.
- Rebuilt bestiary cards with wider hit areas, hover feedback, and threat-colored accents / threat labels.
- Search results drive pagination and display an explicit empty state.
- Quest and skill progress bars scale to the available panel width.
- Bumped the development snapshot to 1.9.9.

## Verification boundary
- CI compilation and JAR packaging do not verify GUI rendering, keyboard focus, resolution scaling, language layout or third-party entity previews.
- Test the journal with default and changed GUI scales, short and wide resolutions, mouse / keyboard navigation, empty and multi-page searches, and a range of researched entity models.


## 1.9.9 responsive interface follow-up
- Shortened tab labels at narrow GUI widths, clipped the player summary to the actual panel width, compacted the threat badge on narrow bestiary cards and made survival bars use the remaining panel width.
- Shifted bestiary cards down slightly to leave a clean gap after the search helper text.
- The next ten milestone sequence is recorded in ROADMAP.md, ending with 2.0.0.


# Prehistoric Survival 1.10.0 — Bestiary 2.0 and reliable field tracking

## Changes
- Track eligibility now includes every live entity whose registry ID has a Field Journal species entry, including the core herbivore catalogue. Previous tracking covered selected predator IDs and optional expansion species only.
- Lowered the required movement distance for a spoor record to 1.5 blocks and added a per-mob 80-tick minimum interval.
- Replaced the old same-owner duplicate rule (30 seconds / 3 blocks) with a 5-second same-block duplicate guard. This was suppressing ordinary short trails.
- Increased local particle visibility from 10 to 18 marks per player, widened the display radius from 40 to 52 blocks, added vertical bounds and rendered four brighter marks per footprint.
- Inspected spoor now records a unique species ID under the player's persistent `TrackEvidence` list. The Bestiary shows whether that species has inspected spoor.
- Territory entry no longer prints the exact predator name or plays a generic bass note. Only 24% of territory entries show a vague environmental clue; players should identify the animal through positional calls / footsteps / foliage sound and spoor.
- Improved the nearby predator sound envelope: distant calls can be heard from closer unseen hunters; close footsteps and breathing are more perceptible without exposing a name.
- Bestiary dossiers now derive diet group, broad size class, hunting style, threat and research state from existing catalogue information. Unknown details remain explicitly unknown; estimated harvest remains labelled as approximate.
- Version bumped to 1.10.0.

## Validation boundary
- CI compilation / packaging does not certify third-party movement patterns or the audible / visual result.
- Test ordinary herd animals and predators walking on grass, sand, dirt and forest floor; confirm particles appear within 52 blocks, Shift + right-click on the ground near a mark inspects it, unique species evidence persists after relog, and sound cues are directional but not excessively loud.
- Check dossier layout at default and narrow GUI scales.


# Prehistoric Survival 1.10.1 — Advanced spoor evidence

## Changes
- Track records now save entity bounding width, a four-way substrate classification and a blood marker.
- Particle scale and footprint spacing are derived from the recorded body width (bounded to safe values); small and large animals no longer leave identical-looking marks.
- Substrate classes: soft soil / sand / gravel / mud / clay; ordinary ground; hard stone; snow. Rock produces only occasional scuffs (less often for small animals). Different substrates use different dust colours and sizes.
- Track lifetimes differ by substrate. Rain halves soft / ordinary ground spoor lifetime; stone marks are shorter-lived and not rain-washed.
- Added a server-side LivingHurtEvent hook: catalogued wildlife damaged by an entity / projectile for at least 1.5 health leaves blood-marked tracks for 600 game ticks (30 seconds). Environmental damage without an attacker does not produce blood spoor.
- Shift + right-click now displays approximate size class, substrate, evidence quality, nearby same-animal trail count (within 28 blocks / 5 minutes) and a blood clue if present.
- Existing 1.10.0 SavedData entries load with defaults for missing BodyWidth, Surface and Blood tags.
- Version bumped to 1.10.1. No entity models or block placements were introduced.

## Validation boundary
- CI compilation / packaging certifies source compatibility and JAR creation, not the in-game visual quality or pacing.
- Test grass / dirt, sand / gravel, snow, stone, rain, a small animal, a giant animal and a damaged animal. Check that blood fades after 30 seconds, rock has fewer readable marks and older 1.10.0 track saves load normally.


# Prehistoric Survival 1.10.2 — Predator hunting AI

## Changes
- Added new server-side class PredatorHuntingAI. It installs a target goal on catalogued species whose Bestiary group marks them as predators.
- Native creature attack / navigation goals are not replaced. The new goal only chooses a suitable target, leaving movement, attack timing, animation and damage to the source mob / mod.
- Prey searches are local and loaded-only. Each predator scans at staggered intervals (35–59 ticks); the search is capped to 46 blocks and a limited vertical area.
- Candidate filtering excludes predators, monsters, dangerous catalogue groups, oversized prey and unsuitable aquatic targets. Vanilla prey is a curated whitelist of common passive animals and fish.
- Threat and entity width limit prey selection. Solitary hunters choose safer / smaller targets; nearby pack support expands the allowed threat / size envelope. Apex predators may select a wider prey range, but avoid the very largest / highest-threat candidates.
- Score prefers nearer prey, weaker / wounded targets, juveniles and animals that have not noticed the hunter.
- Pursuit memory is retained for up to 100 unseen ticks and a maximum range of 68 blocks; escaped targets are dropped.
- Pack hunters can alert up to two nearby same-species members to the same prey. A recursion marker prevents chain-alert loops.
- Existing player-targeting logic remains higher priority; marine hunters are restricted to aquatic prey and land predators do not acquire underwater prey.
- Version bumped to 1.10.2. No new entities, attributes, structures or block placements were introduced.

## Validation boundary
- Both CI workflows must complete. CI only verifies compilation / packaging.
- In-game testing is needed for each predator family, animals with non-standard target selectors, pathfinding through foliage / water, pack coordination, juvenile and wounded-prey priorities, and whether large herbivores remain appropriately dangerous.
- Watch server TPS with dense fauna; the new goal uses staggered, local searches, but the live mob density and third-party pathfinding require playtesting.


# Prehistoric Survival 1.10.3 — Herbivore defence

## Changes
- Herd alarm now starts on LivingChangeTargetEvent when a catalogued predator selects a HERD_SPECIES mob. Existing LivingHurtEvent remains as a fallback for direct attacks. A per-victim 80-tick cooldown limits repeated local scans.
- Alarm scans same-species members in the existing 26-block local radius (plus 8 blocks vertical), with the existing cap of 10 alerted members.
- When a juvenile is threatened and family behaviour is enabled, up to two adults move to a position between the predator and the young animal. Robust adults store the predator UUID and can counterattack only when it closes to about 5.5 blocks; they first attempt to interpose.
- Defensive species whitelist: Triceratops, Ankylosaurus, Stegosaurus, Pachycephalosaurus, Pinacosaurus, Udanoceratops, Gargoyleosaurus, Scelidosaurus, Scutellosaurus and Alex's Mobs bison.
- When an adult defensive herbivore is targeted / hurt, up to two nearby adults with no current target retaliate. Remaining members and non-defensive species use the existing panic movement. Juveniles continue to flee.
- The system only assigns targets and guard movement. Native creature attack goals own strike timing, animation and damage; no extra scripted damage is added.
- Version bumped to 1.10.3.

## Validation boundary
- CI compilation / packaging certifies source compatibility and JAR creation, not the native defensive attack behaviour of every modded species.
- Test predator target acquisition before damage, calf attack / guardian interposition, adult Triceratops / Ankylosaurus / bison retaliation, small-herbivore flight, and target-selector conflicts. Check for cases where a defensive adult receives a target but its source mob has no native attack goal.


# Prehistoric Survival 1.10.4 — Food-web ecology

## Changes
- New server-side class FoodWebEcology records a carcass when a living catalogue Mob dies. Records are saved in per-dimension SavedData (ID `prehistoric_survival_carcass_resources`); no entity or block is spawned and no bonus player drops are created.
- Carcass biomass is based on bounding width and max health, clamped to 1–10 units. It persists as an available food source; one biomass unit decays every 1,200 ticks and total life is hard-capped at 12,000 ticks (10 minutes). Consuming one unit reduces the stored remains; empty records are removed.
- Predators identified by Bestiary group plus selected opportunistic scavengers (Alex's Mobs vulture / Tasmanian devil / grizzly bear registry IDs) receive a goal to find nearby carrion only when they have no live target.
- Search range is bounded to 16–28 blocks for catalogue predators and 34 blocks for the explicit opportunistic scavenger whitelist. The query checks a bounded saved list (128 records maximum per dimension), same land / water medium and already-loaded chunks only.
- On reaching the carcass the animal consumes one biomass unit, receives a small health recovery (up to 4 health), and receives a 1,200-tick feed cooldown. Navigation remains the native mob navigation system.
- Carcass resources persist after world save / reload. Their record contains ID, species ID, position, created / decay timestamps, remaining biomass and aquatic flag.
- Existing HerdGrazingGoal now consumes up to two nearby natural short-grass / fern plants per grazing session, only when mobGriefing is enabled and forage quality is at least 0.55. It intentionally excludes crops, flowers, saplings, leaves, logs and player-built blocks. Seasonal / drought forage quality continues to influence whether grazing occurs.
- Version bumped to 1.10.4.

## Validation boundary
- Both CI workflows must complete; this certifies compilation / packaging only.
- In-game test: kill a large animal without collecting drops, verify a nearby predator / vulture navigates to the death location; allow time for remains to decay; test a carcass near water versus one on land; check that a predator on live hunt does not abandon prey to scavenge; observe that natural grass / fern disappears during grazing only with mobGriefing=true; verify crops / trees / player structures remain untouched.
- The carcass is data-only at this stage: there is no visible corpse model/block. Feeding is signalled by animal behaviour and a small composter particle cue.


# 1.10.4 hotfix — 1.10.3 runtime crash investigation

- Replaced HerdEcology.java with the known 1.10.2 herd-event / parent-protection implementation, then reapplied only the 1.10.4 natural grass / fern grazing method. This removes the 1.10.3 additions that listened to LivingChangeTargetEvent, stored defender attacker UUIDs and issued close-range counterattack targets.
- Retained baseline LivingHurtEvent herd alarm, herd panic, juvenile parent interposition / follow and wildfire escape.
- FoodWebEcology and persistent carcass resources remain unchanged.
- 1.10.4 is a conservative mitigation, not a confirmed root-cause fix: no user crash report or latest.log was attached to the conversation. The exact failure origin remains unverified until the failing crash report is supplied.


# Prehistoric Survival 1.10.4.1 — verified crash diagnosis and hotfix

## Crash cause
- User crash log from 2026-12-21 (Minecraft 1.20.1, Forge 47.4.23, Java 17) reports `Exception ticking world`.
- Root exception: `java.lang.UnsupportedOperationException` from `Collections$UnmodifiableCollection.removeIf`.
- Failing method: `PopulationDirector.onPotentialSpawns(PopulationDirector.java:113)`, called while Forge / Minecraft calculates natural potential spawns.
- The mod attempted to remove excluded entries directly from `event.getSpawnerDataList()`; Forge exposes this event collection as an unmodifiable view.
- This trace does not implicate the 1.10.3 herbivore target-change / counterattack code, shaders, GPU or memory.

## Changes in 1.10.4.1
- Replaced mutation of the Forge event collection with a defensive `ArrayList` snapshot.
- Kept excluded-entity checks during population multiplier and optional-species processing; did not disable biome filters or natural mob caps.
- Updated version metadata and crash / roadmap documentation.
- Development branch: `fix/1.10.5-immutable-spawn-list`.
- `main` was not changed.

## Validation / remaining work
- GitHub Actions build and JAR packaging must pass before this hotfix is considered build-verified.
- Full client runtime testing still needs a fresh world using the user's exact modpack (Forge 47.4.23), with attention to the first natural spawn cycle, biome spawn distribution and server tick stability.
- Duplicate SpawnPlacements warnings and third-party resource-pack / recipe warnings are separate issues; they are not the cause of the supplied crash.
- Next roadmap feature: 1.10.5 Nests and young — bounded nest sites, guarded clutches and juvenile routines, preserving native creature AI and loaded-chunk-only work.


# Prehistoric Survival 1.10.5 — Nests and young (implementation snapshot)

## Implemented
- Added `WildNestBlock` with visible 0–3 egg blockstate variants, low collision shape and right-click inspection.
- Added the common config option `nestEcologyEnabled` (default true).
- Selected registry IDs from Prehistoric Fauna, ShineaL's expansion, Unusual Prehistory and Alex's Mobs are eligible only when their entity is an `AgeableMob`.
- Adults can create a nest after a staggered initial delay on natural dirt / sand / gravel / mud / moss ground, if `mobGriefing` is enabled. Nest placement avoids water edges and nearby recorded nests.
- Clutches contain 1–3 eggs and hatch after roughly 1–1.5 in-game days. The parent is recorded; adult same-species presence is required for hatching, and the parent receives a return-to-nest movement goal.
- Hatching is delayed by nearby high-threat catalogue predators and by a local same-species population ceiling. Babies are created from the exact recorded entity type and set to baby age.
- SavedData is dimension-local, capped at 48 nest records, only processes loaded nest chunks, and expires old unguarded clutches after six in-game days.
- Added Russian / English names, inspection text, blockstate variants, block models and loot table.
- Version set to 1.10.5 on branch `feature/1.10.5-nests-and-young`.

## Important validation limits
- Build / CI has not yet been confirmed for this feature branch.
- Full in-game testing is still needed to verify that each selected optional-mod registry ID is actually an `AgeableMob`, that parent pathfinding behaves as intended, that nest models render correctly, and that clutch state survives restart.
- Egg hatching has a per-species local population ceiling (16 entities in a 36-block radius) and uses non-persistent hatchlings to avoid permanently inflating mob caps.
- The 1.10.4.1 crash hotfix is the branch base; the hotfix remains separately proposed in PR #2 targeting `feature/ecosystem-foundation`.


# Prehistoric Survival 1.10.5.1 — Vanilla slime suppression and dense dinosaur spawns

## Diagnosis
- `PopulationDirector.optionalTypes()` only collected Unusual Prehistory, ShineaL's expansion and a short Unearthed Journey whitelist. It omitted the entire `prehistoricfauna` namespace, so core Prehistoric Fauna species absent from a biome's original table were never added by the extra-species pass.
- The previous excluded-creature matcher did not block vanilla `minecraft:slime`. Vanilla slimes have their own natural rules in slime chunks and swamp biomes, in addition to the normal monster spawn path.

## Changes
- Added `prehistoricfauna` registered entity types to the PopulationDirector's optional candidate list; existing per-category checks and biome habitat filter still apply.
- Added species-aware spawn weights using JournalData threat classification: common herbivores 14–18 before the profile multiplier, dangerous species 5–9, rare apex species remain weight 1.
- Added species-aware group sizing: common herbivores 3–6, mid/high-threat predators 2–4 (existing pack whitelist can reach 3–5), top threats 1–2 and apex / selected aquatic apex 1.
- Kept `populationDensityProfile=very_abundant` as the existing default, so the added common dinosaur weights are multiplied by 3.0. Natural mob caps are unchanged.
- Added `disableVanillaSlimeNaturalSpawns=true` to the common population_director config group.
- Subscribed to Forge `MobSpawnEvent.FinalizeSpawn` and call `setSpawnCancelled(true)` only for vanilla `EntityType.SLIME` spawned by `NATURAL` or `CHUNK_GENERATION`. Spawn eggs, commands and spawners are not blocked.
- Version bumped to 1.10.5.1.

## Validation
- New PR build and JAR packaging are required for this branch.
- Full in-game validation remains necessary for species distribution / population pressure, slime-chunk suppression and swamp suppression under the complete Forge 47.4.23 modpack.
- Use `/prehistoric diagnose` in representative biomes to inspect loaded prehistoric species and the biome's base Prehistoric Fauna spawn entries. The command's base-table count does not include event-added candidates.
- Branch: `fix/1.10.5-no-slimes-more-dinos`. Base branch: `feature/1.10.5-nests-and-young`. `main` was not changed.


---

# Prehistoric Survival 1.10.6 — Live biome population diagnostics

- Branch: `feature/1.10.6-spawn-diagnostics`
- Base: `feature/1.10.5-nests-and-young` at commit `0df65ba75cbcf8b678b409c5c4d1f0f32df74b9c`
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.10.6
- `main` remains unchanged.

## Changes
- Extracted the extra natural-spawn entry calculation into `additionalSpawnEntries(...)`.
- The Forge `LevelEvent.PotentialSpawns` handler and `/prehistoric diagnose` now call the same calculation, avoiding a misleading diagnostic that only inspected the biome's original spawn table.
- The diagnostic walks each mob category for the current biome and reports:
  - supported prehistoric entries already in the biome's base tables;
  - new / boosted entries that this Population Director computes;
  - summed weights and top candidates, including pack / herd group sizes;
  - current natural vanilla slime suppression config state;
  - local loaded wildlife counts and catalogue predator count.
- Output explicitly warns that spawn weights do not guarantee a spawn and do not bypass mob caps, light, safe placement or other vanilla checks.
- No forced spawn, chunk loading, mob-cap bypass, or native creature-AI replacement was introduced.

## Validation boundary
- CI build and artifact upload are required; inspect the packaged JAR metadata before distributing.
- Runtime verification remains open: check first world tick, command output and natural populations in plains, forests, jungle, desert, swamp, river and ocean with the complete dependency set.
- Compare actual nearby mob counts over a few in-game days; a candidate listed by the diagnostic is eligible under the add-on's rules, not guaranteed to appear on every spawn attempt.


---

# Prehistoric Survival 1.10.7 — Dense biome populations and water-only fish

- Branch: `feature/1.10.7-biome-density-rivers`
- Base: `feature/1.10.5-nests-and-young` at the merged 1.10.6 source line.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.10.7
- `main` remains unchanged.

## Diagnosed problems
- Some fish-like entities can be registered by creature mods as `MobCategory.CREATURE`. The previous generic land fallback could include them in land-biome spawn tables, while the optional placement bridge treated non-water categories as ground creatures.
- PopulationDirector included all registered Prehistoric Fauna / Unusual Prehistory / ShineaL entities but only a four-species whitelist from Unearthed Journey.
- Very Abundant had a 3× weight multiplier and common herds were still relatively small.

## Changes
- Added a registry-path based aquatic classification covering fish, killifish, carp-like fish, freshwater fish, marine species and several known aquatic invertebrates.
- Fish-like species registered as `CREATURE` now receive `IN_WATER` placement through the same safe two-water-block check as ordinary aquatic mobs.
- Freshwater killifish / carp-like species can be selected in inland biome pools (including river, swamp and lake-feature biomes), but their placement predicate requires actual water at the mob's spawn position; named ocean species remain ocean-only or deep-ocean biased.
- Extended PopulationDirector's full dynamic sweep to all non-MISC living entities in four prehistoric namespaces: `prehistoricfauna`, `unearthed_journey`, `unusualprehistory`, and `shineals_prehistoric_expansion`.
- Retained explicit exclusions for U.P. iceberg display entities and the known sludge / encrusted anomalies. Alex's Mobs integration remains curated to the river Caiman, rather than importing its whole modern-animal roster into the prehistoric pool.
- Added all live Unearthed Journey creatures to JournalData's dynamic catalogue.
- Raised `very_abundant` multiplier to 5×. Common herd groups now target 4–8, while predator pack sizes continue to scale down with threat.
- River crocodilians / freshwater predators receive a 1.75× additional river-biome weight factor and their own group sizing.
- Taiga / conifer / spruce / pine biomes are treated as forest; T. rex is eligible there at a rare apex weight.
- No forced spawns, mob-cap bypasses or chunk loading were added.

## Validation boundary
- CI build and artifact packaging are required before distributing 1.10.7.
- Full runtime test remains necessary with the exact installed mod versions. Use `/prehistoric diagnose` in taiga / coniferous forest, temperate forest, jungle, plains, desert, swamp, river and ocean.
- Confirm that the killifish / fish-like species only appear in actual water, that river ambush species can appear near freshwater, and that each biome has 15+ eligible prehistoric species where the installed roster allows it.
- Higher spawn weights do not bypass the natural mob cap, light, spawn placement, collision, biome attempts or local player distance. A 15+ species pool is not a promise of 15 simultaneously loaded mobs in every biome.
- Watch server TPS over multiple in-game days; the 5× profile can make the natural pool much more aggressive.


---

# Prehistoric Survival 1.10.8 — Dangerous rivers / oceans and vanilla undead suppression

- Branch: `feature/1.10.8-aquatic-danger-no-undead`
- Base: `feature/1.10.5-nests-and-young` at merged 1.10.7.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.10.8
- `main` remains unchanged.

## Changes
- Increased river / wetland predator weights: river crocodilians, Purussaurus, Alligator, Caiman, Barinasuchus, Kaprosuchus, Beelzebufo, Spinosaurus and several freshwater hunters are strongly favoured.
- Added more IDs to river ambush / warning recognition, including Hyneria, Ophiodon, Palaeophis, Diplocaulus and more species already included by the four-namespace population sweep.
- Broadened Megalodon / Livyatan / Dunkleosteus habitat from deep or cold/deep oceans to ocean biomes generally. Freshwater river species remain separated by registry-path habitat rules; marine apex animals are not force-added to rivers.
- Increased river ambush warning radius; alerts can occur as the player approaches the water. Target acquisition remains conservative: it requires the player to swim, the hunter to be in water, and distance within 12.5 blocks. Existing mob targets are not overwritten.
- Added `disableVanillaUndeadNaturalSpawns=true` to `population_director`. It cancels vanilla ZOMBIE, SKELETON and DROWNED at Forge FinalizeSpawn only for NATURAL and CHUNK_GENERATION. Spawn eggs, commands and spawners remain available.
- Added the undead state to `/prehistoric diagnose`.

## Validation boundary
- CI build / artifact upload and JAR metadata inspection required before distribution.
- Runtime verification remains required with the complete modpack: test a number of rivers, wetlands, coastal oceans and deep oceans; confirm different river hunters, sea megafauna and more frequent crocodilian encounters.
- Verify natural zombie / skeleton / drowned suppression and verify spawn eggs, commands and spawners still work.
- No forced spawning or mob-cap bypass was added. Higher natural weights do not guarantee simultaneous mob counts; mob caps, spawn attempts, water placement and available habitat still apply.
- Check server TPS over multiple in-game days; this is intentionally a dangerous aquatic profile.


---

# Prehistoric Survival 1.10.9 — River megafauna extension

- Branch: `feature/1.10.9-river-megafauna`
- Base: merged `feature/1.10.8-aquatic-danger-no-undead` tree.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.10.9
- `main` remains unchanged.

## Changes
- Added `unearthed_journey:megalodon`, `unearthed_journey:livyatan`, `unusualprehistory:dunk` and `shineals_prehistoric_expansion:dunkleosteus` to the river predator weight set.
- Megalodon, Livyatan and Dunkleosteus are now candidate-eligible in river biomes as well as oceans.
- Their aquatic path classification and IN_WATER placement remain in force; water must be present at the spawn position and below. No ground placement is created for these species.
- Narrow rivers may naturally reject their entity boxes; wide river channels can produce the intended dangerous encounter.
- Natural mob caps and ordinary spawn checks remain unchanged.

## Validation boundary
- CI build / artifact package and JAR metadata inspection required before distribution.
- Runtime verification remains needed in wide rivers and multiple ocean biomes with the full mod set.


---

# Prehistoric Survival 1.10.10 — High-density ecosystem overhaul

- Branch: `feature/1.10.10-ecosystem-overhaul`
- Base: `feature/1.10.5-nests-and-young` at 1.10.9.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Version: 1.10.10
- `main` remains unchanged.

## Changes
- Added `MobCategoryMixin` to increase natural population capacity for wildlife categories: CREATURE 40, AMBIENT 48, WATER_CREATURE 24, WATER_AMBIENT 36, AXOLOTLS 12, UNDERGROUND_WATER_CREATURE 12. MONSTER remains unchanged.
- Applied the existing safe natural-surface placement rule across all supported prehistoric land namespaces (Prehistoric Fauna, Unearthed Journey, Unusual Prehistory, ShineaL's Prehistoric Expansion); aquatic species keep IN_WATER checks.
- Added broad terrestrial habitat matching for hadrosaurid paths and increased weights for mid / small catalogued predators.
- Lowered carp / killifish / minnow-like aquatic weights.
- Reduced Alex's Mobs bison weight and group sizes in plains and meadows.
- Prevented catalogued predators from acquiring other catalogued predators as prey, including native AI target changes. A successful kill adds a 600–1600 tick rest depending on threat.
- Expanded default-on natural spawn suppression to vanilla bats and additional undead: husk, zombie villager, zombified piglin, stray, wither skeleton and phantom alongside zombie, skeleton and drowned.

## Validation boundary
- CI compilation and JAR packaging are required before delivery; inspect the artifact metadata and mixin classes.
- Runtime verification remains required in a fresh world with the complete modpack. Check each biome family, dense but varied land herds, small fauna, river predators, water-only placement, predator target choices, and server TPS over multiple in-game days.
- Raising natural category caps increases available population capacity but does not bypass the natural spawn engine, biome pools, spawn attempts, light, collision, placement or player-distance rules.
- Existing vanilla bats / undead already in the world are not removed; only new natural / chunk-generation spawns are cancelled. Spawn eggs, commands and spawners remain available.


## Alex's Mobs hostile-spawn filter (added during 1.10.10)
- Added common config toggle `disableAlexsMobsHostileNaturalSpawns=true`.
- Cancels natural / chunk-generation spawns of all Alex's Mobs `MobCategory.MONSTER` entities and explicit named hostile exceptions, with `alexsmobs:farseer` included even if its category changes.
- A protected aquatic list keeps hammerhead / frilled sharks, orcas, cachalot whales, giant squid and named water wildlife eligible.
- Does not remove already spawned Alex's Mobs monsters. Spawn eggs, commands and spawners remain available.

# Prehistoric Survival 1.10.11 — High-diversity ecosystem pass

- Branch: `feature/1.10.10-ecosystem-overhaul` (PR #9, still targets `feature/1.10.5-nests-and-young`; `main` untouched).
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Changes
- `abundant` spawn-weight multiplier: 4×; `very_abundant`: 10×. New optional-species weights can reach 240 instead of being capped at 90.
- Natural category caps: MONSTER 112, CREATURE 64, AMBIENT 48, WATER_CREATURE 36, WATER_AMBIENT 40, AXOLOTLS / UNDERGROUND_WATER_CREATURE 16.
- More explicit biome entries for Prehistoric Fauna and ShineaL / Unusual Prehistory across forests, jungle, plains, deserts, snowy regions, savanna, swamps and badlands.
- Habitat corrections: Carnotaurus added to dry open habitats including deserts / badlands; desert Ammit chance increased while keeping it a rare solitary apex; Serpopard remains solitary and desert-only; Phorusrhacidae restricted to plains / savanna; Pteranodon / Therizinosaurus jungle; Anurognathus forest / jungle; Dodo juniper forest; Smilodon cold forest / plains.
- Mammoth weight and group size reduced to improve cold-biome species rotation.
- `/prehistoric diagnose` now reports registered type counts by namespace and category before showing the current biome pool.

## Validation boundary
- The tenfold value is a spawn-selection weight multiplier, not a promise of ten times more simultaneously loaded entities. Natural spawn attempts, biome matching, category caps, light, player-distance checks, placement and collisions still apply.
- No force-spawn loop or chunk loading was introduced. High caps can increase server CPU load and need TPS observation in a fresh world.
- The MONSTER cap is shared by all entities in that category, including remaining vanilla hostile mobs; it is not an exclusive dinosaur-only pool.
- Build validation is pending for this commit until the GitHub Actions run completes; the full in-game distribution test remains necessary.

# Prehistoric Survival 1.10.12 — Snow / river / ocean ecology correction

- Branch: `feature/1.10.10-ecosystem-overhaul`; PR #9 remains open and targets `feature/1.10.5-nests-and-young`. `main` untouched.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Changes
- Yutyrannus gets cold-biome weight 7 and appears as a solitary / pair hunter; its source-native snowy Yixian companions are given stronger weights in cold biomes.
- Thin snow layer over natural sturdy terrain no longer blocks land dinosaur spawn checks. The underlying terrain still has to be natural and sturdy; player-built pads are not accepted.
- Unearthed Journey Purussaurus / Alligator and Alex Caiman are aquatic freshwater predators and use IN_WATER placement, restricted to rivers / swamps.
- Megalodon / Livyatan are removed from the river-predator set, restricted to ocean biomes and require six consecutive water blocks. Dunk / Dunkleosteus are cold-ocean hunters; Jaekelopterus is limited to non-cold ocean; Opabinia stays oceanic.
- River-predator base weight raised to 24; Megalodon / Livyatan weight 24; cold-ocean Dunk weight 18. Apex group size remains solitary except Yutyrannus 1–2.
- WATER_CREATURE / WATER_AMBIENT caps reduced to 24; squid / glow squid natural spawn completion reduced by 75%; carp / killifish / minnow-type fish by 65%, with their native table multiplier reduced to 20% of the general boost.
- Apex territory separation now compares the same habitat domain only: land, rivers / wetlands, or ocean.
- `_skeleton`, `_skull` and `sentinel` entities are excluded from the natural wildlife sweep / catalogue.
- `/prehistoric diagnose` now lists 16 top candidates and displays the aquatic pressure settings.

## Validation boundary
- CI must verify compilation / packaging; it does not simulate the full modpack's natural spawner. No in-game density, exact encounter probability or TPS result is claimed yet.
- Deep-ocean spawn requires six consecutive water blocks at the chosen spawn position. Narrow channels and shallow waters should reject Megalodon / Livyatan.
- Squid / small-fish reduction only affects NATURAL / CHUNK_GENERATION finalization; eggs, commands and spawners continue to work.
- No force-spawn or chunk-loading loop was introduced.
