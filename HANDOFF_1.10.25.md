# Prehistoric Survival 1.10.25 — handoff

**Minecraft:** 1.20.1  
**Forge:** 47.2.0  
**Java:** 17  
**Branch:** `feature/1.10.10-ecosystem-overhaul`  
**PR:** #9 → `feature/1.10.5-nests-and-young`  
**Version:** 1.10.25

## Integrated meat system

Fast-forwarded the nine commits from `feature/unique-meat-textures` (PR #12) into the ecosystem branch. The integration was a clean fast-forward: the previous ecosystem branch was an ancestor, with no diverging commits.

- 17 species-specific meat types for notable prehistoric animals.
- General small / medium / large cuts, juvenile meat, insect meat, rare-species meat and rare prime delicacy.
- A matching smoked item for every new raw cut.
- Campfire and smoker recipes, raw and smoked 32×32 item sprites, RU / EN names.
- Freshness percentage, reduced nutrition as meat ages, nausea / poison chance when spoiled, brief premium-cut bonuses.
- Camp Cache pauses food spoilage while items are stored, including unload / reload handling.

The FieldHarvesting implementation retains the shared physical body-size tier from 1.10.23; meat type and yield still account for species, size, threat, juvenile state, hunting skill and field knife.

## 1.10.25 gameplay changes

- Added `PreyThreatAwareness`: vanilla passive prey and eligible low-threat journal animals outside the herd system can notice a visible predator within 14 blocks and move away before being hit.
- Existing herd species are explicitly excluded from the new goal and continue using `HerdEcology` alarm propagation, family defence, fleeing and regrouping.
- Awareness scans are staggered and limited to three per server level per tick.
- Pack support now counts only active, non-baby adults; juveniles and mobs without AI do not inflate group hunting strength.
- Meat freshness tooltips are translated in Russian and English. Russian species names use corrected grammatical forms.

## Build and verification

- CI compiles and packages the mod through the repository's existing Gradle workflow.
- Source code is not considered live-tested until run in Minecraft with the complete optional creature-mod set.
- Required in-game checks: drops / permits / knife / juvenile yields, all smoking recipes, food spoilage, Camp Cache pause after chunk reload, solitary prey avoidance, herd alarms and pack support.
