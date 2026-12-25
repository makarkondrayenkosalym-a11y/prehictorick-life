# Prehistoric Survival 1.27.0 — Carcass scent and scavenger ecology

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Changes
- Scavengers can detect carcasses across a larger but still local area (maximum 42 blocks).
- Ordinary catalogue predators use a smaller detection radius than dedicated opportunistic scavengers.
- Detection radius scales with body size, remaining meat and carcass freshness.
- Rain and thunderstorms suppress scent, making weather relevant to scavenger behaviour.
- Journal species groups written in English (predator / carnivore / dangerous) are now recognised alongside Russian group labels.
- Existing staged butchery, carcass decay, scavenger healing, SavedData and player progression remain in place.

## Safety and compatibility
- No new dependencies, blocks, items, NBT fields or network protocol changes.
- Searches remain staggered and rate-limited per mob.
- No global entity scans, chunk tickets, forced chunk loads or world-block mutation.
- Existing carcass SavedData schema is unchanged.

## Validation still required
- CI compilation and artifact inspection.
- In-game checks for scavenger detection distance, rain / thunder suppression, pathfinding, decay and staged field dressing.
- Dedicated-server and multiplayer performance.

## Branch policy
- Parent: `feature/1.26.0-scent-and-stealth`.
- Keep PR Draft; do not merge without explicit approval. `main` remains untouched.
