# Prehistoric Survival 1.10.36 — handoff

## Target and Git state
- Minecraft 1.20.1
- Forge dependency range [47,48); the user's game runtime is Forge 47.4.23.
- Java 17
- Working branch: `feature/1.10.36-jungle-crocs-expedition`
- Pull request: #16 (Draft), base: `fix/desert-predator-density-1.10.33`
- `main` was not modified.

## Wildlife and spawn changes
1. Increased the jungle / plains terrestrial predator ladder and added path-based recognition for Baryonyx, Suchomimus, Irritator, Guanlong, Monolophosaurus, Acrocanthosaurus, Concavenator, Gorgosaurus and Tyrannotitan.
2. Added an optional-wildlife registry-path bridge so selected Not Enough Dinosaurs entities are integrated even when the mod namespace differs: Titanoboa, Dimetrodon, Nigersaurus, Edmontonia, Ajnabia, Oviraptor, Tapejara, Protoceratops and Shunosaurus.
3. Titanoboa is a rare, solitary high-threat jungle / wet-tropical-lowland encounter. It is not force-spawned.
4. Crocodilians are recognised by registry path: alligator, caiman, crocodile, gharial and gator variants. They receive jungle / swamp / mangrove / river habitat matching and shoreline-aware natural ground placement.
5. Mangrove Caimans use natural groups of 3–5. Other crocodilians use smaller groups; albino variants remain very rare.
6. Ordinary crocodilian groups are exempted from the large-apex territory exclusion, so members of the same pack are not cancelled just because another member spawned nearby.
7. Registry-path optional wildlife is included in `/prehistoric diagnose`; optional mod namespaces are included in the nearby species report.
8. Semi-aquatic predator weighting is constrained so optional species do not take the entire shared creature cap. Megalodon handling from 1.10.35 remains unchanged.

## Hunting, camp and field journal
- Retained the existing hunting progression, permit tiers, spear requirements, primitive snares, trophies, knife harvesting, persistent footprints, blood spoor and field journal.
- Comfortable camp check: roof + lit campfire + nearby bed / chest / barrel / Camp Cache. The scan remains local and loaded-chunk-only.
- Resting on the ground at a comfortable camp gives faster stamina recovery and 18% lower hydration loss while not sprinting.
- Added a persistent shared expedition objective for 12,000 ticks (10 minutes total) of prepared-camp rest. Progress is stored in Overworld SavedData and contributor rewards use the existing pending-reward system.
- Added the camp-rest counter to the server-to-client journal packet and to the Expedition tab.
- Expanded the in-game guide with hunting permits, tracks, clean harvesting, waterskin use, camp setup and food storage.

## Camp Cache correctness
- Stored perishable food now ages at 0.25× the configured carried-food rate.
- A per-stack NBT marker makes freshness tooltips use the same quarter-speed rate as the actual stored-food ageing calculation.
- The item is aged at carried-food speed up to the moment it enters storage; the marker is cleared when it is withdrawn, so normal inventory ageing resumes.
- The final cache interval is applied before extraction. Unloaded cache time remains paused after a chunk is reloaded, matching the existing cache loading policy.

## Build and artifact verification
- Push workflow run #50797936237 (final documented source head): success.
- Pull-request workflow run #50797946657 (final documented source head): success.
- Artifact ID: 17435673441 (`prehistoric-survival-1.10.36`).
- JAR size: 581,465 bytes.
- JAR SHA-256: `1ad0474b105357a0a0c9368c729fb4fee59cb88dcc3b2fc53fc13257e5e579d5`.
- ZIP SHA-256: `610412f97201c9c54dfcf33641cd4c7a5116c1e6f46e16ab40e065d65610aecb`.
- All 188 JSON resources inside the JAR parse successfully.
- Verified `META-INF/mods.toml`: mod ID `prehistoric_survival`, version `1.10.36`, Minecraft range `[1.20.1,1.21)`, Forge range `[47,48)`.
- Verified compiled classes for PopulationDirector, OptionalPrehistoricSpawnCompatibility, JournalData, ExpeditionData, SurvivalNeeds, FieldJournalScreen, JournalNetwork, FoodPreservation and CampCacheBlockEntity.
- JAR packaging and bytecode/resource presence checks passed. They do not prove live spawn frequency or third-party mob AI compatibility.

## Optional creature mods
- ProjectGator 1.20.1 Forge 1.2.0 provides alligators, crocodiles, caimans and gharials; it requires GeckoLib.
- Not Enough Dinosaurs 1.20.1 Forge 1.3.0 adds Titanoboa and further land species. Both remain optional: code integrates matching registered entity paths rather than linking a required compile-time dependency.
- Use matching gameplay mod versions on the server and every client.

## Runtime test checklist — still required
1. Launch the full modpack with Forge 47.4.23 and inspect `latest.log` for registry / mixin / spawn-placement errors.
2. Check jungle, ordinary swamp, mangrove swamp, river and plains using `/prehistoric diagnose`.
3. Verify ProjectGator alligators / crocodiles / gharials and Alex's Mobs Caimans appear near water; mangrove should show larger Caiman groups.
4. Verify Titanoboa is rare and solitary in jungle / wet tropical areas when Not Enough Dinosaurs is installed.
5. Verify the extra NED terrestrial species are recorded in the journal and appear in plausible habitats; check Dimetrodon and Spinosaurus are associated with wetlands.
6. Follow / inspect tracks, test nearby predator awareness and check hunting permits / knife harvest output.
7. Rest in a comfortable camp and confirm stamina, hydration and shared expedition camp objective progress; test two-player reward delivery and save / reload.
8. Put raw meat in the Camp Cache, compare freshness tooltip after several minutes, remove a partial stack and verify normal ageing resumes in inventory.
9. Measure entity counts and server TPS with the full creature roster; check mob caps and natural spawn conditions.
10. Test a multiplayer client/server pair using the same JAR.

## Caveats
- The assistant did not launch the user's full local modpack or perform live gameplay tests. CI proves compilation and packaging, not actual ecosystem balance.
- Natural spawn weights only influence vanilla spawn selection. Biome tags, mob categories, light / placement conditions, available chunks, mob caps and each source mod's own rules still matter.
- Existing mobs in generated chunks are not automatically moved or respawned.
- Keep this PR in Draft until runtime checks are completed.
