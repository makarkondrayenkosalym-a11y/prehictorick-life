# Prehistoric Survival 1.25.0 — Field Waypoint Navigation

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Included
- Click a surveyed biome card in the Field Journal's Biomes atlas to select or deselect its saved waypoint.
- The selected card is highlighted so the active destination is visible.
- While the journal remains open, the atlas recalculates the horizontal X/Z distance from the player's live position and displays a world-relative eight-point compass bearing.
- Same-dimension destinations show distance, direction and saved X/Y/Z.
- Destinations in another dimension show the destination dimension and coordinates; no false local bearing or distance is shown.
- Historical discoveries without a recorded waypoint remain visible and explicitly report that navigation coordinates are unavailable.
- The feature is client-side presentation over the existing server-authoritative waypoint snapshot. It adds no packet, no dependency, no teleport, no chunk loading and no persistent-data mutation.
- Mod version is 1.25.0. Journal network protocol remains 8 because the packet schema is unchanged.

## Validation
- GitHub Actions builds are triggered by the feature branch commits; record the exact run results and artifact checksum after completion.
- Source-level review confirms navigation uses the existing immutable waypoint snapshot and current client player position only.
- In-game testing remains required for compass quadrants, live movement updates, cross-dimension entries, legacy entries, low GUI scales and multiplayer.

## Compatibility and branch policy
- Parent: `feature/1.24.0-waypoint-navigation` lineage (actual parent branch: `feature/1.24.0-expedition-waypoints`).
- Existing journal NBT, survey rewards, saved coordinates and packet protocol 8 are unchanged.
- Keep the PR Draft; do not merge without explicit approval. `main` remains untouched.
