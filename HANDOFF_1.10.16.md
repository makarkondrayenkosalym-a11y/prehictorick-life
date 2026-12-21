# Prehistoric Survival 1.10.16 — High-density wildlife pass

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Branch: `feature/1.10.10-ecosystem-overhaul`; `main` is intentionally untouched.
- Raised natural spawn-weight profiles: Balanced unchanged, Abundant 7x, Very Abundant 18x.
- Increased CREATURE / AMBIENT / WATER_CREATURE capacity ceilings. Increased final acceptance of large herbivores and rare apexes while preserving apex territory checks and solitary group size.
- Forest-specific weights make Tyrannosaurus rare but possible and give Triceratops, Brachiosaurus, medium carnivores and common herbivores stronger forest representation. Birch / dark-forest biome names are explicitly recognized.
- Savanna Brachiosaurus weight raised from 2 to 12.
- Corrected the global small-fish filter so it no longer suppresses sharks, Megalodon, Livyatan, large prehistoric fish, whales, or giant squid. These species remain routed to ocean water, with deep-water placement for the biggest marine apexes.
- Added Alex's Mobs Cockroach, Centipede, Leafcutter Ant and Tarantula Hawk to the optional natural ecosystem pool, without enabling the rest of Alex's Mobs hostile monsters.
- Added a common-config option that reduces vanilla Creeper natural / chunk-generation spawns by 80%. Eggs, commands and spawners are unaffected.
- Chasing mobs clear natural leaves and brush more frequently while still respecting mobGriefing and only breaking natural foliage.
- Added small / medium / large raw game-meat cuts based on prey body tier, matching smoked cuts, item models, names, campfire recipes and smoker recipes. Raw cuts still spoil.
- Build validation is required before distribution. The CI build does not simulate fresh-world encounter rates, deep-water megafauna, arthropod spawns, TPS or multiplayer behaviour; those still need in-game testing.
