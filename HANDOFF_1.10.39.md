# Prehistoric Survival 1.10.39 — primitive-to-stone progression handoff

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Work branch: `feature/1.10.39-stone-age-progression`
- Base branch: `main` (not modified)
- Minecraft: `1.20.1`
- Forge: `47.2.0`
- Java: `17`
- Mod version: `1.10.39`

## Implemented

### Early survival phase
- Flint hatchet remains the first reliable woodcutting tool.
- Stone-age progression is tracked per player in persistent NBT data.
- The timer requires 45 minutes of active play (54,000 ticks), not world age.
- Activity is refreshed by movement, sprinting, item use and player interactions. After two minutes without activity the timer pauses, preventing AFK farming.
- Creative and spectator players do not accumulate progression time.

### Stone-age unlock requirements
All requirements must be met:
1. At least 45 minutes of active play.
2. Flint hatchet crafted or present in the player's inventory.
3. A campfire or soul campfire placed or used.
4. First successful player-attributed kill.

When complete, the player permanently unlocks stoneworking and receives a reusable Stoneworking Manual. The unlock is saved per player.

### Recipe and tool gates
- The mod's Stone Hatchet upgrade now requires the Stoneworking Manual.
- Vanilla stone pickaxe, axe, shovel and hoe recipes require the manual too.
- The manual is returned by recipes as a crafting remainder, so unlocking the stage does not consume it.
- Stone-tier and higher digging tools cannot break blocks before the Stone Age is unlocked.
- Additional axes become valid for the woodcutting gate after the unlock; the primitive Flint Hatchet remains valid before it.

### Player feedback
- Right-clicking the manual displays its instructions.
- `/prehistoric progression` shows active minutes remaining and each prerequisite.
- Russian and English localization entries are included.

## Validation

- GitHub Actions run `50813958980` for source commit `268bf92f058041948879e02a8ab30cbc377adebc`: **success** (compile and JAR upload completed).
- JSON language and recipe resources were parsed successfully during review.
- In-game checks are still required for multiplayer persistence, recipe-book display, crafting remainder behavior, campfire milestone, first-hunt credit and early-tool restrictions.

## Notes
- Main branch was not changed.
- This progression is deliberately a hard gate, not a cosmetic advancement display.
