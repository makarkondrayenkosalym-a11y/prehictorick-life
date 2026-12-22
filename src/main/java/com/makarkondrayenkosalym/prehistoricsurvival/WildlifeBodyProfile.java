package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.world.entity.Mob;

/**
 * Shared physical-size profile used by prey selection, field harvesting and
 * carcass ecology. It deliberately relies on live entity dimensions and health
 * rather than hard-coding optional creature registry IDs.
 */
public final class WildlifeBodyProfile {
    private WildlifeBodyProfile() {
    }

    /**
     * Returns a bounded body-size tier from 1 (tiny) to 5 (massive).
     * Width is squared to approximate footprint; height and maximum health
     * refine the estimate so differently-scaled creatures of similar threat
     * do not all yield the same amount of food.
     */
    public static int sizeTier(Mob mob) {
        double width = mob.getBbWidth();
        double height = mob.getBbHeight();
        if (!Double.isFinite(width) || width <= 0.0D) width = 0.6D;
        if (!Double.isFinite(height) || height <= 0.0D) height = 1.0D;
        width = Math.max(0.1D, Math.min(8.0D, width));
        height = Math.max(0.1D, Math.min(12.0D, height));

        double maxHealth = Math.max(1.0D, mob.getMaxHealth());
        if (!Double.isFinite(maxHealth)) maxHealth = 20.0D;
        double healthFactor = Math.sqrt(Math.min(400.0D, maxHealth) / 20.0D);
        healthFactor = Math.max(0.75D, Math.min(1.6D, healthFactor));
        double bulk = width * width * height * (0.78D + 0.22D * healthFactor);

        if (bulk <= 0.35D) return 1;
        if (bulk <= 1.5D) return 2;
        if (bulk <= 4.5D) return 3;
        if (bulk <= 10.0D) return 4;
        return 5;
    }

    /**
     * Number of food-resource units represented by a fresh carcass.
     * These units are consumed by the existing scavenging system, not spawned
     * as item entities, and remain bounded for large creatures.
     */
    public static int carcassUnits(Mob mob) {
        return switch (sizeTier(mob)) {
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 4;
            case 4 -> 7;
            default -> 10;
        };
    }
}
