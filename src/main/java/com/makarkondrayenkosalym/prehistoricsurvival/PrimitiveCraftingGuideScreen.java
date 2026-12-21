package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class PrimitiveCraftingGuideScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 238;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;

    public PrimitiveCraftingGuideScreen() {
        super(Component.translatable("screen.prehistoric_survival.primitive_guide.title"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(PANEL_WIDTH, Math.max(240, width - 20));
        panelLeft = (width - panelWidth) / 2;
        panelTop = Math.max(8, (height - PANEL_HEIGHT) / 2);
        addRenderableWidget(Button.builder(
                Component.translatable("screen.prehistoric_survival.primitive_guide.close"),
                button -> onClose()
        ).bounds(width / 2 - 48, panelTop + PANEL_HEIGHT - 29, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        graphics.fill(panelLeft - 3, panelTop - 3,
                panelLeft + panelWidth + 3, panelTop + PANEL_HEIGHT + 3, 0xFF64503A);
        graphics.fill(panelLeft, panelTop,
                panelLeft + panelWidth, panelTop + PANEL_HEIGHT, 0xEE17140F);
        graphics.fill(panelLeft + 3, panelTop + 3,
                panelLeft + panelWidth - 3, panelTop + PANEL_HEIGHT - 3, 0xEE2C251D);

        graphics.drawCenteredString(font, title, width / 2, panelTop + 11, 0xFFF0D7A6);
        graphics.fill(panelLeft + 14, panelTop + 31,
                panelLeft + panelWidth - 14, panelTop + 32, 0xFF806744);

        int textY = panelTop + 42;
        List<String> keys = List.of(
                "screen.prehistoric_survival.primitive_guide.intro",
                "screen.prehistoric_survival.primitive_guide.gather",
                "screen.prehistoric_survival.primitive_guide.flint",
                "screen.prehistoric_survival.primitive_guide.hatchet",
                "screen.prehistoric_survival.primitive_guide.chop",
                "screen.prehistoric_survival.primitive_guide.upgrade",
                "screen.prehistoric_survival.primitive_guide.world"
        );
        int textWidth = panelWidth - 28;
        for (int i = 0; i < keys.size(); i++) {
            Component line = Component.translatable(keys.get(i));
            List<FormattedCharSequence> wrapped = font.split(line, textWidth);
            int colour = i == 0 ? 0xFFF1D39B : 0xFFE7E0D0;
            for (FormattedCharSequence part : wrapped) {
                graphics.drawString(font, part, panelLeft + 14, textY, colour, false);
                textY += 12;
            }
            textY += 3;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
