# Handoff — Prehistoric Survival 1.16.2

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Changes
- Natural spiders, cave spiders and compatible modded monster entities with `spider` in their registry path are now rare: one in ten natural spawn finalizations is allowed.
- Spawn eggs, commands and spawners are unaffected.
- Creepers remain excluded from natural spawning.
- Existing Lycanites Troll/Lobber and matching Bulwark/Bullark brute exclusions remain active for natural, structure, patrol and reinforcement spawns.
- Verified the steel bear trap is included in `mineable/pickaxe` and `needs_stone_tool` tags; it drops when mined with the correct tool.
- Previous 1.16.1 river overflow and 1.16.0 camp/bedroll visual fixes are retained.

## Validation
- GitHub Actions build must complete successfully before distributing the JAR.
- In-game testing of spider density in the full modpack remains required.
- Hunting spear attack-speed tuning remains pending a precise identification of which spear tier should change; no guessed balance change was made.
