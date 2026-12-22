# Prehistoric Survival 1.10.67 — spider spawn control and iron trap refinement

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.67-spider-trap-refine`
- Base: `main` at `d5a15533fcd70c48294d0fdc7615af32a59af99e`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17

## Changes

### Spider control
- Keep the existing vanilla spider, cave spider and creeper suppression.
- Extend the spider rule to hostile third-party entities whose registry path contains `spider`.
- Do not suppress passive / neutral spider-like creatures solely because their name contains "spider".
- Apply the filter at both spawn-placement and finalization events, matching the existing Forge event strategy.

### Iron bear trap
- Require a stone-tier pickaxe or better for the trap to drop when mined.
- Add the trap to Minecraft's `mineable/pickaxe` and `needs_stone_tool` tags.
- Preserve the existing five-second re-arm, damage, slow and loot-table behavior.
- Add RU / EN instructions in the tooltip and field journal.

### Visuals
- Add dedicated 16×16 pixel textures for the steel plate, jaw teeth and spring assembly.
- Use the dedicated textures in both armed and spent models; preserve the current 3D geometry and blockstate transitions.

## Validation still required
- Forge 47.2.0 / Java 17 compile and JAR packaging through GitHub Actions.
- Check every JSON resource in the packaged JAR.
- In game, test natural spider suppression (vanilla and any installed modded hostile spiders), while confirming spawn eggs still work as intended.
- Mine an armed and a spent trap with stone pickaxe, iron pickaxe, hand and unrelated tools; confirm only the correct pickaxe drops the trap.
- Confirm both trap states render with the new texture and the trap still re-arms after five seconds.

The hunting spear's combat values are unchanged in this pass.
