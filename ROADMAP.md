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


## 1.6.0 — Dinosaur population and missing assets (implementation)

- [x] Raise species spawn weights and pack sizes across multiple Overworld biome families.
- [x] Add a natural-spawn compatibility bridge for selected Prehistoric Fauna land dinosaurs on safe exposed stone / gravel / mud surfaces used by Tectonic-style terrain.
- [x] Expand supported herd and predator species in ecology behaviour lists.
- [x] Prevent stale predator-territory warnings when the recorded mob is no longer loaded and alive nearby.
- [x] Reduce Prehistoric Fauna portal chamber and time-temple placement frequency in new chunks using structure-set overrides.
- [x] Port Arena-derived club, machete and hunting spear models / textures; add recipes and tuned item stats.
- [x] Add missing 16×16 icons for Smoked Meat, Bandage, Splint and Waterskin.
- [x] Add subtle red damage vignette.
- [ ] Verify actual species density, model display, portal structure priority and multiplayer performance in a new world with the complete modpack.

## Next 10 version milestones

The sequence below is a staged plan, not a promise that every feature is already implemented. Each stage stays compatible with Minecraft 1.20.1 / Forge 47.2.0 unless the project explicitly starts a future port.

### 1.7.0 — Population director and spawn diagnostics
- [x] Add configurable density profiles (Balanced / Abundant / Very Abundant) by modifying natural spawn weights; no forced entities.
- [x] Add `/prehistoric diagnose` for nearby loaded dinosaur counts, local predator counts and the current biome's base creature spawn table.
- [x] Increase selected non-apex predator weights across several biome families while keeping Tyrannosaurus and Yutyrannus rare.
- [x] Add dedicated Allosaurus pursuit range / damage tuning and bounded foliage clearing during a chase.
- [x] Replace the Bandage and Waterskin icons with supplied art and add a matching original Splint icon.
- [ ] Validate actual population profiles, Allosaurus pathing, item display and multiplayer performance in a fresh world.

### 1.8.0 — Field journal, hunting skills and river ecology
- [x] Copy journal progress during player death / respawn cloning so discoveries, quests and skills are preserved.
- [x] Add an animated slide-in card for new species discoveries.
- [x] Show skill XP bars and explain real gameplay effects for Research, Tracking, Hunting and Survival.
- [x] Expand research observation range, track inspection radius, hunting harvest yield and survival efficiency as skills level up.
- [x] Give the Alex's Mobs Catfish fish-specific harvesting and add Caiman / Catfish to the Bestiary.
- [x] Improve Caiman / Catfish spawn weights in swamp and river biome modifiers.
- [x] Add practical item tooltips and improve the Smoked Meat icon / item description.
- [ ] Validate respawn cloning, notification animation, spawn density, water quality and skill balance in a fresh multiplayer world.

### 1.9.0 — Predator ecology and herd life
- Improve herd cohesion, juvenile protection, grazing / drinking site selection and migration route persistence.
- Add group-size-aware alert calls and more natural spread / regroup behaviour.
- Avoid fake juvenile entities where the source mod does not implement AgeableMob.

### 1.10.0 — Habitat and Tectonic integration
- Improve biome-family classification for Terralith, Tectonic, Swampier Swamps and selected modded ecosystems.
- Add local habitat suitability scoring and report unknown biome IDs for later tuning.
- Keep every search bounded to loaded chunks.

### 1.11.0 — Hunting equipment
- Expand field weapons, spear variants, bait, snares and careful carcass processing.
- Add weapon-specific harvesting bonuses and balanced durability.
- New 2D assets: only item textures for genuinely new tools that do not reuse existing Arena assets.

### 1.12.0 — Research and fossils
- Add more field journal research tasks, fossil / track discoveries, specimen records and camp display rewards.
- Make research progression explain why the player can safely approach or hunt each species.
- Add a compact museum / expedition board presentation.

### 1.13.0 — Aquatic and shoreline ecosystems
- Improve crocodilian, fish and shoreline predator habitats across rivers, lakes, swamps and coastlines.
- Add safe-bank interactions and species-specific aquatic population controls.
- No new aquatic model until a supported third-party entity is missing a required visual.

### 1.14.0 — World events
- Expand the drought / wildfire / flood event family with recovery, forage shifts and wildlife displacement.
- Keep events rare, saved and bounded; no uncontrolled terrain destruction or chunk forcing.
- Add clear warning stages and co-op notifications.

### 1.15.0 — Expeditions and camps
- Improve co-op expedition objectives, campsite quality-of-life, storage and field preparation.
- Add a light expedition progression loop rather than a large unrelated technology tree.
- Candidate assets: small camp props / icons only after the mechanics are stable.

### 2.0.0 — Ecosystem release
- Consolidate spawn profiles, species behaviour, research, hunting and world events into a coherent difficulty curve.
- Add an in-game compatibility / diagnostics page and complete dedicated-server testing.
- Freeze feature scope, fix edge cases and publish a documented modpack compatibility profile.

### Asset work from the user
No extra model is required for 1.6.0: the three Arena-derived weapons and the four missing item icons are included. For later versions, I will request a specific PNG / model only when a planned feature needs a new visual, with exact filename, resolution and reference. Do not make generic placeholder textures in advance.


## 1.7.0 implementation notes
The density profile is applied during Forge's `LevelEvent.PotentialSpawns` for the CREATURE category and adds fresh weighted entries only for Prehistoric Fauna. Apex species are excluded from the multiplier. The diagnostic command reads only already-loaded entities within 64 blocks and the current biome's natural creature table; it does not calculate the server-wide cap or force chunks to load. Allosaurus keeps its source-mod attack AI and receives only separate range / damage tuning plus no-drop foliage clearing while pursuing a player.


## 1.8.0 implementation notes
Basic Spinosaurus remains an optional modpack add-on rather than a hard dependency: confirm its registry ID and interaction with the complete dependency set before adding it to the native journal or hunt gates. The existing Alex's Mobs 1.22.9 already supplies Caiman and Catfish; this addon only supplements their natural-biome weights and catalogue integration.


## 1.9.0 — Integrated prehistoric expansions and gaze research (implemented in this development snapshot)

- [x] Dynamically include registered living mobs from ShineaL's Prehistoric Expansion and Unusual Prehistory in the field journal, hunt progression and trophies.
- [x] Exclude projectile / egg / MISC types and frozen U.P. display models from natural ecosystem integration.
- [x] Add safe natural land / water spawn placement for optional expansion mobs without force-spawn or mob-cap bypass.
- [x] Add biome-aware weighted spawns for forest, jungle, savanna, plains, desert, mountain, cold, beach, river, swamp / mangrove and ocean habitats.
- [x] Set very_abundant as the default population profile (2.4×); keep abundant (1.8×) and balanced.
- [x] Add a three-second crosshair study with server-owned progress and a visible client meter; reset progress when the player loses aim, line of sight or range.
- [x] Add optional expansion predators to predator territories / pack pursuit and allow all integrated land wildlife to leave spoor.
- [x] Add water-ambient fish handling; integrate ShineaL and U.P. species names / descriptions into the journal catalogue.
- [x] Expand Unearthed Journey megafauna / crocodilian spawn weights in the correct ocean / river habitats.
- [ ] Playtest every optional mob family, especially swimming, flight, navigation, night behaviour and crowded biomes.
- [ ] Balance population weights using real in-game /prehistoric diagnose observations in the user's Tectonic / Terralith world.

### 1.9.0 integration notes
The addon's registry sweep operates only on live Mob-category entity types and is guarded by namespace, so either optional expansion can be absent without class-loading failure. Biome rules are based on registry paths plus confirmed Minecraft biome tags. U.P.'s bundled natural spawn pack is intentionally not required; enabling it alongside this addon's curated additions can raise duplicate weights. Marine apex species remain ocean-only and rare.


## 1.9.1 — Full Prehistoric Fauna roster and dynamic threats

- [x] Add every registered living Prehistoric Fauna species to biome-aware natural spawn injection, retaining category, habitat and natural mob-cap checks.
- [x] Add the full Prehistoric Fauna living roster to the field journal and three-second gaze research.
- [x] Generalise threat ratings and pursuit profiles for catalogued dinosaurs missing from the original curated species table.
- [x] Extend predator territories, pack alerts, shoreline targeting and herd danger recognition to dynamic catalogue species.
- [x] Extend safe natural spawn-placement compatibility to the complete Prehistoric Fauna land roster.
- [x] Clear active research progress when a player dies or enters spectator mode.
- [ ] Test actual spawn frequency, all creature categories and performance in a new Terralith / Tectonic world.
- [ ] Verify all optional expansion combinations on client and dedicated server.

## 1.9.2 — Stability hotfix

