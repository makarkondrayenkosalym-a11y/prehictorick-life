# Prehistoric Survival — handoff

Updated: Stage 1.0.0 — Injuries, treatment and food preservation.

## Repository

- Repository: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life
- Development branch: `feature/ecosystem-foundation`
- Pull request: https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/pull/1
- PR #1 remains a draft and is not merged.
- Do not modify `main`; continue on `feature/ecosystem-foundation` unless the owner explicitly directs otherwise.
- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## User-approved direction

- Dense fauna in most regions, with realistic neighbouring habitats for each species.
- Herd sizes vary by species; dinosaurs and Alex's Mobs bison belong in the ecosystem.
- Predators appear regularly, apex predators remain rare.
- Species-specific predator AI; dynamic pack sizes; herbivore grazing, drinking, migration, threat response and juvenile defence.
- Sparse modern wildlife (bison, crocodilians and limited small fauna).
- Field journal, bestiary, quests, custom skills, difficult survival and true multiplayer co-op.
- Slow progression: early players study accessible wildlife, craft primitive equipment and establish a camp. Large-animal hunting should require preparation and meaningful progression.

## Current implementation

### 1.0.0 — Injuries, treatment and food preservation

- Added `SurvivalInjuries.java`: creature hits can cause bleeding; heavy falls can cause sprains. Injury chances have a cooldown to avoid constant repeated procs.
- Bleeding applies weakness and small periodic damage. A crafted Bandage stops it.
- A sprain applies movement slowdown and prevents sprinting. A crafted Splint treats it.
- Injury values are stored in player persistent NBT and copied on respawn.
- Added `FoodPreservation.java`: raw meat and raw fish spoil faster than cooked meat when carried in a player's inventory; spoiled food becomes rotten flesh.
- Food age is attached to each item stack. The player's last update time is stored using Overworld game time, so carried food also ages while the player is offline (while the server world continues advancing).
- Smoked Meat is a preserved food which does not spoil. Seven raw meat / fish types can be processed using a smoker or campfire.
- Added 16 recipes: bandage, splint, and smoker/campfire recipes for beef, pork, chicken, mutton, rabbit, cod and salmon.
- Added common config switches for injuries and spoilage, plus a spoilage-rate multiplier.
- Added Russian / English names and survival journal instructions.
- Food inside chests / barrels is not tracked yet. Only carried inventory is covered.

### 0.9.0 — Survival needs foundation

- Server-authoritative persistent hydration, stamina and body temperature.
- Hydration drains faster during sprinting, heat and fire; serious dehydration applies weakness / slowness and eventually periodic damage.
- Sprinting drains stamina; rest restores it. Exhaustion disables sprinting and applies movement / mining penalties.
- Body temperature reacts to biome base temperature, day / night, rain, water, fire, shelter and leather armour.
- Reusable three-portion Leather Waterskin: crouch + right-click a source water block while holding it to refill; right-click in the air to drink one portion (+35 hydration).
- Client HUD bars and a Survival tab in the J-key Field Journal.
- Per-player NBT persistence, sync from server to client, and respawn copy.
- Separate common-config switches and multipliers for thirst, stamina and body temperature.

### 0.8.0 — Daily herd routines and ecology performance budget

- Selected herbivores and Alex's Mobs bison occasionally pause on natural ground as if grazing.
- Herd animals periodically seek nearby water and try to reach a safe bank.
- Water searches pause while an animal has a target, a nearby predator or an active herd alarm.
- Expensive herd / water searches share a per-dimension budget of at most three new searches per game tick.
- Search cadence is staggered and uses loaded chunks only.

### 0.7.1 — Cooperative expedition board
- Shared server-wide objectives for species discovery, hunting, track inspection and player survival time.
- Contributors are recorded; offline rewards are delivered on next login.

### 0.7.0 — Herd cohesion and alarm response
- Selected herbivores and Alex's Mobs bison receive same-species herd cohesion.
- When a herd member is hurt, nearby same-species animals receive an alarm and flee from the remembered threat position.

### 0.6.0 — Field Journal and personal progression
- J-key journal with Bestiary, Quests, Skills and Expedition Guide.
- Curated species catalogue, personal discoveries, XP and action-based progression.

