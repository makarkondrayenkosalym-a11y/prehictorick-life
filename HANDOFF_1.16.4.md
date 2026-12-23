# Prehistoric Survival 1.16.4 handoff

- Target: Minecraft 1.20.1, Forge 47.2.0, Java 17.
- Version: 1.16.4.
- Changed `assets/prehistoric_survival/models/item/bedroll.json`: the inventory item now inherits the existing low-profile 3D bedroll block model, with compact GUI, ground, fixed and hand transforms.
- Existing bedroll block geometry and texture files are reused; no new binary texture was generated or replaced.
- No changes to placement, sleeping, collision, recipes, or world-save data.
- Previous 1.16.3 scarecrow ward correction remains in main.
- Validation: GitHub Actions build for this version must complete successfully before distributing the JAR. A fresh client launch is still needed for in-game visual confirmation.
