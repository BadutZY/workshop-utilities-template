package com.workshoputilities.client;

import com.workshoputilities.block.UpgradeEnchantingTableBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;

/** Menggambar buku melayang di atas Upgrade Enchanting Table dengan renderer enchanting table vanilla. */
public class UpgradeEnchantingTableRenderer
        implements BlockEntityRenderer<UpgradeEnchantingTableBlockEntity, EnchantTableRenderState> {
    private final EnchantTableRenderer vanilla;

    public UpgradeEnchantingTableRenderer(BlockEntityRendererProvider.Context context) {
        this.vanilla = new EnchantTableRenderer(context);
    }

    @Override
    public EnchantTableRenderState createRenderState() {
        return this.vanilla.createRenderState();
    }

    @Override
    public void extractRenderState(UpgradeEnchantingTableBlockEntity entity, EnchantTableRenderState state,
                                  float tickProgress, Vec3 cameraPos,
                                  ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        // Sejak 1.21.9 renderer bekerja lewat render state: animasi buku diambil dari entity.book,
        // posisi/cahaya dari block entity meja ini sendiri.
        this.vanilla.extractRenderState(entity.book, state, tickProgress, cameraPos, crumblingOverlay);
        BlockEntityRenderer.super.extractRenderState(entity, state, tickProgress, cameraPos, crumblingOverlay);
    }

    @Override
    public void submit(EnchantTableRenderState state, PoseStack matrices,
                       SubmitNodeCollector queue, CameraRenderState cameraState) {
        this.vanilla.submit(state, matrices, queue, cameraState);
    }
}
