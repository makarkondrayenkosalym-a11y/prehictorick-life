# Prehistoric Survival 1.10.31 — size-aware tracking textures

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Work branch: `feature/1.10.26-survival-immersion`
- Base: `feature/1.10.10-ecosystem-overhaul` (1.10.30)

## Added
- Six original transparent 32×32 spoor textures: small / medium / large herbivores and small / medium / large predators.
- Herbivore footprint silhouettes distinguish a small cloven hoof, a broad three-toed foot and a massive heavy foot.
- Predator footprints have separate raptor-like, medium three-toed and large heavy clawed shapes.
- Particle provider registry and six individual particle definitions added.
- Track generation uses `WildlifeBodyProfile.sizeTier(mob)`: size tiers 1–2 use small, 3 uses medium, and 4–5 use large.
- The size tier is persisted with each track. Older world data without that field is loaded with a body-width fallback.
- Blood prints remain separate; nearby display cap increased from 18 to 24.
- Track inspection now reports small / medium / large class.

## Validation
- Build on commit `c1939cfbe3d33a787be3e75bcea267b266b8b047` succeeded as workflow run `50775214148` for 1.10.30.
- Final synchronized branch commit `bc6b207ccf820c7ca00d0d54c7a113bb42fb753b` built successfully in GitHub Actions run `50776085025`, build job `156690441636`.
- Artifact `17427257037`: `prehistoric-survival-1.10.31`.
- Final JAR size: 581,297 bytes. SHA-256: `b5d4f1752ea10de301d7f3dbc58b6926c4af4991c72c3db66e9af6bfac94508f`.
- JAR inspection passed: all six PNG textures and six particle JSON files are present and valid; `WildlifeTracking`, `TrackingParticleTypes` and the particle registration class are present.
- Verify in game: all six size classes, old-world spoor loading, direction/age fade, multiple nearby animals and performance.
- Do not merge to `main` before in-game validation.
