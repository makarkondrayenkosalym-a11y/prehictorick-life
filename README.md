# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 1.19.1  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**Optional prehistoric expansions:** Unusual Prehistory 1.5.0.3 · ShineaL's Prehistoric Expansion 1.5.2  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 1.19.1 — Bedroll rendering and accessible camp progression

- Fixed the bedroll's render path: the block no longer uses BedBlock's animated entity renderer, which bypassed the custom blockstate JSON models. The two-block foot/head models now render through the normal block model pipeline.
- Rebuilt the bedroll's four block textures as original 16x16 pixel art: quilted field-green top, woven canvas underside, stitched brown leather edging and a pale pillow.
- Replaced the inventory/hand bedroll model with a dedicated generated-item model and rolled sleeping-mat icon. This no longer inherits the multi-part placed block model.
- Fixed the Expedition Hearth recipe: its centre ingredient is now the obtainable `prehistoric_survival:campfire_base`, not the inaccessible vanilla campfire item. The campfire base has its own primitive crafting recipe.
- Expanded the hearth's right-click status readout: camp tier, defense radius, workstation count, defenses, storage, roof, lit fire, rest readiness and nearby drying rack.
- Kept the bedroll as a two-block low-profile sleeping mat; sleep rules and the no-respawn-point behavior are unchanged.

**Validation boundary:** CI and packaged-JAR checks must confirm the new textures, item model, recipe and block render override are included. In-game verification is still required for all bedroll orientations, sleeping, item-in-hand display, and hearth recipe discovery / status display.
## 1.19.0 — Survival Overhaul

- Added a four-piece Fur Clothing set (hood, coat, leggings and boots) with dedicated armour models, pixel-art item icons, repairability using Tanned Hide and recipes using hide, wool and animal sinew.
- Fur gear contributes to body-temperature insulation. Dry fur has a stronger cold-weather effect; saturated clothing loses part of its insulation. Fur offers only modest heat protection, so wearing it in hot biomes is not an all-purpose solution.
- Added gradual Heat Exposure alongside the existing cold exposure. Prolonged hot, exposed conditions warn the player, increase hydration consumption and eventually cause weakness / slower movement. Water, rain and cooler areas help recovery; it does not inflict sudden damage on entering a hot biome.
- Added Antiseptic Dressing, crafted from a Bandage and Field Poultice. It is a slow-use medical item that stops bleeding and treats wound infection while preserving a separate stomach infection timer.
- Existing bandage, splint, herbal medicine, water filter, camp cache and climate systems remain compatible. Older player NBT defaults new heat exposure to zero; existing injuries / infections retain their saved timers.

**Validation boundary:** CI verifies compilation and packaged resources. In-game verification is still required for armour slot visuals / durability / repair, temperature balance in wet and dry climates, heat exposure recovery, and targeted infection treatment.

## 1.18.0 — Living Camp

- Added a craftable Expedition Hearth with three persistent upgrade tiers. Right-click inspects the camp; crouch + right-click upgrades it using gathered stone, hides, bones, iron and string.
- Camp status counts nearby workstations, defenses and storage. Existing tanning, fletching, bone-working, clinic, drying and saw-horse stations contribute to a prepared camp instead of being isolated props.
- A comfortable upgraded camp gives measured recovery bonuses to hydration, stamina and warmth. Higher hearth tiers also extend scarecrow protection.
- Camp Cache now has two insulation upgrades: 25% normal spoilage speed, then 18%, then 12%. The cache finishes ageing at its previous rate before an upgrade and stores the new rate on each food stack.
- Noise-triggered night hunters near an upgraded hearth are treated as a camp raid. Alarm posts ring and watchtowers give an early warning; existing scarecrows and spiked barricades remain the defensive tools.
- All new scans are bounded to local, already-loaded chunks. No chunk forcing or new mob category is used.

**Validation boundary:** CI verifies compilation and packaged resources. In-game verification is still required for upgrade recipes / inventory consumption, save-and-reload of hearth and cache tiers, station detection, scarecrow range and full-modpack camp raids.

## 1.17.0 — Field butchery and physical carcasses

- Grounded land wildlife can leave a low-profile, visible carcass instead of immediately dropping all harvest materials. Unsafe positions, water, fish and insects keep their existing safe fallback path.
- Right-click remains with a Field Knife to butcher in stages: meat first, hide second, then bones and animal sinew. The three stages use separate 3D block models and pixel-art textures.
- Carcass meat shares the same SavedData resource pool used by scavengers. A predator or vulture feeding on it reduces the meat the player can later harvest; the carcass still remains for hides / bones / sinew.
- Meat taken from an older carcass receives matching spoilage age, so field butchery does not reset freshness. Existing species-specific meats, smoking recipes, food values and hunting permits are preserved.
- Animal sinew is a new useful crafting material; three sinews can be converted into two vanilla strings.
- Carcasses never replace blocks, plants, water or structures. Searches and decay are bounded, loaded-chunk only, and carcass records remain dimension-local.

**Validation boundary:** CI verifies compilation and packaged resources. In-game verification is still needed for carcass placement across the species catalogue, multiplayer harvesting, decay / reload, and scavenger competition.

## 1.16.7 — Steel spear hunt-permit correction

- The reinforced hunt permit now accepts the steel spear as a valid top-tier weapon, matching its late-game recipe and strongest-spear role.
- The ordinary hunt permit also accepts the steel spear. The same shared weapon check drives the actual damage gate and its missing-requirement message, so the journal cannot say the player is unprepared while holding the steel spear.
- No changes to permit XP, research, tracks, hunt counts, damage multipliers, loot or difficulty.

## Optional combat visual modpack companion

- **Visceral: Ragdoll & Gore** is an optional pack-side addition, not a required Prehistoric Survival dependency.
- Its author lists Forge 1.20.1 and Forge 47.3.10 or newer, and describes automatic detection for modded mobs and weapons.
- Keep the mod installed separately in the modpack; this addon does not bundle its JAR or add a hard dependency.
- Check the in-game Visceral Mobs / Weapons screen (default K) with the exact installed mod list. Automatic detection does not guarantee every optional creature or custom weapon is classified exactly as intended.

## 1.16.6 — Bedroll and camp equipment visual repair

- Explicitly mapped every bedroll facing, occupied state and head/foot half. This removes the unmatched blockstate combinations that could leave the placed sleeping mat without a model.
- Replaced the corrupt pillow texture and refreshed the matching bedroll fabric, canvas and leather pixel-art maps.
- Refreshed alarm-post and spiked-barricade textures; added tapered stake ends and a separate cut-tip texture.
- Added explicit item display transforms for the alarm post and spiked barricade so their 3D models remain legible in GUI and both hands.
- A build-time texture manifest generates the PNG assets into Gradle's resource output, ensuring the updated maps are included in the packaged JAR.

## 1.16.5 — Steel spear and field-ration pass

- Steel spear now uses the established detailed 3D field-spear geometry and its hand transforms, with its own steel-spear texture.
- Steel spear is the strongest currently registered spear: 9 base melee damage, +1.35 block entity reach, 1,500 durability and a slightly faster recovery than the previous tuning. It remains a late-game craft using an iron sheet, bone armour plate and reinforced spear.
- Trail rations now restore 11 hunger points with 1.00 saturation modifier, last 50% longer before spoiling, and grant the existing short speed/recovery bonus while sufficiently fresh.
- Russian localization now names the steel hunting spear and describes the food bonus without calling every qualifying food a delicacy.

## 1.16.4 — Bedroll inventory model

- Replaced the bedroll's flat generated inventory sprite model with the same low-profile 3D mattress geometry used by the placed bedroll.
- The inventory item now renders as a thin floor mat with the existing canvas, leather and pillow textures instead of a generic flat sprite; hand and GUI transforms are scaled for the compact shape.
- No changes to bedroll placement, sleep behavior, collision, recipes or world saves.

## 1.16.3 — Scarecrow ward range correction

- Scarecrow protection now requires both the predator and its targeted player to be within the 10-block ward radius.
- A scarecrow no longer cancels a predator's pursuit of a player who is far outside the protected camp area.

## 1.16.2 — Rare spider population

- Natural spider and cave-spider attempts now have a 1-in-10 chance to complete, including compatible modded monster types whose registry path contains "spider".
- Spawn eggs, commands and spawners are unaffected.
- Creeper suppression and the existing automatic-spawn exclusions for selected brute mobs remain intact.
- The steel bear trap is confirmed in both the pickaxe-mining and stone-tool tags, so it can be mined with the appropriate tool.

