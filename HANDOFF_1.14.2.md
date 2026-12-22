# Handoff — Prehistoric Survival 1.14.2

Target: Minecraft 1.20.1 · Forge 47.x · Java 17

## Startup crash fix
The 2026-12-22 client crash report showed a registration-time failure while constructing `CampExpansion$AlarmPostBlock`:
`IllegalArgumentException: Cannot get property axis ... as it does not exist in Block{minecraft:air}`.
The constructor copied properties from `Blocks.STRIPPED_SPRUCE_LOG`. The fix removes every `BlockBehaviour.Properties.copy(Blocks.*)` call from `CampExpansion.java` and defines the intended map color, strength and sound directly for all ten camp blocks.

## Scope
- No mob IDs or spawn rules changed in this hotfix.
- Existing block interaction logic, loot, recipes, models and collision overrides remain unchanged.
- Version bumped from 1.14.1 to 1.14.2.

## Validation
- Confirm no `Properties.copy(Blocks.*)` references remain in `CampExpansion.java`.
- CI compilation and JAR packaging are the next required checks.
- In-game confirmation still required: client reaches title screen, creates/opens a world, and all ten camp blocks register and render.
