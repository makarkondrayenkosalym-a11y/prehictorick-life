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
| Prehistoric Survival | 1.9.2 development JAR from this repository | Prehistoric ecosystem, field journal, co-op expeditions, hydration, stamina, temperature and waterskin |


## Optional prehistoric expansions — server and every client

These two mods are optional at the code level, but install them on both the server and every joining client to use their creatures. Prehistoric Survival detects their registered living mobs at runtime and adds them to its ecosystem systems.

| Mod | Selected version / loader | Purpose |
|---|---|---|
| [ShineaL's Prehistoric Expansion](https://www.curseforge.com/minecraft/mc-mods/shineals-prehistoric-expansion) | 1.5.2 · Forge 1.20.1 | Spinosaurus in swamps / mangroves, Utahraptor packs, Carnotaurus, Ammit, mammoths, Therizinosaurus, marine and flying species |
| [Unusual Prehistory](https://www.curseforge.com/minecraft/mc-mods/unusual-prehistory) | 1.5.0.3 · Forge 1.20.1 | Additional land, flying, wetland and aquatic prehistoric species |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) | Forge build for 1.20.1 | Animation library required by the creature expansions |

Unusual Prehistory's own built-in natural_prehistoric_mob_spawns data pack is disabled by default. Keep it disabled initially: Prehistoric Survival 1.9.2 retains curated natural spawn entries for compatible U.P. creatures. Enabling both systems can add extra duplicates or species outside the addon's biome distribution.

## Optional crocodilian and Titanoboa expansions — server and every client

These are optional integrations, not hard dependencies. Prehistoric Survival detects their living entities by registry path, so crocodilian habitats and journal entries can work without hard-coding every species ID.

| Mod | Minecraft / loader | What it adds | Integration notes |
|---|---|---|---|
| [ProjectGator](https://www.curseforge.com/minecraft/mc-mods/projectgator) | 1.20.1 · Forge · 1.2.0 | American alligator, saltwater and Nile crocodiles, black caiman, gharial and additional variants. | Requires GeckoLib. Crocodilians are added to suitable jungle / swamp / mangrove / river habitats and use shoreline-aware ground placement. |
| [Not Enough Dinosaurs](https://www.curseforge.com/minecraft/mc-mods/notenoughdinosaurs) | 1.20.1 · Forge · 1.3.0 beta | Additional dinosaurs and reptiles, including Titanoboa, Dimetrodon, Irritator, Guanlong, Nigersaurus, Edmontonia, Ajnabia and Tapejara. | Recognised by registry path: Titanoboa is rare in jungle, Dimetrodon is wetland-biased, and selected land species enter the journal / habitat pools. |

Install the same optional gameplay mods and their required libraries on the server and every client. Keep backups when changing creature-mod versions; the addon does not bundle or redistribute their entity assets.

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
3. Add ShineaL's Prehistoric Expansion 1.5.2 and Unusual Prehistory 1.5.0.3 if you want their creature rosters; optionally add ProjectGator or Not Enough Dinosaurs for crocodilians / Titanoboa. Keep U.P.'s built-in natural-spawn pack disabled at first.
4. Add Terralith, Tectonic and Swampier Swamps.
5. Add True Darkness and Wick to every client.
6. External survival mods are alternatives: do not enable Thirst Was Taken 2 while native thirst is enabled, Cold Sweat while native body temperature is enabled, or Food Spoiling while native carried-food spoilage is enabled.
7. Install the same gameplay and world-generation mods on the server and every client. Visual-only mods stay client-only.
8. Generate a **new world** if you want the new terrain and vegetation. Spawn tables themselves apply to loaded biomes after the world is reloaded.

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
| [Exline's Fishing](https://modrinth.com/mod/exlines-fishing) | 1.20.1; Forge listed | A broad fish roster, including river fish, Arapaima, Piranha and Giant Catfish. | Client and server mod. It expands fishing / aquatic wildlife rather than adding dangerous crocodile AI. |

The current dependency set already contains Alex's Mobs 1.22.9, which supplies the Caiman and Catfish. Prehistoric Survival 1.9.0 supplements their river / swamp spawn weights and integrates the selected Unearthed Journey crocodilians / marine megafauna. Exact natural-spawn availability still depends on biome suitability and the natural mob cap.


## 1.9.0 ecosystem integration notes

- The addon dynamically discovers living entity types in the unusualprehistory and shineals_prehistoric_expansion registries. MISC objects such as projectiles / eggs and U.P.'s frozen iceberg display models are excluded.
- Land placement checks require clear feet / head space and natural solid ground. Aquatic placement checks require actual water. Both are restricted to natural / chunk-generation spawning, and vanilla biome attempts and mob caps continue to apply.
- The default population profile is very_abundant (2.4× weight); abundant is 1.8× and balanced is 1×. Existing user config files retain their selected profile until changed in config/prehistoric_survival-common.toml.
- Aim at an undiscovered animal for about three seconds to study it. The on-screen research meter resets when aim, line of sight or range is lost.
- Megalodon / Livyatan are biased toward deep oceans; U.J. Purussaurus / Alligator are biased toward rivers and wetlands. The addon does not force marine megafauna into narrow freshwater rivers.
- The same expansion versions must be present on server and clients. The addon itself remains loadable without either optional mod.

## 1.10.12 Overworld habitat correction

- Prehistoric Survival now sweeps registered living types from Prehistoric Fauna, Unearthed Journey, Unusual Prehistory and ShineaL's expansion into curated Overworld biome pools, while excluding decorative skeleton / skull entities, custom-dimension sentinel entities and explicitly excluded anomalies.
- Yutyrannus and the Yixian cold-formation fauna are prioritised in snow / cold biomes. A thin natural snow layer over sturdy natural terrain is accepted by the land placement bridge.
- Unearthed Journey's Purussaurus / Alligator and Alex's Caiman use natural water placement in river / wetland biomes. Megalodon / Livyatan are ocean-only deep-water species rather than freshwater river entries.
- ShineaL's official habitat descriptions are used for named specialists: Ammit / Serpopard in deserts, Amargasaurus in savanna, Anurognathus in forest / Juniper forest, Dunkleosteus in cold oceans, Jaekelopterus in non-cold oceans, Opabinia in cold / lukewarm oceans, Phorusrhacidae in plains / savanna, Pteranodon / Therizinosaurus in jungle, Spinosaurus in swamp / mangrove, and Utahraptor in open plains.
- The Overworld distribution is an intentional addon integration. Unearthed Journey's own creatures are also tied to its separate Cenozoic formation dimensions; this addon adds compatible Overworld candidates rather than requiring travel to those dimensions.
