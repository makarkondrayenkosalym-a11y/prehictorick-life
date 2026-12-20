# Prehistoric Survival

A Forge addon for a dangerous, living prehistoric world with dinosaurs, herds, hunting, exploration and survival progression.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Development snapshot:** 0.6.0  
**Creature mods:** Prehistoric Fauna 2.3.3 · Unearthed Journey 2.2.3 · Alex's Mobs 1.22.9  
**World generation:** Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

See [DEPENDENCIES.md](DEPENDENCIES.md) for selected Forge files and installation roles.

## 0.6.0 — Field Journal, discovery and progression

### Field Journal
- Press **J** to open the server-synchronised Field Journal.
- Four tabs: Bestiary, Quests, Skills and Expedition Guide.
- The bestiary contains 28 curated animal records, including dinosaurs, crocodilians, marine predators and the Alex's Mobs bison.
- A species is discovered when a player sees it within 22 blocks with a clear line of sight. Undiscovered records show habitat clues; discoveries reveal the name and behaviour.
- Journal progress is stored per player in persistent NBT and requested from the server when the screen opens.

### Quests and skills
- Five first-step quests: first observation, five species, first hunt, three track inspections and one in-game day survived.
- Rewards grant experience to a global character level.
- Four skill tracks progress from actions: Research, Tracking, Hunting and Survival.
- Repeated track inspections are rate-limited to prevent trivial XP farming.
- Current quest progress is personal to each player. Shared expedition objectives and co-op reward coordination are planned for the next milestone.

### More populated Overworld
- Increased herd weights and group sizes in forests, jungles, plains, savannas, deserts, swamps and rivers.
- Added extra badlands and taiga habitat pools.
- Increased bison groups in plains and meadows using the verified `alexsmobs:bison` registry ID. Alex's Mobs already has native bison spawning; this addon supplements those spawn entries.
- Common vanilla farm-animal density remains reduced. Alex's Mobs contains many other modern animals; disable unwanted species in its config to keep the prehistoric focus.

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
- Spawn weights are first-pass balance values and still need population and performance testing in a fresh world.
- Pack sharing coordinates targets but does not yet implement full flanking and encirclement.
- Crocodilian shoreline logic constrains target selection, but third-party swim controllers are not rewritten.
- Tracks are particles rather than textured decals.
- The first skill system grants levels from actions; manually allocated perks and shared multiplayer quest boards are planned.
- Thirst, temperature and food preservation are recommended separate pack mods; they are not hard Java dependencies.
- Successful CI compilation does not replace in-game and dedicated-server tests.

See [ROADMAP.md](ROADMAP.md) for the staged development plan.
