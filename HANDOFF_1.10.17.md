# Prehistoric Survival 1.10.17 — Marine spawn-placement correction

- Builds on 1.10.16; same feature branch; main remains untouched.
- Fixed the second aquatic filter in OptionalPrehistoricSpawnCompatibility: sharks, Megalodon, Livyatan, large prehistoric marine species and giant squid are no longer skipped before IN_WATER placement registration.
- Added water classification for shark / whale / seal / giant squid paths, including species registered under CREATURE rather than a water category.
- Updated `/prehistoric diagnose` to report the new mob-category limits and the new distinction between ordinary fish / squid suppression and marine megafauna.
- CI build is the compile / packaging check. In-game tests are still required for actual ocean encounters, deep-water checks, biome variety and TPS.
