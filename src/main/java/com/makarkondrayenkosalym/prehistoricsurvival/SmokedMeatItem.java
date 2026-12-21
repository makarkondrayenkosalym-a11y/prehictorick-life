package com.makarkondrayenkosalym.prehistoricsurvival;

/** Preserved meat. It still ages, but far more slowly than raw meat. */
public final class SmokedMeatItem extends MeatFoodItem {
    public SmokedMeatItem() {
        this(6, 0.65F);
    }

    public SmokedMeatItem(int nutrition, float saturation) {
        super(nutrition, saturation, true, 480_000L, false);
    }
}
