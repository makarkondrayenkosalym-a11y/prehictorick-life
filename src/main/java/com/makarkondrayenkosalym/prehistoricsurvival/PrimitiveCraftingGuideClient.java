package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class PrimitiveCraftingGuideClient {
    private PrimitiveCraftingGuideClient() {}

    public static void open() {
        Minecraft.getInstance().setScreen(new PrimitiveCraftingGuideScreen());
    }
}
