# Prehistoric Survival 1.21.0 — Lost World Expeditions

Branch: `feature/1.21.0-lost-world-expeditions`

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## New archaeology systems
- Fossil beds in underground stone/deepslate strata; trowel recovery yields 2–4 fragments and may reveal a fossil tooth or ancient resin. Amber seams are rarer/deeper; they yield amber, with a chance of ancient resin and a bonus fossil fragment.
- Field Trowel: carefully excavates fossil beds and amber seams, with durability cost and research experience.
- Fossil fragments, fossilized teeth, amber and ancient resin with independent item art.
- Rare surface ruins with broken stone walls, an inscription marker and a loot chest.
- Reading each ruin inscription once per player records it in the personal field journal and shared expedition data.
- Bone Workbench: restores a museum specimen from 4 fossil fragments, amber and paper.
- Personal archaeology achievements: 10/30 finds, first/third ruins, restored specimens.
- Shared server expedition goals: 30 fossil pieces, 3 distinct ruins and 5 restored specimens.
- Final shared campaign objective — Lost World Archive: 30 species, 20 hunts, 10 ruins, 100 fossil pieces and 10 restored specimens; rewards each registered server participant with 1,500 XP.
- Field journal now displays shared archaeology progress and its guide has an archaeology chapter.

## 1.20.0 base
Includes camp block upgrade tiers, hearth benefit inspection, improved expedition rations, firecraft changes, softened hunting progression, carcass model redesign, fur armor resources and stuck-crawl recovery.

## Verification
- CI build and resource validation are required before distributing the JAR.
- In-game world generation, ruin placement, excavation drops and client rendering must be playtested.
- No in-game survival playtest is claimed by this handoff.
- Keep as a Draft PR stacked on 1.20.0. Do not merge to `main` without explicit approval.
