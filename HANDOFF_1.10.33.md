# Prehistoric Survival 1.10.33 — Desert predator density tuning

- Branch: `fix/desert-predator-density-1.10.33`
- Base: `feature/1.10.10-ecosystem-overhaul`
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- `main` unchanged.

## Changes
- Carnotaurus arid selection weight: 20 → 7 (about 65% lower).
- Utahraptor arid selection weight: 16 → 5 (about 69% lower).
- Serpopard arid selection weight: 12 → 4 (about 67% lower).
- Desert biome modifier: Carnotaurus 5 → 2; Serpopard 4 → 1.
- Badlands biome modifier: Carnotaurus 4 → 1; Serpopard 3 → 1.
- Pack / group sizes are unchanged. Utahraptor remains a pack predator; Carnotaurus retains its configured small group; Serpopard remains solitary in the direct desert table.
- Other desert fauna, including small herbivores and smaller predators, is unchanged.
- Version bumped to 1.10.33.

## Validation boundary
- JSON and source edits are committed. GitHub Actions build and JAR inspection must pass before distributing.
- The change reduces spawn-selection weight, not mob caps or spawn attempts. Existing mobs are not removed; the effect is seen as new natural spawns occur.
- Full modpack gameplay / TPS test remains required.
