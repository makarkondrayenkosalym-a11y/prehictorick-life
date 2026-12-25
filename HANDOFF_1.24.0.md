# Prehistoric Survival 1.24.0 — Expedition Waypoints

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Included
- The first successful survey of a biome now records the Survey Stake's exact X/Y/Z block position and dimension ID in the player's persistent field journal.
- The Biomes atlas shows each saved point below the localized biome name, including a readable label for Overworld, Nether and End.
- Existing unique-biome IDs and XP rewards are unchanged. Re-entering an already surveyed biome does not overwrite the original waypoint or award repeat survey XP.
- Waypoint records are stored in the separate `SurveyedBiomeLocations` compound list; old `SurveyedBiomes` string entries remain authoritative and are preserved.
- Old atlas entries created before 1.24.0 stay visible and are labelled as legacy entries with no historical coordinates available.
- Journal protocol bumped to 8. The waypoint list is capped at 256 entries during packet serialization and deserialization.
- No new item, block, dependency, biome spawn rule, chunk scan, worldgen change or forced chunk load was added.

## Validation

- GitHub Actions push build **#1360** and Pull Request build **#1361** both completed successfully for implementation commit `92fcc0899e38aa7429ff23d919a1e8d6435335ab`; Gradle build and JAR upload passed in both runs.
- Packaged JAR: `prehistoric_survival-1.24.0.jar`, 1,045,754 bytes.
- SHA-256: `5c5438d2f7b18edc34f86493ebfea238b2e127b98f4425a5cb23559c9a1452d0`.
- Archive inspection: mod metadata reports 1.24.0; all 528 JSON resources parse; all 160 PNG resources decode; JournalData, JournalNetwork, FieldJournalScreen and SurveyStakeExpansion classes are present.
- CI does not replace in-game testing. Markers in Overworld, Nether and End; persistence through save/reload and player death; repeated-biome deduplication; multiplayer isolation; and compact-GUI readability still require runtime verification.


## Compatibility
- Existing worlds and player journal NBT are retained. The new compound list starts empty for historical biome records; their coordinates cannot be inferred retroactively.
- Parent branch is `feature/1.23.0-biome-atlas`. Keep this PR Draft and do not merge without explicit approval; `main` remains unchanged.