- [x] Restore curated natural-spawn placement allow-list for Prehistoric Fauna.
- [x] Stop injecting every registered Prehistoric Fauna entity into all matching biome spawn attempts; retain original PF spawn tables and density tuning.
- [x] Restore stable 1.9.0 predator entity-join, herd-danger and wildlife tracking hooks.
- [x] Preserve full PF journal catalogue and gaze research from 1.9.1.
- [ ] Verify actual world entry on the user's modpack and inspect crash report if still failing.
- [ ] Reintroduce additional PF populations only through incremental, species-tested habitat rules.


### 1.9.3 — Duplicate spawn-placement compatibility

- [x] Diagnose the 20 December 2026 startup crash from the supplied crash report: duplicate placement registration for Unusual Prehistory Stethacanthus and ShineaL Mammoth.
- [x] Add an exact-ID guard that keeps the first registered spawn predicate and skips only a duplicate registration for those two species.
- [x] Keep all species catalogue and spawn-table integration intact; no entity or feature is removed.
- [ ] Verify on the exact client modpack that the initial reload completes and a world opens.
- [ ] Continue the planned achievement set and expand the ecosystem after the startup test.

## 1.9.4 — Stability and field-survival corrections

- [x] Remove static fields from SpawnPlacementsMixin after the 1.9.3 crash report showed a null injected field during SpawnPlacements class initialization.
- [x] Make the waterskin refill handler receive already-cancelled RightClickBlock events at LOWEST priority.
- [x] Add sound-attraction events for sprinting, block breaking / placing and combat; increase sound radius / lifetime and investigation speed at night; suppress sprint noise while crouching.
- [x] Increase very_abundant density from 2.4× to 3.0× and enlarge optional predator packs / herbivore groups while preserving rare solitary apex species.
- [x] Clarify automatic three-second crosshair research and the J journal key in the bestiary instructions.
- [ ] Verify title-screen startup and world loading on the full modpack after the 1.9.3 Mixin regression.
- [ ] Playtest waterskin filling / drinking / filtering / boiling, night sound response, crowd density and performance in a new world and in multiplayer.
- [ ] Add the planned achievement set after stability and ecosystem pacing have been checked in-game.

## 1.9.5 — General duplicate spawn-placement protection

- [x] Diagnose the 1.9.4 client crash: additional duplicate registrations for Unusual Prehistory Majunga and ShineaL Dunkleosteus.
- [x] Replace the previous two-ID allowlist with a generic already-registered check for every EntityType.
- [x] Preserve the first placement predicate and cancel only a later duplicate registration; do not remove or disable any creature.
- [ ] Verify on the exact client pack that startup reaches the title screen and a world loads.
- [ ] After startup is stable, continue river hazard / flood playtesting and add achievements without combining unrelated startup-risk changes.


## 1.9.6 — Ecosystem and immersion pass

- [x] Exclude swamp slime anomalies from optional natural-spawn expansion.
- [x] Remove terrestrial megafauna from the river spawn modifier; add semi-aquatic Spinosaurus and a meadow ecosystem.
- [x] Extend the bestiary to vanilla wildlife and Alex's Mobs; add progressive research lettering.
- [x] Add an animated detailed entry for researched bestiary cards, including a live model preview and hunting/food notes.
- [x] Improve quest, expedition and survival panel contrast.
- [x] Expand distant ambient calls to optional prehistoric expansions using their own registered sounds where available.
- [x] Add conservative chase foliage / megafauna tree interaction behind mobGriefing.
- [ ] Verify all changes in the user's Forge 47.4.23 world and tune spawn weights / performance from the results.


## 1.9.7 — Night hunting and river danger

- [x] Add a configurable repeated-noise response at night that can spawn a small hunting party.
- [x] Use biome-aware candidate pools and early / later world-day escalation without spawning apex predators.
- [x] Enforce per-player cooldown, response chance, local predator cap, loaded-chunk checks, safe natural ground, dark spawn locations and out-of-view placement.
- [x] Add tracking-skill-based warning distance and close-range aquatic predator ambushes during swimming.
- [ ] Test night response frequency, spawn quality, aquatic targeting and server performance in the full modpack.


## 1.9.8 — Night-hunt progression correction

- [x] Fix the day-1–4 contradiction: threat-2/3 hunters are now eligible during the small-predator phase.
- [x] Unlock threat-4+ land predators from day 5 and threat-5+ from day 15, with a threat-8 ceiling and the existing apex / aquatic exclusions.
- [x] Count every catalogued land predator from threat 2 upward against the local hunting cap.
- [x] Remove night-hunt candidate IDs that have no matching Field Journal species profile.
- [ ] Verify actual candidate availability, warning messages, spawn spacing and multiplayer caps in the full Forge 47.4.23 pack.


## 1.9.9 — Field Journal interface overhaul

- [x] Expand and adapt the journal panel to the available GUI size.
- [x] Highlight the selected tab and improve player progression summary.
- [x] Add live bestiary search by species name, group, habitat, behaviour and entity ID.
- [x] Redesign species cards with hover feedback and threat color.
- [x] Keep bestiary pagination synchronized with search results and show an empty state.
- [x] Make quest / skill progress bars use the available panel width.
- [ ] Verify keyboard focus, GUI scales, small resolutions and entity model previews in-game.


# Next ten milestones — from 1.9.9 to 2.0.0

The following sequence is the product direction. A milestone is complete only after implementation, CI build and relevant in-game checks. New models are optional and will be requested only when a specific creature needs custom geometry or animation.

## 1.9.9 — Field Journal interface overhaul
- Larger adaptive journal, clearer tabs, XP summary, searchable bestiary, clearer threat cards and responsive progress bars.
- In-game checks: GUI scale, keyboard focus, search, pagination and entity preview.

## 1.10.0 — Bestiary 2.0
- More useful species dossiers: known facts, research stage, diet group, habitat notes and threat explanation.
- Distinguish confirmed species data from estimated hunting information.

## 1.10.1 — Track evidence
- Track age, direction, size class and evidence quality.
- Differentiate single tracks, trails and signs of struggle without spawning fake animals.

## 1.10.2 — Predator hunting AI
- Prey selection, cautious approach, interrupted pursuit, pack pressure and retreat logic.
- Preserve third-party AI when it is already competent; add only bounded compatibility goals.

## 1.10.3 — Herbivore defence
- Alarm propagation, juvenile protection, herd defence and species-specific flee / stand-ground reactions.

## 1.10.4 — Food-web ecology
- Feeding opportunities, scavenger visits and persistent but lightweight carcass remains.
- Keep per-chunk work bounded and avoid global entity searches.

## 1.10.5 — Nests and young
- Nest sites, guarded clutches and juvenile routines for selected compatible species.
- Custom models / textures / animations only where stock entities cannot express the behaviour.

## 1.10.6 — Hunter equipment and injuries
- Expanded treatment, equipment progression, field preparation and meaningful trade-offs between weapon / tool choices.

## 1.10.7 — Expeditions and fossil sites
- Discoverable dig sites, evidence collection, fossil finds and expedition objectives tied to exploration skills.

## 2.0.0 — Expedition ecosystem release
- Connect research, tracking, hunting, survival, camp utilities and co-op objectives into one readable progression.
- Add a central expedition dashboard and curated difficulty / population settings.
- Release only after fresh-world, multiplayer, performance and migration checks.


## 1.10.0 — Bestiary 2.0 and reliable field tracking

- [x] Add catalogue-wide spoor eligibility so herbivores and common listed animals leave evidence too.
- [x] Reduce the track interval and remove the 30-second / 3-block duplicate suppression that was hiding most short trails.
- [x] Make track particles larger, lighter, more frequent per nearby player and visible over a wider local radius.
- [x] Record inspected species as persistent per-player track evidence.
- [x] Add field dossier labels for diet, size class, hunting style, threat and research stage; avoid presenting missing catalogue facts as certainty.
- [x] Remove direct predator-name warnings on territory entry; use rare environmental clues and rely on positional wildlife sounds.
- [ ] Playtest spoor generation / visibility / inspection and sound mix in the user's full modpack.


## 1.10.1 — Advanced spoor evidence

- [x] Store animal body width, ground surface and recent-injury marker with each footprint.
- [x] Render small / large tracks at different scales and with surface-specific colours.
- [x] Make rock produce rare weak scuffs instead of full footprints; let snow, soft soil and ordinary ground preserve clearer marks.
- [x] Shorten evidence lifetime on hard rock / snow and let rain wash soft-ground spoor sooner.
- [x] Add short-lived blood spoor after meaningful combat damage to catalogued wildlife.
- [x] Add same-animal nearby trail count, footprint size, substrate, evidence quality and wound clues to Shift + right-click inspection.
- [x] Keep saved track data compatible with older 1.10.0 worlds.
- [ ] Playtest tracks on grass, sand, snow, stone and during rain; validate blood trail lifetime and multiplayer visibility.


