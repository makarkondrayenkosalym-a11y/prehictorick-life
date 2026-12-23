# Prehistoric Survival 1.18.0 — Living Camp handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.18.0.
- Branch: `feature/1.18.0-living-camp`, stacked on `feature/1.17.0-field-butchery`. `main` remains unchanged.
- Latest validated source commit: `71f46b01daa6188f0ae5b750a57410d8e7e2f69d`.

## Implemented

### Expedition Hearth and camp progression
- New craftable Expedition Hearth anchor, persistent in blockstate with four states: tier 0, I, II and III.
- Right-click inspects the camp; crouch + right-click attempts an upgrade.
- Upgrade costs:
  - Tier 0 -> I: 12 cobblestone, 8 sticks, 4 leather.
  - Tier I -> II: 8 bones, 4 tanned hides, 4 iron nuggets.
  - Tier II -> III: 12 stone bricks, 8 tanned hides, 8 string, 4 iron ingots.
- The camp status shows local workstation, defense and storage counts.
- Upgraded comfortable camps modestly reduce hydration loss, improve stamina recovery and bring body temperature closer to a safe resting temperature.

### Workstations and defenses
- Existing drying rack, tanning rack, bone workbench, field clinic, fletching rack, saw-horse and rain collector count as functional camp workstations.
- Existing scarecrows, alarm posts, spiked barricades, reinforced palisades / gates and watchtowers count as defenses.
- Scarecrow ward radius increases by 2 blocks for each hearth tier (base 10, maximum 16). Threat-category filtering is unchanged.
- Noise-triggered night hunters near a tier I+ hearth raise a camp-raid warning. Alarm posts sound and watchtowers use the strongest warning message. The existing bounded night-hunt spawner and target AI remain in use.

### Camp Cache insulation
- Crouch + right-click a Camp Cache to upgrade storage insulation; normal right-click still opens the inventory.
- Tier 0: 25% of normal spoilage speed (existing behavior).
- Tier I: 18%, costs 8 leather + 4 string.
- Tier II: 12%, costs 6 tanned hides + 4 charcoal.
- Insulation tier persists in block-entity NBT. Each stored food stack records the actual cache rate. Existing cache NBT loads as tier 0.
- Before insulation changes, stored items are aged at the old rate; after the upgrade, their saved rate is updated, avoiding a free freshness reset.

## Validation still required
- CI build and packaged JAR resource inspection.
- In-game test of all hearth upgrade costs, state persistence after save / reload and after break / replace.
- Test Camp Cache ageing at 25 / 18 / 12% over time, including taking food out after an upgrade and save / reload.
- Test station and defense counts, scarecrow radii 10 / 12 / 14 / 16, alarm-post sound, watchtower warning, and night-hunt raids in multiplayer.
- Confirm old no-hearth camps retain their former comfort behavior.

## Build and packaged-JAR validation
- GitHub Actions push build #1246 / run `51359432725`: **success**.
- Artifact: `prehistoric-survival-1.18.0` (ID `17674505766`).
- Packaged JAR: `prehistoric_survival-1.18.0.jar` (969,427 bytes).
- All 484 JSON resources parse; all 144 PNG resources decode successfully.
- Verified the packaged JAR contains CampHearthBlock, ExpeditionCamp, CampCacheBlockEntity, four hearth level models, blockstate, recipe, loot table, and both corrected hearth-wood / fletching-rack textures.
- JAR SHA-256: `c62fbf96d9a94b978291a31dd67323241003f64783f26912c32d30a4159827ce`.
- Runtime playtesting has not yet been performed; use the in-game test checklist above.

## Guardrails
- Local scans remain bounded and loaded-chunk-only; no chunk forcing was added.
- Night raids reuse the existing noise-response system and its per-player cooldown / local predator cap.
- No changes to `main`; do not merge without explicit user approval.
