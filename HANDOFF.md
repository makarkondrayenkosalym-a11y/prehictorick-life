# Prehistoric Survival — handoff

Updated: Stage 0.9.0 — Survival needs foundation.

## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: `feature/ecosystem-foundation`
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify `main`; continue on `feature/ecosystem-foundation` unless the owner explicitly directs otherwise.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## User-approved direction

- Dense fauna in most regions, with realistic neighbouring habitats for each species.
- Herd sizes vary by species; dinosaurs and Alex's Mobs bison belong in the ecosystem.
- Predators appear regularly, apex predators remain rare.
- Species-specific predator AI; dynamic pack sizes; herbivore grazing, drinking, migration, threat response and juvenile defence.
- Sparse modern wildlife (bison, crocodilians and limited small fauna).
- Field journal, bestiary, quests, custom skills, difficult survival and true multiplayer co-op.
- Slow progression: early players study accessible wildlife, craft primitive equipment and establish a camp. Large-animal hunting should require preparation and meaningful progression.

## Current implementation

### 0.9.0 — Survival needs foundation
- Added server-authoritative persistent hydration, stamina and body temperature in `SurvivalNeeds.java`.
- Hydration drains over time and faster during sprinting, heat and fire. Low hydration applies weakness / slowness; extended dehydration at zero health causes periodic starvation damage.
- Sprinting drains stamina; resting restores it. Exhaustion disables sprinting and applies movement / mining penalties.
- Body temperature reacts to biome base temperature, day / night, rain, water, fire, shelter and leather armour. Extreme exposure applies penalties and critical exposure causes periodic damage.
- Added a reusable three-portion `WaterskinItem`: crouch + right-click a source-water block while holding the item to refill; right-click in the air to drink one portion (35 hydration).
- Added client HUD bars for water, stamina and temperature; added a Survival tab in the J-key Field Journal.
- Player needs are saved in persistent NBT, copied on respawn, and synced from server to client.
- Added individual config switches for thirst, stamina and body temperature, plus drain / temperature multipliers.
- Added waterskin recipe and Russian / English translations.

### Previous milestones
- 0.8.0: grazing pauses, water-bank seeking for selected herbivores, shared per-dimension spatial-search budget.
- 0.7.1: server-wide cooperative expedition board and offline contributor rewards.
- 0.7.0: herd cohesion and same-species alarm / flee response.
- 0.6.0: J-key Field Journal, curated bestiary, personal quests and action-based progression.
- Earlier: regional prehistoric spawns, bison supplements, predator targeting, atmosphere, floods and tracks.

## Known limitations

- Survival needs are implemented but still require in-game balance testing. The current thresholds / rates are first-pass values.
- Waterskin water is not yet contaminated; water purification is future work.
- Temperature is a broad biome / exposure model, not a full wind / weather simulation.
- Injuries, bandages, food spoilage, food preservation and quality-based harvesting are not yet implemented.
- Large-animal hunting is not yet gated behind research and equipment; this is the next stage.
- Herd family roles, migration and parent defence remain future work.
- CI compilation does not replace dedicated-server and multiplayer testing.

## Next stage

1.0.x should add injuries / medical items and food preservation as one cohesive survival loop: bleeding / sprains with bandages, meat spoilage, smoking / drying and water purification. Then add primitive hunting progression and gate apex hunts behind equipment, knowledge and camp preparation.

## Per-stage workflow

1. Fetch latest branch and PR HEAD before edits.
2. Do not modify `main` or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and version.
6. Update this HANDOFF.md with current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.


## Verified 0.9.0 build record

- Source commit: `d00da3c286db54920cdc7c5b5b516ad72f9924ae`.
- Push CI run: [50629379920](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50629379920) — SUCCESS.
- Pull-request CI run: [50629386452](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50629386452) — SUCCESS.
- Actions artifact ID: `17367221964`, unexpired when downloaded.
- Extracted JAR: `prehistoric_survival-0.9.0.jar`, 176,392 bytes.
- JAR SHA-256: `59b05adbd7d3088d2582fe31e21a8dc1f7bb7752739ea7a5b678b5007e219ffe`.
- ZIP and JAR integrity checks passed; `META-INF/mods.toml` reports mod version `0.9.0`.
- Verified JAR contains `SurvivalNeeds`, `SurvivalHud`, `WaterskinItem`, `JournalNetwork$NeedsSync`, the expanded `FieldJournalScreen`, and the waterskin recipe.
- CI confirms compilation and packaging. It does NOT certify live thirst balance, HUD placement, body-temperature tuning or dedicated-server gameplay.



## Final branch verification

- Final fully built branch HEAD: `a2761245729e8dbf8cd9ab2e756f018908a7cdad` (includes final HANDOFF / dependency notes; survival source is commit `d00da3c286db54920cdc7c5b5b516ad72f9924ae`).
- Final push CI run: [50629587934](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50629587934) — SUCCESS.
- Final pull-request CI run: [50629593094](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50629593094) — SUCCESS.
- Final push artifact ID: `17367631111`.
- Final downloaded JAR: `prehistoric_survival-0.9.0.jar`, 176,392 bytes.
- Final JAR SHA-256: `bf1396c4f214ed4e6844b1d7eac659d8b9484353a3380dabc7bcc71e21752418`.
- The final ZIP and JAR passed integrity checks; mod metadata reports `0.9.0`.
- The latest handoff-only update after this record does not change Java source or resources; it only keeps this file's verification record current.
