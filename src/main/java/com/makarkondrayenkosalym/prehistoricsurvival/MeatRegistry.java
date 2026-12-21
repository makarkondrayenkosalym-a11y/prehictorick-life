package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Extra species-specific meat items and their matching smoked variants. */
public final class MeatRegistry {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PrehistoricSurvival.MOD_ID);
    private static final List<RegistryObject<Item>> CREATIVE_ITEMS = new ArrayList<>();
    private static final Map<String, SpeciesMeat> SPECIES = new LinkedHashMap<>();

    public static final RegistryObject<Item> INSECT_MEAT =
            raw("insect_meat", 2, 0.22F, 24_000L, false);
    public static final RegistryObject<Item> JUVENILE_GAME_MEAT =
            raw("juvenile_game_meat", 4, 0.38F, 36_000L, false);
    public static final RegistryObject<Item> PRIME_DELICACY =
            raw("prime_delicacy", 11, 0.95F, 60_000L, true);
    public static final RegistryObject<Item> OTHER_SPECIES_MEAT =
            raw("other_species_meat", 5, 0.48F, 48_000L, false);

    public static final RegistryObject<Item> SMOKED_INSECT_MEAT =
            smoked("smoked_insect_meat", 3, 0.32F, 300_000L, false);
    public static final RegistryObject<Item> SMOKED_JUVENILE_GAME_MEAT =
            smoked("smoked_juvenile_game_meat", 5, 0.52F, 360_000L, false);
    public static final RegistryObject<Item> SMOKED_PRIME_DELICACY =
            smoked("smoked_prime_delicacy", 12, 1.05F, 600_000L, true);
    public static final RegistryObject<Item> SMOKED_OTHER_SPECIES_MEAT =
            smoked("smoked_other_species_meat", 6, 0.62F, 480_000L, false);

    static {
        addSpecies("tyrannosaurus", 10, 0.92F, true, 60_000L);
        addSpecies("carnotaurus", 9, 0.84F, true, 54_000L);
        addSpecies("allosaurus", 8, 0.78F, false, 54_000L);
        addSpecies("velociraptor", 5, 0.52F, false, 42_000L);
        addSpecies("dilophosaurus", 4, 0.42F, false, 42_000L);
        addSpecies("coelophysis", 3, 0.30F, false, 36_000L);
        addSpecies("megalodon", 11, 0.98F, true, 60_000L);
        addSpecies("spinosaurus", 10, 0.94F, true, 60_000L);
        addSpecies("caiman", 7, 0.70F, false, 48_000L);
        addSpecies("utahraptor", 8, 0.80F, true, 54_000L);
        addSpecies("pteranodon", 4, 0.40F, false, 42_000L);
        addSpecies("pachycephalosaurus", 7, 0.68F, false, 48_000L);
        addSpecies("stegosaurus", 9, 0.84F, false, 54_000L);
        addSpecies("ankylosaurus", 10, 0.90F, true, 60_000L);
        addSpecies("triceratops", 9, 0.85F, false, 54_000L);
        addSpecies("parasaurolophus", 8, 0.78F, false, 54_000L);
        addSpecies("baryonyx", 8, 0.80F, false, 54_000L);
    }

    private MeatRegistry() {}

    private static RegistryObject<Item> raw(String id, int nutrition, float saturation,
                                            long shelfLife, boolean bonus) {
        RegistryObject<Item> item = ITEMS.register(id,
                () -> new MeatFoodItem(nutrition, saturation, false, shelfLife, bonus));
        CREATIVE_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> smoked(String id, int nutrition, float saturation,
                                               long shelfLife, boolean bonus) {
        RegistryObject<Item> item = ITEMS.register(id,
                () -> new MeatFoodItem(nutrition, saturation, true, shelfLife, bonus));
        CREATIVE_ITEMS.add(item);
        return item;
    }

    private static void addSpecies(String id, int nutrition, float saturation,
                                   boolean bonus, long rawShelfLife) {
        RegistryObject<Item> raw = raw(id + "_meat", nutrition, saturation, rawShelfLife, bonus);
        RegistryObject<Item> smoked = smoked("smoked_" + id + "_meat",
                Math.min(12, nutrition + 1), Math.min(1.10F, saturation + 0.12F),
                Math.max(360_000L, rawShelfLife * 10L), bonus);
        SPECIES.put(id, new SpeciesMeat(raw, smoked));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    public static List<RegistryObject<Item>> itemsForCreativeTab() {
        return List.copyOf(CREATIVE_ITEMS);
    }

    /** Returns the matching preserved form for supported raw meat, or EMPTY for unsupported items. */
    public static ItemStack driedVariant(ItemStack rawStack) {
        if (rawStack == null || rawStack.isEmpty()) return ItemStack.EMPTY;
        Item raw = rawStack.getItem();
        if (raw instanceof MeatFoodItem meat && !meat.isSmoked()) {
            return new ItemStack(smokedFor(raw));
        }
        if (rawStack.is(Items.APPLE)) return new ItemStack(PrehistoricSurvival.DRIED_APPLE.get());
        if (rawStack.is(Items.CARROT)) return new ItemStack(PrehistoricSurvival.DRIED_CARROT.get());
        if (rawStack.is(Items.POTATO)) return new ItemStack(PrehistoricSurvival.DRIED_POTATO.get());
        if (rawStack.is(Items.BEEF)) return new ItemStack(Items.COOKED_BEEF);
        if (rawStack.is(Items.PORKCHOP)) return new ItemStack(Items.COOKED_PORKCHOP);
        if (rawStack.is(Items.CHICKEN)) return new ItemStack(Items.COOKED_CHICKEN);
        if (rawStack.is(Items.MUTTON)) return new ItemStack(Items.COOKED_MUTTON);
        if (rawStack.is(Items.RABBIT)) return new ItemStack(Items.COOKED_RABBIT);
        if (rawStack.is(Items.COD)) return new ItemStack(Items.COOKED_COD);
        if (rawStack.is(Items.SALMON)) return new ItemStack(Items.COOKED_SALMON);
        return ItemStack.EMPTY;
    }

    public static Item meatForSpecies(String speciesId, int bodyTier, boolean juvenile, int threat) {
        if (juvenile) return JUVENILE_GAME_MEAT.get();

        String path = speciesId == null ? "" : speciesId.toLowerCase(Locale.ROOT);
        int separator = path.indexOf(':');
        if (separator >= 0) path = path.substring(separator + 1);

        if (isInsectSpecies(path)) {
            return INSECT_MEAT.get();
        }

        for (Map.Entry<String, SpeciesMeat> entry : SPECIES.entrySet()) {
            if (path.contains(entry.getKey())) return entry.getValue().raw().get();
        }

        if (threat >= 8) return OTHER_SPECIES_MEAT.get();
        if (bodyTier <= 1) return PrehistoricSurvival.SMALL_GAME_MEAT.get();
        if (bodyTier >= 4) return PrehistoricSurvival.LARGE_GAME_MEAT.get();
        return PrehistoricSurvival.RAW_GAME_MEAT.get();
    }

    public static boolean isInsectSpecies(String speciesId) {
        if (speciesId == null) return false;
        String path = speciesId.toLowerCase(Locale.ROOT);
        int separator = path.indexOf(':');
        if (separator >= 0) path = path.substring(separator + 1);
        boolean namedAnt = path.equals("ant") || path.equals("ants")
                || path.startsWith("ant_") || path.startsWith("ants_")
                || path.endsWith("_ant") || path.endsWith("_ants")
                || path.contains("_ant_") || path.contains("_ants_");
        if (namedAnt || path.equals("bee") || path.endsWith("_bee") || path.startsWith("bee_")
                || path.equals("jaekelopterus")) return true;
        return containsAny(path, "insect", "arthropod", "beetle", "grub", "larva", "locust",
                "mantis", "mosquito", "moth", "cricket", "grasshopper", "spider", "scorpion",
                "cockroach", "centipede", "millipede", "caterpillar", "termite", "wasp", "hornet",
                "dragonfly", "firefly", "leech", "worm", "tarantula");
    }

    public static Item smokedFor(Item rawMeat) {
        if (rawMeat == INSECT_MEAT.get()) return SMOKED_INSECT_MEAT.get();
        if (rawMeat == JUVENILE_GAME_MEAT.get()) return SMOKED_JUVENILE_GAME_MEAT.get();
        if (rawMeat == PRIME_DELICACY.get()) return SMOKED_PRIME_DELICACY.get();
        if (rawMeat == OTHER_SPECIES_MEAT.get()) return SMOKED_OTHER_SPECIES_MEAT.get();
        if (rawMeat == PrehistoricSurvival.SMALL_GAME_MEAT.get())
            return PrehistoricSurvival.SMALL_DRIED_MEAT.get();
        if (rawMeat == PrehistoricSurvival.RAW_GAME_MEAT.get())
            return PrehistoricSurvival.DRIED_MEAT.get();
        if (rawMeat == PrehistoricSurvival.LARGE_GAME_MEAT.get())
            return PrehistoricSurvival.LARGE_DRIED_MEAT.get();
        for (SpeciesMeat meat : SPECIES.values()) {
            if (rawMeat == meat.raw().get()) return meat.smoked().get();
        }
        return PrehistoricSurvival.DRIED_MEAT.get();
    }

    private static boolean containsAny(String value, String... fragments) {
        for (String fragment : fragments) {
            if (value.contains(fragment)) return true;
        }
        return false;
    }

    private record SpeciesMeat(RegistryObject<Item> raw, RegistryObject<Item> smoked) {}
}
