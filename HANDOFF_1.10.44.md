# Prehistoric Survival 1.10.44 — waterskin, creative catalogue and food drying

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.39-stone-age-progression`
- Target PR: `#19` into `main`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.44`
- Commit: `149bdb51dcb0daa987e567b1ba39e89a41d6eb81`

## Changes

### Waterskin refill fix
- Refill now ray-traces source water in the player's look direction using the source-fluid clip mode.
- Added a small, chunk-safe fallback search around the clicked block for submerged ground clicks and modded fluid shapes.
- The flask still requires crouch + right-click, has three portions, and retains swamp contamination plus the off-hand charcoal filter logic.

### Dedicated creative tab
- Added one **Prehistoric Survival** creative tab.
- Gathered main mod items, primitive materials/tools, camp equipment, cache, weapons, medical supplies, and every raw/smoked species meat item in that tab.
- Removed old vanilla-tab injection listeners to prevent split catalogues and duplicates.

### Drying rack: six food slots
- Converted the drying rack into a persistent block entity with six independent food slots.
- Right-click with supported raw meat/fish to add one portion; crouch + right-click fills up to six free slots.
- Each portion takes ten in-game minutes to dry. Progress pauses when the rack is exposed to the sky and resumes when it is covered.
- Empty-hand right-click collects one ready portion; crouch + empty-hand right-click collects all finished portions.
- Outputs use the matching preserved mod meat or vanilla cooked meat/fish variant. Clean-harvest quality is retained.
- Added a client-only item renderer so occupied rack slots are visible in-world.
- Existing rack function for drying wet clothing remains.

### Primitive tinder and visuals
- Added a craftable Tinder Bundle: three dry branches + bark cord; each bundle adds two minutes of campfire fuel.
- The original campfire-base ignition flow and the independent 20% chance per flint strike remain unchanged.
- Reworked the ground fallen-branches texture into a more legible multi-twig pixel-art cluster.
- Added a handmade pixel-art icon for the tinder bundle.
- Updated the field journal guide and RU/EN translations.

## Validation
- GitHub Actions Build run **50833237209** completed successfully.
- Artifact **prehistoric-survival-1.10.44** was produced; JAR size: **676,410 bytes**.
- Verified JAR contains the drying rack block entity, rack renderer, client registration, tinder item, model, recipe and updated textures.
- RU/EN language files and recipes/models parsed as valid JSON; both 16×16 PNG textures have valid PNG structure.
- In-game testing is still needed for ray-traced flask fill in shallow/modded water, rack save/load and timing, roof pause/resume, renderer visibility and multiplayer behavior. Compile success is not in-game testing.

Main is not edited directly; the work is committed to the existing feature branch and PR #19 remains open and unmerged.
