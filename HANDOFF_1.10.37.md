# Prehistoric Survival 1.10.37 — primitive foraging handoff

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Work branch: `feature/1.10.37-primitive-woodcutting`
- Base branch: `feature/1.10.36-jungle-crocs-expedition`
- Minecraft: `1.20.1`
- Forge build target: `47.2.0` (Forge 47.x range)
- Java: `17`

## Implemented systems

### Ground resources
- Adds `loose_stones` and `fallen_branches` as static, low-profile ground blocks.
- Patches have no BlockEntity, no scheduled tick, no entity and no per-tick scan.
- Right-click gathers 1–2 flint pebbles or dry branches and removes the patch.
- Breaking a patch also has a simple loot table.
- Support is limited to solid natural ground; the patches cannot float over water or player-built walls.

### Primitive tool progression
1. Gather pebbles and branches from the ground.
2. Craft two pebbles into a knapped flint shard.
3. Craft a flint hatchet from a shard and dry branches.
4. Upgrade to a stone hatchet using cobblestone and a branch.

### Woodcutting gate
- Survival players cannot break blocks tagged `minecraft:logs` unless holding an axe.
- Creative and spectator modes are exempt.
- A rate-limited actionbar hint explains the primitive hatchet progression.
- The check is event-based; no player or chunk polling is added.

### World generation
- Resource patches are placed using configured / placed features and a Forge biome modifier for `#minecraft:is_overworld`.
- The placement runs during vegetation decoration, with bounded counts (5 pebble patches and 4 branch patches per chunk before survival / biome filters).
- New chunks only; existing terrain is not retroactively scanned or modified.

### Textures and models
- Added custom 16×16 vanilla-style pixel-art item textures for pebbles, branches, knapped flint and two hatchets.
- Added two low-profile block textures and simple 3D block models for scattered stone and twigs.
- Added Russian and English names / woodcutting hint.

### Retained previous features
- Carries forward the 1.10.36 jungle / wetland predator, crocodilian and camp work.
- Carries forward size-aware six-texture animal tracking and the older SavedData size fallback.
- Does not change `main`.

## Validation boundary
- Must pass GitHub Actions build and packaged-resource checks.
- Runtime checks still required: patch distribution in new chunks, right-click gathering, recipe progression, empty-hand / non-axe log breaking, axe log breaking, durability and multiplayer behavior.
- CI compilation does not verify gameplay balance or actual worldgen density.
