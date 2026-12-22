# Prehistoric Survival 1.11.0 — Brutal survival overhaul

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.67-spider-trap-refine`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17

## Difficulty overhaul
- Hydration drains faster, especially while sprinting, hot or ill.
- Sprinting consumes more stamina; wetness and carried load weigh more heavily on endurance.
- Body temperature changes faster and cold exposure accumulates faster, especially when wet.
- Food freshness is shorter; raw meat and fish spoil sooner, and the general spoilage rate is higher.
- Wounds occur more often, bleed for longer, and can become infected sooner if left untreated.
- Dirty water and wound infections are more likely and last longer.
- Nocturnal noise responses are more frequent: higher spawn chance, larger groups, a larger local cap and shorter cooldown. High-threat predators are still weighted less often than smaller hunters.
- Catalogued predators hit harder according to journal threat tier. Same-species packs can alert one additional hunter.
- River predators acquire swimmers at a greater distance; blood trails persist longer.
- Hunting permits for dangerous and apex creatures require more experience, tracks, discoveries and successful prior hunts.

## Counterplay remains available
- Clean water, waterskins, campfires, roofed camps, drying racks and preserved food are more valuable.
- Treat bleeding immediately; use splints for sprains and herbal medicine for infections.
- Avoid loud work after dark, use palisades and bone spikes, scout river crossings and keep an escape route.
- The in-game field guide now contains a dedicated hardcore-survival section.

## Validation boundary
- Source changes are isolated on the feature branch; `main` is not modified.
- A successful CI build and resource validation are required before distributing the JAR.
- In-game testing remains necessary for actual damage balance, spawn pressure, illness pacing and survival drain. Compilation cannot establish that the overall difficulty feels fair.
