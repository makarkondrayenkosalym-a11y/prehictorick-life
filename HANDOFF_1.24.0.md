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
- GitHub Actions push and PR builds must pass.
- Inspect the packaged JAR for mod version 1.24.0, waypoint fields and protocol 8.
- Parse every JSON resource and decode every PNG from the package.
- In-game testing remains necessary for markers in all three vanilla dimensions, persistence through save/reload and player death, repeated-biome deduplication, multiplayer isolation and UI readability with modded dimension IDs.

## Compatibility
- Existing worlds and player journal NBT are retained. The new compound list starts empty for historical biome records; their coordinates cannot be inferred retroactively.
- Parent branch is `feature/1.23.0-biome-atlas`. Keep this PR Draft and do not merge without explicit approval; `main` remains unchanged.
