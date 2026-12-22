# Prehistoric Survival 1.10.57 — rotatable scarecrow ward

- Minecraft 1.20.1 · Forge 47.2.0 · Java 17
- Branch: `feature/1.10.39-stone-age-progression`; PR #19 to `main`
- The `main` branch is not modified.

## Changes
- The camp scarecrow can now be rotated in four horizontal directions when placed.
- Collision shape is symmetrical so rotated visuals do not leave invisible collision gaps around the crossbar.
- Its protection list now includes selected medium hunters in addition to the existing small predators: Utahraptor and Ceratosaurus.
- The scarecrow still does not repel tyrannosaurs or other apex giants.
- Russian and English tooltips now describe the expanded protection and its limits.

## Validation boundary
- GitHub Actions must pass source compilation and resource packaging.
- In-game testing is still needed for all four placement directions, actual Utahraptor / Ceratosaurus target cancellation, and behavior near apex predators.
