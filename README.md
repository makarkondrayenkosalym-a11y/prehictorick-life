# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 0.7.0  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 0.7.0 — Living herd behaviour

- Added species-matched herd cohesion to selected prehistoric herbivores and Alex's Mobs bison. Separated animals periodically calculate the centre of nearby same-species members and path back toward the group.
- Added alarm propagation: when a herd member is hurt by an entity, up to ten nearby same-species animals receive the same threat position and enter a short flee response.
- Panic overrides ordinary wandering only while the alarm timer is active. The original creature AI and native attack goals remain in place.
- Searches are limited to loaded nearby entities; this feature never force-loads chunks.
- Existing spawn supplements already create larger groups of herbivores and bison in their selected habitat families.

## 0.6.0 — Field Journal and progression

- Press **J** to open the server-synchronised Field Journal with Bestiary, Quests, Skills and Expedition Guide tabs.
- 28 curated animal records include dinosaurs, crocodilians, marine predators and Alex's Mobs bison.
- A species is discovered when a player sees it within 22 blocks with a clear line of sight.
- Per-player persistent research, action-based skill tracks and discovery / hunting / tracking / survival quests.
- Track inspection is rate-limited to prevent trivial XP farming.

## Existing ecosystem and atmosphere

- Dakotaraptors and Velociraptors are included in predator targeting and pack target-sharing.
- Selected packs can alert up to three nearby same-species members; native creature attack goals are preserved.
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

## Known limitations

- Herd cohesion currently regroups separated animals; it does not yet create full migration, grazing, water-seeking or parent / juvenile defence routines.
- Alarm response is a simple same-species flee signal, not a predator-specific tactical simulation.
- Spawn weights are first-pass balance values and still need population and performance testing in a fresh world.
- Pack sharing coordinates targets but does not yet implement full flanking and encirclement.
- Crocodilian shoreline logic constrains target selection, but third-party swim controllers are not rewritten.
- Tracks are particles rather than textured decals.
- Shared multiplayer quest boards and reward coordination are planned.
- Successful CI compilation does not replace in-game and dedicated-server tests.

See [ROADMAP.md](ROADMAP.md) for the staged development plan.
