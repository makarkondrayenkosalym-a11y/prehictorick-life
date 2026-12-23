# Prehistoric Survival 1.16.5 handoff

- Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.
- Version: 1.16.5.
- Steel spear now reuses the detailed field-spear 3D model and transforms, while mapping its own steel spear texture.
- Steel spear tuning: diamond tier, +5 item attack modifier (9 total base melee damage), -2.35 attack speed modifier, +1.35 entity reach, 1,500 durability. Recipe remains late-game: iron sheet + bone armour plate + reinforced spear.
- Trail rations: 11 nutrition, 1.00 saturation modifier, 1,800,000 tick shelf life, and the existing short speed/regeneration bonus while fresh.
- Updated Russian item name and generic bonus-food tooltip.
- Previous 1.16.4 bedroll inventory model and 1.16.3 scarecrow ward fix remain in main.
- CI compilation/package must pass before distributing the JAR. In-game combat and food balance still need playtesting.
