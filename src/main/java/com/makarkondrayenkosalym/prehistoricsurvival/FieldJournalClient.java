package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

/** Client-only keybind and screen entry point for the journal. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FieldJournalClient {
    public static final KeyMapping TOGGLE_SURVIVAL_HUD = new KeyMapping(
            "key.prehistoric_survival.toggle_survival_hud",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.prehistoric_survival"
    );

    public static final KeyMapping OPEN_JOURNAL = new KeyMapping(
            "key.prehistoric_survival.open_journal",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.categories.prehistoric_survival"
    );

    private static volatile String discoveryName = "";
    private static volatile String discoveryGroup = "";
    private static volatile String discoveryHabitat = "";
    private static volatile long discoveryStartedAt;
    private static volatile String studyName = "";
    private static volatile int studyPercent;
    private static volatile boolean studyActive;

    private FieldJournalClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_JOURNAL);
        event.register(TOGGLE_SURVIVAL_HUD);
    }

    public static void open(JournalData.Snapshot snapshot) {
        Minecraft.getInstance().setScreen(new FieldJournalScreen(snapshot));
    }

    public static void showDiscovery(String name, String group, String habitat) {
        discoveryName = name;
        discoveryGroup = group;
        discoveryHabitat = habitat;
        discoveryStartedAt = System.currentTimeMillis();
    }

    public static void updateStudyProgress(String name, int percent, boolean active) {
        studyName = active ? name : "";
        studyPercent = Math.max(0, Math.min(100, percent));
        studyActive = active;
    }

    public static void renderStudyProgress(GuiGraphics graphics) {
        if (!studyActive || Minecraft.getInstance().player == null) return;
        Minecraft mc = Minecraft.getInstance();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int width = 224;
        int x = (screenWidth - width) / 2;
        int y = screenHeight / 2 + 34;

        graphics.fill(x, y, x + width, y + 42, 0xD91B211D);
        graphics.fill(x, y, x + 3, y + 42, 0xFFD4A65F);
        int revealed = Math.max(1, Math.min(studyName.length(),
                (int) Math.ceil(studyName.length() * studyPercent / 100.0D)));
        String progressiveName = studyName.substring(0, revealed)
                + "·".repeat(Math.max(0, studyName.length() - revealed));
        graphics.drawCenteredString(mc.font, "ИЗУЧЕНИЕ: " + progressiveName,
                screenWidth / 2, y + 5, 0xFFF0E4C8);
        graphics.fill(x + 10, y + 21, x + width - 10, y + 29, 0xFF3B433C);
        int fill = (width - 20) * studyPercent / 100;
        if (fill > 0) graphics.fill(x + 10, y + 21, x + 10 + fill, y + 29, 0xFFC59A56);
        graphics.drawCenteredString(mc.font, studyPercent + "%",
                screenWidth / 2, y + 31, 0xFFD8D0BF);
    }

    public static void renderDiscoveryToast(GuiGraphics graphics) {
        long elapsed = System.currentTimeMillis() - discoveryStartedAt;
        if (discoveryName.isEmpty() || elapsed < 0L) return;
        if (elapsed >= 4_000L) {
            discoveryName = "";
            return;
        }

        double slideIn = Math.min(1.0D, elapsed / 260.0D);
        double slideOut = Math.min(1.0D, (4_000L - elapsed) / 380.0D);
        double progress = Math.min(slideIn, slideOut);
        int x = -230 + (int) Math.round(230.0D * progress);
        int y = 16;
        graphics.fill(x, y, x + 220, y + 56, 0xE817201D);
        graphics.fill(x, y, x + 3, y + 56, 0xFFD4A65F);
        graphics.fill(x + 8, y + 8, x + 30, y + 30, 0xFF374A3D);
        graphics.drawString(Minecraft.getInstance().font, "НОВАЯ ЗАПИСЬ", x + 38, y + 7, 0xFFDDBA7A, false);
        graphics.drawString(Minecraft.getInstance().font, discoveryName, x + 38, y + 20, 0xFFFFFFFF, false);
        graphics.drawString(Minecraft.getInstance().font, discoveryGroup, x + 38, y + 33, 0xFFB9C9B2, false);
        graphics.drawString(Minecraft.getInstance().font, discoveryHabitat, x + 8, y + 43, 0xFF9FA99B, false);
    }
}
