# Prehistoric Survival 1.10.60 — fieldcraft, iron hunting gear and medicine

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17
- Branch: `feature/1.10.60-fieldcraft-hunting-medicine`
- PR: #22 into `main`; main has not been edited.

## New gameplay

### Machete fieldcraft
- Machete is now a dedicated item class with an in-game tooltip describing its field role.
- Breaks leaves, vines, glow lichen, flowers, tall grass, ferns, dead bushes and berry bushes 3.5x faster.
- Bonus salvage is chance-based: leaves can yield sticks, vines/glow lichen can yield string, tall plants can yield seeds, and berry bushes can yield berries.
- Each harvested brush block costs one durability. Bonus drops are server-authoritative and creative mode does not generate them.

### Iron hunting weapons
- Reinforced spear is an intermediate upgrade; field spear is the final iron spear with 5 damage, 1.40 extra reach and 1,000 durability.
- Reinforced spear: 4 damage, 1.15 extra reach and 650 durability.
- Advanced hunting permits now recognize field spear as a valid advanced weapon.
- Machete and reinforced spear recipes now require a forged iron sheet. Field spear is crafted as an upgrade from reinforced spear plus an iron sheet and leather.

### Medical treatment
- Fixed the bandage treatment branch: ordinary missing health can now be healed even if the player is not bleeding.
- If bleeding is active, the bandage stops it and restores health; splints remain specific to sprains.
- Bandages do not get consumed when there is no bleeding and the player is already at full health.

## Included earlier
- 1.10.59 on-screen track inspection report, bandage treatment foundation and iron weapon balance.
- 1.10.56 reusable snare, 1.10.57 rotatable scarecrow, 1.10.58 3D bedroll item model.

## Validation boundary
- Russian and English language JSON and the three changed weapon recipe JSON files parse successfully.
- GitHub Actions build for this branch must pass before publishing a JAR.
- Not yet tested inside a live Minecraft world. Check brush harvesting/durability, multiplayer bonus drops, crafting progression, hunting permits and bandage use in-game.
- The bedroll placed in-world is still the existing two-block sleeping implementation; the one-block ground bedroll redesign is not part of this update.
