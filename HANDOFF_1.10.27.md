# Prehistoric Survival 1.10.27 — implementation handoff

**Minecraft:** 1.20.1  
**Forge:** 47.2.0  
**Java:** 17  
**Version:** 1.10.27  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`

## Spawn issues found and corrected

1. **Large herbivores were suppressed after selection.** `PopulationDirector.onFinalizeSpawn` cancelled 85% of every large-herbivore natural / chunk-generation spawn. Removed this blanket rejection; ordinary mob caps and placement checks remain.
2. **Alex's Mobs passive land wildlife was over-amplified.** The same 18x multiplier was applied to elephants, emus and many other passive entities sharing the CREATURE cap with dinosaurs. Passive land species now use their source-mod biome tables without the prehistoric multiplier. Selected aquatic Alex's Mobs wildlife remains eligible; `alexsmobs:caiman` is explicitly protected from the generic hostile-MONSTER exclusion.
3. **Small insects could crowd the spawn pool.** Insects / flies now use lower target weights and no longer receive the prehistoric 18x multiplier.
4. **Badlands recognition depended too heavily on biome names.** Desert detection now uses `BiomeTags.IS_BADLANDS` as well as desert / mesa / badlands / arid registry paths. This supports modded clay badlands even when their biome IDs are unusual.
5. **Arid / open habitats were underweighted.** Added region targets for Megalania, Carnotaurus, Velociraptor, Protoceratops, Pinacosaurus, Udanoceratops and Spinosaurus. Spinosaurus can use arid regions and rivers in addition to swamp habitat.
6. **Forests and savannas lacked strong large-herbivore guarantees.** Raised target weights for Triceratops, Ankylosaurus, Stegosaurus, hadrosaurs and several other land species. Removed the 85% large-herbivore rejection.
7. **Old Balanced configs could retain 1x weighting.** Balanced is now 4x, Abundant 8x and Very Abundant remains 18x.
8. **Repeated spawn-pool calculation could add CPU overhead.** Additional biome/category candidates are now cached by biome, category and density profile. Boosted source-mod entries are capped at 240 total weight.
9. **Hippocampus natural spawning is disabled.** Spawn eggs / commands are not affected.

## Tracking update included

Fast-forwarded the separate 1.10.26 survival-immersion branch into the ecosystem branch:
- Ground-aligned textured decals for herbivore hoofprints, predator prints and blood.
- Direction, body scale and age fading.
- Higher contrast tinting and slower fade for older prints.
- Existing track records, inspection and territory logic remain compatible.

The current tracking textures distinguish hoof / predator / blood categories, not a fully unique footprint sprite for every individual species. More species-specific track shapes remain a follow-up.

## Bird-warning message

The line `Птицы внезапно смолкли. В зарослях что-то движется.` is a territory-entry clue, not a random ambient line. It is considered only when the player enters a saved predator territory whose owner is currently loaded, alive and within the territory's vicinity; one of four vague clues is shown with a 24% chance. The predator species is intentionally not named.

## Build and verification

- GitHub Actions push run **50773335124** and PR run **50773343842** both completed successfully; Gradle build and JAR upload passed.
- Artifact: `prehistoric-survival-1.10.27`, Actions artifact ID `17425613460`.
- JAR: `prehistoric_survival-1.10.27.jar`, 570,812 bytes.
- JAR SHA-256: `9552c6a217e153c887a6f009c00446a76ce3dcb0826023e1793ace8cafc67cf0`.
- The archive contains 395 entries; all 188 JSON resources parse successfully. Verified the JAR contains PopulationDirector, TrackingParticle / TrackingParticleTypes, MeatRegistry, PreyThreatAwareness, HerdEcology and MobCategoryMixin; mods.toml declares version 1.10.27.
- In-game testing remains outstanding. Test desert / Badlands / savanna / forest variety, river crocodilians, Hippocampus suppression, dense-world TPS, and tracking decals in the full modpack. Natural spawn selection remains subject to source-mod placement checks, mob caps, light, collision and player distance.
- No changes are made to `main`.
