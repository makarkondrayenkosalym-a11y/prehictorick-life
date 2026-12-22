# Prehistoric Survival 1.10.69 — field spear pacing

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.67-spider-trap-refine`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17

## Balance
- The final iron Field Spear previously used `attackSpeed = -2.15F`, giving the player 1.85 attacks per second from Minecraft's 4.0 base.
- Changed it to `-2.60F`, giving 1.40 attacks per second. A full cooldown now takes about 0.714 s instead of 0.541 s (roughly 32% longer).
- Damage remains 2 bonus + iron tier, durability stays 1,000, and entity reach bonus remains 1.15.
- Bone Spear and Reinforced Spear are unchanged.

## Included earlier in this branch
- Natural/chunk-generation-only spider, cave spider and creeper suppression; manual spawn routes remain available.
- Iron trap pickaxe-only recovery, custom plate/jaw/spring textures, RU/EN instructions.

## Validation
- Java 17 / Forge 47.2.0 CI build and JAR packaging.
- Verify the 1.40 attacks/second tooltip and practical cooldown in-game.
- Manual runtime test remains necessary for spawn egg / command behavior and iron trap interactions.
