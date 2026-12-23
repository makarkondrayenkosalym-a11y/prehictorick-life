# Prehistoric Survival 1.19.1 — Bedroll and Hearth Fix handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.19.1.
- Branch: `fix/1.19.1-bedroll-render-and-hearth-recipe`, based on `feature/1.19.0-survival-overhaul`. The main branch is unchanged.

## Bedroll rendering repair
- `BedrollBlock` still extends `BedBlock` so the existing sleep interaction and two-part bed behavior are preserved.
- Explicitly overrides `getRenderShape` to `RenderShape.MODEL`. BedBlock's default animated renderer bypasses the custom blockstate JSON; the override sends this camping mat through its normal blockstate / block-model assets instead.
- Rebuilt the quilt, canvas, leather edging and pillow as original 16x16 RGBA pixel-art textures.
- The item model now uses `minecraft:item/generated` and a dedicated rolled-bedroll icon instead of inheriting the multi-part placed block model. Hand / GUI transforms were adjusted for a readable bundle.
- The block remains a thin ground mat; collision shape remains low profile. Sleep rules and the no-respawn-point message are retained.

## Camp hearth recipe and status
- Changed `camp_hearth.json` centre ingredient from `minecraft:campfire` to `prehistoric_survival:campfire_base`.
- The mod's campfire base has its own primitive recipe using dry branches, bark cord and logs; it is the reachable progression ingredient.
- Right-clicking the hearth now reports level, defense radius, workstation count, defense count, storage count, roof, lit fire, rest readiness and nearby drying rack.
- Crouch + right-click upgrade flow and material costs are unchanged.

## Build and packaged-JAR validation
- GitHub Actions push run 51363704017: success; PR validation run 51364300464: success.
- JAR: prehistoric_survival-1.19.1.jar, 985,672 bytes.
- 494 JSON resources parse; 151 PNG resources decode successfully.
- Verified the packaged JAR contains the bedroll blockstate, all referenced head/foot/item models, four block texture maps, rolled item texture, BedrollBlock class, hearth recipe and campfire-base recipe.
- Hearth recipe centre ingredient is prehistoric_survival:campfire_base.
- The checksum for the exact downloadable JAR is recorded in the validation section of PR #28.
- Draft PR #28: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/28.

## Runtime validation still required
- Check assets/prehistoric_survival/textures/block/bedroll*.png, textures/item/bedroll.png, bedroll blockstate and head/foot/item models inside the packaged JAR: complete and valid.
- Confirm all bedroll texture PNGs decode and every model texture reference resolves.
- In-game test both placed parts in all four facings, night / thunder sleep, waking, item in GUI and both hands.
- Test hearth recipe in recipe book / JEI using the obtainable campfire base, then test camp status with and without shelter, burning fire, drying rack and at every tier.
- No claim of live gameplay verification: the JAR has not yet been launched in the complete modpack.

## Guardrails
- No changes to `main`.
- Preserve existing world block IDs, bed save data and sleep behavior.
- Keep PR Draft until runtime testing; do not merge without explicit user approval.