# Prehistoric Survival — handoff

Updated: Stage 0.7.0 — Herd cohesion and alarm response.

## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: `feature/ecosystem-foundation`
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify `main`. Continue on `feature/ecosystem-foundation` unless the owner explicitly directs otherwise.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Current verified code commit

- Commit: `0cac8a4f0923311c17392bae239c679197ecd734`
- Commit message: `Add species-aware herd cohesion and alarm response (0.7.0)`
- Push CI: run `50626215404` — SUCCESS.
- Pull-request CI: run `50626220606` — SUCCESS.
- Artifact: `17366615261`, name `prehistoric-survival`.
- Verified JAR: `prehistoric_survival-0.7.0.jar`, 143,616 bytes.
- JAR SHA-256: `e316859621599cfcdfb796c2d9d4e160c4c9ef45c8cccf0346f8b781f29696bf`.
- The archive and JAR passed ZIP integrity checks. `META-INF/mods.toml` reports mod version `0.7.0`.
- Checked JAR contains `HerdEcology`, field-journal classes, and the plains/meadow bison spawn modifiers.
- CI verifies compilation and packaging. It does NOT prove in-game AI, population balance, or multiplayer behaviour.

## User-approved direction

- Dense fauna in most regions, with realistic neighbouring habitats for each species.
- Herd sizes vary by species; dinosaurs and Alex's Mobs bison belong in the ecosystem.
- Predators appear regularly, apex predators remain rare.
- Species-specific predator AI; dynamic pack sizes; herbivore grazing, drinking, migration, threat response and juvenile defence.
- Sparse modern wildlife (bison, crocodilians and limited small fauna).
- Field journal, bestiary, quests, custom skills, challenging survival and multiplayer co-op.
- Slow progression: early players study small / accessible wildlife, craft primitive equipment and establish a camp. Large-animal hunting should require hours of research and preparation.

## Current implementation

### 0.7.0 — Herd cohesion and alarm response

- Added `HerdEcology.java`.
- Selected herbivore species and `alexsmobs:bison` receive a low-priority same-species cohesion goal. If separated from nearby group members, they periodically path back toward the herd centre.
- When a herd member is hurt by an entity, nearby members of the same species (bounded to ten) remember the threat position and flee for a short duration.
- The alarm goal temporarily takes movement priority; native creature attack goals remain intact.
- No world chunks are force-loaded.

### 0.6.0 — Field Journal

- Press J for Bestiary, Quests, Skills and Expedition Guide.
- Per-player discovery, XP, four action-based skill tracks, hunt / tracks / survival stats.
- Species catalog includes dinosaurs, crocodilians, ocean predators and `alexsmobs:bison`.
- Bison spawn supplements exist for plains and meadows, alongside Alex's Mobs native spawning.

## Known limitations

- The herd system is a first behavioural layer: it regroups stragglers and propagates a flee alarm, but does not yet implement feeding, watering, migration, juvenile family roles or active parent defence.
- The alarm uses a remembered point rather than species-specific predator classification.
- The current bison and dinosaur spawn weights still require a fresh-world population / server performance test.
- Journal species IDs are curated and still need a registry audit against the exact installed dependency jars.
- Current skills are action-based progression tracks; a later stage can add unlock perks and equipment gates. Hunting the biggest animals is NOT yet gated behind hours of progression.
- Co-op objectives are not yet shared across players.
- CI compilation does not replace in-game testing, especially with several players and large herds.

## Next stage

0.8.x should add grazing/resting and water-seeking in a way that does not pin animals to one location, then add age-aware family groups and parent defence. Add local population budgets before increasing spawn weights further. Keep the herd logic bounded and avoid chunk loading.

## Per-stage workflow for the next chat

1. Fetch the latest branch and PR HEAD before edits; another chat may have pushed newer commits.
2. Do not modify `main` or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and its version.
6. Update this HANDOFF.md with the current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.
