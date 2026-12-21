# Prehistoric Survival 1.10.29 — implementation handoff

**Minecraft:** 1.20.1  
**Forge:** 47.2.0  
**Java:** 17  
**Version:** 1.10.29  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`

## Main goal

Bring back a visibly dense, varied prehistoric ecosystem: every major Overworld land-biome family should have a chance to host small, medium and large herbivores plus small, medium and large predators. Each species still has a preferred habitat; secondary roaming weights broaden the range without making every biome identical.

## PopulationDirector changes

- Added six guild / body-size tiers:
  - small herbivores
  - medium herbivores
  - large herbivores
  - small predators
  - medium predators
  - large predators
- Added a secondary land-roaming pool for registered species that do not match their primary biome rule. This uses lower weights than a preferred habitat; in the current `very_abundant` profile the secondary weight is capped at 180 per species.
- Roaming tier weights before the density multiplier:
  - small herbivores: 12
  - medium herbivores: 10
  - large herbivores: 8
  - small predators: 10
  - medium predators: 9
  - large predators: 7
- Expanded the recognized small dinosaur / small predator roster by registry path (only existing registered EntityTypes are used).
- Increased the augmentation for pack and ordinary predators from 1.15x / 1.25x to 1.45x.
- Removed the remaining 0.85x modifier that had slightly reduced large-herbivore spawn augmentation.
- True specialists remain restricted: aquatic crocodilians / fish, Spinosaurus, Yutyrannus, mammoths, Smilodon, Ammit, Serpopard, Dodo, Harpy and dedicated flyers do not use the unrestricted secondary land pool.
- The secondary pool is only applied in Overworld land biomes. Ocean / reef / underwater / cave biomes are excluded; Nether and End receive no Population Director additions.
- The mixin category caps are unchanged (CREATURE 128, MONSTER 128 etc.) to avoid increasing peak entity load while broadening the candidate mix.
- `/prehistoric diagnose` now reports counts for all six land tiers in the biome's additional spawn candidate pool.

## Crash guard integrated

Fast-forwarded the separate `fix/1.10.28-pf-retaliation-null-guard` branch into the ecosystem branch before this work. It adds a pseudo mixin that cancels only Prehistoric Fauna 2.3.3's retaliation-goal start when its inherited target is already null immediately before the unsafe UUID call. Valid retaliation behavior is left unchanged.

## Build verification

- GitHub Actions push run **50774822397** and PR run **50774831183** both completed successfully; Gradle build and JAR upload passed for head commit `104233c93252c76899cb2c80359f10e3f5a8b886`.
- Artifact ID: `17426079411`, name `prehistoric-survival-1.10.29`.
- JAR: `prehistoric_survival-1.10.29.jar`, 574,410 bytes.
- JAR SHA-256: `9ce028fd0bfd488cad6258928cb02e6a4d8b0ed8b3642b0f71657d2d88f687b8`.
- Inspected `mods.toml`: mod ID `prehistoric_survival`, version `1.10.29`.
- All 188 JSON resources in the JAR parse successfully. `PopulationDirector.class` and `PrehistoricFaunaRetaliationGoalMixin.class` are present.
- No forced-spawn loop was added. This remains natural spawning, with source-mod placement / light / collision checks, player-distance checks and natural category caps.
- Existing already-loaded entities are not respawned or redistributed by changing the candidate pool. Population turnover in older chunks can take time.
- CI success confirms compilation / packaging, not real spawn rates or TPS in a complete modpack.
- In-game testing remains required for six-tier diversity and performance. The previous report of occasional lag makes TPS measurement especially important before raising category caps.

## Required tests

1. Run `/prehistoric diagnose` in forest, plains, savanna, desert / Badlands, taiga / snowy land, mountain, river and ocean biomes.
2. In each land biome, check all six tier counts; confirm that primary-habitat species are more common than secondary roamers.
3. Observe small hunters (Coelophysis / Megapnosaurus / similar), medium pack hunters (Velociraptor / Utahraptor / similar) and large hunters (Allosaurus / Carnotaurus / similar).
4. Confirm large herbivore herds (Triceratops / hadrosaurs / Ankylosaurus / similar) and small / medium herbivores appear alongside predators.
5. Check crocodilians / fish stay in suitable water, and verify no prehistoric creatures are added to the Nether / End.
6. Measure server TPS and loaded mob counts after 10–20 minutes with the full creature-mod set.

`main` remains untouched.
