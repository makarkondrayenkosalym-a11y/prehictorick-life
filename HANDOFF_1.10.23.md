# Prehistoric Survival 1.10.23 — handoff

## Repository
- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.10-ecosystem-overhaul`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod version: 1.10.23
- Work remains on the existing development PR branch; `main` is untouched.

## Implemented

### Shared physical body profile
Added `WildlifeBodyProfile`, which derives a bounded tier (1–5) from live entity width, height and maximum health. The profile does not depend on specific optional-mod classes or invented registry IDs.

### Field harvesting
- Field-harvest yield now uses the greater of the journal/threat baseline and physical body-size tier.
- Existing clean-knife bonus, hunting XP bonus, fish harvesting, hide/bone yield and permit checks remain intact.
- Clean-harvest feedback includes the resulting body tier.

### Food web
- Carcass resource units now scale with body tier (1, 2, 4, 7 or 10).
- Existing saved carcass records remain compatible; only newly-created carcasses use the new size calculation.
- Scavengers may use both journal species labelled as predators and those labelled as dangerous.
- Existing decay interval, maximum age, per-dimension cap and loaded-chunk checks remain unchanged.

### Predator prey selection
- Uses the shared physical size tiers in addition to the existing width gate.
- Lone hunters are restricted to prey no larger than their own size tier.
- Nearby packs may challenge prey one tier larger; apex hunters get a two-tier allowance.
- Prey scoring now weighs relative body size in addition to distance, threat, health and whether prey has noticed the hunter.
- Existing target cooldown, aquatic restrictions, predator-vs-predator exclusion and source-mod combat AI are preserved.

## Validation
- Source changes use bounded calculations and exact, single-occurrence source replacements.
- GitHub Actions compile/package and artifact inspection are pending.
- Actual prey choices, body scaling, carcass feeding, loot balance, TPS and multiplayer behaviour need in-game testing with the full modpack.
- No new third-party dependencies, registry IDs, forced spawns or chunk loads were added.

## Next
1. Observe herd migration and threat reactions in a live world.
2. Improve pack hunting, ambush positioning and predator communication.
3. Profile crowded-biome server performance and tune only from measured results.
