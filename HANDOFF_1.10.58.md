# Prehistoric Survival 1.10.58 — 3D bedroll inventory model

- Minecraft 1.20.1 · Forge 47.2.0 · Java 17
- Branch: `feature/1.10.39-stone-age-progression`; PR #19 to `main`
- `main` is not modified.

## Changes
- Bedroll inventory/held representation now uses the existing custom 3D rolled bedroll block model rather than a flat generated item sprite.
- Added explicit first-person, third-person, GUI, ground and fixed display transforms for a compact rolled sleeping kit.
- Reuses the existing bedroll canvas/leather/pillow textures and existing block model; no new texture path was introduced.

## Validation boundary
- GitHub Actions build and packaged resource validation pending.
- The placed bedroll remains the current two-block sleeping bed. Converting it to a true single-block ground roll requires a separate placement, sleeping-position, removal, collision and multiplayer rewrite; this update does not claim that conversion.
- In-game checks still needed for held scale, GUI readability and ground item orientation.