## 1.10.2 — Predator hunting AI

- [x] Add server-side prey selection for catalogue species classified as predators.
- [x] Keep native creature navigation / attack goals; add a bounded target-acquisition layer instead of replacing their AI.
- [x] Filter prey by catalogue threat, body width, entity category, habitat and aquatic capability.
- [x] Make lone hunters favour manageable prey; nearby pack support permits riskier / larger targets.
- [x] Prefer injured and unaware prey when otherwise suitable.
- [x] Keep a short pursuit memory after line of sight is broken; abandon targets that escape too far or remain unseen too long.
- [x] Coordinate up to two nearby same-species pack members around an acquired prey target.
- [ ] Playtest every predator family, target conflicts, pack size, aquatic hunts and third-party pathfinding in the full modpack.


## 1.10.3 — Herbivore defence (advanced target-change layer deferred)

- [ ] Early alarm on predator target selection; the experimental target-change listener remains reverted for separate compatibility testing.
- [ ] Adult counterattack layer; reintroduce only after native AI / target-selector compatibility checks.
- [x] Preserve baseline flight response for juveniles and non-defensive herd species.
- [x] Preserve baseline parent interposition / juvenile-follow routines from 1.10.2.
- [ ] Reassess the target-change and counterattack layer independently; the 1.10.3 crash report supplied on 2026-12-21 identifies a different fault in `PopulationDirector.onPotentialSpawns`.


## 1.10.4 — Food-web ecology

- [x] Add persistent, dimension-local carcass resources when catalogue wildlife dies; do not duplicate player drops.
- [x] Scale remains biomass by body width and max health with a hard 1–10 unit bound.
- [x] Decay carcass biomass over time and remove empty / expired records.
- [x] Add bounded scavenging / carrion-feeding goal for catalogue predators and selected opportunistic scavengers.
- [x] Use same-medium, loaded-only nearest-carcass lookup and native navigation; no chunk forcing or global entity scan.
- [x] Allow feeding to consume biomass and restore a small amount of health with a long per-mob cooldown.
- [x] Make existing herbivore grazing consume at most two natural short-grass / fern plants per session, obeying mobGriefing and avoiding crops / trees / player builds.
- [ ] Playtest carnivore feeding, vulture / scavenger support, aquatic / land separation, corpse decay and grazing in a dense world.


## 1.10.4 hotfix note
- [x] Retain the 1.10.2 herd alarm / defence event implementation while the experimental target-change / counterattack layer receives separate compatibility testing.
- [x] Keep the new 1.10.4 carcass ecology and safe grass / fern grazing.

## 1.10.4.1 — Immutable potential-spawn list hotfix
- [x] Identify the 1.10.3 world-tick crash: `PopulationDirector.onPotentialSpawns` called `removeIf` on Forge's unmodifiable potential-spawn list.
- [x] Build a defensive snapshot and keep the add-on's exclusion checks without mutating the event collection.
- [x] Preserve configured natural-spawn expansion, biome filters and vanilla mob caps.
- [ ] Verify first-world-tick stability and natural spawning in the full Forge 47.4.23 modpack.

## 1.10.5 — Nests and young (implementation; playtesting pending)
- [x] Add a visible wild-nest block with 0–3 egg variants and right-click clutch inspection.
- [x] Allow selected ageable prehistoric species to attempt nest building on natural dirt, sand, gravel, mud or moss ground.
- [x] Store species, parent UUID, clutch size, hatch deadline and expiry in dimension-local SavedData.
- [x] Add parent return-to-nest movement and pause hatching near high-threat catalogue predators.
- [x] Hatch babies of the recorded species; cap local species population and total saved nests.
- [x] Keep all nest searches local / loaded-only and respect mobGriefing; no chunk forcing or world-wide entity scans.
- [ ] Verify actual AgeableMob support for each selected optional-mod species.
- [ ] Playtest nest placement, guard pathing, predator interruption, hatching, save/reload and multiplayer before marking the milestone complete.


## 1.10.5.1 — No-slimes / dense dinosaur spawn hotfix
- [x] Add registered Prehistoric Fauna entity types to the additional natural-spawn expansion.
- [x] Use species threat classification to weight herbivore herds more strongly than dangerous predators; keep apex species rare.
- [x] Apply group sizes by species risk: larger herbivore herds, smaller predator packs and solitary apex animals.
- [x] Disable natural vanilla slime spawns (slime chunks and swamp rules) while preserving spawn eggs, commands and spawners.
- [x] Add a config toggle: `disableVanillaSlimeNaturalSpawns` (default true).
- [ ] Verify first-world-tick stability, dinosaur variety / density, and slime suppression in a fresh full-modpack world.


## 1.10.6 — Live biome population audit
- [x] Refactor extra spawn-entry generation into one shared builder used by the Forge spawn event and diagnostics.
- [x] Report candidate species added by Population Director for the player's current biome and every mob category.
- [x] Report candidate spawn weights and pack / herd group sizes so missing species and low weights are visible.
- [x] Report the vanilla slime natural-spawn config state in the same diagnostic.
- [x] Clarify that candidate weights do not bypass natural mob caps, light, spawn placement, distance or collision rules.
- [ ] Build and inspect the packaged JAR.
- [ ] In a fresh full-modpack world, compare diagnostics in plains, forest, jungle, desert, swamp, river and ocean; verify actual spawn distribution and that vanilla slimes no longer spawn naturally.


## 1.10.7 — Dense biome populations and aquatic spawn correction
- [x] Identify fish-like entity IDs even when source mods register them as `MobCategory.CREATURE`.
- [x] Register killifish / carp-like and other identified marine species with water-only spawn placement.
- [x] Keep freshwater fish in inland biome candidate pools (including rivers, wetlands and lake biomes), while requiring actual water at the spawn position; keep ocean species in marine biomes.
- [x] Include every registered non-MISC living mob from Prehistoric Fauna, Unearthed Journey, Unusual Prehistory and ShineaL's Prehistoric Expansion in the extra population pass.
- [x] Add Unearthed Journey dynamic creatures to the Field Journal catalogue.
- [x] Raise `very_abundant` spawn-weight multiplier to 5× and make common herds larger (4–8); threat-based predator groups stay smaller.
- [x] Add river-specific weight pressure for crocodilians and freshwater predators.
- [x] Treat taiga / spruce / pine / conifer biomes as forest habitat; allow rare Tyrannosaurus encounters there.
- [x] Extend `/prehistoric diagnose` to count unique eligible species in the current biome pool and report whether it reaches 15+.
- [ ] Use `/prehistoric diagnose` in at least seven biome families and confirm 15+ eligible prehistoric species in the candidate pool where the installed roster supports it.
- [ ] Verify fish never appear on dry land and check live density / TPS over multiple in-game days in a fresh world.


## 1.10.8 — Dangerous freshwater and marine ecosystems; remove vanilla undead
- [x] Raise river / wetland candidate weights for crocodilians and freshwater predators.
- [x] Include Spinosaurus among the river / wetland danger species.
- [x] Expand river fauna and warning recognition to Hyneria, Ophiodon, Palaeophis, Diplocaulus and configured river hunters.
- [x] Make Megalodon, Livyatan and Dunkleosteus eligible throughout ocean biomes, not only deep / cold variants.
- [x] Expand marine predator awareness for ocean crossings; warnings can occur near the bank, attacks still require swimming.
- [x] Add default-on natural spawn suppression for vanilla zombies, skeletons and drowned (spawn eggs, commands and spawners stay functional).
- [x] Report undead-spawn suppression in `/prehistoric diagnose`.
- [ ] Build and inspect the JAR.
- [ ] Test river and ocean species distribution with all four prehistoric creature mods installed.
- [ ] Verify zombie / skeleton / drowned absence for natural and chunk-generation spawns; confirm spawners and spawn eggs still work.
- [ ] Check server TPS and mob variety in long river / ocean tests.


## 1.10.9 — River megafauna extension
- [x] Add Megalodon, Livyatan and Dunkleosteus to the river candidate pool as rare large-water threats, while retaining ocean eligibility.
- [x] Keep all three water-only through the aquatic placement predicate; no dry-land spawn path is added.
- [x] Keep large entities subject to ordinary spawn placement, collision and natural mob-cap checks.
- [ ] Build and inspect the JAR.
- [ ] Test wide rivers and ocean biomes with the full modpack; confirm water-only placement and actual encounter rate.


## 1.10.10 — High-density ecosystem overhaul
- [x] Raise natural caps for wildlife categories while leaving hostile MONSTER cap unchanged.
- [x] Apply safe natural-ground placement compatibility across all four prehistoric creature namespaces.
- [x] Make hadrosaurids eligible across terrestrial Overworld biome families.
- [x] Reduce tiny carp / killifish-like weights and nerf bison spawn pressure.
- [x] Prevent catalogued predators from targeting one another.
- [x] Add threat-scaled rest after successful kills so predators do not chain-hunt without pause.
- [x] Suppress natural vanilla bat and expanded undead spawning by default.
- [ ] Verify dense land and aquatic populations in a fresh world with every creature mod installed.
- [ ] Confirm large predators remain visible but locally spaced, and measure TPS over extended play.

