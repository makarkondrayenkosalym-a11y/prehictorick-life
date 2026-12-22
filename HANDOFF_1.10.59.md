# Prehistoric Survival 1.10.59

Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Changes
- Track inspection now appears as a compact on-screen actionbar report instead of filling the chat with multiple lines.
- Bandages stop bleeding and restore up to 2 health; when there is no active bleeding, a bandage restores up to 4 health. A bandage is not consumed when the player has full health and no bleeding.
- Improved the iron field spear: 4 attack damage, faster recovery, 800 durability and +1.30 entity reach.
- Improved machete combat: 5 attack damage, faster recovery and 600 durability.

## Verification
- Source changes committed to `feature/1.10.59-tracking-medicine-weapons`.
- GitHub Actions build must pass before distributing the JAR.
- Not yet tested in a live Minecraft world.
- Track particle texture files exist in the resource tree; this update changes their inspection UI, not the underlying pixel art. Any remaining purple/black track texture should be verified against an in-game screenshot before replacing artwork blindly.

## Next
- Audit track particle PNGs visually and repair only the broken variants.
- Add a dedicated iron spear recipe/model progression if the current field spear crafting chain is not sufficient.
- Give machete a distinct field utility (dense foliage/harvest) without making it replace the axe.
- Continue the one-block bedroll redesign as a separate carefully tested change.
