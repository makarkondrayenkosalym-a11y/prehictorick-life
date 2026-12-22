# Prehistoric Survival 1.10.21 — Habitat-aware wildlife diversity

- Working branch: `feature/1.10.10-ecosystem-overhaul`; default `main` remains untouched.
- Based on 1.10.20, including improved noise-triggered night hunters and predator foliage clearing.
- PopulationDirector now consults cached Field Journal habitat notes as a final filter for curated species after the existing specialist registry-name rules.
- Expanded independent spawn weights for small ground wildlife and small / large flying wildlife, while preserving natural mob caps and spawn placement.
- Added species-specific group sizing for Anuro / Anurognathus, Dimorphodon, Pteranodon and Phorusrhacidae.
- Dodo now follows coniferous forest biomes, Pteranodon is focused on jungle, Utahraptor can use open woodland, and Gigantopithecus is restricted to forest / jungle.
- `/prehistoric diagnose` reports small-wildlife, flying-wildlife and supported Alex's Mobs insect registry counts.
- No new mob IDs or forced entity spawns were invented; additions use already registered entities from supported creature mods.
- GitHub Actions build for this exact revision is required before distributing the JAR. Actual spawn variety, flying behavior, multiplayer balance and TPS still require fresh-world testing.
