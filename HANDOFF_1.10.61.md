# Prehistoric Survival 1.10.61 — camp and hunting expansion

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Target branch: `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.61`

## Implemented

### One-block field bedroll
- Replaced the two-block BedBlock implementation with a single horizontal-facing sleeping mat.
- The model is a ground-laid canvas/leather roll with a pillow and folded blanket detail.
- Placement requires a sturdy supporting block; rotation and mirroring are supported.
- Sleeping remains night/thunderstorm-only, allows nearby hostile mobs, checks for another sleeping player nearby, and never sets a respawn point.
- Existing worlds should be checked after upgrade because old two-part placements are being read by a single-block state definition.

### Two distinct snare bait types
- Existing forage bait continues to lure small herbivores.
- Raw meat now baits a snare for small land predators (catalogued species threat <= 3); water predators and apex species are excluded.
- Plant bait holds captured prey for 12 seconds; meat bait holds it for about 7 seconds; unbaited snares retain the short 6-second capture.
- Snare keeps its reusable cooldown and restores the captured mob's original no-AI state on release.
- The meat/plant bait state is visible in the trap model.

### Reusable iron bear trap
- Added a craftable iron trap made from forged iron sheets and a chain.
- It triggers on catalogued dangerous wildlife (threat >= 3), damages and slows the animal, then visually closes for a 5-second reset.
- Apex-class creatures take reduced damage and receive a shorter, weaker slow.
- Players are never damaged by the trap.

## Validation boundary
- GitHub Actions Java 17 compile and JAR packaging are the required automated validation.
- Resource JSON files are parsed before commit.
- In-game testing remains necessary for old-world two-block bedroll migration, bedroll player position/wake behavior, AI lure behavior on each supported species, multiplayer capture ownership and trap reset timing.

## Notes
- All changes in this update are committed directly to `main` as requested.
