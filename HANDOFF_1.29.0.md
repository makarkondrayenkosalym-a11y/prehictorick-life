# Prehistoric Survival 1.29.0 — Herd defence tactics and safer prey selection

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Gameplay changes
- Up to two adult herd members now take distinct positions between a visible predator and a threatened juvenile.
- One guardian takes the centre line; two guardians form a split defensive arc / flanks.
- The existing alarm, flee, parent-defence and regrouping goals remain in charge of movement. No native creature attack AI is replaced.
- Predator prey scoring checks whether a juvenile is near adult same-species companions. Lone hunters strongly prefer isolated young; pack hunters can still challenge guarded targets, but at a higher score cost.
- Actively bleeding herd wildlife becomes a slightly more attractive prey target, using the existing bleeding timer only.
- Predator role, pack and aquatic labels accept Russian and English group text.

## Compatibility and performance
- No new items, blocks, dependencies, packets or SavedData schema changes.
- Formation data is stored in existing entity persistent NBT with new optional integer keys.
- Local group members are gathered once and reused for group-risk and guardian-count logic.
- Guard destinations are checked with loaded-chunk-only block access and fall back to the juvenile's position on unsuitable ground.
- No forced chunk loading, global entity scan or replacement of source-mod combat AI.

## Validation still required
- CI compilation and artifact inspection.
- In-game checks for parent movement, two-guardian spacing, cliff / water / wall fallback, and save / reload.
- Validate predator prey choice for isolated juveniles, guarded young, injured herbivores, lone hunters and pack hunters.
- Dense ecosystem / dedicated-server / multiplayer tests across optional creature-mod combinations.

## Branch policy
- Parent: `feature/1.28.0-carcass-competition`.
- Keep PR Draft; do not merge without explicit approval. `main` remains untouched.
