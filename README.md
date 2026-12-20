# Prehistoric Survival

Forge addon for a dangerous prehistoric survival world. Target: Minecraft 1.20.1, Forge 47.2.0, Java 17.

Required companion mods: Prehistoric Fauna 2.3.3 and Unearthed Journey 2.2.3, plus the GeckoLib Forge dependency required by Unearthed Journey. Install the same files on every client and the server. See DEPENDENCIES.md.

## Implemented in 0.2.0
- Increases follow range for configured Prehistoric Fauna predators while keeping their original goals and attack logic.
- Gives configured predators sharper senses at night and gradually increases their detection range over the first 40 in-game days (configurable).
- Snowballs create temporary investigation points. Nearby configured predators without an active target may investigate; the snowball does not steal a predator away from an active attack.
- Swamp, marsh and Unearthed Journey's Pebas wetland water slow horizontal movement; mud-like wetland ground slows movement and blocks sprinting.
- Adds a craftable Bone Spear.
- Apex predators slowly break a single wooden obstacle blocking a nearby player's line of sight, only when mobGriefing is enabled.

## Configuration
After first launch, tune config/prehistoric_survival-common.toml. Predator registry IDs and movement/noise values are configurable.

## Not yet implemented
New swamp biome generation, crocodile grab attacks, stone-block destruction, and pack coordination are future work. Unearthed Journey's registry IDs have not yet been verified from its 2.2.3 JAR; those profile defaults are provisional. A successful build is not the same as a tested client/server playtest.
