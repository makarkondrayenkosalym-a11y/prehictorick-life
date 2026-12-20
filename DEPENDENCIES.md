# Required dependencies

Target: **Minecraft 1.20.1**, **Forge 47.2.0**, **Java 17**.

The addon is designed to run alongside both of the following mods. Install them in the `mods` folder on **both client and server**.

| Mod | Required version for this target | Loader | Notes |
|---|---|---|---|
| [Prehistoric Fauna](https://www.curseforge.com/minecraft/mc-mods/prehistoric-fauna) | 2.3.3 | Forge | CurseForge lists this as the 1.20.1 release. Its dependency page reports no required related projects. |
| [Unearthed Journey](https://www.curseforge.com/minecraft/mc-mods/unearthed-journey) | 2.2.3 | Forge | Includes the Pebas wetland biome; Pisco Formation is a separate biome. Its dependency listing marks GeckoLib as required. The project page is marked discontinued. |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) | A Forge build compatible with Minecraft 1.20.1 | Forge | Required by Unearthed Journey. Use the matching 1.20.1 Forge file, not a Fabric or NeoForge build. |

## Installation
1. Install Minecraft 1.20.1 with Forge 47.2.0.
2. Install the required files above. Also install GeckoLib for Forge 1.20.1.
3. Put all four JAR files (this addon plus the three dependencies) into the instance's `mods` folder.
4. Make sure the same mod set is installed on the server and every client.
5. Launch once and check the Forge mod list for missing-dependency warnings.

## Compatibility note
Versions above are the selected baseline, not a claim that every later file is compatible. Do not mix loaders. Unearthed Journey is marked discontinued on its project page, so its compatibility and behavior should be regression-tested before each release of this addon.

## Sources checked
- [Prehistoric Fauna project and 1.20.1 files](https://www.curseforge.com/minecraft/mc-mods/prehistoric-fauna)
- [Prehistoric Fauna dependencies](https://www.curseforge.com/minecraft/mc-mods/prehistoric-fauna/relations/dependencies)
- [Unearthed Journey project and 1.20.1 files](https://www.curseforge.com/minecraft/mc-mods/unearthed-journey)
- [Unearthed Journey dependencies](https://www.curseforge.com/minecraft/mc-mods/unearthed-journey/relations/dependencies)
