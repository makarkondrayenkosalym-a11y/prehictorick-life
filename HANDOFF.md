# Prehistoric Survival — handoff

Updated: Stage 0.7.1 — cooperative expedition board.

## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: feature/ecosystem-foundation
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify main. Continue on feature/ecosystem-foundation unless the owner explicitly directs otherwise.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## User-approved direction

- Dense fauna in most regions, with realistic neighbouring habitats for each species.
- Herd sizes vary by species; dinosaurs and Alex's Mobs bison belong in the ecosystem.
- Predators appear regularly, apex predators remain rare.
- Species-specific predator AI; dynamic pack sizes; herbivore grazing, drinking, migration, threat response and juvenile defence.
- Sparse modern wildlife (bison, crocodilians and limited small fauna).
- Field journal, bestiary, personal quests, custom skills, difficult survival and true multiplayer co-op.
- Slow progression: early players study accessible wildlife, craft primitive equipment and establish a camp. Large-animal hunting should require preparation and meaningful progression.

## Current implementation

### 0.7.1 — Cooperative expedition board
- Added ExpeditionData SavedData stored in the Overworld, shared by players and dimensions.
- Shared goals: discover 10 unique catalogued species, hunt 5 catalogued creatures, inspect 10 tracks and accumulate 120,000 player-ticks (five player-days).
- Contributors are stored by UUID. Completing a goal schedules XP for each contributor.
- Online contributors receive XP immediately; offline contributors retain pending rewards until their next login.
- Added the fifth Field Journal tab, "Экспедиция", and network synchronisation of its counters and completion flags.
- Personal bestiary, personal quests and skill progress remain in player NBT.

### 0.7.0 — Herd cohesion and alarm response
- Added HerdEcology.java.
- Selected herbivore species and alexsmobs:bison receive a low-priority same-species cohesion goal. Stragglers path toward nearby herd members.
- When a herd member is hurt by an entity, up to ten nearby same-species animals remember the threat position and flee briefly.
- Native creature goals remain intact; no chunks are force-loaded.

### 0.6.0 — Field Journal
- Press J for Bestiary, Quests, Skills and Expedition Guide.
- Per-player discovery, XP, four action-based skill tracks, hunt / tracks / survival stats.
- Species catalogue includes dinosaurs, crocodilians, ocean predators and alexsmobs:bison.
- Bison spawn supplements exist for plains and meadows, alongside Alex's Mobs native spawning.

## Known limitations
- The herd system regroups and propagates alarms; feeding, watering, migration, juvenile family roles and active parent defence remain future work.
- Shared goals are server-wide; player-created parties and party-specific quest boards are not yet implemented.
- Offline contributor rewards are pending until the player next logs in.
- Spawn weights and herd behaviour still require fresh-world and multiplayer playtesting.
- Journal species IDs are curated and need final audit against exact dependency JARs.
- CI compilation does not replace gameplay validation on a dedicated server and in multiplayer.

## Next stage
0.8.x should add grazing/resting and water-seeking with low-frequency decisions that do not pin animals in place, followed by age-aware family groups and parent defence. Add local population budgets before increasing spawn weights further.

## Per-stage workflow
1. Fetch latest branch and PR HEAD before edits.
2. Do not modify main or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and version.
6. Update this HANDOFF.md with current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.

## Verified 0.7.1 build record

- Source commit: `78cf210b30ed40d358096468b2469f476bc91887`.
- Push workflow run: [50626822019](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50626822019) — success.
- Pull Request workflow run: [50626826656](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50626826656) — success.
- Actions artifact ID: `17366191989`, unexpired when downloaded.
- Extracted JAR: `prehistoric_survival-0.7.1.jar`, 152,208 bytes.
- JAR verification: manifest `Implementation-Version: 0.7.1`; `META-INF/mods.toml` version `0.7.1`; contains `ExpeditionData`, `JournalNetwork`, `FieldJournalScreen` and `HerdEcology`.
- Validation covers compilation and packaging. It does not yet certify live gameplay balance, herd behaviour, survival systems or multiplayer performance.
