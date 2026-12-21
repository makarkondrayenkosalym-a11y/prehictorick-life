# Handoff — Prehistoric Survival 1.10.26

## Repository state

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Version: `1.10.26`
- Work branch: `feature/1.10.26-survival-immersion`
- Base branch: `feature/1.10.10-ecosystem-overhaul`
- Pull request: #13 (draft): https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/13

Do not merge into `main` until the in-game tests below have been completed.

## Implemented

### Tracking
- Replaced four faint dust dots with one textured, ground-aligned footprint decal per track.
- Added separate original textures for herbivore hoofprints, predator paw/claw prints and blood.
- Track direction, body scale and age fade are passed into the particle.
- Existing saved track records, inspection and territory logic remain in place.

### Injuries, illness and first aid
- Untreated bleeding accumulates an infection-risk timer.
- After 20 seconds of untreated bleeding, a wound infection is rolled once (18% chance).
- Drinking contaminated water can cause a stomach illness (24% chance).
- Illnesses have persistent timers and recurring symptoms; they increase thirst pressure.
- Added craftable herbal medicine. Recipe: sweet berries + dandelion + brown mushroom.
- Existing bandage and splint remain the treatment for bleeding and sprains; herbal medicine treats illness.

### Wet clothing, weight and camp
- Rain and water increase clothing wetness. Roof cover slowly dries clothing; a nearby lit fire dries it faster.
- Wet clothing increases body cooling.
- Inventory weight is recalculated every 5 seconds; heavy loads increase sprint stamina drain and can slow/stop sprinting.
- A comfortable camp requires a roof, a lit campfire and a nearby chest, trapped chest, barrel, bed or Camp Cache.
- A complete camp moderates body temperature, dries clothing and improves stamina recovery.

### Seasons and ecosystem
- Added a seasonal body-temperature modifier and season-change notices.
- Existing herd migration and forage selection are retained; they already use the four-season cycle.
- Drought and wildfire systems remain integrated with forage conditions.

### Predator hunting
- Target selection now accounts for same-species herd companions.
- Solo predators are more cautious around large defensive groups; pack hunters can challenge guarded prey more readily.
- Existing size, health, age and species-threat scoring is preserved.

## In-game test checklist

1. Walk across suitable terrain after nearby animals move. Check that hoof, predator and blood marks are visible, lie flat on the ground, point in the travel direction and fade with age.
2. Fill a waterskin in swamp water and drink it several times. Confirm illness is chance-based, symptoms persist, and herbal medicine cures them.
3. Take a wound from a hostile mob and leave it untreated. Check that the infection risk is delayed; use a bandage to stop bleeding before it accumulates.
4. Get wet in rain or water. Confirm wetness rises, cold becomes more severe, and shelter/fire dry clothing.
5. Build a roof over a campfire and place a chest, barrel, bed or Camp Cache nearby. Confirm the camp message, faster drying, temperature comfort and stamina recovery.
6. Carry several stacks of heavy blocks and sprint. Confirm stamina drains faster and overload eventually slows movement.
7. Let the world progress through the season boundary. Confirm the season notice and temperature change; verify herds still migrate.
8. Observe a lone predator and a pack near a herd. Confirm that solitary hunters are less likely to attack large guarded groups.

## Verification status

- GitHub Actions run `50771558450` completed `gradle build` successfully for source commit `275e6bbcae0523ed315d39550f2e8b31c8026771` (build job `156675257022`).
- Artifact `17423993312` (`prehistoric-survival-1.10.26`) was downloaded and inspected. All 188 JSON resources parse; the required particle/item textures and new classes are present.
- Current branch head `01070b159c3eeff6b4f0c2a871ce7fbb2e3566ee` adds only this handoff document after the successfully built code commit.
- A successful build is not a substitute for in-game testing. Multiplayer behavior, particle visibility at different graphics settings and balance still need manual verification.
