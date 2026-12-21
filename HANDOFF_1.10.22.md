# Prehistoric Survival 1.10.22 — handoff

## Repository state

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Development branch: `feature/1.10.10-ecosystem-overhaul`
- Target Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod version: 1.10.22
- Pull request: #9, still targeting the existing development base branch. Do not merge to `main`.

## Changes

### PopulationDirector
- Recognises additional registered pterosaur / flying-creature families by registry path, without adding hard dependencies or inventing registry IDs.
- Spreads flying species across the main Overworld land habitats instead of restricting Pteranodon to jungle, Dimorphodon to beaches and Harpy to mountain biomes only.
- Keeps flyers out of ocean spawn pools and leaves actual flight movement to the source entity AI.
- Applies a minimum weight target for flyer species in both source-mod entries and dynamically discovered species; per-entry weight remains capped at 240.
- Gives common small and medium flyers larger natural group ranges, while Harpy / large specialist flyers stay scarce.
- Corrects the taxonomy: Phorusrhacidae / terror birds are flightless ground hunters and are no longer included in the aerial count.
- Widens compact terrestrial dinosaur habitats while preserving Dodo's coniferous-forest rule.
- Expands integration to registered safe Alex's Mobs wildlife. MONSTER-category / known hostile entries, MISC entities and ordinary small fish remain excluded; source natural tables, category caps and spawn checks remain active.
- Extends `/prehistoric diagnose` with the safe Alex's Mobs wildlife count.

### Field Journal
- Dynamically discovered pterosaur-like entities receive a flying-wildlife group, broader habitat note and matching behaviour description.

### Documentation
- Bumped `mod_version` to 1.10.22.
- Updated the population profile config comment.
- Added the 1.10.22 roadmap milestone and test checklist.

## Validation status

- Static source edits used exact single-occurrence replacements; each targeted code block was checked before updating.
- GitHub Actions build and JAR inspection are pending for this branch update.
- In-game testing is still required for actual flight AI, biome distribution, mob density, TPS and multiplayer. CI compilation alone cannot verify source-mod movement behaviour.

## Next planned work

1. Check and tune actual species density using `/prehistoric diagnose` in forests, plains, deserts, taiga, mountains and wetlands.
2. Continue the food-web pass: prey recognition, carcass / meat sizing and predator-prey balance.
3. Improve herd migration and threat reactions.
4. Proceed to pack hunting / ambushes and performance profiling only after the new population mix is playtested.