- [x] Disable natural spawning of Alex's Mobs MONSTER-category mobs and explicit hostile exceptions (including Farseer / Прозреватель).
- [x] Preserve sharks and the selected aquatic wildlife registry IDs; leave existing mobs and manual spawning methods untouched.

## 1.10.11 — High-diversity biome roster
- [x] Raise Very Abundant spawn-selection weight to 10× and rebalance large mammoth herds.
- [x] Expand MONSTER / CREATURE / aquatic natural population caps while retaining Minecraft's natural spawning checks.
- [x] Broaden and specialise habitat rules for ShineaL's desert, jungle, forest and plains predators / wildlife.
- [x] Add additional Prehistoric Fauna and optional expansion creatures to the biome spawn tables.
- [x] Report registered species by mod namespace and MobCategory in `/prehistoric diagnose`.
- [ ] Verify actual species rotation and population density in a fresh full-modpack world; measure server TPS under prolonged high density.

## 1.10.12 — Biome and aquatic spawn corrections
- [x] Raise Yutyrannus and its cold-formation companion species in snowy biomes.
- [x] Permit natural land spawns through a thin natural snow layer when supported by natural sturdy ground.
- [x] Place Purussaurus / Alligator / Caiman in actual water in rivers and wetlands.
- [x] Keep Megalodon / Livyatan ocean-only with deep-water placement; restrict Dunkleosteus to cold ocean and Jaekelopterus to non-cold ocean.
- [x] Reduce squid / small-fish pressure and lower shared aquatic mob-category caps.
- [x] Separate land, freshwater and ocean apex territories.
- [x] Exclude decorative skeleton / skull and sentinel entities from wildlife spawn selection.
- [ ] Verify encounters in a fresh world and check TPS with every selected creature mod installed.


## 1.10.19 — Night-hunt integration hardening

- [x] Integrate the separate night-hunter branch into the ecosystem development branch; keep the default `main` branch untouched.
- [x] Trigger the hunting response after one strong noise event or a short build-up of ordinary movement noise.
- [x] Select hunters from the live Field Journal roster, with small predators weighted heavily and apex predators kept extremely rare and solitary.
- [x] Let registered land predators clear only natural leaf blocks directly in front of them during a player pursuit; respect `mobGriefing` and loaded-chunk boundaries.
- [x] Cache journal-based land-predator classification and the candidate pool to reduce repeated work in dense chases.
- [x] Extend `/prehistoric diagnose` with active night-hunt settings, nearby hunter count and candidate counts by threat tier.
- [ ] Verify trigger cadence, foliage clearance and apex rarity in a fresh multiplayer world; measure server performance under high wildlife density.


## 1.10.20 — Night-hunt noise threshold tuning

- [x] Set the fresh-install noise threshold to two points, so one block break / placement / combat event can trigger a hunting response.
- [x] Allow the config threshold to be lowered to one point for a more dangerous survival profile; ordinary movement noise can then trigger a response by itself.
- [x] Keep older config files compatible: a previous value of four remains accepted, while runtime logic safely caps the effective threshold at two.
- [x] Keep combat noise, block changes and sprint noise connected to the same server-side hunting response.
- [ ] Compare real night-hunt cadence at threshold 1 and 2 in a multiplayer world; tune response chance and cooldown from observed results.


## 1.10.21 — Habitat-aware wildlife diversity

- [x] Use curated Field Journal habitat notes as a final compatibility filter for species without a more specific biome rule.
- [x] Cache the journal species map used by biome habitat checks so dense spawn events do not rebuild or repeatedly scan the roster.
- [x] Expand small-bodied wildlife weights for Coelophysis, Megapnosaurus, Kayentavenator, Tanycolagreus, Ornithomimus, Dryosaurus, Psittacosaurus, Incisivosaurus, Beipiaosaurus, Sinosauropteryx and Dodo where those entities are registered.
- [x] Give small flying species and larger flyers their own weights and group sizes (Anurognathus / Anuro, Dimorphodon, Pteranodon and Harpy).
- [x] Keep small insects on their dedicated population path and expose small-fauna / flying / insect roster counts in `/prehistoric diagnose`.
- [x] Tighten several species-specific ranges: Dodo follows coniferous forest habitat, Pteranodon is jungle-weighted, Utahraptor uses open forest as well as plains, and Gigantopithecus stays in forest / jungle.
- [ ] Verify actual species presence in birch forest, dark forest, taiga, jungle, desert, savanna and wetlands; ensure flying mobs use safe source-mod spawn placement.
- [ ] Compare spawn variety and TPS in a fresh multiplayer world with the complete creature-mod set.


## 1.10.22 — Widespread flyers and a richer wildlife roster

- [x] Expand flying-species recognition across registered pterosaur families (Anuro, Dimorphodon, Pteranodon, Pterodaustro, Harpy and matching expansion species discovered by registry path).
- [x] Allow confirmed flyers across the major Overworld land habitat families: forests, jungles, plains, savannas, deserts, mountains, cold land, wetlands, river valleys and coasts; keep them out of open-ocean spawn pools.
- [x] Apply a minimum per-species flyer weight target to both original source-mod spawn entries and additional registered species, respecting the existing 240 per-entry ceiling and normal mob caps.
- [x] Increase flyer group sizes where appropriate while keeping apex / large specialist flyers in small groups.
- [x] Keep flightless Phorusrhacidae / terror birds classified as ground hunters rather than aerial wildlife.
- [x] Broaden small terrestrial dinosaur habitats so compact species rotate through more than forest edges without changing Dodo's conifer-forest preference.
- [x] Include registered safe Alex's Mobs wildlife in the population director; continue excluding MONSTER-category / known hostile entities, MISC entities and ordinary small fish.
- [x] Label newly discovered pterosaur-like entities as flying wildlife in the Field Journal and report the safe Alex's Mobs roster count in `/prehistoric diagnose`.
- [x] Preserve dynamic registry discovery, loaded-biome checks, natural mob caps and the existing safe ground / water spawn placement rules.
- [ ] Verify actual flight AI, spawn rates and the new species rotation in every major Overworld biome with the complete creature-mod set.
- [ ] Verify that Alex's Mobs passive wildlife does not crowd out prehistoric species; measure TPS and multiplayer behaviour in a fresh world.
- [ ] Check that no new species appear in the wrong dimension or outside their source-mod natural spawn conditions.


## 1.10.23 — Body-size food web and smarter prey selection

- [x] Add one shared, bounded body-size profile derived from live entity width, height and maximum health; no per-mod hard-coded entity IDs are required.
- [x] Use the same body-size tiers for field-harvest yield and carcass food-resource units.
- [x] Make lone predators avoid prey above their physical size tier; nearby packs can challenge prey one size tier larger and apex predators retain a wider prey range.
- [x] Improve target scoring to prefer manageable prey while retaining distance, threat, health and ambush-opportunity factors.
- [x] Expand carcass scavenging eligibility to catalogue species labelled as dangerous as well as explicitly labelled predators.
- [x] Preserve existing food-web persistence, carcass decay, loaded-chunk limits, hunting permits and vanilla/source-mod movement / attack goals.
- [ ] Verify body tiers against tiny prey, common farm animals, medium dinosaurs, large herbivores and apex species in the complete modpack.
- [ ] Observe lone and pack hunters over multiple in-game days; confirm that predators neither ignore all medium prey nor repeatedly target oversized herds.
- [ ] Check carcass feeding, skill bonuses, knife harvesting, loot stacking and multiplayer performance.


## 1.10.24 — Proactive herd awareness and family defence

- [x] Add low-frequency line-of-sight predator awareness so eligible herds can react before the first animal is bitten.
- [x] Propagate one alarm through a nearby same-species group; staggered scans and per-entity cooldowns prevent repeated alarm spam.
- [x] Let up to two adults move to the threat-facing side of the nearest juvenile when a predator is detected near the group.
- [x] Keep other herd members fleeing, then allow the existing cohesion goal to pull the group back together after the danger passes.
- [x] Scale escape duration and movement speed, plus adult defence duration, with the detected predator's journal threat tier.
- [x] Extend herd recognition to additional low-threat herbivore / herd / animal entries discovered in the Field Journal for the four supported prehistoric namespaces.
- [x] Extend predator recognition to journal-labelled dangerous / aggressive species, while retaining the curated registry roster.
- [x] Give threat awareness a separate strict per-dimension scan budget so it cannot starve the existing water, grazing and seasonal migration searches.
- [x] Cache dynamic herd / predator classification by registry ID; retain loaded-chunk and line-of-sight checks.
- [ ] Verify predator approach detection ranges and false-alarm rate around mixed herds in a complete modpack.
- [ ] Test adult protection with babies, fleeing speed for low / high threat hunters, and regrouping after the predator leaves.
- [ ] Measure scan frequency and server TPS with dense populations and multiple players in multiplayer.

