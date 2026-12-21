package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Renders each occupied food slot as a small item resting on the rack. */
public final class DryingRackBlockEntityRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
    private static final double[][] POSITIONS = {
            {0.25D, 0.30D}, {0.50D, 0.30D}, {0.75D, 0.30D},
            {0.25D, 0.70D}, {0.50D, 0.70D}, {0.75D, 0.70D}
    };

    public DryingRackBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DryingRackBlockEntity rack, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = rack.getLevel();
        if (level == null) return;
        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (int slot = 0; slot < DryingRackBlockEntity.SLOT_COUNT; slot++) {
            ItemStack item = rack.getItem(slot);
            if (item.isEmpty()) continue;
            poseStack.pushPose();
            poseStack.translate(POSITIONS[slot][0], 0.64D, POSITIONS[slot][1]);
            poseStack.scale(0.25F, 0.25F, 0.25F);
            itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                    poseStack, buffers, level, slot);
            poseStack.popPose();
        }
    }
}
