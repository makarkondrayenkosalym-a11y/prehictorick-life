# Prehistoric Survival 1.10.35 — handoff

## Target
- Minecraft 1.20.1
- Forge 47.2.x (the user's runtime is Forge 47.4.23)
- Java 17
- Working branch: `fix/desert-predator-density-1.10.33`
- Pull request: #15 (base: `feature/1.10.10-ecosystem-overhaul`)
- `main` was not modified.

## Changes
1. Increased land-predator representation in the secondary Overworld spawn pool. Small, medium and large predators can be selected in more terrestrial biomes, with cold / wetland specialists retained in their preferred habitats.
2. Added an explicit warm-plains predator weight profile. T. rex remains a solitary rare apex but is no longer effectively absent from plains.
3. Increased the forest predator roster and added Austroraptor, Hwachavenator and Majunga to the forest / plains biome modifier lists.
4. Slightly reduced non-Megalodon aquatic spawn weighting. Megalodon's own spawn weighting remains unchanged.
5. Changed predator classification in `WildlifeTracking` to use the journal's group / role labels. Lower-threat predators such as Dilophosaurus, Ceratosaurus and Sinraptor are now treated as predators for spoor, territory and player-acquisition behavior.
6. Increased predator follow range by threat tier.
7. Added a rate-limited growl cue when a tracked predator is nearby. The cue does not identify the species.
8. Increased nearby footprint visibility limits and particle render distance. Existing persistent spoor data, direction, size, age, surface quality, blood and territory inspection are preserved.

## Existing hunting system retained
The branch already contains `WildlifeTracking`, `TrackingParticle`, `TrackingParticleTypes`, `HuntingProgression`, `HuntingSnareBlock`, `HuntTrophyItem` and `NightHuntManager`. The current, newer implementations were retained instead of overwriting them with the older `feature/night-hunters-noise-attraction` versions.

## Checks
- JSON biome modifiers are edited as parsed JSON, with duplicate entity IDs rejected by the editing script.
- GitHub Actions push build #50782236892: success.
- GitHub Actions PR build #50782245551: success.
- Artifact ID: 17428943440 (`prehistoric-survival-1.10.35`).
- JAR SHA-256: `0e368738f619896a4d1e8d1974775f64f937f76fc2c0dded5c4d14a88eadca2c`.
- ZIP SHA-256: `45dabbd6a1174c6620c4d332c9fb7313b26e6efd4ae612c0aef53bcf8398cf67`.
- All 188 JSON resources inside the built JAR parse successfully.
- Full in-game spawn / sound / multiplayer testing has not been performed by the assistant.
- Existing mobs in already-generated chunks are not respawned or repositioned by these changes.

## User test focus
1. Forest: verify Dilophosaurus, small pack hunters and at least one medium / large predator appear.
2. Plains: verify small hunters, medium theropods and rare solitary T. rex encounters.
3. Other terrestrial biomes: verify the small / medium / large predator spread while cold / swamp specialists remain habitat-appropriate.
4. Water: verify the overall aquatic population is slightly lower while Megalodon occurrence remains unchanged.
5. Tracking: walk near a predator for a non-identifying growl cue; inspect spoor for footprint direction, age, size and species evidence.

## Known caveat
A natural spawn weight changes selection probability; it does not guarantee a mob will spawn at a particular location. Minecraft mob caps, light, placement predicates, biome tags, loaded chunks and mod-specific conditions still apply.