## 1.10.25 — Prey awareness and expanded meat ecology

- [x] Integrate the unique-meat branch without losing the shared physical body-size profile or the 1.10.24 herd work.
- [x] Add 17 species-specific raw meats and matching smoked cuts, plus insect, juvenile, rare-species and prime-delicacy meat.
- [x] Add campfire and smoker recipes, 32×32 raw / smoked icons, and Russian / English item names.
- [x] Preserve freshness, nutrition reduction, spoilage effects and camp-cache pause behaviour for the new items.
- [x] Localise all dynamic meat tooltips and correct Russian species-name grammar.
- [x] Let solitary non-herd prey notice nearby visible predators and flee before their first hit.
- [x] Keep herd species on the existing coordinated alarm / family-defence system to avoid duplicate flee controllers.
- [x] Use a strict per-dimension awareness scan budget and staggered per-mob cooldowns.
- [x] Count only active adults as pack support, so juveniles and disabled mobs do not make a predator pack unrealistically stronger.
- [ ] Playtest every species-specific meat drop, smoking recipe, freshness decay and cache save / reload in a full modpack.
- [ ] Verify non-herd prey flee before contact, herds still alarm together, and no movement-goal conflicts occur.
- [ ] Measure server TPS with dense populations and multiple players; tune awareness radius and scan budget from observed results.

## 1.10.27 — Biome spawn restoration and visible tracking

- [x] Diagnose the severe population imbalance: 85% of large-herbivore natural spawn attempts were being cancelled after selection.
- [x] Remove the arbitrary large-herbivore cancellation; retain natural mob caps, habitat rules and spawn-placement checks.
- [x] Stop multiplying all passive Alex's Mobs land entries by the prehistoric 18x profile; preserve their own native biome tables.
- [x] Keep selected aquatic Alex's Mobs species in the expansion pool, including Caiman, while excluding hostile monsters.
- [x] Lower small insect / fly spawn weights so they do not crowd out large prehistoric wildlife.
- [x] Add tag-aware Badlands / mesa / arid biome recognition, including modded biomes that do not use vanilla biome path names.
- [x] Add weighted arid habitat targets for Megalania, Carnotaurus, Velociraptor, Protoceratops, Pinacosaurus, Udanoceratops and Spinosaurus.
- [x] Allow Spinosaurus in rivers / arid regions in addition to swamp habitat.
- [x] Increase forest and savanna targets for Triceratops, Ankylosaurus, Stegosaurus, hadrosaurs and other large herbivores.
- [x] Raise the legacy Balanced density multiplier from 1x to 4x (Abundant 8x; Very Abundant remains 18x).
- [x] Cap boosted source-mod species weights at 240, matching dynamically added species and preventing a single entry from dominating the spawn pool.
- [x] Cache computed biome/category spawn pools to reduce repeated roster scans during natural spawn attempts.
- [x] Disable natural Hippocampus spawns without affecting spawn eggs / commands.
- [x] Import the 1.10.26 tracking decals and increase contrast / age persistence for hoof, predator and blood spoor.
- [x] Expand `/prehistoric diagnose` with biome profile and current habitat-boost summary.
- [ ] Verify dense land populations in desert, Badlands, savanna and forest after natural mob-cap turnover.
- [ ] Verify Caiman / alligator / Brachychampsa / Calsoyasuchus in rivers and confirm no Hippocampus natural spawns.
- [ ] Measure server TPS with the new cached spawn pools and dense populations; check that Alex's Mobs passive land wildlife no longer crowds out prehistoric species.
- [ ] Confirm track visibility under low / fancy particle settings and in multiplayer.

## 1.10.29 — Six-tier wildlife distribution across the Overworld

- [x] Add a secondary low-weight roaming pool for land species outside their primary biome, so a biome is not left without an entire wildlife size / guild tier when source-mod spawn tables are narrow.
- [x] Provide separate small / medium / large herbivore and small / medium / large predator weights.
- [x] Keep primary habitat weights stronger than secondary roaming weights; preserve desert, savanna, forest, cold, specialist and river preferences.
- [x] Keep aquatic / marine species, flyers, insects, apex specialists and true habitat specialists out of the land-roamer pool.
- [x] Expand compact wildlife and small-predator registry-path recognition for optional prehistoric creature mods.
- [x] Increase regular pack / medium-predator augmentation and remove the remaining 15% large-herbivore weight penalty.
- [x] Restrict Population Director additions to the Overworld; retain source-mod spawn placement checks and natural mob caps.
- [x] Add six-tier counts to `/prehistoric diagnose` so biome candidate variety can be measured instead of guessed.
- [x] Integrate the Prehistoric Fauna retaliation null-target guard from the 1.10.28 side branch.
- [ ] Verify all six land tiers appear in forest, plains, savanna, desert / Badlands, taiga / snowy land and suitable mountain biomes.
- [ ] Verify large hunters remain rarer than medium / small predators and apex hunters remain rare and solitary.
- [ ] Check that aquatic species remain in water-only habitats and no land roamers are added to oceans, caves, the Nether or the End.
- [ ] Measure TPS and entity counts in a new world and in already-generated terrain; adjust secondary weights only from observed population results.

## 1.10.30 — Crash compatibility hardening

- [x] Re-check the supplied Prehistoric Fauna 2.3.3 Dilong crash: `DinosaurHurtByTargetGoal.start()` dereferenced inherited `targetMob.getUUID()` after the target could be rejected / cleared.
- [x] Keep the targeted null guard immediately before the unsafe getUUID call; valid retaliation targets continue through the original Prehistoric Fauna logic.
- [x] Make the optional mixin injection `require = 0`, so a future Prehistoric Fauna release that changes the exact bytecode callsite cannot crash mixin application solely because the guard target moved.
- [x] Verify the mixin is listed in `prehistoric_survival.mixins.json` and the optional target uses `@Pseudo`.
- [x] Re-check the older Forge potential-spawn crash: current `PopulationDirector.onPotentialSpawns` copies Forge's read-only spawn list into an `ArrayList` and does not call `removeIf` on the event list.
- [x] Preserve the 1.10.29 ecosystem and six-tier spawn work; no broad AI disable or spawn-system rollback.
- [ ] Runtime regression-test Prehistoric Fauna 2.3.3: provoke a Dilong retaliation where target policy rejects / clears the target; confirm the server continues ticking and valid retaliation still works.
- [ ] Runtime-test the first natural spawn cycle with the full modpack to verify no immutable-list mutation / world-tick crash.
- [ ] Review any new crash report separately; CI success is not a blanket guarantee against unrelated mod conflicts.

## 1.10.31 — TargetGoal accessor startup hotfix

- [x] Diagnose the 1.10.30 startup crash: `@Shadow targetMob` was aimed at Prehistoric Fauna's subclass while the field is declared in Minecraft's `TargetGoal` superclass.
- [x] Replace inherited-field shadowing with a dedicated `TargetGoalAccessor` mixin targeting the declaring class.
- [x] Register the accessor and keep the null-retaliation guard narrowly scoped to Prehistoric Fauna's goal.
- [x] Preserve the Forge potential-spawn defensive-copy fix and the current six-tier ecology.
- [x] GitHub Actions push and PR builds passed; packaged JAR contains both mixins and the config entries parse correctly.
- [ ] Launch the complete Forge 47.4.23 + Prehistoric Fauna 2.3.3 modpack and confirm startup reaches the title screen.
- [ ] Reproduce the original Dilong retaliation null-target edge case in-game.

## 1.10.32 — Sleeping predator retaliation crash fix

- [x] Diagnose the second Dilong crash: 1.10.31 mixin was present but its @Pseudo injection could silently miss the deobfuscated start/getUUID callsite.
- [x] Target the exact runtime SRG names recorded in the user's Forge log and require one injection match.
- [x] Keep TargetGoalAccessor for inherited targetMob access.
- [x] Allow attacked resting predators to retaliate against players while retaining the rest restriction against proactive wildlife hunting.
- [ ] Verify push/PR builds and inspect the final JAR metadata.
- [ ] Runtime-test hit/wake/retaliation of a resting Dilong in Forge 47.4.23 + Prehistoric Fauna 2.3.3.


## 1.10.35 — Predator tiers, warning growls and tracking polish

