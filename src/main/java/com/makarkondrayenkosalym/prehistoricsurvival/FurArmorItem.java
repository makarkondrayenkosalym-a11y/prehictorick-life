package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.item.ArmorItem;

/** Four independent equipment pieces; insulation is calculated by SurvivalNeeds. */
public final class FurArmorItem extends ArmorItem {
    public FurArmorItem(Type type) {
        super(FurArmorMaterial.INSTANCE, type, new Properties());
    }
}
