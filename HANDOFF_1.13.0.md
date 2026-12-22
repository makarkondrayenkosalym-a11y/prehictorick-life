# Prehistoric Survival 1.13.0 — Camp Cache freshness handoff

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Fix
Food stacks carry a 0.25 spoilage-rate marker while inside the Camp Cache. When a stack is moved back into the player's inventory, the inventory tick previously removed that marker before applying the elapsed interval. That could charge the interval at the normal carried-food rate.

The inventory update now:
1. Reads freshness while the stored-rate marker is still present.
2. Advances the elapsed interval using the marked storage rate.
3. Removes the marker only after the interval is committed.
4. Reads the resulting carried-food freshness with the updated timestamp.

The same helper now supplies the stored-rate value to tooltip freshness calculations, keeping the display and saved age consistent.

## Scope
- Ordinary carried food keeps its normal spoilage rate.
- Food inside the Camp Cache remains at 0.25× spoilage rate.
- No recipes, item IDs, block IDs, world data formats or player data formats changed.
- No chunk forcing or additional ticking systems introduced.

## Testing still required in game
- Move raw meat into the Camp Cache, wait, then remove it; confirm the freshness loss matches 0.25× for the stored interval.
- Confirm food carried in inventory still spoils at the normal rate.
- Reopen a cache after unloading its chunk and verify its saved age / tooltip agree.
