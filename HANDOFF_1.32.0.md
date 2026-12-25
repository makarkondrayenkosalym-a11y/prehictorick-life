# Prehistoric Survival 1.32.0 — Handoff

## Target
- Minecraft 1.20.1
- Forge 47.2.0
- Java 17
- Mod version: 1.32.0

## Player goals and replay loop
- Added a persistent five-chapter personal expedition campaign displayed in the Field Journal's Quests tab.
- Chapter 1: discover 3 species and inspect 3 tracks.
- Chapter 2: survey 5 unique biomes and survive for 2 in-game days.
- Chapter 3: recover 10 fossil fragments and discover 1 ancient ruin.
- Chapter 4: discover 15 species, complete 12 hunts and restore 1 museum specimen.
- Chapter 5: obtain a unique Tyrannosaurus / Rex trophy and survey 10 unique biomes.
- Sequential chapter rewards: 250 / 350 / 500 / 700 / 1,500 global XP, with additional Research XP.
- Progress is stored on the player; old saves start at the first chapter but retain all existing stats, so already-earned objectives can count toward the campaign.

## Repeatable field contracts
- The active contract changes on each Minecraft in-game day (not every real-world day).
- Contract types rotate per player: 3 catalogued creature hunts, 3 track inspections, or 10 minutes of survival.
- Completion awards 75 global XP and 30 XP in the corresponding Hunting / Tracking / Survival skill.
- Contract day, type, progress and completion marker are saved in the player journal. The contract cannot pay twice during the same in-game day.

## Tyrannosaurus natural spawning
- Increase T. rex / Rex selection weights in plains and forest from 3 to 6, jungle from 2 to 4, and broad warm-land default from 6 to 8.
- Raise rare-apex finalization acceptance from 28% to 52% specifically for Tyrannosaurus / Rex.
- Preserve solitary spawn group, existing 72-block apex territory separation, natural mob caps and biome / placement safety checks.
- No forced entity spawning or mob-cap bypass was added.

## Guardrails
- No new dependencies, registry entries, items, blocks, packets or SavedData schema.
- Campaign and daily contract data are additive keys under the existing player Field Journal NBT.
- No change to existing creature registries or source-mod combat AI.
- The main branch is unchanged. Pull request remains Draft and must not be merged without explicit approval.

## Runtime verification still needed
- Play through all five campaign chapters with a fresh character and an existing high-progress save.
- Verify save / reload, death / clone and multiplayer persistence of campaign + daily contract data.
- Verify each daily task rewards only once, then rotates at the next in-game day.
- Measure natural T. rex encounters over multiple forests / plains / jungle biomes and ensure the species remains rare and solitary.
- CI compilation and JAR inspection do not substitute for in-game playtesting.
