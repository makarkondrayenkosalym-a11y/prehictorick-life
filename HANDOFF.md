# Prehistoric Survival — handoff

Updated: Stage 0.8.0 — Daily herd routines and ecology performance budget.

## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: `feature/ecosystem-foundation`
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify `main`. Continue on `feature/ecosystem-foundation` unless the owner explicitly directs otherwise.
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

### 0.8.0 — Daily herd routines and ecology performance budget
- Reworked `HerdEcology.java`.
- Selected herbivores and `alexsmobs:bison` occasionally pause on dirt-tagged ground as if grazing; subtle composter particles make the pause visible.
- Periodic water-bank seeking searches for nearby source water and chooses a solid, dry bank block with a reachable navigation path.
- Water searches are skipped while a predator is nearby, the animal has a target, or the herd alarm is active.
- Cohesion and water path searches share a per-dimension budget: no more than three expensive spatial searches can start per game tick.
- Checks are staggered by entity ID and inspect loaded chunks only. No chunk forcing.
- The mod's native movement and combat goals remain installed.

### 0.7.1 — Cooperative expedition board
- Fifth `Экспедиция` tab in the J-key Field Journal.
- Shared server-wide goals for species discoveries, hunts, track inspections and five player-days of survival.
- Contributors are recorded. Completion grants XP to contributors; offline rewards are delivered on next login.
- Personal bestiary, quests and skills remain per-player.

### 0.7.0 — Herd cohesion and alarm response
- Selected herbivores and Alex's Mobs bison receive same-species cohesion.
- When a herd member is hurt, up to ten nearby same-species animals receive an alarm and flee from the remembered threat position.

### 0.6.0 — Field Journal
- Press J for Bestiary, Quests, Skills and Expedition Guide.
- Per-player discovery, XP, four action-based skill tracks, hunt / tracks / survival stats.
- Species catalogue includes dinosaurs, crocodilians, ocean predators and `alexsmobs:bison`.
- Bison spawn supplements exist for plains and meadows, alongside Alex's Mobs native spawning.

## Known limitations

- Grazing is currently a visible idle / particle routine; it does not consume world blocks or restore nutrition.
- Water-seeking is a destination attempt to reach a safe bank. There is no custom thirst meter, drinking animation or water-consumption mechanic yet.
- The per-dimension search budget is conservative but still needs in-game TPS profiling with dense populations.
- The herd system does not yet implement age-aware family groups, migration or active parent defence.
- The cooperative objective board is server-wide rather than player-created parties.
- Spawn weights and actual animal population balance still require a fresh-world test with the full modpack.
- CI compilation does not replace gameplay testing on a dedicated server and with multiple players.

## Next stage

0.9.x should focus on a genuine survival / hunting loop: thirst and temperature integration without duplicate systems, fatigue, moderate injuries and field treatment, food preservation, primitive hunting tools, traps and quality-based harvesting. Crucially, large-animal hunts must be gated behind research, equipment and preparation so a new player cannot casually hunt a tyrannosaur.

## Per-stage workflow

1. Fetch latest branch and PR HEAD before edits.
2. Do not modify `main` or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and version.
6. Update this HANDOFF.md with current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.


## Verified 0.8.0 build record

- Source commit: `e5dbf263a748e8d497dadea3e10c2b273f8c81a8`.
- Push CI run: [50627538144](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50627538144) — success.
- Pull-request CI run: [50627543705](https://github.com/makarkondrayenkosalym-a11c/prehictorick-life/actions/runs/50627543705) — success.
- Push artifact ID: `17366632336`; PR artifact ID: `17366712189`; both were unexpired at verification.
- Extracted JAR: `prehistoric_survival-0.8.0.jar`, 160,571 bytes.
- JAR SHA-256: `22990ce0ceae9d6cd566b6431672f2ac6f2116dc8dc3d3e1340aa0bf9de4b48c`.
- JAR ZIP integrity passed; manifest and `META-INF/mods.toml` both report version `0.8.0`.
- JAR contains `HerdWaterSeekGoal`, `HerdGrazingGoal`, `HerdCohesionGoal`, `HerdPanicGoal`, Field Journal and Expedition Data classes, plus the bison biome modifiers.
- CI confirms compilation and packaging. It does NOT certify live herd behaviour, water-path selection, population balance, TPS or multiplayer.
