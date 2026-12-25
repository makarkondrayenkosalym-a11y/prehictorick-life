# Prehistoric Survival 1.30.0 — Handoff

## Target
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Mod version: 1.30.0

## Changes
- Predator target scoring now more strongly favours prey that has not noticed the hunter, giving the creature's native AI a better ambush opportunity.
- Bleeding prey receives a modest tracking / target-priority bonus regardless of herd classification.
- Active pursuits re-check prey threat and physical size every 20 ticks. If a pack disperses and the target becomes unsuitable for a lone hunter, the hunt is abandoned.
- Pursuits are bounded by target memory, time out after prolonged loss of sight, abandon long-range pathing that makes no progress, and have a maximum duration.
- A failed hunt adds a short retry delay and avoids the exact same prey entity for 300 ticks.
- Successful kills retain the existing separate rest timer; player self-defence and third-party creature movement / attack AI remain untouched.

## Guardrails
- No new dependencies, registry entries, items, blocks, packets or SavedData schema.
- No forced spawning, teleportation, global entity scans, chunk tickets or forced chunk loading.
- Native creature-mod navigation, movement, attack goals, damage, and animations remain authoritative.
- The main branch is unchanged. Pull request remains Draft and must not be merged without explicit approval.

## Runtime verification still needed
- Confirm target scoring creates a perceptible ambush advantage in-game.
- Test pack dispersal and ensure solo hunters release prey that is beyond their supported threat / size tier.
- Test line-of-sight loss, terrain-blocked paths, stuck hunts, same-prey cooldown and successful-kill rest.
- Test aquatic / marine hunters and dense wildlife performance on a dedicated server.

CI compilation and artifact checks are separate from in-game verification.
