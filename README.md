# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 0.7.1  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 0.7.1 — Cooperative expedition board

- Added a fifth **Экспедиция** tab to the J-key Field Journal.
- The server maintains shared expedition data in Overworld SavedData, so it persists across restarts and is visible in every dimension.
- Shared objectives: discover 10 unique species, hunt 5 catalogued creatures, inspect 10 animal tracks and accumulate five player-days of survival time across the server.
- Players are registered as contributors when they help with discovery, hunting, tracking or active survival.
- Completion grants XP to every recorded contributor. Rewards for offline contributors remain pending until their next login.
- Individual bestiary discoveries, skill experience and personal quests remain separate for each player.

## 0.7.0 — Herd cohesion and alarm response

- Selected herbivores and Alex's Mobs bison receive same-species herd cohesion. Stragglers path back toward nearby group members.
- When a herd member is hurt by an entity, up to ten nearby same-species animals receive an alarm and flee the remembered threat position for a short time.
- Panic overrides ordinary movement only while the alarm is active. Native creature behaviours remain in place.
- Searches are limited to nearby loaded entities; no chunks are force-loaded.

## 0.6.0 — Field Journal and personal progression

- Press **J** to open the server-synchronised Field Journal with Bestiary, Quests, Skills and Expedition Guide.
- The catalogue includes 28 curated animals: dinosaurs, crocodilians, marine predators and Alex's Mobs bison.
- A species is discovered when a player sees it within 22 blocks with a clear line of sight.
- Per-player discoveries, global XP, four action-based skills and personal quests are saved in player data.
- Track inspection is rate-limited to prevent trivial XP farming.

## Existing ecosystem and atmosphere

- Dakotaraptors and Velociraptors are included in predator targeting and pack target-sharing.
- Selected packs can alert up to three nearby same-species members; native attack goals are preserved.
- Rare anonymous hunt-start warning: "На вас начали охоту..."
- Purussaurus and configured crocodilians use shoreline-limited target selection.
- Distant positional calls, echoes, heavy footsteps, breathing and foliage cues.
- Darker night/storm color grading without changing configured render distance.
- Multi-zone flood events, restoration safeguards and wildlife evacuation.
- Temporary animal spoor, territory clues and snowball noise investigation.

## Gameplay controls

- **J:** open the Field Journal.
- **Shift + right-click** a visible track: inspect species, age and direction.
- Discover species by approaching and observing them.
- Use the **Экспедиция** tab to see shared server goals and group progress.

## Known limitations

- Herd cohesion regroups separated animals and propagates a flee alarm; grazing, watering, migration and age-aware family groups are not implemented yet.
- Shared expedition goals are server-wide rather than separate player-created parties.
- Offline rewards are delivered the next time a contributing player joins.
- Spawn weights are first-pass balance values and still need population and performance testing in a fresh world.
- Pack sharing coordinates targets but does not yet implement full flanking and encirclement.
- Crocodilian shoreline logic constrains target selection, but third-party swim controllers are not rewritten.
- Tracks are particles rather than textured decals.
- Successful CI compilation does not replace dedicated-server and multiplayer gameplay tests.

See [ROADMAP.md](ROADMAP.md) for the next stages.
