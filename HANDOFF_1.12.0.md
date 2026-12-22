# Prehistoric Survival 1.12.0 — medical reliability update

Target: Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Fix
The old illness model stored a single Type and RemainingTicks pair. Contracting stomach illness while a wound infection was active (or vice versa) overwrote the previous condition. 1.12.0 tracks both conditions independently:
- StomachRemainingTicks + NextStomachSymptom
- WoundRemainingTicks + NextWoundSymptom

Both can coexist without losing their durations or symptom cadence. Herbal medicine removes both active tracks. The thirst modifier uses the stronger active infection modifier (maximum 1.50x), not a multiplicative combination.

## Compatibility
Legacy Type / RemainingTicks / NextSymptom NBT is migrated lazily when the player's illness data is first read. The migration preserves the active old condition and removes the obsolete keys. Existing player data and world saves do not require reset.

## Testing still required in game
- Contract both infections and verify both timers/symptoms persist.
- Treat both with one herbal medicine.
- Die and respawn while both are active.
- Load a save carrying the old single-infection NBT and verify migration.
