# Prehistoric Survival 1.10.68 — natural-spawn-only mob suppression

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.67-spider-trap-refine`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17

## Bug fix
- The 1.10.67 fallback `FinalizeSpawn` filter matched all spawn types, not only natural spawns. That could also block spawn eggs, commands, dispensers or other manual spawn routes.
- Both the placement check and finalization fallback now act only on `MobSpawnType.NATURAL` and `MobSpawnType.CHUNK_GENERATION`.
- Vanilla spider, cave spider and creeper suppression remains.
- Hostile modded spider IDs are still detected by registry path; harmless spider-like animals are not.
- Spawn eggs, commands, spawners, breeding, dispensers and other non-natural routes are left alone.

## Preserved from 1.10.67
- Iron bear trap requires a correct stone-tier pickaxe or better for drops.
- Trap uses dedicated plate, jaw and spring textures in armed and spent models.
- RU/EN tooltip and journal explain recovery.

## Validation
- Forge 47.2.0 / Java 17 compilation and JAR packaging.
- Parse all packaged JSON resources.
- Runtime test: natural spider / creeper spawn blocked; spawn eggs, commands and spawners still create the entities.
- Runtime trap test: break an armed and spent trap with hand, stone pickaxe and iron pickaxe; confirm drop and re-arm.