### Earlier ecosystem work
- Region-based prehistoric spawns and bison supplements.
- Predator targeting and pack target-sharing, rare anonymous hunt warnings.
- Shoreline predator targeting, night atmosphere, flood events, tracks and sound cues.

## Current limitations

- 1.0.0 is a first balance pass. CI confirms compilation and packaging, not in-game balance.
- Injuries currently cover bleeding and sprains only; there are no fractures, infection, medical stations or long-term recovery system.
- Food spoilage tracks items in player inventories only. Chests, barrels, dropped items and other containers are not yet tracked.
- Smoked Meat preserves food, but there is no dedicated storage block, food quality tiers or water purification.
- Temperature is a broad biome / exposure model, not a full wind simulation.
- Large-animal hunting is not yet gated behind research and equipment; this is the next major progression goal.
- Herd family roles, migration and parent defence remain future work.
- Dedicated-server and multiplayer gameplay tests are still required.

## Verified 1.0.0 build record

- Source commit: `3cc9711fb64e3484274f9723a4cc8e5e84332e8d`.
- Push CI run: [50630986661](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50630986661) — SUCCESS.
- Pull-request CI run: [50630992857](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50630992857) — SUCCESS.
- Push artifact ID: `17368380418`.
- Extracted JAR: `prehistoric_survival-1.0.0.jar`, 190,722 bytes.
- JAR SHA-256: `7be12ecfa33186518ebf895643a8c71294e58b16f410791da0a09337ee1401b4`.
- ZIP and JAR integrity checks passed; `META-INF/mods.toml` reports mod version `1.0.0`.
- Verified classes include `SurvivalInjuries`, `TreatmentItem`, `FoodPreservation`, plus bandage, splint and smoked meat recipe resources.
- All 16 new recipe JSON resources parse successfully. Smoker / campfire recipes use the cooking serializer's item-ID result form.
- CI confirms compilation and packaging. It does NOT certify live injury balance, offline food-ageing, recipe display in a running world or dedicated-server gameplay.

## Next stage recommendation

1.1.x should focus on the hunting progression loop:
1. Gate large-animal hunts using bestiary research, tools and preparation rather than arbitrary level walls.
2. Add primitive traps, decoys and better tracking tools.
3. Add species-based harvest quality, meat / hide / bone yields and trophy records.
4. Add camp storage and food preservation containers, then water purification.
5. Keep apex hunts as late-game expeditions, not first-day activities.

## Per-stage workflow

1. Fetch latest branch and PR HEAD before edits.
2. Do not modify `main` or merge PR #1.
3. Implement one cohesive stage only.
4. Run both push and pull-request CI; inspect the actual build job.
5. Download and verify the resulting JAR and version.
6. Update this HANDOFF.md with current commit, CI run IDs, artifact ID, limitations and next-stage recommendation.


## Final 1.0.0 artifact verification

- Code commit: `3cc9711fb64e3484274f9723a4cc8e5e84332e8d`; final handoff / PR metadata commit at verification: `79adda15fc000aecd11e5d36c6fe91de6693975a`.
- Final push CI run: [50631356222](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50631356222) — SUCCESS.
- Final pull-request CI run: [50631363179](https://github.com/makarkondrayenkosalym-a11y/prehictorick-life/actions/runs/50631363179) — SUCCESS.
- Final artifact ID: `17368128007`.
- Final downloaded JAR: `prehistoric_survival-1.0.0.jar`, 190,722 bytes.
- Final JAR SHA-256: `b5f9197c0e0699716e33c5cefb0888f456cb403d1b3775d341c1e0ac3f13dfe3`.
- ZIP and JAR integrity checks passed; metadata reports version `1.0.0`.
- All 18 recipe JSON resources in the JAR parse successfully, including the 16 new medical / smoked-meat recipes. Smoker and campfire recipe results are item-ID strings as required by those cooking serializers.
- The verified source commit is `3cc9711fb64e3484274f9723a4cc8e5e84332e8d`; subsequent commits through `79adda15fc000aecd11e5d36c6fe91de6693975a` only update README / ROADMAP / DEPENDENCIES / HANDOFF / PR metadata, not Java source or gameplay resources.
