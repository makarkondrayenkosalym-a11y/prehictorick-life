package com.makarkondrayenkosalym.prehistoricsurvival;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Displays the actual log and mounted saw on top of the camp sawhorse. */
public final class SawhorseBlockEntityRenderer implements BlockEntityRenderer<SawhorseBlockEntity> {
    public SawhorseBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SawhorseBlockEntity station, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = station.getLevel();
        if (level == null) return;
        var renderer = Minecraft.getInstance().getItemRenderer();
        ItemStack log = station.getLog();
        if (!log.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.79D, 0.5D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.56F, 0.56F, 0.56F);
            renderer.renderStatic(log, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                    poseStack, buffers, level, 0);
            poseStack.popPose();
        }
        ItemStack saw = station.getSaw();
        if (!saw.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.805D, 0.79D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.34F, 0.34F, 0.34F);
            renderer.renderStatic(saw, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                    poseStack, buffers, level, 1);
            poseStack.popPose();
        }
    }
}