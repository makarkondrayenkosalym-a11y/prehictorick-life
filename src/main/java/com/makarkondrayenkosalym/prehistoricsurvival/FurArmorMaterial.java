package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/** Lightweight hide-and-fur armour with modest protection and strong cold insulation. */
public enum FurArmorMaterial implements ArmorMaterial {
    INSTANCE;

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 88;
            case CHESTPLATE -> 128;
            case LEGGINGS -> 120;
            case BOOTS -> 104;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 1;
            case CHESTPLATE -> 4;
            case LEGGINGS -> 3;
            case BOOTS -> 1;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 12;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(CampExpansion.TANNED_HIDE.get());
    }

    @Override
    public String getName() {
        return PrehistoricSurvival.MOD_ID + ":fur";
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
