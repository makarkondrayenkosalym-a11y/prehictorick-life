package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.Item;

/** Reusable charcoal filter; one durability point cleans one three-portion waterskin refill. */
public final class WaterFilterItem extends Item {
    public WaterFilterItem() {
        super(new Item.Properties().durability(32));
    }
}
