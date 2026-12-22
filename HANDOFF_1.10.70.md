# Prehistoric Survival 1.10.70 — full-playthrough progression and camp building

- Repository: `makarkondrayenkosalym-a11y/prehictorick-life`
- Branch: `feature/1.10.67-spider-trap-refine`
- Minecraft: 1.20.1
- Forge: 47.2.0
- Java: 17

## New blocks
- **Field Guide Board:** place in camp and right-click it to request the server-synced journal. A translated tooltip explains the interaction.
- **Palisade Wall:** strong solid camp barrier made from sharpened stakes and bark cord.
- **Palisade Gate:** single-block wooden gate; right-click toggles open / closed state, shape and collision update with it.

## New items and recipes
- **Sharpened Stake:** flint shard + dry branches; used to build the palisade.
- **Expedition Ration:** smoked meat + dried plant foods; 8 nutrition, 0.82 saturation, long (720,000 tick) freshness lifetime.
- Added recipes for the board, wall, gate and ration. The new blocks have models, blockstates, drops and axe-mining tags.

## Guide and achievements
- Replaced the dense guide text with nine clear stages: first days, stone tools, fire / shelter, food / water, hunting / research, medicine, camp defence, iron age and long expeditions.
- Added 15 story advancements with small pop-culture nods (Flintstones, Prometheus, X-Files, Jurassic Park, Lord of the Rings, Star Trek, Roadside Picnic).
- Advancement triggers use inventory milestones and chain into a progression tree.

## Validation still required
- Forge 47.2.0 / Java 17 compilation and JAR packaging.
- Parse all recipes, advancements, loot tables, blockstates and models.
- Check every custom PNG decodes as 16×16 RGBA and is present in the JAR.
- In game: board opens journal, gate opens/closes and blocks mobs when closed, walls block pathing, new recipes appear, advancements toast and parent links resolve.
- Runtime playtesting is still required; CI cannot prove the gate feels right in-world or that natural dinosaurs navigate the fortifications sensibly.
