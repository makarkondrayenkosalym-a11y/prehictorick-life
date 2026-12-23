# Prehistoric Survival 1.19.0 — Survival Overhaul handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.19.0.
- Branch: `feature/1.19.0-survival-overhaul`, stacked on `feature/1.18.0-living-camp`. `main` remains unchanged.

## Implemented

### Fur clothing
- Added Fur Hood, Fur Coat, Fur Leggings and Fur Boots as vanilla armour-slot equipment.
- New Fur Armor Material: modest armour values, leather equip sounds, repairable using Tanned Hide.
- Recipes use tanned hide, wool and animal sinew.
- Added individual 16x16 pixel item icons and two 64x32 armour-layer textures.
- Existing leather armour insulation remains. Fur increases cold insulation; wet fur provides a reduced benefit. Fur has only modest heat insulation, so the set is not a universal temperature solution.

### Heat exposure
- Added persistent Heat Exposure to the existing SurvivalNeeds player NBT.
- Prolonged hot outdoor conditions trigger one warning, then additional hydration consumption and gradual weakness / movement slowdown at higher exposure levels.
- Entering water, rain or cooler conditions reduces exposure. The system does not apply sudden damage or injury merely for entering a hot biome.
- Heat exposure is reset in creative / spectator modes and when body temperature is disabled. Old player data safely starts with zero exposure.

### Targeted field medicine
- Added a slow-use Antiseptic Dressing item, crafted from one Bandage and one Field Poultice.
- The dressing can stop bleeding and clear a wound infection.
- Added selective wound-infection treatment to SurvivalIllnesses; a stomach infection has its own timer and is not removed by wound care.
- Existing bandage, splint and full Herbal Medicine behavior remains available.

## Validation still required
- CI build and packaged JAR resource inspection.
- In-game test of item registration, all four armour slots, repair ingredient, durability, item icons and armour texture rendering.
- Check dry / wet fur warmth in cold, rainy, temperate and hot biomes.
- Check hot-weather warning cadence, water / rain / shade recovery, hydration pressure and disabling body temperature.
- Test antiseptic dressing with bleeding only, wound infection only, both together, stomach illness only, and multiplayer.
- Confirm old player injury / illness NBT survives world upgrades.

## Guardrails
- Existing main and earlier draft PRs remain unchanged.
- No new global scans, chunk tickets, forced spawns or third-party dependency requirements.
- Keep this PR Draft until runtime testing on the complete modpack; do not merge without explicit user approval.