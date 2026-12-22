# Prehistoric Survival 1.10.56 — reusable hunting snares

- Minecraft 1.20.1 · Forge 47.2.0 · Java 17
- Branch: `feature/1.10.39-stone-age-progression`; PR #19 to `main`
- Main branch is not modified.

## Changes
- A snare no longer destroys itself when it catches eligible prey.
- After a catch, its bait is consumed and the trap enters a cooldown matching the capture window (6 seconds unbaited / 12 seconds baited).
- The trap automatically rearms when the cooldown expires.
- A cooling trap cannot be baited or trigger another catch; players receive a localized feedback message.
- Baited and unbaited trap visuals are preserved through the new armed-state variants.
- Fixed malformed duplicate snare translation entries in both language files; both JSON files now parse.
  
## Validation boundary
- Source and resource validation must pass in GitHub Actions.
- In-game checks are still required for mob attraction, trigger reliability, capture duration, rearming after chunk unload, and multiplayer synchronization.
