# Prehistoric Survival 1.10.30 — size-aware tracking textures

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Work branch: `feature/1.10.26-survival-immersion`
- Base: `feature/1.10.10-ecosystem-overhaul`

## Added in 1.10.30

### Six separate footprint textures
- Herbivores: small cloven hoof, medium three-toed broad foot, large heavy megaherbivore footprint.
- Predators: small, medium and large three-toed claw marks with different toe spacing, pad shape and depth.
- Blood spoor remains a separate visual mark.
- Textures are 32×32 transparent RGBA PNGs and have independent particle definitions.

### Correct size selection
- New tracks store the physical size tier from `WildlifeBodyProfile.sizeTier(mob)`.
- Tiers 1–2 use small textures; tier 3 uses medium; tiers 4–5 use large.
- Track inspection reports the same size class.
- Old saved spoor entries without `SizeTier` are migrated using their saved body width; no world wipe is required.
- The visible nearby track cap is raised from 18 to 24 while keeping a bounded client particle budget.

## Test checklist
1. Compare tracks from a small raptor, a medium predator and a giant predator.
2. Compare tracks from a small herbivore, an ornithopod-sized herbivore and a large megaherbivore.
3. Confirm the largest textures occupy more ground area but do not cover neighboring marks.
4. Save/reload a world created before 1.10.30 and inspect old tracks.
5. Check track direction, age fade, blood marks and shift-right-click inspection.
6. Test with multiple nearby animals to check particle count and frame rate.

## Build verification
- GitHub Actions run `50775214148`, job `156687516452`: `BUILD SUCCESSFUL` (Minecraft 1.20.1 / Forge 47.2.0 / Java 17).
- Artifact `17427006609`: `prehistoric-survival-1.10.30`.
- Final JAR: `prehistoric_survival-1.10.30.jar` (581,284 bytes).
- Verified in the JAR: all six 32×32 PNG textures, all six particle JSON definitions, `WildlifeTracking`, `TrackingParticleTypes` and the particle registration class.
- JAR SHA-256: `d69132a6f62e91b263bd2388afdea5e9d84a6a91f340df50122884f2576a3f04`.
- Build is not an in-game visual test. Test the six size classes, old-world spoor loading, track readability and particle performance before merging.
