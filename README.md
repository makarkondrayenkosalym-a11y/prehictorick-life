# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 1.0.0  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 1.0.0 — Injuries, medical treatment and food preservation

- Creature attacks can cause bleeding; heavy falls can cause a sprain. Both are stored in player persistent data and survive reconnects / respawn.
- Bleeding applies weakness and small periodic damage. A crafted Bandage stops bleeding.
- A sprain prevents sprinting and slows movement. A crafted Splint treats it.
- Injury chances have a cooldown, so repeated hits do not stack new injuries continuously.
- Raw meat and raw fish carried in player inventory spoil faster than cooked meat. Spoiled food becomes rotten flesh.
- Smoked Meat is a preserved food, crafted by cooking seven kinds of raw meat or fish in a smoker or campfire.
- Food age is stored on the individual stack. Carried food continues ageing while the player is offline, based on Overworld game time.
- Common config toggles let server owners disable injuries or carried-food spoilage, and tune the spoilage rate.

### Current food-storage boundary

Only meat carried in player inventories is aged. Items inside chests / barrels are not yet tracked. Smoked Meat is exempt from spoilage; there is no dedicated storage block or water purification in this stage.

## 0.9.0 — Survival needs foundation

- Added server-persisted hydration, stamina and body temperature for survival-mode players.
- Hydration drains over time and faster during sprinting, heat and fire. At low hydration players become weak and slow; prolonged zero hydration causes gradual damage.
- Stamina drains while sprinting, recovers while resting and is required to maintain a sprint. Exhausted players move and mine more slowly.
- Body temperature reacts gradually to biome climate, night, rain, water, fire, shelter and leather armour. Extreme cold / heat applies penalties; critical exposure causes gradual damage.
- Added a reusable three-portion **Leather Waterskin**. Crouch and right-click a source water block while holding it to refill. Right-click in the air to drink.
- Added live HUD bars for water, stamina and temperature, plus a Survival tab in the J-key Field Journal.
- The server owns the values and sends compact HUD updates. Player values persist through reconnects and are copied on death / respawn.
- Added common config switches for thirst, stamina and temperature individually, plus drain / temperature adjustment multipliers. This allows disabling overlapping systems when using other survival mods.

### Balance notes

- The values are intentionally forgiving during normal walking, but long sprints and hot / cold expeditions require preparation.
- Leather armour provides partial thermal protection; being indoors reduces environmental temperature pressure.
- A full waterskin has three drinks. Each drink restores 35 hydration points.
- The new thirst and temperature systems are optional individually in `config/prehistoric_survival-common.toml`.

## 0.8.0 — Daily herd routines and ecology performance budget

- Selected herbivores and Alex's Mobs bison occasionally pause on natural ground as if grazing.
- Herd animals periodically seek nearby water and try to reach a safe bank.
- Water searches pause while an animal has a target, a nearby predator or an active herd alarm.
- Expensive herd / water searches share a per-dimension budget of at most three new searches per game tick.
- Search cadence is staggered and uses loaded chunks only.

## 0.7.1 — Cooperative expedition board

- Fifth **Экспедиция** tab in the J-key Field Journal.
- Shared server-wide objectives for species discovery, hunting, track inspection and five player-days of survival.
- Contributors are recorded; offline rewards are delivered on next login.

## 0.7.0 — Herd cohesion and alarm response

- Selected herbivores and Alex's Mobs bison receive same-species herd cohesion.
- When a herd member is hurt, nearby same-species animals receive an alarm and flee from the remembered threat position.

## 0.6.0 — Field Journal and personal progression

- Bestiary, personal quests, four action-based skills and the Expedition Guide.
- Curated records include dinosaurs, crocodilians, marine predators and Alex's Mobs bison.
- Per-player discoveries and progression are server-saved.

## Existing ecosystem and atmosphere

- Dakotaraptors and Velociraptors are included in predator targeting and pack target-sharing.
- Rare anonymous hunt-start warning: "На вас начали охоту..."
- Purussaurus and configured crocodilians use shoreline-limited target selection.
- Distant positional calls, echoes, heavy footsteps, breathing and foliage cues.
- Darker night / storm color grading without changing configured render distance.
- Multi-zone flood events, restoration safeguards and wildlife evacuation.
- Temporary animal spoor, territory clues and snowball noise investigation.

## Gameplay controls

- **J:** open the Field Journal.
- **Shift + right-click** a visible track: inspect species, age and direction.
- **Crouch + right-click a source water block with a waterskin:** refill it (three portions).
- **Right-click with a filled waterskin:** drink one portion.
- Discover species by approaching and observing them.
- Use the **Экспедиция** tab to see shared server goals and group progress.

## Known limitations

- The survival system does not yet include bleeding injuries, bandages, food spoilage, calories or quality-based harvesting.
- Water currently has no contamination / purification model.
- The thermal model uses biome base temperature and broad exposure modifiers; it is not a full weather / wind simulation.
- The HUD and needs have compiled and are server-authoritative, but still require real client and dedicated-server playtesting.
- Large-animal hunting is not yet locked behind research / equipment; that is the next progression step.

See [ROADMAP.md](ROADMAP.md) for the next stages.
