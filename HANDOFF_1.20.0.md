# Prehistoric Survival 1.20.0 — Fieldcraft & Camp Mastery

Branch: `feature/1.20.0-fieldcraft-camp-mastery`

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Included

- Persistent two-tier upgrades for drying racks, tanning racks, water cisterns, rain collectors, bone workbenches, fletching racks, scarecrows, watchtowers, alarm posts, field clinics, spiked barricades, sawhorses, ironworking stations and palisade walls/gates.
- Upgrade interaction: crouch + right-click with 3 cobblestone for tier I; crouch + right-click with 2 iron ingots and 1 reinforced rope for tier II. The upgrade level is saved per block position and dimension. Breaking the block removes its saved upgrade.
- Functional station effects: faster drying/water collection, better tanning yield, improved bone-plate output, more arrows/planks/iron sheets, larger defence/detection radii, better clinic treatment and local palisade protection.
- Camp Hearth right-click now displays current camp effects, current comfort status and the next upgrade's benefits/costs in chat instead of a short-lived action-bar line.
- Expedition Ration: 12 food, 12 hydration, short movement/recovery effect, and a recipe yielding 3.
- Tinder Bundle: 4 minutes of campfire fuel and 55% camp-base ignition chance. Flint Spark: 70% ignition chance (65% relight chance). Coal Fragment: 2 minutes of fuel.
- Steel Hunting Spear reuses the established hunting-spear 3D geometry and transforms with its own steel-head texture.
- Fur armor has dedicated item sprites and full 64×32 armor-layer textures.
- Carcass models now show visible rib cages and meat sections through fresh, skinned and bone stages.
- Hunt progression is soft-scaled rather than a hard carcass lock. Dangerous prey becomes harder to fight before the required hunting experience; carcasses remain dressable. First careful dressing awards hunting experience. Additional 500-XP milestones are attached to hunt, discovery and tracking achievements.
- A stuck crawl/swimming pose is cleared once the player's standing hitbox fits; real underwater/low-ceiling crawling remains allowed.

## Balance notes

- Tier I costs 3 cobblestone.
- Tier II costs 2 iron ingots + 1 reinforced rope.
- Tier I/Tier II production times: 80%/50% of base.
- Dangerous prey combat readiness starts at 50% outgoing damage; it ramps toward 100% by the relevant hunting XP threshold. Incoming creature damage receives at most a 15% increase while unprepared.
- Butchery is never blocked by hunting rank. Higher-rank trophy eligibility can still follow the hunting progression.

## Verification status

- Resource JSON/PNG and Minecraft client rendering must be validated against the built JAR.
- CI build is required before distributing the JAR.
- No in-game survival playtest is claimed by this handoff.
- Keep this work on the feature branch and in a Draft PR. Do not merge to `main` without explicit approval.