## 1.16.1 — Riverbank overflow propagation fix

- Improved the one-block river overflow front: it can now rise over the river surface and queue exposed top cells above adjacent low bank blocks, then spread across those surfaces.
- Kept the strict river-biome source selection, sky visibility, sturdy-bank checks, 14-block reach and one-block height limit.
- This is a follow-up to 1.16.0; it does not change smokehouse recipes, block models or camp workstations.

## 1.16.0 — Bedroll, camp block fixes and river overflow

- Replaced the bedroll inventory sprite with a dedicated, correctly mapped item icon. Its placed two-block mattress is now a thin three-pixel sleeping mat with no legs, matching its floor-level collision shape.
- Fixed the bone workbench's missing bone texture reference, added a bottom support panel so the ground no longer shows through underneath, and matched its collision to the table shape.
- Inset reinforced palisade and gate geometry so their model elements no longer reach into adjacent blocks. Corrected their collision profiles; the alarm post now has pole-sized collision instead of an invisible full cube.
- Rebuilt the stone smokehouse's block, lit and item models with new stone textures. Its recipe now uses cobblestone, a furnace and bricks; it no longer consumes a campfire. The block retains the vanilla smoker inventory and smoking recipes.
- Reworked floods into river overflow: only exposed surface river biomes can be selected; water spreads onto exposed low riverbanks with firm ground below, reaches one block above the river level and stays within a small radius. Caves, interiors, lakes and oceans are excluded.
- Added a flood-data schema migration: any old large active flood zones from earlier versions stop expanding and restore untouched terrain safely after the update.
- Refreshed textures for the camp alarm post, water cistern, field clinic, hunting blind, watchtower, tanning rack, spiked barricade, fletching rack and reinforced timber defenses.
- Preserved the three creative tabs and all previously implemented camp functions: tanning hides, storing rainwater, sounding alarms, treating injuries, hiding from hunters, surveying wildlife, crafting bone plates and making arrows.

## 1.15.0 — Camp crafting, three creative tabs and timber textures

- Kept the bedroll's coordinated 16×16 pixel-art canvas, leather and pillow texture set from 1.14.3.
- Reworked palisade and gate textures with matching timber grain, log end-grain, rope binding and reinforced dark boards. Updated both wall halves and open/closed gate models to use the matching texture maps.
- Split the creative inventory into three clear tabs: Items, Meat and Provisions, and Blocks and Structures. Block items, loose equipment and food are separated; primitive and camp-expansion registries now provide separate block/item lists.
- Added a functional Arrow Fletching Rack. With a flint/stone hatchet, field knife or machete, use 1 flint shard, 2 dry branches and 1 feather to craft 4 arrows; the cutting tool loses durability.
- Added the station's model, blockstate, item model, loot table, recipe and Russian/English descriptions.

## 1.14.3 — Bedroll texture overhaul

- Replaced all four 16×16 bedroll block texture maps with a coordinated pixel-art set: worn olive sleeping cloth, tan woven canvas, dark brown leather edging/straps, and a light padded pillow.
- The existing two-part bedroll block model, placement states, collision and sleep behavior are unchanged. The new maps are used by both head and foot model variants as well as the held block-item model.
- Version bumped to 1.14.3.

## 1.14.2 — Camp block registration crash fix

- Fixed a startup crash during deferred registration of the expedition camp blocks. The alarm post previously copied block properties from `Blocks.STRIPPED_SPRUCE_LOG`, triggering an invalid vanilla log-state lookup (`axis` requested from `minecraft:air`) on the user's Forge 1.20.1 setup.
- Removed vanilla `Blocks.*` property-copy calls from all ten Camp Expansion block constructors. Each block now defines its map color, strength and sound directly, while retaining its intended collision/occlusion and tool-drop settings.
- Bumped the addon version to 1.14.2.

**Validation boundary:** source checks and CI compilation / packaging validate the patch. A fresh client launch with the same modpack is still required to confirm startup and world entry.

## 1.14.1 — Clean respawn and unwanted brute spawn suppression

- Fixed infection persistence on death: wound infection and food-borne illness timers are cleared when a player dies, and their symptom effects are removed from the replacement player. Illness is still preserved during non-death clones such as returning from the End.
- Fixed physical injury persistence on death: bleeding, untreated-wound counters, sprains and their weakness / slowness effects no longer follow the player into a new body. Dimension transfers continue to preserve those timers.
- Disabled automatic Overworld / structure spawning for Lycanites Mobs Troll and Lobber, plus registry IDs named Bulwark/Bullark Brute or Lobber. Spawn eggs, commands and spawners remain usable; unrelated mobs are unchanged.

**Validation boundary:** Forge compilation and resource packaging are checked by CI. In-game verification still needs to confirm death / respawn clears illness and injuries, End return preserves them, and no new Troll / Lobber / Bulwark spawns appear in a freshly explored area.

## 1.14.0 — Expanded expedition camp and late-game field equipment

- Added ten functional camp blocks: a hide-tanning station, rainwater cistern, predator alarm, spike barricade, reinforced palisade and gate, bone workbench, field clinic, hunting blind and watchtower.
- The cistern gathers rainwater over time and refills an empty waterskin; the alarm and watchtower reveal nearby catalogued wildlife, while the blind briefly masks a crouching hunter.
- The spike barricade damages dangerous catalogued wildlife, while the reinforced wall and gate provide a tougher camp perimeter.
- Added ten late-game items and materials: tanned hide, bone armour plate, reinforced rope, field poultice, hunter horn, field repair kit, signal flare, filter cartridge, trail rations and a steel spear.
- The horn is deliberately risky: it can drive off lesser hunters but draws apex predators toward the caller. The repair kit and filter cartridge restore existing equipment instead of replacing its progression.

**Design note:** new stations extend the current camp-cache, drying-rack, rain-collector, smokehouse and ironworking systems rather than duplicating them. The hide and bone components create a further crafting tier without adding a separate currency or an oversized armour set.

**Validation boundary:** Forge 47.2.0 / Java 17 compilation and resource parsing are checked by CI. Rain collection, threat marking, blind concealment, gate collision and item repair still need a live in-game test.

- Restored the functional camp-expansion source after the initial registration-only commit so the main branch compiles again.
- Added a true two-block palisade: a single item places both halves, mining either half removes the other, the upper half returns only one item, the recipe yields four wall blocks, and sharpened log silhouettes replace the old fence-like look.
- Added discovery advancements for 1, 5, 10 and 25 species, plus apex, aquatic, flying and herbivorous discoveries. Awards use the completed Field Journal study event.
- Rebuilt the bedroll's canvas, leather underside and linen-pillow textures; retained its vanilla two-block sleeping behaviour.
- Replaced the bone spear's broken hand-model texture reference with a dedicated item sprite and refreshed the iron trap's three metal textures.

## 1.13.0 — Camp-cache freshness handoff fix

- Fixed food returning from the Camp Cache: elapsed time since its last cache update is now charged at the stored-food rate (0.25×), before the storage marker is removed.
- Freshness tooltips and persisted spoilage age now agree at the exact moment food leaves storage; food no longer receives an accidental full-rate catch-up interval.
- Ordinary carried food remains at the normal spoilage rate, and the cache's four-times-slower preservation remains unchanged.

**Validation boundary:** source-level transition logic and CI compilation / packaging; moving food in and out of the Camp Cache in a live world still needs playtesting.

## 1.12.0 — Independent infection tracking and medical reliability

- Fixed a state-overwrite bug: dirty-water illness and wound infection now have separate persistent timers and symptom schedules, so contracting one no longer erases the other.
- Both infections can coexist; thirst pressure uses the stronger active illness modifier instead of stacking two extreme multipliers.
- Herbal medicine clears both active infection tracks in one deliberate treatment.
- Existing single-illness player data is migrated automatically into the new fields on first access; no manual reset is needed.
- Expired illness data is removed only after both timers reach zero; temporary infections are cleared on death and retained across non-death dimension clones.

**Validation boundary:** Java/Forge compilation and packaged resources are checked in CI. A real-world test should verify simultaneous illness, herbal treatment, clean death/respawn, End-return persistence and legacy-world migration.

## 1.11.0 — Brutal survival and predator pressure

