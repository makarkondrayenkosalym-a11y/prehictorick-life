# Prehistoric Survival 1.26.0 — Predator Scent and Field Camouflage

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## New gameplay
- Raw meat carried in player inventory, bleeding and sprinting contribute to a scent strength.
- Crouching reduces scent. Rain reduces it further; entering water removes the scent and washes away any mud camouflage.
- Catalogued predators in a bounded nearby area can occasionally acquire a strong-scent player even without direct line of sight. Checks are server-side, limited to nearby loaded entities, and rate-limited per predator / player.
- Right-click with a vanilla Mud block in the air to apply a five-minute scent mask. One Mud block is consumed. Swimming washes the mask away.
- Mud tooltip explains the interaction; Russian and English action-bar messages describe application, washing and strong scent.
- Field Journal guide includes scent, camouflage and practical stealth advice.

## Tracking progression polish
- At Tracking skill level 1, unfamiliar spoor reports only an unknown animal and its physical evidence.
- At level 2, unfamiliar spoor identifies the animal group.
- At level 3, unfamiliar spoor identifies the exact species.
- Species already independently discovered in the player's Field Journal remain identifiable at any tracking level.
- Existing track persistence, territory records and network protocol remain unchanged.

## Compatibility / safety
- Mod version: 1.26.0.
- No new mod dependency or custom item/block registration. The camouflage uses the vanilla Mud block, obtained through the normal dirt-and-water interaction.
- Existing player NBT, animal track SavedData and journal protocol are retained.
- No global scans, chunk tickets, forced chunk loads, teleportation or world-block mutation.
- Runtime verification is required for scent sources, predator response, mud-mask duration / washing, tracking skill tiers and multiplayer performance.

## Branch policy
- Parent branch: `feature/1.25.0-waypoint-navigation`.
- Keep the pull request Draft; do not merge without explicit approval. `main` remains untouched.
