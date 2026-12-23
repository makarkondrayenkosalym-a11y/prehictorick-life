# Prehistoric Survival 1.23.0 — Personal Biome Atlas

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Included
- The Field Journal has a dedicated **Biomes** tab with a personal atlas of all biomes surveyed by that player.
- Survey IDs remain in the player's existing persistent journal NBT. Existing worlds and previously recorded biomes are preserved; no reset or resurvey is required.
- The server sends the recorded biome IDs in the existing journal packet; the channel protocol is bumped to 7.
- The atlas resolves the localized biome name where the installed language pack provides one, and falls back to a readable registry path for modded biomes.
- The list is alphabetically sorted and paginated; the display packet is bounded to 256 entries to avoid unbounded network payloads.
- Added personal cartography rewards at 15 and 25 unique biomes (500 XP and 900 XP).
- The personal quest page now uses two columns so its growing set of milestones remains inside the journal panel.
- The existing shared expedition map and 15-biome Lost World Archive requirement are unchanged.

## Safety / compatibility
- Survey deduplication remains server-authoritative and per-player; the shared expedition map still deduplicates biome IDs across the entire server.
- No new block, item, dependency, chunk scan, forced load, worldgen change or mob-spawn behavior was introduced.
- Old player data without a SurveyedBiomes list continues to behave as an empty atlas.

## Validation

- GitHub Actions Pull Request build **#1348** completed successfully for head commit `2ab4b0091d40db7a6536a1017578a64c80b62ae3`; both the Gradle build and JAR upload steps passed.
- Built artifact: `prehistoric_survival-1.23.0.jar` (1,042,672 bytes).
- SHA-256: `f280c7111d8cb99c14b07b6a83b4cd07af773cac424fef4eefdd85bf50da7a0c`.
- Archive inspection: version metadata is 1.23.0; 528 JSON resources parse successfully; all 160 PNG resources validate; compiled FieldJournalScreen, JournalNetwork and JournalData classes are present.
- In-game checks are still required for opening the Biomes tab, localized vanilla and modded biome names, paging beyond eight entries, reward delivery at 15 / 25, and multiplayer synchronization.
- CI success does not replace testing the complete creature modpack in a client and dedicated server.
- This is a draft branch stacked on 1.22.0. Do not merge without explicit approval; main remains unchanged.