- Increased the survival pressure across hydration, stamina, temperature exposure, food spoilage, bleeding and untreated infections.
- Raised the chance and duration of injuries; a wound left untreated can become infected sooner, while bandages, splints and herbal medicine remain the intended counterplay.
- Shortened food freshness windows and accelerated spoilage, making drying, smoking, clean storage and carrying only essential provisions much more important.
- Increased nocturnal hunt response odds, group size and the local predator cap; reduced the response cooldown and made mid/high-threat predators less improbable.
- Predator melee attacks now scale with catalogued threat, while pack coordination can alert one additional same-species hunter.
- River ambushes detect swimmers from farther away; tracking skills still widen warning distance.
- Extended blood-trail persistence and made recent tracks remain useful for longer.
- Increased hunting permit requirements so large and apex prey demand more research, track reading and previous hunts.
- Added a final stage to the in-game guide explaining the hardcore survival priorities.

**Balance note:** this is a deliberately punishing default ruleset, not a literal multiplier on every number. Existing config toggles still control whether the underlying survival systems are enabled. Runtime playtesting is required to tune the feel of predator damage and survival drain.

## 1.10.70 — Full-playthrough progression, guide board and camp fortifications

- Added the Field Guide Board: place it in a camp and right-click to open the synced Field Journal.
- Added a defensive Palisade Wall and a manually operated Palisade Gate for building a secure camp perimeter.
- Added Sharpened Stakes as an intermediate crafting material and Expedition Rations as a late-game preserved meal.
- Reworked the guide into nine clear stages, from first flint tools and fire to hunting permits, medicine, camp defence, ironworking and long expeditions.
- Added 15 story advancements with small pop-culture nods, each connected to a real inventory milestone.

**Validation boundary:** Forge 47.2.0 / Java 17 compilation, advancement and recipe parsing, model / blockstate validation and packaged PNG checks. In-game placement, gate collision, board interaction and achievement toasts still need playtesting.

## 1.10.69 — Field spear attack pacing

- The final iron field spear's attack-speed modifier changes from `-2.15` to `-2.60`, reducing its effective attack speed from 1.85 to 1.40 attacks per second (about 32% longer between full-strength attacks).
- Damage, durability, reach bonus and the reinforced / bone spear remain unchanged.
- This is a pacing nerf to offset the field spear's longer-than-normal melee reach.

**Validation boundary:** Forge 47.2.0 / Java 17 compile and JAR packaging; verify the item tooltip and actual cooldown in game.

## 1.10.68 — Natural-spawn-only spider suppression

- Restrict the spider / cave-spider / creeper suppression path to `NATURAL` and `CHUNK_GENERATION` spawn types.
- Hostile modded spiders are still recognized by registry path, while harmless spider-like mobs remain unaffected.
- Spawn eggs, commands, spawners, breeding, dispensers and other non-natural spawn routes are no longer caught by the fallback finalization event.
- Keep the trap recovery and custom trap textures from 1.10.67.

**Validation boundary:** Forge 47.2.0 / Java 17 compile and JAR packaging; verify natural spawns are denied while spawn eggs / commands remain usable.

## 1.10.67 — Spider spawn control and iron trap refinement

- Natural spawning is blocked for vanilla spiders, cave spiders and hostile modded entities whose registry path identifies them as spiders. Harmless spider-like creatures are not filtered.
- The iron bear trap now requires a stone-tier pickaxe or better to drop when mined, making it recoverable by the player without allowing hand-mining to recover the item.
- Replaced generic vanilla iron / chain surfaces on the trap model with dedicated weathered-steel plate, serrated jaw and spring textures.
- Updated the journal and RU / EN tooltip to explain how to recover the trap.

**Validation boundary:** CI compilation, packaged-resource validation and an in-game natural-spawn / pickaxe-harvest check are required.

## 1.10.37 — Primitive foraging and tool-gated woodcutting

- Adds small, static pebble patches and fallen branches to newly generated Overworld chunks. They are lightweight blocks, not ticking entities or block entities.
- Players pick flint pebbles and dry branches directly from the ground; two pebbles can be knapped into a flint shard.
- The first flint hatchet is crafted from a shard and branches; a stone hatchet is the sturdier upgrade.
- Survival players cannot fell logs with bare hands, vanilla axes or unrelated tools. Only the new flint and stone hatchets can chop trees. Creative and spectator behavior is unchanged.
- Patches generate during vegetation decoration with bounded per-chunk counts and natural-ground support checks.
- Preserves the jungle / crocodilian / expedition-camp systems and six-size animal spoor.

**Validation boundary:** CI build and archive checks pass; patch distribution, gathering and woodcutting still need an in-game test in newly generated chunks.

## 1.10.36 — Jungle predators, crocodilian wetlands and expedition camps

- Expands the terrestrial predator roster in jungles, forests and plains with stronger small / medium / large predator selection.
- Discovers crocodilians by entity registry path across optional creature mods, including alligators, caimans, crocodiles and gharials, without requiring one hard-coded mod namespace.
- Opens suitable natural habitat for crocodilians in jungle, swamp, mangrove and river biomes. Mangrove caimans receive stronger selection and larger natural group sizes.
- Adds path-based discovery and jungle habitat weighting for Titanoboa when a compatible creature mod is installed; Titanoboa remains a rare solitary apex encounter.
- Optional crocodilian and Titanoboa natural placement is limited to exposed natural ground near water where appropriate. Vanilla mob caps and natural spawn attempts remain active.
- Adds a prepared-camp rest loop: a roof, a lit campfire and a nearby bed / chest / barrel / Camp Cache make a comfortable camp. Resting there restores stamina faster and reduces hydration loss.
- Integrates registry-path matched optional NED wildlife (including Dimetrodon, Irritator, Guanlong, Nigersaurus, Edmontonia, Ajnabia, Oviraptor, Tapejara, Protoceratops and Shunosaurus) without hard-coding the mod namespace. Journal roles, habitat weighting and safe placement are applied to the recognized species.
- The camp cache stores an explicit 0.25 spoilage-rate marker, so both freshness calculations and item tooltips show the same slower ageing; removing food clears the marker and returns it to normal carried-food ageing.
- Adds a shared expedition objective for 10 minutes of camp rest, with progress saved in Overworld SavedData and an experience reward for expedition participants.
- Corrects Camp Cache freshness behavior to age stored meat at one-quarter speed (four times slower), matching the intended field-storage role.
- Expands the in-game guide with hunting permits, clean harvesting, tracks, field water, camp setup and preservation instructions.

**Validation boundary:** CI build and packaged-resource checks are required for this milestone. Natural-spawn distribution, crocodilian AI, Titanoboa behavior and multiplayer camp progress still require in-game testing with the exact installed modpack.

## 1.9.5 — General duplicate-placement crash hotfix

- The latest 1.9.4 crash report exposed two more duplicate registrations: `unusualprehistory:majunga` and `shineals_prehistoric_expansion:dunkleosteus`.
- Replaced the two-ID filter with a generic duplicate check: if an EntityType already has a placement rule, a later registration attempt is cancelled and logged. The first predicate is kept; no species are removed.
- The Mixin has no static fields and does not change any non-duplicate registration.
- This is a startup-compatibility patch only. Confirm the full modpack reaches the title screen and opens a world before adding more spawn or behaviour hooks.

## 1.9.4 — Crash hotfix, field survival and night sound ecology

- Corrected the 1.9.3 startup regression: the spawn-placement compatibility Mixin no longer declares static fields on Minecraft's SpawnPlacements class. It only filters repeat registrations for the two affected optional-mod entity IDs.
- Waterskin: Shift + right-click a source water block to refill three portions; right-click in the air with a filled waterskin to drink. The refill listener now handles block-click events already cancelled by another mod.
- Noise ecology: sprinting, digging, building and player-inflicted combat create sound points. Nearby configured predators may investigate them. Nighttime sounds carry farther and last longer; investigating predators move faster. Crouching suppresses sprint noise.
- The very_abundant population profile raises natural spawn-selection weights to 3.0× and increases optional non-apex group sizes while keeping apex creatures rare.
- Research remains automatic: hold the crosshair on an undiscovered catalogue animal for about three seconds. No G key is required; J opens the field journal.

**Validation boundary:** GitHub Actions confirms compilation and JAR packaging. The 1.9.4 JAR still requires a runtime launch and playtest with the user's full modpack. Vanilla natural mob caps and biome placement rules remain active.

## 1.9.2 — Stability hotfix after 1.9.1 world-entry crash

- Restored the 1.9.0 curated allow-list for Prehistoric Fauna spawn-placement compatibility. The bridge no longer overrides failed placement checks for every registered PF land mob.
- Restored the 1.9.0 population director's separation between the original Prehistoric Fauna biome spawn tables and optional expansion creatures. PF creatures keep their existing natural entries and density multiplier; U.P. / ShineaL / selected Unearthed Journey additions keep the controlled habitat injection.
- Restored the 1.9.0 predator profile, herd-danger and wildlife-tracking handlers while isolating the new dynamic threat expansion from world-entry entity hooks.
- Kept the expanded Prehistoric Fauna bestiary, dynamic species records and three-second gaze research from 1.9.1.
- Kept server-authoritative research progress and the fix that clears the study HUD on death / spectator mode.

