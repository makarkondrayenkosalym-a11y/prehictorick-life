# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 0.8.0  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 0.8.0 — Daily herd routines and ecology performance budget

- Selected herbivores and Alex's Mobs bison now occasionally pause on natural dirt / grass surfaces as if grazing. Small compost particles make the idle behaviour visible.
- Herd animals periodically look for nearby water sources and try to reach a safe bank tile rather than entering the water block itself.
- Water-seeking is suspended while a predator is nearby, when the animal has a target, or while it is responding to a herd alarm.
- Herd regrouping and water searches use a shared per-dimension spatial-search budget. At most three expensive herd / water searches can begin per game tick in each dimension.
- Search cadence is staggered by entity ID; scans only inspect already-loaded blocks and entities, never force-load chunks.
- Existing native animal goals remain in place; the new routines only take movement control while they are actively running.

## 0.7.1 — Cooperative expedition board

- Fifth **Экспедиция** tab in the J-key Field Journal.
- Shared server-wide objectives: discover 10 species, hunt 5 catalogued creatures, inspect 10 tracks and accumulate five player-days of survival time.
- Contributors are recorded. Completion grants XP to contributors; offline rewards are delivered on next login.
- Personal bestiary, quests and skills remain per-player.

## 0.7.0 — Herd cohesion and alarm response

- Selected herbivores and Alex's Mobs bison receive same-species herd cohesion.
- When a herd member is hurt, up to ten nearby same-species animals receive an alarm and flee from the remembered threat position.
- Native creature behaviours are preserved.

## 0.6.0 — Field Journal and personal progression

- Press **J** to open the server-synchronised journal with Bestiary, Quests, Skills and Expedition Guide.
- Curated records include dinosaurs, crocodilians, marine predators and Alex's Mobs bison.
- Per-player discoveries, XP, four action-based skills and personal quests are saved server-side.

## Existing ecosystem and atmosphere

- Dakotaraptors and Velociraptors are included in predator targeting and pack target-sharing.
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

- Grazing currently adds short idle / particle behaviour; it does not consume blocks or restore a hunger stat.
- Water-seeking is a periodic destination attempt, not a full thirst simulation; it does not force animals to drink or modify their needs.
- The per-dimension budget caps expensive herd / water searches, but live server profiling is still required with large animal populations.
- The herd system does not yet implement age-aware families, migration or active parent defence.
- Shared expedition goals are server-wide rather than separate player-created parties.
- Successful CI compilation does not replace dedicated-server and multiplayer gameplay tests.

See [ROADMAP.md](ROADMAP.md) for the next stages.
