# Handoff — Prehistoric Survival 1.16.0

Target: Minecraft 1.20.1 · Forge 47.2.x · Java 17

## Fixed visuals
- Bedroll now has a dedicated 32×32 generated item sprite, a thin floor-level two-part mattress model, and a three-pixel collision profile. No legs.
- Bone workbench now uses a real mod texture for bone details instead of the invalid vanilla texture ID. A lower support panel closes the see-through underside; collision matches the table shape.
- Reinforced palisade/gate model vertices are inset from 0/16 block boundaries. Collision shapes are inset to match; alarm post has a pole-and-cap shape instead of full-block collision.
- Added new pixel-art textures for smokehouse, workbench, bone detail, camp stations, defenses and outdoor stations.

## Camp blocks and use
- Stone smokehouse: vanilla smoker block entity/recipes; crafted with cobblestone + furnace + bricks, no campfire.
- Tanning rack: leather + bark cord -> tanned hide.
- Water cistern: gathers rain and refills an empty waterskin using stored portions.
- Alarm post: rings and outlines known dangerous animals in range.
- Spiked barricade: damages and slows dangerous catalogued wildlife that steps on it.
- Bone workbench: 3 bones + 1 leather -> bone armour plate (empty hand to operate).
- Field clinic: uses poultices, bandages and splints to treat illness/injuries.
- Hunting blind: crouch-use to briefly break nearby predators' sight-based pursuit.
- Watchtower: surveys and marks known animals in a wide area.
- Reinforced palisade/gate: high-durability defensive perimeter; gate toggles open/closed.
- Fletching rack: 1 flint shard + 2 dry branches + 1 feather -> 4 arrows; requires a cutting tool and costs one durability.

## River overflow
- New flood zones can originate only from exposed source water in river biome surfaces.
- Overflow is one block high, within a 14-block radius, and only places water into sky-exposed cells with sturdy ground beneath.
- This excludes lakes, oceans, caves and enclosed interiors.
- SavedData schema 2 migrates active zones from previous broad floods to restoration while preserving the original-block journal and player-touched protection.

## Validation boundary
- CI compilation and packaging are required before distributing the JAR.
- In-game testing is still needed for the visuals, block interactions and river flooding in the user's modpack.
