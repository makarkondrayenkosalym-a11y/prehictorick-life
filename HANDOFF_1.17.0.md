# Prehistoric Survival 1.17.0 — Field Butchery handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.17.0.
- Development branch: `feature/1.17.0-field-butchery`, stacked on `feature/1.16.7-steel-spear-hunt-gate-visceral`. `main` remains unchanged.

## Implemented

- Eligible grounded land catalogue animals leave a temporary visible carcass marker in an already-air block above sturdy ground. The feature never replaces grass, plants, water, terrain or player structures.
- Aquatic animals, fish, insects, airborne deaths and unsafe placement positions retain the existing safe immediate-drop / data-only fallback path.
- Right-click a visible carcass with the Field Knife in the active hand to harvest in three stages:
  1. Raw meat portions.
  2. Leather hides.
  3. Bones and the new Animal Sinew material.
- Each completed stage consumes one Field Knife durability. The carcass changes appearance after each stage and disappears after every harvestable part is collected.
- Meat harvested from older remains carries the carcass's elapsed age into FoodPreservation, so the freshness clock is not reset when a player cuts it.
- Scavengers and player butchery use the same persistent carcass meat reserve. Feeding reduces the remaining meat that can later be harvested.
- Existing species-specific meats, smoked forms, freshness effects, trophy drops and native creature AI remain in place. The same threat-tier hunting permit is checked before a player can butcher a carcass they personally killed; wildlife-killed carcasses remain available as scavenged resources.
- Added matching RU / EN names and instructions, 3 carcass sizes × 3 butchery-stage block models, and original 16×16 pixel textures for hide, flesh, bones and sinew.
- Added a recipe: 3 Animal Sinew -> 2 String.

## Data compatibility and limits

- Existing `prehistoric_survival_carcass_resources` SavedData is backward-compatible: old records load with their remaining biomass as meat, but are not retroactively made into visible carcass blocks.
- Carcass records remain dimension-local, capped at 128 per dimension, use loaded chunks only, and expire after 12,000 game ticks (10 minutes).
- Carcass blocks have no item form and are not listed in creative tabs; they are ephemeral world remains.
- Unsafe or unsupported death positions continue using the old harvest fallback, avoiding dropped-loot duplication.

## Validation still required

- GitHub Actions build and packaged JAR resource inspection.
- In-game test on small / medium / large land species, juveniles, four orientations / placement surfaces, underwater / fish / flying fallback, all three harvest stages, knife durability, save/reload, ten-minute decay, scavenger feeding versus player harvesting, and multiplayer interaction.
- Verify every new carcass model and texture visually with the complete modpack. CI cannot certify the visual result or third-party mob behavior.
