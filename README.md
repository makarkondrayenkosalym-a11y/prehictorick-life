# Prehistoric Survival

Forge addon and modpack foundation for a dangerous prehistoric survival world.

**Target:** Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Core creatures:** Prehistoric Fauna 2.3.3 + Unearthed Journey 2.2.3  
**Selected pack:** Alex's Mobs 1.22.9 · Terralith 2.5.1 · Tectonic 3.0.6 · Swampier Swamps 4.0.0

Install gameplay mods on both the server and every client. Client-only darkness and dynamic-light mods belong on each client. See [DEPENDENCIES.md](DEPENDENCIES.md) for exact files and installation roles.

## Development snapshot: 0.5.0

### Overworld ecosystem and predator pressure
- Prehistoric Fauna species receive natural Overworld spawn entries in biome families matching their habitats: forest, jungle, plains, savanna, desert, snowy regions, swamps and rivers.
- Dakotaraptor and Velociraptor are included in the predator roster. Dakotaraptors spawn in small groups rather than as isolated one-off encounters.
- Common vanilla farm animals are removed from the default spawn pools and reintroduced at reduced weights across the Overworld. The goal is fewer modern herds, not an empty world.
- Selected pack hunters acquire targets at greater distances. Dakotaraptor, Velociraptor, Coelophysis, Megapnosaurus and Sinraptor can share a player target with up to three nearby members of the same species.
- Pack members retain their creature mod's own attack goals; the addon coordinates target selection instead of replacing their combat AI.
- A generic chat warning — **"На вас начали охоту..."** — is deliberately uncommon (25% roll, with a player-side cooldown). It does not reveal the species; positional roars, heavy movement, foliage and tracks are intended to give the player clues.
- Purussaurus and configured crocodilians are treated as shoreline hunters, not land apex predators. Their target search and pursuit are constrained to the vicinity of water.
- The invalid Prehistoric Fauna Thoracosaurus default entry was removed from the 1.20.1 addon roster.

### Previous systems retained
- Distance-aware positional calls and delayed outdoor echoes; heavy low-pitched steps, close breathing and foliage rustles.
- Darker night/storm atmosphere and rare giant old-growth tree features in new chunks.
- Persistent multi-zone floods, bounded block journals, restoration safeguards and wildlife evacuation.
- Temporary animal spoor, territory clues, predator investigation of snowball noise and wetland movement penalties.
- Bone Spear and controlled wooden-obstacle breaking by configured apex predators.

## World generation selected for the pack
- **Terralith + Tectonic**: dramatic terrain, large mountain ranges, deep valleys, varied landscapes and expanded caves.
- **Swampier Swamps**: denser wetland features.
- Create a **new world** after installing or changing world-generation mods. Existing chunks will not be regenerated.

## Configuration
After first launch, tune `config/prehistoric_survival-common.toml`. Predator ranges and night multipliers are in the `predator_senses` section. Flood and atmosphere settings remain configurable.

## Known limitations
- Spawn weights and group sizes are first-pass values. They still need a fresh-world population test with all selected mods installed.
- Pack target-sharing is server-authoritative, but actual attack and movement capability still depends on each third-party creature's native goals.
- Shoreline leash logic constrains target selection and pursuit; it does not rewrite a third-party crocodilian's swim controller.
- Tracks remain lightweight particles rather than textured decals.
- CI compilation does not replace in-game testing, especially on a dedicated server and in multiplayer.

See [ROADMAP.md](ROADMAP.md) for planned hunting, nests and young-defense, scent and blood trails, structures, injuries and seasonal systems.
