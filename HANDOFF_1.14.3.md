# Handoff — Prehistoric Survival 1.14.3

Target: Minecraft 1.20.1 · Forge 47.x · Java 17

## Bedroll texture overhaul
- Replaced `textures/block/bedroll.png` with a worn olive canvas sleeping surface.
- Replaced `bedroll_canvas.png` with tan woven canvas.
- Replaced `bedroll_leather.png` with dark brown leather edging and strap texture.
- Replaced `bedroll_pillow.png` with a light padded cream pillow texture.
- All four files are 16×16 RGBA PNG textures, built from one matching pixel-art palette.
- Existing block models already reference these four maps in foot/head variants; no blockstate, geometry, placement, or sleep logic changes.

## Validation
- Verify all four PNG files are valid and exactly 16×16.
- Build/package with the project CI workflow.
- In-game visual review is still required to confirm the final look from top and side angles.
