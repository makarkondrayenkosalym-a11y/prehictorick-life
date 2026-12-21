# Meat, freshness and preservation — implementation handoff

**Target:** Prehistoric Survival 1.10.24 · Minecraft 1.20.1 · Forge 47.2.0 · Java 17  
**Branch:** `feature/unique-meat-textures`  
**PR:** #12 — resource assets and meat gameplay implementation.

## Meat sources and harvesting

- Catalogue-aware harvesting still requires the player to be responsible for the kill and respects hunting permits for high-threat species.
- Body tier controls the amount of meat, hide and bones. Juveniles produce smaller portions and fewer secondary materials.
- Small insects/arthropods produce insect meat; small, medium and large animals produce their matching general cut.
- 17 notable prehistoric species have their own meat items. Other dangerous unclassified species can drop a generic rare-species cut.
- A prime delicacy is a rare bonus drop from especially dangerous species, with a higher chance when using the field knife.
- Fish harvesting retains its fish-drop path.

## Smoking

- Every new meat type has a matching smoked item, with a darker/browner icon.
- Campfire cooking and smoker recipes are supplied for insect, juvenile, prime, fallback and species-specific meat.
- The existing small/medium/large meat also keeps its campfire and smoker recipes and maps to the existing smoked items.
- Smoked food restores slightly more hunger/saturation and has a much longer shelf life than the raw cut.

## Freshness and food effects

- Each meat stack tracks its own spoilage age in NBT.
- The item tooltip shows freshness from 100% to 0%; lower freshness reduces hunger and saturation restored.
- At low freshness the meal can cause nausea; very stale meat also has a chance to cause poison.
- High-value rare cuts give a brief speed bonus; the rarest fresh cuts can also give a very short regeneration bonus.
- Expired meat remains identifiable as that meat at 0% freshness rather than silently turning into rotten flesh.

## Storage

- Meat placed inside the Camp Cache keeps its current freshness; spoilage pauses completely while stored.
- On loading an unloaded cache, stored food timestamps are refreshed before normal ageing resumes, so time spent with the chunk unloaded does not spoil it.
- Taking meat back out resumes spoilage from the stored freshness.

## Texture resources

There are 24 raw meat sprites and 24 matching smoked sprites, 32×32 RGBA, original vanilla-inspired pixel art. Each species-specific raw icon has a darker smoked counterpart. Item models and RU/EN localizations are included.

## Important test checklist

1. Kill small, medium and large catalogue species; check drop type and quantity.
2. Kill a juvenile AgeableMob; confirm reduced juvenile meat and secondary drops.
3. Test field-knife bonus, rare delicacy drop and hunting permit restrictions.
4. Smoke every category and species cut using both a campfire and a smoker.
5. Check freshness over time and the hunger reduction at low freshness.
6. Eat very stale meat; verify nausea and probabilistic poisoning.
7. Test a fresh prime cut for its short buff.
8. Put partly aged meat in Camp Cache, wait, unload/reload the chunk, then remove it; freshness should have paused while stored.
9. Verify all icons and names in creative inventory and JEI.

## Main paths

Java: `src/main/java/com/makarkondrayenkosalym/prehistoricsurvival/`  
Textures: `src/main/resources/assets/prehistoric_survival/textures/item/`  
Models: `src/main/resources/assets/prehistoric_survival/models/item/`  
Recipes: `src/main/resources/data/prehistoric_survival/recipes/`  
Translations: `src/main/resources/assets/prehistoric_survival/lang/`
