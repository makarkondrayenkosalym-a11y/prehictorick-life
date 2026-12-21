# Prehistoric Survival 1.10.19 — Night-hunt integration hardening

- Working branch: `feature/1.10.10-ecosystem-overhaul`; default `main` remains untouched.
- Integrated PR #10 from `feature/night-hunters-noise-attraction` into the ecosystem branch.
- Night-hunt candidates now come from the Field Journal roster and are weighted by threat tier; small hunters dominate, large threats use smaller groups, and threat 8+ candidates spawn alone.
- One strong noise event (block break, block placement or combat) supplies two noise points. Ordinary movement noise supplies one point and can accumulate within the configured window. The old config threshold is capped at two effective points.
- Predators in the journal's land-predator roster clear up to four natural leaf blocks per two-tick check while chasing a player. Player-persistent leaves are skipped; the logic respects `mobGriefing` and never force-loads chunks.
- Added a cache for journal species classification and for the candidate pool to avoid repeated roster scans during dense pursuits.
- Expanded `/prehistoric diagnose` with night-hunt enabled state, effective noise threshold, response chance, time window, cooldown, local cap, nearby hunter count and threat-tier candidate totals.
- In-game testing of actual spawn cadence, leaf clearing, rare apex frequency and TPS is still required.
