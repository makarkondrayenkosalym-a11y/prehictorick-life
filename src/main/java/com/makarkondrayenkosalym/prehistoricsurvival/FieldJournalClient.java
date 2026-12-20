package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

/** Client-only keybind and screen entry point for the journal. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FieldJournalClient {
    public static final KeyMapping OPEN_JOURNAL = new KeyMapping(
            "key.prehistoric_survival.open_journal",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.categories.prehistoric_survival"
    );

    private FieldJournalClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_JOURNAL);
    }

    public static void open(JournalData.Snapshot snapshot) {
        Minecraft.getInstance().setScreen(new FieldJournalScreen(snapshot));
    }
}