**Reason:** 1.9.1 crashed while entering a world in the user's test. The crash report was not attached, so the exact exception is not confirmed. These changes roll back the broadest untested spawn and entity-join hooks while retaining the journal feature.

**Validation boundary:** CI build success only confirms compilation and packaging. A real world-entry test is still required before calling this hotfix confirmed.

## 1.9.1 — Full dinosaur roster and dynamic threat pass

- The natural population director now considers every registered living Prehistoric Fauna creature, not only species already present in a biome's original spawn table. Species are added only to matching mob categories and suitable biome families.
- The full Prehistoric Fauna living roster is also added to the dynamic field journal, so new species can be researched by keeping the crosshair on them for about three seconds.
- New catalogue-rated predators from Prehistoric Fauna and the optional expansions receive matching pursuit ranges, night pressure, territory warnings and herd-escape recognition. Pack and shoreline behaviour is extended to additional registered predator species.
- The Prehistoric Fauna placement bridge now covers every land CREATURE / MONSTER entity from that mod, but only when its original natural-placement check fails on safe, exposed Overworld ground.
- Study progress is cleared after death or spectator-mode changes, preventing a stale research meter from remaining on screen.

**Boundary:** this remains natural spawning. The default Very Abundant profile increases spawn-selection weights and group sizes without bypassing vanilla mob caps or force-spawning entities. Test dense regions with `/prehistoric diagnose` before raising the profile further.

## 1.4.0 — Seasonal forage and local drought

- Added a persistent local drought event for warm, dry grassland and open-woodland regions. A qualifying area must have three consecutive in-game dry-day checks; after that, each qualifying dry day has an 18% default chance to start an event.
- A drought is announced 2,400 ticks before it becomes active. It affects one bounded area at a time (80-block default radius), lasts 2–4 in-game days and has a 12-day default cooldown.
- Exposed players inside the active drought area lose hydration faster. Players underground or in water are not given the outdoor thirst penalty.
- Herds in an active drought area seek water more frequently. Grazing pauses use a biome / season forage-quality score, and seasonal migration compares up to five reachable local waypoints before choosing the better-forage option.
- Forage quality reflects biome family, seasonal phase, temperature, local rain and the active drought area.
- Climate event state is stored in Overworld SavedData. No weather is globally changed, no blocks are removed, no mobs are spawned and no chunks are force-loaded.

**Configuration:** `droughtEventsEnabled`, `droughtChancePercentPerDryDay`, `dryDaysBeforeDrought`, duration, warning, cooldown, radius and outdoor thirst multiplier are available under `climate_ecology`.

**Boundary:** forage quality is a bounded biome-and-climate heuristic; this stage does not simulate individual plant biomass, permanently dry rivers, or wildfire damage.

## 1.3.0 — Family herds and seasonal migration

- Ageable members of the configured herd species now recognise nearby same-species adults and young. Juveniles periodically follow the closest adult when they drift away from the group.
- When a juvenile is attacked, up to two nearby adults react by moving to the threat-facing side of the young animal. The rest of the herd keeps its alarm-and-flee response.
- Existing AgeableMob growth and third-party child models are left intact; the addon does not invent baby variants or replace creature models.
- Herds in the Overworld follow a four-season local route. A season changes every 24 in-game days; the waypoint direction is species-phased so different herds do not all take the same route.
- The default waypoint distance is 56 blocks and can be tuned in the common config (24–96). Destinations require safe footing, enough headroom and an already loaded chunk.
- Migration waypoints are stored in entity data, so interrupted routes can resume after the animal or chunk is reloaded. No teleportation, mob spawning or forced chunk loading is used.

**Configuration:** `herdFamilyBehaviorEnabled`, `seasonalHerdMigrationEnabled` and `herdMigrationDistance` are available in the common config.

**Boundary:** family roles only apply to herd species implemented as Minecraft `AgeableMob`. The current seasonal system is a bounded local route, not a complete world-scale climate or forage simulation.

## 1.2.2 — Camp food storage

- Added a craftable Camp Cache with a persistent 27-slot inventory and the standard chest interface.
- Raw meat, fish and cooked meat age four times more slowly while stored inside the Camp Cache.
- Spoilage time is saved per stack, so moving food between player inventory and camp storage does not repeatedly count the same interval.
- The cache applies elapsed ageing when its chunk is loaded again; no chunk forcing or scans of ordinary chests / barrels are used.
- Ordinary chests and barrels are unchanged. Smoked Meat remains preserved and does not spoil.

**Boundary:** only the dedicated Camp Cache slows spoilage. Player inventory keeps the normal spoilage rate; other containers remain untouched.

## 1.2.1 — Water quality and field purification

- Waterskins now preserve water quality in item NBT as well as remaining portions.
- Water collected in swamp and jungle biomes is contaminated; drinking it restores less hydration and causes brief hunger / nausea.
- Craft a durable Charcoal Water Filter and hold it in the off hand while filling a waterskin to purify a contaminated refill. One durability point filters all three portions.
- Alternatively, crouch and right-click a lit campfire while holding a waterskin with contaminated water to boil and purify its remaining portions.
- Existing filled waterskins from older worlds without a quality tag remain clean, preserving saved-game compatibility.

**Boundary:** contamination is detected from biome registry IDs using common wetland markers (`swamp`, `mangrove`, `marsh`, `bog`, `fen`, `jungle`, `pebas`). This catches common modded wetland names, but remains a gameplay heuristic rather than a full water-safety simulation.

## 1.2.0 — Species-based field harvest

- Player kills of catalogued species now produce raw game meat, leather and bones in quantities based on threat and body-size group.
- Added a durable Field Knife. Holding it for the killing blow improves meat and hide yield; each processed kill uses one durability point.
- Raw Game Meat has a harvest-quality tooltip and uses the existing carried-food spoilage system.
- Raw Game Meat can be cooked in a campfire or smoker into the existing preserved Smoked Meat item.

**Current limitation:** the knife bonus is applied at the killing blow. A separate corpse-carving animation / timed carcass interaction is not implemented yet.

## 1.1.0 — Research-gated hunting, snares and trophies

- Added research-and-equipment permits for dangerous catalogued species. Small prey (threat 1–4) remains available from the beginning.
- Threat 5–6: Hunting XP 200, 5 species discovered, 3 tracks inspected, 3 previous successful hunts and a Bone Spear in the main hand.
- Threat 7–8: Hunting XP 550, 10 species discovered, 8 tracks inspected, 6 previous successful hunts and a Reinforced Spear in the main hand.
- Threat 9–10: Hunting XP 1,000, 15 species discovered, 12 tracks inspected, 10 previous successful hunts and a Reinforced Spear in the main hand.
- Unprepared attacks against dangerous animals are blocked. If the creature is already attacking the player, self-defence remains possible at a reduced damage multiplier configurable by the server.
- Successful eligible hunts drop a unique Hunting Trophy. Its item data records species, threat rating and hunter name; trophies can be collected as expedition records.
- Added a craftable primitive snare. It catches only catalogued small herbivores within the configured size limits, consumes itself on trigger and holds the animal for about six seconds.
- Added a Reinforced Spear recipe by upgrading the Bone Spear with iron and leather.
- Added two personal hunting milestones: five successful hunts and twelve successful hunts.
- Hunting permits can be disabled in the common config; the self-defence damage multiplier is configurable.

### Hunting progression design

The permit is based on the player's existing saved journal progress, not an arbitrary time lock. Observation, inspected tracks, prior hunts and the Hunting skill all contribute. Apex animals are intentionally late-game targets.

## 1.0.0 — Injuries, medical treatment and food preservation

- Creature attacks can cause bleeding; heavy falls can cause a sprain. Both are stored in player persistent data and survive reconnects / respawn.
- Bleeding applies weakness and small periodic damage. A crafted Bandage stops bleeding.
- A sprain prevents sprinting and slows movement. A crafted Splint treats it.
- Injury chances have a cooldown, so repeated hits do not stack new injuries continuously.
- Raw meat and raw fish carried in player inventory spoil faster than cooked meat. Spoiled food becomes rotten flesh.
- Smoked Meat is a preserved food, crafted by cooking seven kinds of raw meat or fish in a smoker or campfire.
- Food age is stored on the individual stack. Carried food continues ageing while the player is offline, based on Overworld game time.
- Common config toggles let server owners disable injuries or carried-food spoilage, and tune the spoilage rate.

