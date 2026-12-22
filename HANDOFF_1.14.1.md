# Prehistoric Survival 1.14.1 handoff

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Death and respawn cleanup
- The illness clone handler now checks Forge's PlayerEvent.Clone.isWasDeath().
- Wound infection and stomach illness timers are removed when the player dies; Confusion, Hunger, Weakness and Poison symptom effects are removed from the replacement player.
- The injury clone handler uses the same death check. Bleeding, untreated-wound timer, infection-roll flag, sprain timer and InjuryCooldown do not transfer to a new body.
- Non-death cloning (for example returning from the End) still carries the persistent illness / injury data. No inventory or unrelated player progression is changed by these handlers.

## Unwanted stone-throwing brutes
- Automatic spawn attempts for lycanitesmobs:troll and lycanitesmobs:lobber are denied.
- Compatibility fallback also rejects entity IDs whose path names a Bulwark/Bullark Brute or Bulwark/Bullark Lobber.
- Spawn eggs, commands and spawners are not blocked, and no other Lycanites creature is excluded by this rule.
- The existing spider / creeper natural-spawn suppression remains in place.

## Verification boundary
CI compilation and packaging are required. Runtime tests still needed:
1. Acquire wound infection and die; after respawn, no infection text, poison, weakness or hidden infection timer remains.
2. Acquire bleeding / sprain and die; after respawn, those effects and counters are cleared.
3. Return from the End with an illness / injury active; timer persistence remains intact.
4. Explore fresh Overworld chunks and confirm Troll / Lobber / matching Bulwark-Bullark mobs do not spawn naturally, while unrelated creatures continue to spawn.
