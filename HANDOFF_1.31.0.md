# Prehistoric Survival 1.31.0 — Handoff

## Target
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Mod version: 1.31.0

## Changes
- Pack hunters still alert up to four eligible same-species companions to the same prey.
- The first two supporters receive distinct flank roles and approach opposite sides of the prey relative to the pack leader.
- Remaining supporters join using their native movement / combat routines.
- Flank approaches are land-only, use loaded safe ground with headroom, recalculate every 10 ticks and try small angular alternatives around obstacles.
- At a size-scaled striking distance, flankers stop their approach so native attack goals can take over.
- If a flank path cannot be found after three attempts, the role is released and native direct pursuit remains available.
- If the leader gives up or changes target, flankers stop following the stale shared target.
- During the leader's pursuit, prey threat / size is rechecked against pack members actively targeting the same prey, not merely idle animals nearby.

## Guardrails
- No new dependencies, registry entries, items, blocks, packets or SavedData schema.
- Role / target / leader markers use bounded per-entity persistent data and expire after 600 game ticks.
- Searches are local and loaded-only. No forced entity spawning, teleportation, global scans, block changes or chunk loading.
- Third-party damage, attack animations and native navigation remain authoritative; the custom goal only performs the flank approach and yields at close range.
- Aquatic and marine predators keep their existing routines.
- The main branch is unchanged. Pull request remains Draft and must not be merged without explicit approval.

## Runtime verification still needed
- Confirm followers move to opposite flanks rather than converging behind the leader.
- Test blocked paths, narrow ravines, trees / cliffs, uneven ground, and prey moving while the flank route is active.
- Confirm native attack goals take over promptly once flankers close in.
- Test leader death / target loss, follower role expiry, pack dispersal, aquatic hunters and high-density server performance.

CI compilation and artifact inspection are not a substitute for in-game testing.