### Food-storage boundary

Only meat carried in player inventories is aged. Items inside chests / barrels are not yet tracked. Smoked Meat is exempt from spoilage; there is no dedicated storage block or water purification in this stage.

## 0.9.0 — Survival needs foundation

- Added server-persisted hydration, stamina and body temperature for survival-mode players.
- Hydration drains over time and faster during sprinting, heat and fire. At low hydration players become weak and slow; prolonged zero hydration causes gradual damage.
- Stamina drains while sprinting, recovers while resting and is required to maintain a sprint. Exhausted players move and mine more slowly.
- Body temperature reacts gradually to biome climate, night, rain, water, fire, shelter and leather armour.
- Added a reusable three-portion **Leather Waterskin**. Crouch and right-click a source water block while holding it to refill. Right-click in the air to drink.
- Added live HUD bars for water, stamina and temperature, plus a Survival tab in the J-key Field Journal.
- The server owns the values and sends compact HUD updates. Player values persist through reconnects and are copied on death / respawn.

## Earlier ecosystem and progression

- 0.8.0: grazing pauses, safe-bank water seeking for selected herbivores and a per-dimension ecology search budget.
- 0.7.1: shared server-wide expedition board with offline contributor rewards.
- 0.7.0: herd cohesion and same-species alarm / flee response.
- 0.6.0: bestiary, quests, four action-based skills and the J-key Field Journal.
- Earlier: regional prehistoric spawns, bison supplements, predator targeting / pack target-sharing, night atmosphere, floods, tracks and positional sounds.

## Gameplay controls

- **J:** open the Field Journal.
- **Shift + right-click** a visible track: inspect species, age and direction.
- **Crouch + right-click a source water block with a waterskin:** refill it (three portions).
- **Right-click with a filled waterskin:** drink one portion.
- **Place a Primitive Snare** on natural ground to catch small catalogued herbivores. It is consumed on trigger.
- **Use a Bone Spear** for the first large-game permit tier. Upgrade it to a Reinforced Spear for more dangerous hunts.
- Collect Hunting Trophies to keep a record of successful kills.
- Discover species by approaching and observing them; inspect tracks and hunt smaller animals to earn Hunting XP and unlock larger permits.

## Known limitations

- Hunting permits currently cover the 28 species in the journal catalogue. Uncatalogued modded animals are not restricted by this system.
- Snares only affect small catalogued herbivores within the size limits. They are simple one-use traps; they do not attract animals or provide an automatic harvest.
- Trophies record the species and hunter, but there are not yet quality grades, meat / hide / bone yields or a full butchering system.
- Food spoilage tracks items in player inventories only; chests, barrels and dropped items are not tracked.
- Water has no contamination / purification system. Temperature is a broad biome / exposure model, not a full weather / wind simulation.
- The HUD, hunting gates and traps compile, but still require real client, dedicated-server and multiplayer gameplay tests.
- Migration, age-aware family groups, parent defence, camp storage and seasonal world events remain future work.

See [ROADMAP.md](ROADMAP.md) for the next stages.


## 1.5.0 — Bounded wildfire and soil recovery

- Rare low-intensity brushfires can begin only in dry, eligible woodland / grassland biomes during an active local drought.
- Players receive a warning before ignition. The front advances in bounded, incremental work batches.
- The event removes only selected small surface plants (grass, ferns, flowers, dead bushes and vines). It never places vanilla fire, spreads to logs, touches block entities or force-loads terrain.
- Selected herd species move away from an active fire. Recently scorched ground temporarily reduces forage quality, then recovers.
- Settings are grouped under `climate_ecology` in the common config.
- Turning off the mob-griefing gamerule prevents ignition / plant removal. Live in-game pacing and modded-biome coverage still require testing.


## 1.6.0 — Dinosaur population, terrain compatibility and field weapons

- Raised prehistoric creature spawn weights and pack sizes across forests, jungles, plains, deserts, savannas, swamps, rivers, badlands and taiga. Apex predators remain rare.
- Added a guarded compatibility bridge for selected Prehistoric Fauna land dinosaurs. On natural Overworld spawns only, it allows safe exposed stone / gravel / mud surfaces when Prehistoric Fauna's default soil check rejects them. Light, fluids, collision, vanilla spawn caps and natural biome spawn tables still apply.
- Added many additional herbivore and small-predator IDs to herd / predator ecology routines so more of the configured species use grazing, cohesion, alarm and tracking logic where supported.
- Fixed misleading stale territory alerts: the warning now requires the actual living predator entity to be loaded nearby.
- Reduced Prehistoric Fauna portal_chamber and time_temple structure-set frequency for newly generated chunks by overriding their spacing / separation values. Already generated terrain is unchanged.
- Added Arena-derived club, machete and hunting spear models / textures, with new crafting recipes and conservative Prehistoric Survival stats.
- Added missing item models and 16×16 pixel textures for Smoked Meat, Bandage, Splint and Leather Waterskin.
- Added a brief red edge vignette when the player takes damage.

**Spawn compatibility boundary:** the bridge only relaxes Prehistoric Fauna's ground-material predicate for its explicit supported land-dinosaur ID list. It does not force-spawn entities, bypass natural mob caps, ignore biome spawn entries or load chunks. Actual density still depends on the loaded modpack, biome modifiers and in-game natural spawn cycles.

**Portal boundary:** structure-set overrides affect only newly generated chunks, and another higher-priority datapack can supersede them. Existing worlds do not have their old structures removed.

**Arena boundary:** the port uses the original Arena item geometry and textures. Weapon stats and crafting are adapted to Prehistoric Survival; Arena-specific combat abilities are not copied as a dependency.

## 1.7.0 — Population director, spawn diagnostics and predator pressure

- Added three natural population profiles in the common config: `balanced`, `abundant` (default) and `very_abundant`. The director adds weighted entries to the existing Prehistoric Fauna creature spawn table; it never directly creates mobs and does not bypass biome checks or the natural mob cap.
- Added the read-only `/prehistoric diagnose` command. It reports the current biome, nearby loaded Prehistoric Fauna species, predator count, and the biome's base spawn entries and weights. The local mob count is not the global mob cap.
- Increased selected small / pack predator weights moderately in forests, jungles, plains, deserts, savannas and badlands. Tyrannosaurus and Yutyrannus remain rare.
- Allosaurus now has a longer target range, a modest attack-damage increase and a stronger night range. Its native attack goals are preserved.
- A chasing Allosaurus can break leaves and small plants in its path when `mobGriefing` is enabled. It does not break logs, trunks, fences, doors or other solid / player-built blocks; foliage is removed without drops.
- Replaced the Bandage and Leather Waterskin 16×16 item icons with supplied artwork, and added a matching original Splint icon.

**Validation boundary:** source and resource changes are prepared for CI compilation. Spawn pacing, Allosaurus pursuit / foliage pathing and multiplayer performance still require a real in-game test with the full modpack.

## 1.8.0 — Field journal, hunting skills and wetland wildlife

- Preserved the personal field-journal NBT during player death / respawn cloning. Discoveries, quest completion, hunting history and all four skill experience pools now move to the replacement player instead of being lost.
- Added a sliding discovery card with species name, group and habitat whenever a new catalogue animal is first observed.
- The journal now shows progress bars for all four skills and explains their gameplay perks. Page arrows are visible only in the Bestiary tab.
- Research skill expands automatic observation range. Tracking skill expands the radius from which footprints can be inspected. Hunting skill adds a capped meat / fish-yield bonus. Survival skill reduces hydration and sprint-stamina costs (up to 18%).
- Added Alex's Mobs Caiman and Catfish to the field catalogue. The catfish is harvested as fish instead of receiving land-animal hide / bone drops.
- Increased Caiman / Catfish natural spawn weights in the addon's river and swamp biome modifiers; vanilla natural spawn rules and mob caps still apply.
- Added clear tooltips for the charcoal water filter, leather waterskin, bandage, splint and smoked meat. The filter only loses durability when it purifies a contaminated refill; a lit campfire can also boil dirty water.
- Replaced the Smoked Meat item class with a dedicated tooltip-enabled shelf-stable food item and updated its 16×16 pixel texture.

**Validation boundary:** source / resource changes are prepared for CI. Player-death data transfer, GUI notification timing, natural river spawns, water cleansing, skill balance and multiplayer behaviour still require an in-game test.


