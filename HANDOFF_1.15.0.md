# Handoff — Prehistoric Survival 1.15.0

Target: Minecraft 1.20.1 · Forge 47.x · Java 17

## Included
- Retains the 1.14.3 bedroll pixel-art texture maps.
- Reworked palisade and gate textures with matching timber grain, log end-grain, rope binding and reinforced dark boards. Updated both wall halves and open/closed gate models to use the matching texture maps.
- Split the creative inventory into three clear tabs: Items, Meat and Provisions, and Blocks and Structures. Block items, loose equipment and food are separated; primitive and camp-expansion registries now provide separate block/item lists.
- Added a functional Arrow Fletching Rack:
  - Requires a flint/stone hatchet, field knife or machete in the used hand.
  - Costs 1 flint shard, 2 dry branches and 1 feather.
  - Produces 4 arrows and damages a damageable cutting tool by 1 durability.
  - Creative mode ignores material costs and tool wear.
- Added block model, blockstate, item model, crafting recipe, loot table, translations and tooltip.

## Validation boundary
- CI compilation and artifact packaging are required.
- In-game testing still needed for the new block interaction and visual review of palisade and gate from multiple angles.
