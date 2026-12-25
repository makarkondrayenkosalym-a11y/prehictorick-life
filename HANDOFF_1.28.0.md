# Prehistoric Survival 1.28.0 — Carcass competition and herd warning

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## New gameplay
- Carcass feeding uses a runtime-only 100-tick claim to prevent multiple scavengers repeatedly trying to feed simultaneously.
- Claim priority combines Field Journal threat rating and body width. A challenger needs a clear dominance advantage to displace an existing claimant; equal rivals wait for expiry.
- The active feeding goal refreshes its claim while navigating and releases it on stop. Dead / unloaded claimants cannot hold a permanent lock.
- Only the current claimant consumes one carcass resource unit.
- When a recognised predator successfully feeds, up to two nearby, visible herbivore herd species receive an alarm. Existing panic / flight, juvenile protection and regrouping goals handle the response.
- Herd and predator role classification now accepts Russian and English group labels.

## Compatibility and performance
- No new dependency, block, item, network packet or SavedData schema change.
- Claims are deliberately not persisted; no stale claim survives server restart.
- Uses one local 16-block herd search per successful feeding, limited to two distinct species groups and rate-limited per predator.
- No forced chunk loading, global entity scans, direct combat commands or replacement of source-mod AI.

## Validation still required
- CI compilation and artifact inspection.
- In-game checks for equal-rank competition, high-dominance takeover, lease release, carcass depletion, predator warning, herd panic and juvenile guardian behaviour.
- Dense-population dedicated-server and multiplayer checks.

## Branch policy
- Parent: `feature/1.27.0-carcass-ecology`.
- Keep PR Draft; do not merge without explicit approval. `main` remains untouched.
