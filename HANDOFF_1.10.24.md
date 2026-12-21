# Prehistoric Survival 1.10.24 — handoff

## Repository
- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.10-ecosystem-overhaul`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod version: 1.10.24
- Work remains on PR #9's development branch; `main` is untouched.

## Implemented

### Herd membership
- Keep the existing curated herd roster.
- Dynamically classify additional low-threat herbivore / herd / animal / bird entries from Field Journal species in Prehistoric Fauna, Unearthed Journey, Unusual Prehistory and ShineaL's expansion.
- Exclude journal groups identified as predators, dangerous, aquatic, marine, fish or flying from the dynamic herd fallback.
- Cache both herd and predator classifications by registry ID.

### Proactive predator awareness
- Herd members periodically scan a 17-block radius with line-of-sight for curated or journal-classified predators.
- Detection propagates one alarm to up to ten nearby same-species members.
- Per-entity cooldowns, staggered tick phases and a separate maximum of two awareness scans per dimension tick cap work.
- Awareness does not require the animal to be damaged first.

### Family defence and escape
- When a nearby juvenile is present, up to two adults move to the threat-facing side of the closest young animal.
- Other group members flee using the existing path-navigation system.
- Escape duration and speed increase with predator threat tier.
- Adult defence lasts longer against more dangerous predators.
- The existing cohesion goal can reassemble a group after panic ends.

### Performance and compatibility
- Awareness uses a separate scan budget, leaving the shared water / grazing / migration budget available.
- Registry-based optional species detection does not introduce hard dependencies or fabricated IDs.
- The system only queries loaded entities / chunks and uses line-of-sight for proactive detections.
- Native source-mod movement, attack and animation goals are not replaced.

## Validation
- Static source review completed; the GitHub Actions run for source commit `03dd90359a0620b79bd59b3efdcbb4e7359961de` completed successfully (run #50767212288).
- The uploaded JAR was inspected: `mods.toml` reports `prehistoric_survival` version `1.10.24`; `HerdEcology.class`, `WildlifeBodyProfile.class` and `PopulationDirector.class` are present.
- JAR SHA-256: `3c56671893a1bb6cdb27788b115c06fb372394786ab1dd796d1c06df675fb35d`.
- In-game testing is still needed for detection ranges, false alarms, guardian positioning, regrouping, dense-herd TPS and multiplayer.
- No changes were made to spawn caps or item drops. Existing entity NBT fields remain compatible; only additive panic-strength and next-scan cooldown keys are stored.

## Next planned work
1. Test the new alarm and regrouping logic in a full world.
2. Continue into pack hunting / ambush tactics with careful protection against excessive repeated scans.
3. Profile crowded-biome server performance before raising herd density further.
