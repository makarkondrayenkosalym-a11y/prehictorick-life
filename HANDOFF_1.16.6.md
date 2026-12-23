# Prehistoric Survival 1.16.6 handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.16.6.
- Fixed the bedroll blockstate selector: all 16 combinations of facing, occupied and head/foot are now explicitly mapped. This prevents the two halves from falling through an unmatched model variant and rendering invisible.
- Replaced the invalid pillow PNG and refreshed the matching 16×16 RGBA bedroll cloth, canvas and leather textures. The same maps are used by the placed bedroll and its 3D inventory/hand model.
- Refreshed the alarm-post and spiked-barricade 16×16 textures; the barricade now has tapered stake tops with a separate cut-tip texture.
- Added explicit GUI, ground, fixed and first-/third-person transforms for the alarm post and spiked barricade item models.
- Added a Gradle texture-manifest task. It decodes the checked-in base64 texture manifest into generated resource PNGs during processResources; generated maps override the previous bundled maps.
- Validation still required: CI build/JAR resource inspection, then a fresh client launch to inspect the bedroll placed in all four orientations, pillow in both hands, alarm post and barricade from inventory and world views. CI cannot prove the in-game visual result.
