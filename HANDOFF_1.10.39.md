# Prehistoric Survival 1.10.39 — crafting, textures, and food icon hotfix

Target: Minecraft 1.20.1 · Forge 47.x · Java 17

## Included
- Reworked the flint hatchet icon as a larger dark charcoal flint head with a clearer wooden handle.
- Added explicit first-person and third-person display transforms for the flint hatchet, retaining the vanilla handheld model parent.
- Improved the dry branch item icon and the bark material used by the fallen-branches ground patch.
- Added a craftable Field Crafting Guide. Right-clicking it opens an in-game screen describing pebble/branch gathering, two-pebble flint crafting, the flint hatchet, and the stone-hatchet upgrade.
- Kept the flint recipe based on exactly two flint pebbles.
- Replaced three invalid meat PNGs: small game meat, smoked velociraptor meat, and raw dilophosaurus meat. The latter was found during full texture validation.
- Updated Russian and English item and guide text.

## Validation
- Source and resource JSON syntax will be checked in the build.
- All packaged item PNGs will be decoded after the JAR is built.
- Actual Minecraft rendering and right-click gameplay still require an in-game test.