- Expand the secondary land-predator roster so small, medium and large terrestrial hunters can appear across warm Overworld land biomes; retain cold and aquatic habitat specialists.
- Give T. rex a low-weight warm-land fallback and stronger dedicated forest / plains weighting while preserving solitary, rare-apex behavior.
- Increase predator selection pressure in forests and grasslands, including Dilophosaurus, Coelophysis, Megapnosaurus, Ceratosaurus, Sinraptor, Austroraptor, Hwachavenator and Majunga.
- Reclassify tracked predators from the journal's ecological role rather than a threat-score threshold. Lower-threat PF predators now receive territory tracking and player-acquisition behavior.
- Raise player awareness ranges by predator threat tier and add rate-limited proximity growl cues that do not identify the species.
- Increase the number and distance of visible footprint particles so spoor is easier to notice and follow.
- Slightly reduce non-Megalodon aquatic spawn pressure; Megalodon selection weight is explicitly unchanged.
- Runtime verification remains pending; build and asset validation are required before release.

## 1.10.36 — Jungle predators, crocodilian wetlands and expedition camps

### Implemented in code
- [x] Expand journal-aware predator classification with additional theropod registry-name families (Baryonyx, Suchomimus, Irritator, Guanlong, Monolophosaurus, Acrocanthosaurus, Concavenator, Gorgosaurus and Tyrannotitan).
- [x] Raise small / medium terrestrial predator weights in plains and provide a dedicated jungle weight ladder rather than relying only on source-mod defaults.
- [x] Resolve crocodilians by registry path across optional creature mods: alligator, caiman, crocodile, gharial and gator variants no longer depend on a single namespace being hard-coded.
- [x] Add jungle + wetland + river habitat matching for crocodilians; keep them out of cold land and arid regions.
- [x] Strengthen crocodilian selection in primary jungle / wetland habitats while applying a roster density factor so a large optional crocodile pack does not overwhelm the shared creature cap.
- [x] Give mangrove caimans larger natural group sizes (3–5) and stronger selection than ordinary river caimans.
- [x] Discover Titanoboa by registry path, classify it as a rare high-threat land predator, keep its preferred habitat to jungles / wet tropical lowlands, and retain solitary group size.
- [x] Register optional crocodilian and Titanoboa land-placement compatibility without forcing spawns; shoreline reptiles require nearby water and natural exposed ground.
- [x] Add comfortable-camp progression: players resting on the ground at a prepared camp contribute to a shared 12,000-tick team objective.
- [x] Make a comfortable camp provide a modest stamina recovery bonus and reduce hydration drain while the player is resting there.
- [x] Correct Camp Cache ageing to 0.25× carried-food rate (four times slower) instead of refreshing spoilage timestamps without adding age.
- [x] Update the Field Journal guide with hunting, permit, tracking, hydration, camp setup and preservation instructions.
- [x] Discover supported Not Enough Dinosaurs land species by registry path even when its namespace differs: Dimetrodon, Irritator, Guanlong, Nigersaurus, Edmontonia, Ajnabia, Oviraptor, Tapejara, Protoceratops and Shunosaurus.
- [x] Classify new NED herbivores as herd wildlife, Dimetrodon / Irritator / Guanlong as dangerous hunters, and Spinosaurus as a semi-aquatic predator; apply suitable swamp / jungle / open-land habitat rules.
- [x] Keep crocodilian groups from being cancelled by apex-territory separation; optional crocodiles may form local groups, while Titanoboa and other apex threats retain rare / solitary treatment.
- [x] Include registry-path matched optional creatures in /prehistoric diagnose so their nearby counts are not hidden by unfamiliar namespaces.
- [x] Store the camp-cache ageing multiplier in item NBT so tooltips and actual freshness show the same quarter-speed rate; clear the marker when food leaves storage.
- [x] Update optional dependency documentation for ProjectGator and Not Enough Dinosaurs.

### Runtime checks still required
- [ ] Launch Forge 47.4.23 with the actual installed creature-mod set and confirm startup / registry registration.
- [ ] Confirm ProjectGator crocodilians and Alex's Mobs Caiman spawn near water in jungle / swamp / mangrove, with visibly higher Caiman groups in mangrove.
- [ ] Confirm Titanoboa appears rarely in jungle when its source mod is installed, and does not appear in dry plains or oceans.
- [ ] Check that new predator categories enter the Field Journal, can be tracked, and use the expected hunting permits.
- [ ] Rest at a prepared camp and verify the HUD needs, stamina regeneration and shared camp objective progress; test two-player reward delivery and save / reload.
- [ ] Put raw meat in a Camp Cache and confirm it loses freshness at one-quarter carried-food speed; move it back to inventory and verify normal ageing resumes.
- [ ] Use /prehistoric diagnose in jungle, mangrove swamp, ordinary swamp, river and plains; check candidate counts and actual entity caps.
- [ ] Measure server TPS and inspect latest.log with the full modpack. CI compilation alone does not certify third-party AI or real natural-spawn frequency.

### Design guardrails
- Natural spawn tables and placement checks remain in use. No forced entity spawning, mob-cap bypass or chunk loading was introduced.
- Optional creature mods remain optional; integrations are resolved from registered entity IDs at runtime.
- main remains untouched. This milestone is a proposal for the active feature line until its build and playtest are reviewed.


## 1.10.37 — Primitive foraging and tool-gated woodcutting

- [x] Add lightweight pebble and fallen-branch patches that can be gathered directly from the ground.
- [x] Add flint pebbles, dry branches and knapped flint as the first resource chain.
- [x] Add a flint hatchet and a sturdier stone hatchet with vanilla-like axe behavior.
- [x] Block survival-mode log breaking unless the player holds the dedicated flint or stone hatchet; leave creative / spectator modes unchanged.
- [x] Add static, non-colliding, no-block-entity forage patches with natural-ground support checks.
- [x] Add new-chunk Overworld placement through bounded placed features and a Forge biome modifier.
- [x] Preserve the latest ecosystem and size-aware animal spoor from the active development line.
- [ ] Verify gathering, recipes, durability and log-breaking with empty hand, vanilla axe, sword, flint hatchet and stone hatchet.
- [ ] Verify patch density in forests, plains, taiga, savanna, jungle and wetland biomes; measure TPS in multiplayer.
- [ ] Confirm existing chunks are unchanged and newly generated chunks receive the resource patches.


## 1.17.0 — Field butchery and physical carcasses

- [x] Reuse the existing body-size profile and carcass SavedData rather than creating a second corpse / ecology system.
- [x] Add a low-profile visible carcass marker for eligible grounded land animals; never replace non-air terrain, plants, liquids or player structures.
- [x] Route safe land carcass kills away from instant meat / hide / bone drops so the same resources are not duplicated.
- [x] Add three-stage Field Knife interaction: meat, hide, then bones and sinew.
- [x] Keep scavengers and player butchery on the same diminishing meat pool; predators cannot eat the meat and leave the full player yield untouched.
- [x] Preserve carcass age on newly collected meat so freshness and food quality do not reset at harvest.
- [x] Add original carcass hide / flesh / bone pixel textures, separate size / stage models, and animal sinew crafting.
- [ ] Playtest small / medium / large species, juveniles, safe placement, underwater / flying fallback, carcass saving / decay, scavenger competition, and multiplayer.
- [ ] Inspect the final carcass models in-game and tune their height / readability if needed.

### Design guardrails
- Existing hunting permits, species-specific meat, smoking, food freshness, trophies and native creature AI remain authoritative.
- Unsafe / unsupported death positions retain the existing immediate-drop harvesting path.
- No extra corpse entities, chunk forcing, global scans or unbounded per-tick searches are introduced.


## 1.18.0 — Living Camp

- [x] Add a craftable Expedition Hearth with three persistent upgrade tiers and inventory-cost progression.
- [x] Report local workstations, storage and defenses when inspecting the camp core.
- [x] Apply balanced tier-based recovery bonuses while resting at a comfortable camp; retain existing hydration / stamina / temperature systems.
- [x] Add two Camp Cache insulation upgrades (25% -> 18% -> 12% spoilage rate), persist cache tier, and preserve the old rate up to the exact upgrade moment.
- [x] Connect successful noise-triggered night-hunt spawns near upgraded hearths to camp-raid warnings; alarm posts ring and watchtowers provide the strongest warning.
- [x] Extend scarecrow protection radius by two blocks per hearth tier; retain threat filtering and spiked-barricade damage.
- [x] Add original 16x16 pixel textures, four block model tiers, blockstate, item model, crafting recipe and RU / EN text.
- [ ] Playtest each hearth cost tier and persistence after break / pickup / replace; verify cache ageing at 25 / 18 / 12% across save / reload and after extraction.
- [ ] Test station and defense detection with all existing camp blocks, scarecrow radius tiers, alarm sound range and watchtower messages in multiplayer.
- [ ] Observe multiple night hunts near a tiered camp and confirm the warning remains rate-limited without suppressing ordinary hunts elsewhere.