## 1.9.0 — Expanded prehistoric ecosystems and gaze research

- Added optional-registry integration for all living Mob-category entities from Unusual Prehistory and ShineaL's Prehistoric Expansion. Their MISC projectiles, eggs, and U.P. frozen display models are intentionally excluded.
- Added safe natural land / water placement checks for these optional mobs; only natural and chunk-generation placement is accepted. No forced spawning, chunk loads or mob-cap bypass.
- Added biome-aware, weighted spawns for forests, jungles, savannas, plains, deserts, mountains, cold regions, beaches, rivers, mangroves, swamps and oceans. Apex creatures remain scarce while packs, herbivores and smaller predators occur more often.
- New default population profile is very_abundant (weight multiplier 2.4); abundant remains a strong 1.8 profile and balanced preserves baseline weights.
- Added ShineaL Spinosaurus, Utahraptor, Carnotaurus, Ammit, mammoth, Therizinosaurus, aquatic species and other registered creatures to the journal. U.P. species are discovered dynamically from the entity registry.
- Gaze study is now a three-second action: aim at an undiscovered creature, keep it in sight and watch the progress bar fill. Looking away, losing line of sight or moving out of research range resets the study. Research skill increases range.
- Newly integrated land creatures can leave tracks; only catalogued dangerous species receive predator territories / player-target behaviour. Pack species can alert nearby members.
- Hunt permits, trophies and harvesting use the expanded catalogue. Water-ambient species are handled as fish rather than ordinary land carcasses.
- Unearthed Journey's Megalodon and Livyatan receive stronger deep-ocean weights; its Purussaurus and Alligator are added to wetlands / river habitat entries.
- /prehistoric diagnose now reports loaded nearby species from all integrated creature namespaces.

Validation boundary: source changes are prepared for CI compilation. Spawn distribution, entity-specific navigation, hunting AI, HUD progress timing and multiplayer behaviour still require in-game testing with the complete optional modpack.


## 1.9.3 — Duplicate spawn-placement compatibility hotfix

- Added a narrowly scoped Mixin guard for two duplicate spawn-placement registrations found in the user's full startup crash report: `unusualprehistory:stethacanthus` and `shineals_prehistoric_expansion:mammoth`.
- The guard checks the existing placement for every registered EntityType. It skips only a repeat registration and preserves the first rule; it does not remove creatures, catalogue entries, or natural spawn-table entries.
- All other entity registrations retain the original vanilla/Forge path.
- Added the Mixin configuration and reference-map build setup to the mod jar.

**Crash diagnosis:** the report shows the game crashing during the initial resource reload, before a world is entered. Forge's deferred work queue fails because both expansion mods call `SpawnPlacements.register` for an entity type that already has a placement registered. The report's duplicate-registration stack traces point into Unusual Prehistory's `UPEntityPlacement` and ShineaL's `MammothEntity.init`; Prehistoric Survival itself did not call `SpawnPlacements.register` for either entity.

**Validation boundary:** a successful CI build verifies compilation and packaging only. The exact modpack must still be launched to verify that the duplicate-registration workaround allows startup and world loading.

## 1.9.6 — Ecosystem, field journal and atmosphere

- Excluded optional swamp slime anomalies from natural spawn selection so they no longer compete with dinosaurs for monster spawn slots; the entities remain registered.
- Removed land-herbivore entries from the river spawn table. Added rare semi-aquatic Spinosaurus presence in rivers and swamps, increased the rare savanna Tyrannosaurus weight slightly, and added a meadow herd profile.
- Expanded the catalogue to cover Alex's Mobs and vanilla non-hostile wildlife. Research continues to use the existing crosshair hold mechanic, now revealing the species name progressively.
- Discovered bestiary cards open an animated detail page with a live creature model, threat rating, habitat, behaviour and field-harvest estimate.
- Improved quest / expedition / survival panel contrast and reduced text overflow.
- Expanded distant positional wildlife calls to both optional prehistoric expansions and made the ambient call cadence more noticeable without using external game audio.
- Added chase-only foliage breaking and limited natural-tree trunk damage for selected large-bodied species. Requires mobGriefing and does not load chunks.

**Validation boundary:** CI verifies compilation and packaging. Spawn balance, model preview rendering, sound selection and tree interaction still require in-game testing with the full modpack.


## 1.9.7 — Night hunting and dangerous river crossings

- Repeated sprinting, mining, building and combat sounds at night now build up a per-player noise level. After the configured threshold, a cooldown-limited response roll can bring in a small local pack of biome-appropriate hunters.
- The hunting response uses early-game small predators before day 5 and more dangerous species later, excludes aquatic and apex species, checks natural surfaces / light / clear space, stays inside already-loaded chunks, and is bounded by a nearby-predator cap.
- Tracking skill now helps detect aquatic predators sooner while swimming. Existing configured crocodilians and large aquatic predators warn at range and can acquire a swimming player at close distance; they do not override existing targets.
- New settings in the common config control night-hunt threshold, accumulation window, cooldown, chance, local cap and group size.

**Validation boundary:** CI confirms source compilation and JAR packaging. Actual spawn balance, third-party mob AI, nighttime performance and river combat require in-game playtesting.


## 1.9.8 — Night-hunt progression correction

- Fixed an eligibility mismatch that prevented the first-five-days small-predator pool from spawning: its threat-2/3 species were being filtered out by a global threat-5 minimum.
- Night hunts now use stage-based threat bands: threat 2–3 before day 5, threat 4–8 from day 5, and threat 5–8 from day 15. Apex and aquatic exclusions remain in force.
- Local predator caps now count all catalogued land predators from threat 2 upward, so early hunting groups cannot bypass the cap.
- Removed candidate IDs without a Field Journal species profile from the night-hunt pools; only documented, classified predators can be selected.

**Validation boundary:** CI verifies compilation and packaging. Night frequency, candidate presence in the exact dependency build, third-party target AI and multiplayer balance still need in-game testing.


## 1.9.9 — Field Journal interface overhaul

- Expanded the parchment journal layout and added responsive panel sizing so the notebook uses more of the available screen while retaining a centered layout.
- Reworked tab navigation with a clear active-tab state, expanded level / discovery summary and an experience progress strip.
- Added a live bestiary search over species name, group, habitat, behaviour and registry ID.
- Rebuilt bestiary cards with larger hit areas, stronger hover feedback, and color-coded threat levels.
- Pagination now follows the current search results; empty searches show a clear no-results state.
- Quest and skill progress bars now use the available journal width instead of fixed-size bars.

**Validation boundary:** CI verifies compilation and packaging. Check the journal at different GUI scales and screen resolutions, keyboard focus / search interaction, and entity preview rendering in-game.


## Roadmap — next ten milestones

The planned sequence runs from 1.9.9 through 2.0.0: Field Journal UI, deeper bestiary records, track evidence, predator hunting AI, herbivore defence, food-web ecology, nests and young, hunting equipment / injuries, expeditions / fossil sites, then a unified 2.0.0 expedition ecosystem. See [ROADMAP.md](ROADMAP.md) for implementation gates and testing requirements.


## 1.10.0 — Bestiary 2.0 and field evidence

- Reworked species dossiers with field-derived diet, broad size class, hunting style, threat rating, estimated harvest, inspected-spoor status and research stage. Labels are derived from existing catalogue categories; unknown details remain explicitly unknown.
- All Field Journal catalogue species can leave tracks, not only selected predators and optional expansion creatures.
- Reduced the movement distance needed to leave spoor, added a per-animal spacing guard, relaxed duplicate suppression, increased the number / range / visibility of rendered footprints, and made tracks easier to inspect with Shift + right-click on nearby ground.
- Track inspection now records the species in the player's persistent research evidence and exposes that knowledge in its Bestiary entry.
- Territory entry no longer names the predator. Rare environmental text clues and positional footsteps / breathing / distant calls let players infer what is nearby.

**Validation boundary:** CI verifies compilation and JAR packaging. Actual footprint visibility, Shift + right-click targeting, audio balance and dossier layout need in-game testing.


## 1.10.1 — Advanced spoor evidence

- Footprints now retain the animal's bounding width, surface class and recent-injury marker in world SavedData.
- Track particles are scaled to the animal's actual width; large and small species leave noticeably different marks.
- Soft ground / sand, ordinary ground, snow and rock render different spoor. Small animals rarely leave readable signs on bare rock; large animals occasionally leave scrape marks.
- Surface and weather affect evidence lifetime: rain washes soft-ground spoor sooner, snow and rock have distinct persistence.
- A recent combat wound can leave short-lived blood spoor. Inspection reports the clue without placing blocks or changing the animal's health.
- Shift + right-click inspection reports footprint size, substrate, evidence quality, nearby same-animal trail count and blood when present.
- The SavedData loader remains backward-compatible with 1.10.0 track records by assigning safe defaults to missing metadata.

