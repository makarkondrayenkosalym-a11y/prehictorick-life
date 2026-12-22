# Prehistoric Survival 1.10.20 — Night-hunt tuning

- Working branch: `feature/1.10.10-ecosystem-overhaul`; default `main` remains untouched.
- Based on 1.10.19, which integrates the separate improved night-hunters branch and caches candidate / species classification.
- Fresh-install `nightHuntNoiseEventsToAttractPredators` now defaults to 2 points and accepts values from 1 to 12.
- One block break, block placement or combat event supplies 2 points; sprint movement supplies 1 point per recorded noise event.
- A threshold of 1 enables a more dangerous profile where a single recorded movement-noise event can trigger a hunt.
- Existing configs with the old value 4 are still valid; runtime logic caps the effective threshold at 2.
- Build verification is required for this exact commit; actual in-game spawn cadence and multiplayer balance remain untested.