### Design guardrails
- Existing camps without a hearth keep their former comfort behavior. The new core adds progression but does not make old shelters invalid.
- Camp raids use the existing bounded night-hunt response. No extra forced-spawn loop, global entity scan or chunk loading is introduced.
- Existing Camp Cache items and NBT remain compatible; old caches load as insulation tier 0.


## 1.19.0 — Survival Overhaul

- [x] Add a four-piece repairable Fur Clothing set with crafting recipes, item icons and two armour-layer textures.
- [x] Integrate dry / wet fur insulation into the existing server-authoritative body-temperature calculation; keep leather insulation intact.
- [x] Add persistent Heat Exposure with gradual warning, additional hydration pressure and non-lethal early consequences; cool down in water, rain and cooler conditions.
- [x] Add an Antiseptic Dressing crafted from a Bandage and Field Poultice.
- [x] Add targeted wound-infection treatment so the dressing does not erase an independent stomach infection.
- [x] Preserve existing player NBT and older injury / illness timers.
- [ ] Playtest fur armour visuals, repair, durability, and warmth across frozen, temperate, rainy and hot biomes.
- [ ] Verify hot-weather exposure cadence, recovery in water / rain / shade, hydration balance and config-off behavior.
- [ ] Verify antiseptic dressing with bleeding only, wound infection only, both together, stomach illness only, and multiplayer.

### Design guardrails
- Fur clothing offers insulation, not full immunity to temperature or weather.
- Heat exposure is gradual and recoverable; no instant biome-entry damage or random heat injury.
- Wound treatment is selective and must not silently clear unrelated infection timers.


## 1.19.1 — Bedroll and accessible hearth fix

- [x] Override BedBlock's special animated render shape so the custom bedroll foot/head JSON models render normally.
- [x] Use a dedicated rolled-bedroll item icon and generated item model for inventory and both hands.
- [x] Replace all four block maps with new 16x16 pixel textures for quilt, canvas, leather and pillow.
- [x] Replace the unreachable vanilla campfire ingredient in the hearth recipe with the mod's obtainable primitive campfire base.
- [x] Show shelter, fire, comfort and drying rack state in the hearth status display.
- [ ] Test the sleeping mat in all four orientations, its two parts, night / storm sleep and both hand views.
- [ ] Test hearth recipe in recipe book / JEI and craft from primitive campfire base materials.
- [ ] Verify camp hearth status with open/covered shelters, lit/unlit fires, drying rack and all upgrade levels.

## 1.24.0 — Expedition Waypoints and surveyed locations

- [x] Record the exact block coordinates (X/Y/Z) and dimension when a player first surveys a biome with a Field Survey Stake.
- [x] Keep the existing per-player unique-biome list authoritative; a biome still rewards research only once per player.
- [x] Store waypoint records in a separate persistent NBT list so older `SurveyedBiomes` string entries remain compatible and are never reset.
- [x] Add a dedicated immutable waypoint record to the field-journal snapshot and synchronize it with journal protocol 8.
- [x] Bound waypoint packet transfer to 256 records and validate non-negative decoded list sizes.
- [x] Display the original survey coordinates and dimension in the Biomes atlas. Old discoveries without a recorded point remain visible with an honest legacy label.
- [ ] In-game test markers in Overworld, Nether and End; verify the biome ID and saved dimension match the actual stake position.
- [ ] Confirm coordinate entries persist through death, logout / login, world save / reload and dedicated-server restart.
- [ ] Verify a player's second survey attempt in the same biome does not overwrite the original waypoint or award repeat XP.
- [ ] Test multiplayer so each player sees their own first survey point and shared expedition totals remain unchanged.
- [ ] Check the atlas card text at low GUI scales and with long modded dimension IDs.

### Design guardrails
- No chunks are loaded or scanned to record a waypoint; the stake's own loaded block position is the only source.
- No existing biome survey, shared expedition count, reward threshold or generated terrain is changed.
- Old saves without waypoint records continue to load; they show the biome but cannot reconstruct a historical coordinate.
- Keep the 1.23.0 Biome Atlas and the 1.22.0 Survey Network as stacked parents; `main` remains untouched.


## 1.25.0 — Field waypoint navigation

- [x] Make biome atlas entries selectable by clicking their cards; selected waypoint receives a clear visual highlight.
- [x] Show live horizontal distance from the player's current position to the selected waypoint, recalculated while the journal is open.
- [x] Show an eight-point compass bearing (N / NE / E / SE / S / SW / W / NW) for same-dimension waypoints.
- [x] Handle cross-dimension targets honestly: identify the destination dimension and saved coordinates instead of displaying a misleading local bearing.
- [x] Keep legacy discoveries selectable but explain that navigation is unavailable when historical coordinates were never recorded.
- [x] Preserve existing waypoint storage, survey rewards, journal protocol 8 and save compatibility; no teleportation or chunk loading.
- [ ] Runtime-test bearing and distance while moving in all four quadrants; confirm the target direction updates smoothly.
- [ ] Verify cross-dimension and legacy entries, long coordinate values, low GUI scales and multiplayer client-side rendering.
- [ ] Confirm selecting / deselecting cards and switching atlas pages does not alter saved waypoint data.

### Design guardrails
- Navigation is informational only: it never teleports players, changes blocks, loads chunks or sends extra server requests.
- Distances are horizontal X/Z distances, rounded to the nearest block; compass direction is world-relative.
- The server's first-survey waypoint remains the sole authoritative target; no client-side edits to persistent data are made.
- Keep this feature on top of the 1.24.0 waypoint branch; `main` remains untouched.


## 1.26.0 — Predator scent and field camouflage

- [x] Add server-authoritative scent accumulation from carried raw meat, bleeding and sprinting.
- [x] Let crouching and rain reduce scent; swimming completely washes away the scent trail.
- [x] Let nearby catalogued predators occasionally acquire a strong-scent player without requiring direct line of sight; keep checks bounded to a local loaded-entity AABB and rate-limit each predator.
- [x] Add temporary mud camouflage: right-click with a Mud block in the air to reduce scent for five minutes; entering water washes the mask away.
- [x] Explain the mud-mask interaction in the vanilla Mud tooltip and add Russian / English feedback messages.
- [x] Connect the scent mechanic to the existing raw-meat warning tooltip and add a dedicated Field Journal guide section.
- [x] Make tracking skill progression meaningful: early trackers identify broad animal groups, experienced trackers identify exact species, and previously catalogued species remain recognizable.
- [x] Keep existing track storage, territory records, predator AI goals and player journal NBT compatible.
- [ ] Playtest raw meat stacks, vanilla raw food, bleeding, sprinting, crouching, rain, water and mud-mask duration / removal.
- [ ] Verify predators investigate scent without repeated target flicker, excessive group aggro or targeting creative / spectator players.
- [ ] Test tracking identification at levels 1, 2 and 3, including species already discovered in the journal.
- [ ] Run dedicated-server multiplayer and performance checks with dense wildlife populations.

### Design guardrails
- Scent is an additional predator-awareness cue, not a replacement for native vision, hearing or existing hunting goals.
- Mud camouflage is temporary and not absolute: carrying a large amount of raw meat can partially overcome it.
- No global entity scans, chunk tickets, forced chunk loads or persistent world-block changes are introduced.
- Keep this release on top of the 1.25.0 waypoint-navigation branch; `main` remains untouched.


## 1.27.0 — Carcass scent and scavenger ecology

- [x] Increase the maximum local scavenger detection envelope while keeping searches bounded to loaded carcass records.
- [x] Make detection range depend on carcass size, remaining meat and freshness: large, fresh carcasses are easier to smell than small or depleted remains.
- [x] Let rain and thunderstorms suppress carcass scent, so weather changes scavenging behaviour without changing world blocks.
- [x] Recognise English ecological role labels (predator / carnivore / dangerous) as well as Russian journal groups when installing scavenging behaviour.
- [x] Preserve server-authoritative carcass resources, native navigation, existing decay and field-dressing stages.
- [ ] Verify actual scavenger arrival distance, rain suppression, pathfinding and dedicated-server performance in a full modpack world.

### 1.27.0 implementation notes
Carcass searches remain staggered and rate-limited per mob. Each candidate is checked against its own effective scent radius; no world-wide entity scan, chunk ticket, forced chunk load or block mutation is introduced. The maximum scavenger envelope is 42 blocks, and ordinary catalogue predators use a smaller base radius. Freshness and remaining meat scale the radius; rain and thunderstorms reduce it. Existing carcass SavedData format is unchanged.


## 1.28.0 — Carcass competition and herd warning

