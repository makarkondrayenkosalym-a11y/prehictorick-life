# Prehistoric Survival 1.14.0 handoff

Target: Minecraft 1.20.1 · Forge 47.2.0 · Java 17

## Camp equipment and late-game field tools
- Ten block stations / defensive structures: hide tanning rack, rainwater cistern, alarm post, spiked barricade, reinforced palisade and gate, bone workbench, field clinic, hunting blind and watchtower.
- Ten items / materials: tanned hide, bone armour plate, reinforced rope, field poultice, hunter horn, field repair kit, signal flare, charcoal filter cartridge, trail rations and steel spear.
- New blocks have block/item models, RU/EN names and tooltips, crafting recipes, and loot tables.
- Cistern fills while exposed to rain; 3 units refill an empty waterskin. Alarm and watchtower briefly mark catalogued wildlife. Hunting blind clears nearby mob targets when used crouching. Spike barricade harms dangerous catalogued mobs, not players.
- Horn is intentionally risky: it drives off some lesser hunters but draws apex threats to the caller. Repair kit restores tools / weapons; filter cartridge restores water-filter durability.

## Camp and progression polish
- Palisade is a real two-block structure. One item places both parts; breaking either half removes the other; only one item drops. Recipe now produces four wall blocks (two full-height sections).
- New discovery advancements for 1, 5, 10 and 25 species, plus apex, aquatic, flying and herbivorous discoveries. Awards use the completed Field Journal study event.
- Bedroll keeps vanilla two-block sleeping behaviour; renewed ground-laid canvas / leather / pillow textures.
- Bone spear now uses a dedicated item texture; iron bear trap uses refreshed plate / jaw / spring textures.

## Verification boundary
CI compilation and packaging plus JSON / PNG archive checks are required. Live in-game placement, breaking both bedroll and palisade halves, rain collection, mob marking, target clearing, treatment, tool repair and discovery toast timing still need runtime playtesting. No live client/server playtest is claimed here.