**Validation boundary:** CI verifies compilation and packaging. Track scaling, surface classification, rain fading, blood visibility and inspection output still require in-game playtesting.


## 1.10.2 — Predator hunting AI

- Added a server-side prey-selection target goal for species whose Bestiary group identifies them as predators. The goal searches only nearby loaded entities at staggered intervals and uses existing native attack / navigation goals.
- Prey selection filters out predators, dangerous species, monsters and oversized targets. Threat and body width influence what a lone predator can safely choose; nearby pack support expands the prey-size / threat range.
- Wounded and juvenile prey are more attractive; prey that has not noticed the hunter receives a small ambush-priority bonus.
- Marine hunters are restricted to aquatic prey. Land predators do not acquire targets that are currently underwater.
- A predator keeps a target briefly after losing line of sight, then drops it if the trail is lost.
- Pack hunters can alert up to two nearby same-species members to a valid prey target. Player-targeting behaviour and third-party native attacks remain untouched.

**Validation boundary:** CI verifies compilation and JAR packaging. Actual prey selection, navigation, target conflicts with third-party AI, marine targeting and pack performance require in-game playtesting.


## 1.10.3 — Herbivore defence

- Herd alarm now begins when a catalogue predator actually selects a herd animal as its target, not only after the first damaging hit. A per-animal cooldown prevents repeated target changes from triggering repeated full herd scans.
- Juveniles and non-defensive herd species keep the flight response. Up to two adult herd members move to the threat-facing side of an attacked juvenile.
- Selected defensive species (Triceratops, Ankylosaurus, Stegosaurus, Pachycephalosaurus, Pinacosaurus, Udanoceratops, Gargoyleosaurus, Scelidosaurus, Scutellosaurus and Alex's Mobs bison) can stand their ground: adults retaliate when attacked, while guardians first move between a threatened juvenile and the predator and counterattack only when the predator closes in.
- Existing native attack goals still perform the actual strike; no generic damage injection or forced movement is used.

**Validation boundary:** CI verifies compilation and JAR packaging. Actual parent response, native defensive attack behaviours, predator target conflicts and herd movement need in-game playtesting.


## 1.10.4 — Food-web ecology

- Every death of a catalogue Mob creates a bounded, dimension-local carcass resource in SavedData. It stores species, position, aquatic / land context, biomass and decay timestamps. It creates no extra player loot and does not place blocks or entities.
- Carcass biomass scales with creature width and maximum health (1–10 units). One unit decays every 1,200 game ticks; total lifetime is capped at 12,000 ticks (10 minutes). Scavengers and catalogued predators can consume one unit at a time.
- Predators and selected opportunistic scavengers (Alex's Mobs vulture, Tasmanian devil and grizzly bear IDs) receive a bounded feeding goal. They seek the nearest same-medium carcass with native navigation, only when they have no live target, then consume one unit and recover a small amount of health. Feeding has a 1,200-tick cooldown.
- The carcass list is capped at 128 per dimension, persisted through SavedData, and searches are simple bounded data-list lookups. No chunk loads, spawned corpse entities, forced drops or global entity scans are used.
- Herd grazing now removes at most two nearby natural short-grass / fern plants per grazing session when mobGriefing is enabled and forage quality is sufficient. Crops, flowers, saplings, leaves, logs and player-built blocks are excluded.

**Visual scope:** carcasses are lightweight invisible food-web records, not rendered corpse models or blocks. Animals visibly travel to the recorded site and use a small feeding particle cue. Custom corpse models can be added later for species that need them.

**Validation boundary:** CI verifies compilation and packaging. Predator / vulture navigation, grass consumption, carcass decay, aquatic filtering and server performance require in-game playtesting.


### 1.10.4 hotfix note — temporary herd-AI rollback

The unverified 1.10.3 target-change alarm / adult counterattack extension was rolled back to the 1.10.2 herd event logic while the runtime issue was being isolated. Existing alarm-on-damage, panic escape and juvenile parent-protection routines remain. Food-web and grazing work from 1.10.4 are retained.

## 1.10.4.1 — Natural spawn crash hotfix

- Fixed the world-tick crash in `PopulationDirector.onPotentialSpawns`: Forge exposes the potential-spawn entries as an unmodifiable list, so the mod now creates a defensive copy instead of calling `removeIf` on the event collection.
- Kept the optional-anomaly exclusions in this add-on's density multiplier and additional-species expansion. Existing biome spawn tables are not mutated.
- Did not disable natural mob caps, habitat filters, or the configured population profiles.

**Validation boundary:** GitHub Actions compilation and JAR packaging verify source compatibility. A fresh-world test with the full modpack is still required to confirm natural spawning and stability during the first world ticks.


## 1.10.5 — Nests and young (implementation; playtesting pending)

- Selected compatible ageable species from Prehistoric Fauna, ShineaL's Prehistoric Expansion, Unusual Prehistory and Alex's Mobs can build a wild nest on suitable natural ground. Nest attempts are staggered and controlled by the common config option `nestEcologyEnabled`; they also respect `mobGriefing`.
- Nests visibly show zero to three eggs. Right-clicking a recorded nest displays the species, clutch size and approximate remaining hatch time. Player-built decorative nests do not create a clutch.
- Clutches and parent links persist in dimension-local SavedData. Incubation takes about one to one-and-a-half in-game days; hatching pauses while a catalogued high-threat predator is close or no adult of the same species is guarding the area.
- Eggs hatch into baby entities of the recorded species. A local population ceiling limits each clutch, and nests expire after six in-game days if conditions never become safe.
- Parents receive a bounded return-to-nest goal. The system uses only local entity queries, caps records at 48 per dimension, and skips nest positions in unloaded chunks; it does not force chunk loads or scan the whole world.

**Validation boundary:** CI compilation / packaging does not confirm that every optional creature mod exposes the selected species as an `AgeableMob`. Test nest construction, parent return behaviour, egg rendering, predator delay, hatchling spawn and save/reload in a fresh world with each optional mod combination before treating 1.10.5 as fully verified.


## 1.10.5.1 — No-slimes / dense dinosaur spawn hotfix

- Fixed the PopulationDirector omission that kept registered `prehistoricfauna` entity types out of the additional natural-spawn expansion. Core Prehistoric Fauna species now enter matching biome categories even when they were absent from the biome's original spawn pool.
- The already-configured `very_abundant` default profile now gives common Prehistoric Fauna herbivores strong additional spawn weights (14–18 before the profile multiplier) and smaller but meaningful weights to dangerous predators (5–9); rare apex species remain rare. Packs and herds use species-aware group sizes.
- Added a default-on `disableVanillaSlimeNaturalSpawns` option. It cancels only natural / chunk-generation spawns of vanilla `minecraft:slime`, including slime-chunk and swamp spawns. Spawn eggs, commands and spawners continue to work.
- The slime rule uses Forge's `MobSpawnEvent.FinalizeSpawn.setSpawnCancelled(true)` path; the immutable potential-spawn list is never modified.
- Existing biome habitat filters and vanilla mob caps are preserved.

**Validation boundary:** CI compilation / JAR packaging verifies source compatibility. A new-world test with the full creature modpack is required to confirm actual spawn density, species distribution and slime suppression in overworld caves, slime chunks and swamps.


## 1.10.6 — Live biome spawn diagnostics

- Refactored the population candidate builder so natural-spawn handling and the diagnostic command use the same calculation.
- `/prehistoric diagnose` now reports the current biome's supported base entries across mob categories, extra entries contributed by Population Director, summed weights, and the strongest candidates with their group sizes.
- The diagnostic also reports whether natural vanilla slime spawning is disabled by config and clearly states that weights do not bypass mob caps, light, placement or other spawn checks.
- No forced spawning, mob-cap bypass or chunk loading was added.

**Validation boundary:** CI verifies compilation and JAR packaging. Actual species density, habitat fit and slime suppression still need a fresh-world test with the full modpack.


## 1.10.7 — Dense biome populations, water-only fish and dangerous rivers

- Corrected fish-like prehistoric species that are registered as `MobCategory.CREATURE`: killifish / carp-like species can be selected in inland biome pools (so lake features work), but use water-only spawn placement and cannot spawn on dry land. They are no longer treated as ordinary land wildlife.
- Added all non-MISC living entity types from the Prehistoric Fauna, Unearthed Journey, Unusual Prehistory and ShineaL's Prehistoric Expansion registries to the population director, while retaining exclusions for display models and the known swamp anomalies.
- Added the full Unearthed Journey roster to the dynamic Field Journal catalogue.
- Raised the `very_abundant` natural-spawn weight multiplier from 3× to 5× and increased common herd sizes to 4–8. Predator groups stay smaller according to threat.
- Increased river encounter pressure for crocodilian / freshwater predator species; rivers and wetlands now favour dangerous river species instead of sharing the generic land pool.
- Included taiga / coniferous forests in the forest habitat matcher, allowing rare Tyrannosaurus encounters there.
- No forced spawning or mob-cap bypass was added. Spawn density still depends on available natural mob cap, suitable spawn surfaces, light, placement checks and nearby players.

**Validation boundary:** CI verifies compilation and JAR packaging. A new full-modpack world still needs checks in coniferous forest, ordinary forest, jungle, plains, desert, swamp, river and ocean. `/prehistoric diagnose` reports the number of unique eligible species in the current biome pool and whether it meets 15+. This is a candidate-pool target, not 15 guaranteed living mobs at once.


## 1.10.8 — Dangerous rivers and seas; remove vanilla undead spawns

- Raised river / wetland predator weights: giant crocodilians, alligators, caimans, Barinasuchus, Kaprosuchus, Spinosaurus and other river hunters are strongly favoured in freshwater habitats.
- Added further freshwater danger and water-warning coverage for Hyneria, Ophiodon, Palaeophis, Diplocaulus and related aquatic hunters.
- Expanded ocean distribution: Megalodon, Livyatan and Dunkleosteus are eligible throughout ocean biomes rather than being restricted to deep / cold ocean variants. Other marine predators and large aquatic species keep their ocean habitat filters.
- Expanded River Ambush warnings to trigger as the player approaches nearby water; actual attacks still require the player and hunter to be swimming. Detection range is longer and includes more freshwater / marine predator IDs.
- Added `disableVanillaUndeadNaturalSpawns=true`: vanilla zombies, skeletons and drowned are cancelled only for natural / chunk-generation spawns. Spawn eggs, commands and spawners remain available.
- `/prehistoric diagnose` reports whether vanilla undead natural spawning is disabled.

No forced-spawn loops or mob-cap bypass were added. River / ocean encounters still depend on natural caps, category attempts, water placement and available habitat. Runtime density / TPS testing in the complete modpack remains required.


## 1.10.9 — River megafauna extension

- Added Megalodon, Livyatan and Dunkleosteus to the river candidate pool as extremely dangerous large-water encounters, while retaining their ocean eligibility.
- These large marine predators remain water-only: the spawn placement predicate still requires real water at the spawn position and below. They cannot naturally appear on dry land.
- The river pool now combines freshwater crocodilians / fish hunters with occasional marine apex encounters; narrow channels may reject large entities through their normal collision / placement checks.
- No forced spawning or mob-cap bypass was added.


## 1.10.10 — High-density ecosystem and predator pacing

- Raised the natural population caps for wildlife categories only: CREATURE 40, AMBIENT 48, WATER_CREATURE 24, WATER_AMBIENT 36, AXOLOTLS / UNDERGROUND_WATER_CREATURE 12. Hostile MONSTER capacity is unchanged; vanilla natural spawning checks still apply.
- Unified safe natural-ground placement for the land rosters of Prehistoric Fauna, Unearthed Journey, Unusual Prehistory and ShineaL's Prehistoric Expansion. Aquatic species retain water-only placement.
- Expanded hadrosaurid habitat matching to terrestrial Overworld biomes and improved weights for medium / small catalogued predators.
- Reduced selection weight of tiny carp / killifish-like species so they do not crowd out larger river and lake wildlife.
- Reduced Alex's Mobs bison weight and group size so bison no longer dominate plains / meadows.
- Predators now reject other catalogued predators as prey, and successful hunters rest for a threat-scaled period before choosing another target.
- Expanded natural-spawn suppression to vanilla bats and a broader undead roster (husk, zombie villager, zombified piglin, stray, wither skeleton and phantom in addition to zombie / skeleton / drowned).

**Validation boundary:** GitHub Actions compilation / packaging verifies the build. New-world full-modpack testing is still needed to measure actual density, species diversity, water encounters, predator behaviour and server TPS. The category caps are raised, not bypassed; natural light, biome, placement, collision and spawn-attempt checks still apply.

- Added `disableAlexsMobsHostileNaturalSpawns=true`: all Alex's Mobs entries in the MONSTER category are prevented from spawning naturally, plus named hostile exceptions including `alexsmobs:farseer` (Farseer / Прозреватель), Skreecher, Underminer, Murmur, Void Worm, Dropbear, Cosmaw, Warped Mosco, Froststalker, Spectre, Bone Serpent and others.
- Explicit aquatic exceptions preserve hammerhead / frilled sharks, orcas, cachalot whales, giant squids and other listed water wildlife. Existing spawned mobs are not removed; spawn eggs, commands and spawners continue to work.

## 1.10.11 — Tenfold spawn pressure and broader species rotation

- Raised the `very_abundant` natural-spawn weight multiplier from 5× to 10× (`abundant` is now 4×); the spawn engine, habitat checks and collision / placement checks remain active.
- Increased natural mob capacity for the MONSTER, CREATURE and aquatic wildlife categories so predator species are not crowded out by the previous lower wildlife caps. The MONSTER cap is now 112; the largest apex predators remain locally spaced and rare.
- Corrected biome specialisation: Carnotaurus can now appear in dry forests, plains, savannas, deserts and badlands; Ammit and Serpopard have a visible but controlled desert chance; Phorusrhacidae stays in plains / savanna; Pteranodon and Therizinosaurus are jungle specialists; Anurognathus uses forest / jungle; Dodo is restricted to juniper forest biomes; Smilodon is available in cold forests / plains.
- Added extra curated Prehistoric Fauna and ShineaL's / Unusual Prehistory species to the forest, jungle, plains, desert, snowy, savanna, swamp and badlands biome tables.
- Reduced mammoth spawn weight and group size so cold regions rotate through mammoths, Smilodon and other fauna instead of being dominated by one herd species.
- Added registered roster counts by mod namespace and mob category to `/prehistoric diagnose` to verify which creature mods and spawn categories are actually loaded.

**Validation boundary:** GitHub Actions compilation / JAR packaging validates source compatibility and resources. A full in-game playtest with all four creature mods is still required; 10× spawn selection weight does not mean 10× simultaneous mobs because natural spawn attempts, category caps, chunk/player distance, light, biome, safe placement and server performance still constrain results. The new high-density cap profile may increase CPU load.

## 1.10.12 — Snow, river and deep-ocean spawn corrections

- Raised Yutyrannus to a meaningful cold-biome selection weight (7, matching its source mod's snowy-forest table) and added its cold-formation hunting companions to the snow-biome predator pool.
- Fixed snow-layer ground validation: a thin natural snow cover is now accepted only when the block beneath it is sturdy natural terrain. Snow no longer accidentally blocks most land-dinosaur spawn positions.
- Classified Unearthed Journey Purussaurus / Alligator and Alex's Caiman as water-placed freshwater predators. Their candidate habitats are restricted to rivers, swamps and wetlands.
- Removed Megalodon, Livyatan and Dunkleosteus from the freshwater river-predator set. Megalodon / Livyatan are ocean-only and require a six-block water column; Dunkleosteus is restricted to cold oceans. Jaekelopterus is biased to non-cold oceans and Opabinia remains oceanic.
- Increased optional marine-apex and river-predator weights; the largest water predators remain solitary and subject to normal placement, collision and population rules.
- Reduced water category caps to 24 for WATER_CREATURE and WATER_AMBIENT. Natural squid / glow-squid spawn completion is thinned by 75%, and the small carp / killifish / minnow group by 65%; spawn eggs, commands and spawners are unaffected.
- Separated large-predator territories into land, river / wetland and ocean domains so a predator in one habitat cannot block an unrelated apex species in another.
- Excluded decorative `_skeleton` / `_skull` entity types and custom-dimension sentinel entities from the Overworld wildlife sweep and field journal.
- Expanded `/prehistoric diagnose` to show the top 16 eligible candidates and the new aquatic-balance settings.

**Validation boundary:** GitHub Actions build / resource packaging is required. The exact full-modpack spawn test, encounter frequency and server TPS still need in-game verification. No forced-spawn loop or mob-cap bypass was added.
