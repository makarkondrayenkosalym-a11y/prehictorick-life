# Selected modpack dependencies

Target: **Minecraft 1.20.1 · Forge 47.2.0 · Java 17**.

## Core creatures and addon — server and every client

| Mod | Selected version / file | Purpose |
|---|---|---|
| [Prehistoric Fauna](https://www.curseforge.com/minecraft/mc-mods/prehistoric-fauna) | 2.3.3 · Forge 1.20.1 | Main dinosaur roster |
| [Unearthed Journey](https://www.curseforge.com/minecraft/mc-mods/unearthed-journey) | 2.2.3 · Forge 1.20.1 | Additional prehistoric creatures and Pebas wetland biome; project is marked discontinued, so keep a backup |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) | Forge build for 1.20.1 | Required by Unearthed Journey |
| [Alex's Mobs](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs/files/5698791) | 1.22.9 · Forge 1.20.1 | Bison, crocodiles and a small set of modern wildlife |
| [Citadel](https://www.curseforge.com/minecraft/mc-mods/citadel/files/7476570) | 2.6.3 · Forge 1.20.1 | Required library for Alex's Mobs |
| Prehistoric Survival | 1.8.0 development JAR from this repository | Prehistoric ecosystem, field journal, co-op expeditions, hydration, stamina, temperature and waterskin |

## World generation — server and every client

| Mod | Selected version / file | Purpose |
|---|---|---|
| [Terralith](https://www.curseforge.com/minecraft/mc-mods/terralith/files/5351328) | 2.5.1 · Forge 1.20.1 | Large variety of terrain, biomes and caves |
| [Tectonic](https://www.curseforge.com/minecraft/mc-mods/tectonic/files/6845552) | `tectonic-3.0.6-forge-1.20.1.jar` | Larger mountains, valleys and terrain formations |
| [Swampier Swamps](https://www.curseforge.com/minecraft/mc-mods/swampier-swamps/files/4578599) | 4.0.0 · Forge 1.20.1 | Denser wetlands and swamp features |

## Recommended visual atmosphere — client only

| Mod | Selected version / file | Purpose |
|---|---|---|
| [True Darkness — Forge updated fork](https://www.curseforge.com/minecraft/mc-mods/true-darkness-forge-updated-fork/files/5080314) | `darkness-forge-1.20.1-2.0.103-fork.jar` | Dark unlit nights and caves |
| [Wick](https://www.curseforge.com/minecraft/mc-mods/wick-lights/files/10356514) | `wick-forge-1.1.2-mc1.20.1.jar` | Dynamic light from held and dropped torches/lanterns |

When using Oculus shaders, add [True Darkness Compat](https://www.curseforge.com/minecraft/mc-mods/true-darkness-compat).

## Recommended difficult survival — server and every client

These three mods cover the systems selected in the survey. They are optional pack-level mods, not hard code dependencies of Prehistoric Survival.

| Mod | Forge 1.20.1 version | Role |
|---|---|---|
| [Thirst Was Taken 2](https://www.curseforge.com/minecraft/mc-mods/thirst-was-taken-2/files/9340941) | `ThirstWasTaken2-1.10.1+1.20.1-forge.jar` | Thirst and water purity |
| [Cold Sweat](https://www.curseforge.com/minecraft/mc-mods/cold-sweat/files) | 2.4.5 · Forge 1.20.1 | Temperature, heat and cold exposure |
| [Food Spoiling](https://www.curseforge.com/minecraft/mc-mods/food-spoiling/files/7344657) | `food_spoiling-1.0.3-forge-1.20.1.jar` | Optional alternative to the addon's carried-food spoilage; do not run both by default |

Do not add another stamina/temperature/thirst overhaul on top without checking overlap. Prehistoric Survival's own fatigue, injuries and seasonal effects are planned as native systems; avoid stacking several mods that penalise the same action.

## Installation order

1. Create Minecraft **1.20.1 Forge 47.2.0** and use Java 17.
2. Install Prehistoric Fauna, Unearthed Journey, GeckoLib, Alex's Mobs, Citadel and Prehistoric Survival.
3. Add Terralith, Tectonic and Swampier Swamps.
4. Add True Darkness and Wick to every client.
5. External survival mods are alternatives: do not enable Thirst Was Taken 2 while native thirst is enabled, Cold Sweat while native body temperature is enabled, or Food Spoiling while native carried-food spoilage is enabled.
6. Install the same gameplay and world-generation mods on the server and every client. Visual-only mods stay client-only.
7. Generate a **new world**. World-generation changes do not regenerate existing chunks.

## Compatibility and balance notes

- The selected large-landscape setup is **Terralith + Tectonic mod JAR + Swampier Swamps**. Do not use the Tectonic datapack alongside the mod JAR.
- Do not add WWOO, Regions Unexplored and Nature's Spirit on top of this setup at the same time; treat them as alternatives to test separately.
- Alex's Mobs already provides native bison spawning in plains, snowy plains and meadows. Prehistoric Survival 0.6.0 supplements bison spawn entries in plains and meadows to make groups more noticeable.
- Alex's Mobs adds many modern creatures. Disable unwanted species in its config and keep bison, crocodiles and a small number of ambient animals.
- Common vanilla cows, pigs, sheep, chickens, horses and donkeys are reduced by this addon.
- Unearthed Journey is marked discontinued upstream. Keep a clean backup of the instance and world before changing its version.
- If using this addon's native carried-food spoilage, disable the Food Spoiling mod or its overlapping meat rules; otherwise meat may be penalised twice.
- If using this addon's native thirst and temperature systems, disable the overlapping Thirst Was Taken 2 / Cold Sweat modules as described in the common config.
- Do not mix Forge, Fabric and NeoForge files.


## 1.6.0 compatibility notes

- The addon includes a guarded Forge MobSpawnEvent.SpawnPlacementCheck compatibility bridge for a curated list of Prehistoric Fauna land-dinosaur registry IDs. It only applies to NATURAL Overworld spawning, and only if the original Prehistoric Fauna placement check fails.
- The bridge accepts exposed natural stone, deepslate / tagged overworld stone, gravel, sand and mud-like ground while retaining the source mod's light threshold, requiring collision-free feet / head space and empty fluids. Vanilla natural spawn caps and biome spawn tables still decide whether the mob is attempted.
- This is intended to improve natural dinosaur spawning on Tectonic-like rocky terrain; it does not guarantee every species in every biome. A new world and in-game density test are recommended.
- The jar includes data overrides for Prehistoric Fauna portal_chamber and time_temple structure sets, increasing spacing / separation for newly generated chunks. Prehistoric Survival declares an optional load-order dependency after Prehistoric Fauna 2.3.3 so its same-namespace overrides are applied later when that version is installed. A higher-priority external datapack may still supersede these values. Existing chunks are unchanged.
- Arena-derived weapon models / textures are embedded in Prehistoric Survival; the Arena mod itself is not a runtime dependency.
- Keep the same gameplay mod versions on the server and every client. Client-only shader / lighting mods remain optional.



## Optional aquatic additions to test

These are not hard dependencies of Prehistoric Survival. Add them to a copy of the pack first, and install the same gameplay mod on every client and the server.

| Mod | Minecraft / loader | What it adds | Notes |
|---|---|---|---|
| [Basic Spinosaurus](https://www.curseforge.com/minecraft/mc-mods/basic-spinosaurus) | 1.20.1 Forge file: `spinoremodel.jar` | Semi-aquatic, neutral Spinosaurus that naturally appears rarely in rivers; it can swim and has its own attacks / animations. | Requires GeckoLib, which is already present for Unearthed Journey. Test its AI and spawn behaviour before adding the entity to our hunt progression. |
| [Exline's Fishing](https://modrinth.com/mod/exlines-fishing) | 1.20.1; Forge listed | A broad fish roster, including river fish, Arapaima, Piranha and Giant Catfish. | Client and server mod. It expands fishing / aquatic wildlife rather than adding dangerous crocodile AI. |

The current dependency set already contains Alex's Mobs 1.22.9, which supplies the Caiman and Catfish. Prehistoric Survival 1.8.0 supplements their river / swamp spawn weights. Exact natural-spawn availability still depends on the source mod's spawn predicates, biome tags and the natural mob cap.
