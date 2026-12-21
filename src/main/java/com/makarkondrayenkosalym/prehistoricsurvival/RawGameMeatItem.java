package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Raw meat harvested from a catalogued prehistoric or wild species. */
public final class RawGameMeatItem extends MeatFoodItem {
    public RawGameMeatItem() {
        this(5, 0.35F);
    }

    public RawGameMeatItem(int nutrition, float saturation) {
        super(nutrition, saturation, false, 48_000L, false);
    }

    public static ItemStack create(int count, boolean cleanHarvest) {
        return create(count, cleanHarvest, 2);
    }

    public static ItemStack create(int count, boolean cleanHarvest, int bodyTier) {
        net.minecraft.world.item.Item meat = bodyTier <= 1
                ? PrehistoricSurvival.SMALL_GAME_MEAT.get()
                : bodyTier >= 4 ? PrehistoricSurvival.LARGE_GAME_MEAT.get()
                : PrehistoricSurvival.RAW_GAME_MEAT.get();
        return withHarvestQuality(new ItemStack(meat, count), cleanHarvest);
    }

    public static ItemStack create(int count, boolean cleanHarvest, int bodyTier,
                                   String speciesId, boolean juvenile, int threat) {
        net.minecraft.world.item.Item meat =
                MeatRegistry.meatForSpecies(speciesId, bodyTier, juvenile, threat);
        return withHarvestQuality(new ItemStack(meat, count), cleanHarvest);
    }

    private static ItemStack withHarvestQuality(ItemStack stack, boolean cleanHarvest) {
        if (cleanHarvest && !stack.isEmpty()) {
            stack.getOrCreateTag().putBoolean(CLEAN_HARVEST_TAG, true);
        }
        return stack;
    }
}
