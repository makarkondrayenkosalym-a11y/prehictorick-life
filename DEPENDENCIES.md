# Selected modpack dependencies

Target: **Minecraft 1.20.1 · Forge 47.2.0 · Java 17**.

## Install on server and every client

| Mod | Exact target / selected file | Purpose |
|---|---|---|
| [Prehistoric Fauna](https://www.curseforge.com/minecraft/mc-mods/prehistoric-fauna) | 2.3.3 · Forge 1.20.1 | Main dinosaur roster and prehistoric creatures |
| [Unearthed Journey](https://www.curseforge.com/minecraft/mc-mods/unearthed-journey) | 2.2.3 · Forge 1.20.1 | Additional prehistoric creatures and Pebas wetland biome; project is marked discontinued, so keep a backup |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) | Forge build for 1.20.1 | Required by Unearthed Journey |
| [Alex's Mobs](https://www.curseforge.com/minecraft/mc-mods/alexs-mobs/files/5698791) | 1.22.9 · Forge 1.20.1 | Crocodiles and a small selection of modern wildlife; requires Citadel |
| [Citadel](https://www.curseforge.com/minecraft/mc-mods/citadel/files/7476570) | 2.6.3 · Forge 1.20.1 | Required library for Alex's Mobs |
| Prehistoric Survival | 0.5.0 development JAR from this repository | Overworld dinosaur spawns, predator behavior, atmosphere and survival systems |
| [Terralith](https://www.curseforge.com/minecraft/mc-mods/terralith/files/5351328) | 2.5.1 · Forge 1.20.1 | Large variety of terrain, biomes and caves |
| [Tectonic](https://www.curseforge.com/minecraft/mc-mods/tectonic/files/6845552) | `tectonic-3.0.6-forge-1.20.1.jar` | Much larger terrain features, mountain ranges and valleys; use the mod JAR |
| [Swampier Swamps](https://www.curseforge.com/minecraft/mc-mods/swampier-swamps/files/4578599) | 4.0.0 · Forge 1.20.1 | More substantial swamps and wetland features |

## Recommended client-side atmosphere

Install these on every player client. They do not need to be on the dedicated server.

| Mod | Selected file / target | Purpose |
|---|---|---|
| [True Darkness — Forge updated fork](https://www.curseforge.com/minecraft/mc-mods/true-darkness-forge-updated-fork/files/5080314) | `darkness-forge-1.20.1-2.0.103-fork.jar` | Dark unlit nights and caves without lowering the render-distance setting |
| [Wick](https://www.curseforge.com/minecraft/mc-mods/wick-lights/files/10356514) | `wick-forge-1.1.2-mc1.20.1.jar` · Forge 1.20.1 | Handheld and dropped torches/lanterns emit dynamic light |

When using Oculus shaders, add [True Darkness Compat](https://www.curseforge.com/minecraft/mc-mods/true-darkness-compat). Otherwise it is not needed. Test the darkness mod with your shader pack before committing to it.

## Optional survival difficulty

- [Thirst Was Taken](https://www.curseforge.com/minecraft/mc-mods/thirst-was-taken): Forge 1.20.1. Adds thirst and water-quality decisions. Put it on the server and all clients.
- [Cold Sweat](https://www.curseforge.com/minecraft/mc-mods/cold-sweat): Forge 1.20.1. Adds temperature pressure. Add only after the core pack is stable.

## Installation order

1. Create a Minecraft **1.20.1 Forge 47.2.0** instance and use Java 17.
2. Put Prehistoric Fauna, Unearthed Journey, GeckoLib, Alex's Mobs and the Prehistoric Survival JAR in the `mods` folder.
3. Add Terralith, Tectonic and Swampier Swamps.
4. Add True Darkness and Wick to each client. Add the shader compatibility bridge only when using an Oculus shader setup.
5. Install the same gameplay and world-generation mods on the server and every client. Client-only visuals stay client-only.
6. Generate a **new world**. World-generation changes do not rebuild already generated chunks.

## Compatibility and balance notes

- The selected large-landscape setup is **Terralith + the Tectonic mod JAR + Swampier Swamps**. Do not use the Tectonic datapack alongside Terralith; the mod build is the intended combination.
- Do not add WWOO, Regions Unexplored and Nature's Spirit on top of this setup at the same time. They add overlapping biome/world-generation changes and are alternatives to evaluate separately.
- Alex's Mobs adds many modern creatures. To preserve the prehistoric focus, lower or disable spawn weights for animals you do not want in its generated config; keep crocodiles and only a few small ambient species enabled.
- Common vanilla cows, pigs, sheep, chickens, horses and donkeys are reduced by this addon. Other vanilla wildlife is left alone.
- Unearthed Journey is marked discontinued upstream. Keep a clean backup of the instance and world before updating it.
- Do not mix Forge, Fabric and NeoForge files.