- [x] Add a short-lived exclusive feeding claim to each carcass so nearby scavengers do not all feed at the same time.
- [x] Let a clearly more dominant animal (species threat plus body size) displace a weaker claimant; equal rivals wait for the lease to expire.
- [x] Refresh claims while an animal follows a valid loaded-only path and release them when it abandons the feeding goal.
- [x] Keep claims runtime-only and out of SavedData so no abandoned owner lock survives a world restart.
- [x] When a recognized predator feeds, alert up to two nearby visible herbivore herd species; reuse existing panic, juvenile protection and regrouping goals.
- [x] Recognise English and Russian ecological role labels in herd / predator classification.
- [x] Keep feeding, carcass decay, player butchery, native movement / combat AI and SavedData schema compatible.
- [ ] Playtest dominance takeovers, equal-rank waiting, carcass depletion, rain / scent interaction and herd flee / guardian response.
- [ ] Verify dense-population performance and multiplayer behaviour on a dedicated server.

### 1.28.0 implementation notes
Feeding priority is calculated from journal threat rating and physical body width; takeover requires a clear score advantage. Each lease lasts 100 ticks and is refreshed by the active goal. Only the current claimant may consume a carcass unit. Abandoned / dead claimants release naturally through lease expiry, and claims are not serialized. A predator feeding visit scans a single 16-block local volume, filters to visible herds, alerts at most two distinct species groups and applies a 240-tick per-predator cooldown. No chunk forcing, global scans or direct third-party goal replacement is introduced.


## 1.29.0 — Herd defence tactics and safer prey selection

- [x] Place up to two adult herd guardians in distinct threat-facing positions around a threatened juvenile instead of sending both adults to the same block.
- [x] Use a centre guard for a single adult and a two-sided defensive arc when two adults are available.
- [x] Reuse the existing server-side parent defence movement and per-species alarm system; no attack / retaliation goal replaces source-mod AI.
- [x] Make predators account for nearby adult guardians when scoring juvenile prey: lone hunters strongly prefer unguarded young, while coordinated packs may still accept the extra risk.
- [x] Keep group-member counts from triggering additional scans; reuse the single local same-species result for group pressure and guardian counts.
- [x] Prefer actively bleeding herd prey slightly more, using its existing tracking / injury timer without applying extra damage or forcing movement.
- [x] Recognise English and Russian predator, pack and aquatic role labels in predator prey classification.
- [x] Preserve existing entity NBT keys, carcass competition, herd alarms and native source-mod combat AI.
- [ ] Playtest one / two parent guardians, path collisions, tight terrain fallback, lone hunters vs pack hunters and injured prey selection.
- [ ] Verify dense herd CPU cost, save / reload during defence, multiplayer and all optional-creature combinations on a dedicated server.

### 1.29.0 implementation notes
Guardian formation uses two transient integer tags alongside the existing defence coordinates. A single adult guards the centre line; when two adults are available they move to separate flanks 1.55 blocks apart, 2.8 blocks ahead of the juvenile toward the threat. Destination checks remain loaded-chunk-only and preserve the existing safe fallback to the juvenile's position. Predator scoring reuses the already-collected nearby same-species list: lone hunters receive a larger score penalty for a juvenile with adult companions than pack hunters do. Bleeding only changes target priority; it does not inflict damage or alter the spoor timer. No new SavedData schema or network packets are introduced.

## 1.30.0 — Predator hunting tactics and failed-pursuit recovery

- [x] Give predators a stronger preference for prey that has not yet detected them, rewarding a clean ambush opening without teleporting animals or replacing native movement / attack goals.
- [x] Apply the existing bleeding-spoor priority to all eligible prey, not only species classified as herd animals.
- [x] Re-check prey size and threat compatibility while a hunt is in progress; a lone hunter can abandon a target that is no longer reasonable after its pack disperses.
- [x] Retain bounded target memory after line of sight is broken, but abandon hunts that exceed the memory range, lose sight for too long, make no meaningful progress at long range, or exceed the maximum pursuit window.
- [x] Add a short recovery delay after a failed hunt and temporarily avoid reacquiring the exact same prey entity.
- [x] Preserve the separate longer rest period after a successful kill, player self-defence, source-mod navigation / combat goals, and transient pack coordination.
- [ ] Playtest ambush target preference, pack dispersal, prey escaping behind terrain, stalled pathfinding, repeat-target avoidance and kill-rest timing.
- [ ] Verify lone / pack hunters, aquatic hunters, juvenile protection and high-density wildlife on a dedicated server.

### 1.30.0 implementation notes
The new logic is confined to the existing predator target-selection goal and prey score. It does not force crouching, teleport, change movement speed, replace native pathfinding, or override creature-mod attacks. Pursuit checks reuse the same threat / body-size rules; a local pack count is refreshed every 20 ticks. Failed hunts apply a 100–179 tick retry delay and a 300-tick same-prey avoidance marker. Successful kills continue to use the existing threat-scaled rest timer. Spatial searches remain local to the predator's loaded entity area.

## 1.31.0 — Coordinated pack hunting and flanking

- [x] Preserve the existing pack alert size: up to four same-species companions can join the original hunter on one valid prey target.
- [x] Assign two nearby supporters distinct left / right flank roles; remaining supporters use their creature mod's normal approach.
- [x] Add a bounded land-only flank approach that uses the leader-to-prey direction to select opposite sides of the target.
- [x] Recalculate flank paths every 10 ticks, try small angle alternatives around blocked terrain, and accept only safe positions in already-loaded chunks.
- [x] Yield movement as soon as the flanker enters a size-scaled striking distance so native attack goals regain control.
- [x] Fall back to the source creature's ordinary pursuit if no flank route can be found; release followers when the leader abandons the shared target.
- [x] Re-check prey risk against the number of pack members actively committed to the same target, rather than counting idle nearby members as support.
- [x] Keep aquatic / marine hunters on their existing movement routines; no custom land flank path is installed for them.
- [ ] Playtest two-sided approach, cramped terrain, elevation changes, route failure fallback, target death, leader loss and pack regrouping.
- [ ] Verify that native bite / attack goals resume promptly at striking distance and that dense pack populations remain performant.

### 1.31.0 implementation notes
The pack leader shares one target with up to four eligible members, as before. The first two supporters receive temporary roles and target / leader UUID markers; their flank goal uses a short local loaded-entity search and checks floor / headroom before pathing. It never places blocks, loads chunks, teleports entities, or changes damage. At melee distance it stops navigation and yields to third-party combat goals. If no safe path is found after three path attempts, the role is released and normal native pursuit continues. Ongoing prey suitability uses the active target-sharing group, so unrelated nearby pack members no longer count as help. No new registry entries, dependencies, packets or world SavedData schema are added.

## 1.32.0 — Expedition campaign, daily field contracts and Tyrannosaurus encounters

- [x] Add a five-chapter personal expedition campaign stored in the existing player journal NBT, with sequential chapter unlocks and global / research XP rewards.
- [x] Make the chapters progress through the existing survival loops: species discovery and track study; biome surveying and long-term survival; fossil recovery and ruin exploration; hunting and specimen restoration; finally, a Tyrannosaurus trophy plus ten surveyed biomes.
- [x] Track unique Tyrannosaur proof from either supported registry ID: Prehistoric Fauna Tyrannosaurus or Unusual Prehistory Rex.
- [x] Add rotating, repeatable field contracts that change with each in-game day: three hunts, three track inspections, or ten minutes of survival. Award global and relevant skill XP once per in-game day.
- [x] Show the active campaign chapter, current objective progress, and today's field contract at the top of the Field Journal's Quests tab.
- [x] Announce a newly rolled in-game-day contract once when it changes; preserve progress across save / reload and return to the same day.
- [x] Raise natural Tyrannosaurus spawn weights in ordinary forests, plains and jungle, improve its warm-land secondary range, and raise its finalization acceptance from 28% to 52%.
- [x] Keep T. rex as a solitary rare apex: single-spawn group, existing territorial separation, natural mob caps, habitat rules and safe placement checks remain active.
- [ ] Runtime-test all five campaign chapter transitions on a fresh and existing player save, including reconnect / save reload and reward delivery.
- [ ] Verify daily contracts roll over only when the in-game day changes, do not double-reward, and work in multiplayer.
- [ ] Measure Tyrannosaurus natural encounter frequency in ordinary forests / plains / warm secondary biomes and verify it remains a rare solitary apex rather than a common spawn.

### 1.32.0 implementation notes
Campaign state and unique Tyrannosaurus trophy IDs are stored in the existing player field-journal NBT, so older saves migrate by defaulting to chapter 1 with all previous discovery / hunt / survey evidence preserved. The final chapter accepts either `prehistoricfauna:tyrannosaurus` or `unusualprehistory:rex`. Daily contract rotation is based on the current Minecraft in-game day, not real-world calendar time. Its three contract types use existing hunt, track-inspection and survival events. Tyrannosaurus remains a natural spawn only; there are no forced spawns, chunk tickets, mob-cap bypasses or command-based injection. Its spawn weight increases are still bounded by current population density profiles and the existing 72-block apex territory separation.

