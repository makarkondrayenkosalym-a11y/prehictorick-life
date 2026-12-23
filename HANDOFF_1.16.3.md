# Handoff — Prehistoric Survival 1.16.3

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Changes
- Scarecrow protection now checks both the predator's distance and the targeted player's distance from the scarecrow. Both must be within the 10-block ward radius.
- Prevents a scarecrow from cancelling a predator's pursuit of a player who is outside the protected camp area.
- Retains the 1.16.2 rare-spider spawn adjustment and existing brute exclusions.

## Validation
- GitHub Actions build is required before distributing the JAR.
- In-game test: place a scarecrow, approach within 10 blocks with a covered predator, then verify the scarecrow does not affect a player standing outside its radius.
