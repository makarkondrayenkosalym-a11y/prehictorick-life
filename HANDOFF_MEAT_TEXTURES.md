# Unique Meat Texture Pack — handoff for main development

**Target:** Prehistoric Survival 1.10.21 · Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Branch:** `feature/unique-meat-textures`  
**Scope:** resource assets only. No Java files, item registrations, loot tables, recipes, food values, harvesting rules or mob behavior are changed.

## Included assets

- 24 original raw-meat item sprites: six general categories and 18 species-specific cuts.
- Six matching smoked-food sprites.
- Matching generated-item model JSONs.
- Russian and English item names for every supplied texture ID.
- Existing models for `small_game_meat`, `raw_game_meat`, `large_game_meat`, `small_dried_meat`, `dried_meat` and `large_dried_meat` now point to the custom artwork instead of vanilla placeholder icons.

Every PNG is a transparent 32×32 RGBA sprite in an original, vanilla-inspired pixel-art style. The artwork is original generated work; no Minecraft or mod texture has been copied.

## General categories

| Item ID | Intended use |
|---|---|
| `insect_meat` | Small bugs, beetles, grubs and other edible arthropods |
| `small_game_meat` | Tiny and small wildlife |
| `medium_game_meat` | Medium animals. Existing `raw_game_meat` model uses this image |
| `large_game_meat` | Large animals and large dinosaur portions |
| `juvenile_game_meat` | Smaller portions from juvenile animals |
| `prime_delicacy` | Rare high-quality cut from selected exceptional species |

## Species-specific raw meat

`tyrannosaurus_meat`, `carnotaurus_meat`, `allosaurus_meat`, `velociraptor_meat`, `dilophosaurus_meat`, `coelophysis_meat`, `megalodon_meat`, `spinosaurus_meat`, `caiman_meat`, `utahraptor_meat`, `pteranodon_meat`, `pachycephalosaurus_meat`, `stegosaurus_meat`, `ankylosaurus_meat`, `triceratops_meat`, `parasaurolophus_meat`, `baryonyx_meat`, `other_species_meat`.

## Smoked variants

`smoked_insect_meat`, `smoked_small_game_meat`, `smoked_medium_game_meat`, `smoked_large_game_meat`, `smoked_juvenile_game_meat`, `smoked_prime_delicacy`.

Existing `small_dried_meat`, `dried_meat` and `large_dried_meat` models now point to the small, medium and large smoked sprites respectively.

## Main-chat integration checklist

1. Cherry-pick or merge this resource-only branch into the current ecosystem branch. It is based on the 1.10.21 development head.
2. Register only the new IDs the gameplay design will actually use. The existing `small_game_meat`, `raw_game_meat`, `large_game_meat` and three dried-meat IDs already exist.
3. Add harvesting/drop logic by body tier and species. Suggested mapping: insects → `insect_meat`; small wildlife → `small_game_meat`; medium animals → `raw_game_meat`; large bodies → `large_game_meat`; juveniles → `juvenile_game_meat`. Reserve species-specific drops and `prime_delicacy` for selected exceptional species instead of dropping a unique cut on every kill.
4. Add recipes and balanced food values for newly registered IDs. These have intentionally not been guessed in this asset branch.
5. Test inventory icons at GUI scale 2–4 and in JEI/creative inventory after registration.

## Paths

Textures: `src/main/resources/assets/prehistoric_survival/textures/item/`  
Models: `src/main/resources/assets/prehistoric_survival/models/item/`  
Translations: `src/main/resources/assets/prehistoric_survival/lang/`
