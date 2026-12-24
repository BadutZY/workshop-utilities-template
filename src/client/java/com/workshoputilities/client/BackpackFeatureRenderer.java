package com.workshoputilities.client;

import com.workshoputilities.item.BackpackItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.mojang.math.Axis;

/**
 * Menggambar Backpack 3D di punggung pemain saat tas dipakai di slot Backpack.
 *
 * Yang digambar adalah model item itu sendiri (models/item/<tier>_backpack.json), jadi bentuk di punggung,
 * di inventory, dan di tangan selalu sama dan ikut berubah bila model/texture diganti (juga lewat resource pack).
 * Posisi mengikuti badan pemain (body.applyTransform), sehingga ikut membungkuk saat sneak, berenang, atau terbang.
 *
 * Konstanta TRANSLATE_* (piksel model) memetakan koordinat model item ke ruang model pemain; nilainya sama dengan
 * T_X/T_Y/T_Z di tools/preview_backpack.py. Sisi NORTH model (rata) menempel di punggung, sisi SOUTH menghadap keluar.
 *
 * Sejak 1.21.2 renderer menerima render state (bukan entity); data tas/elytra datang dari {@link BackpackRenderData}.
 */
public class BackpackFeatureRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final float TRANSLATE_X = 0.0F;
	private static final float TRANSLATE_Y = 4.5F;
	private static final float TRANSLATE_Z = 7.3F;
	/**
	 * Sisi dalam model tas berada sekitar 2,3 px di belakang pusat badan. Chestplate (dilation 1) menonjol sampai
	 * 3 px dan sayap Elytra sampai 5 px, jadi tas digeser ke belakang sesuai yang dipakai agar tidak menembusnya.
	 */
	private static final float ARMOR_EXTRA_Z = 1.0F;
	private static final float ELYTRA_EXTRA_Z = 3.0F;

	public BackpackFeatureRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> context) {
		super(context);
	}

	@Override
	public void submit(PoseStack matrices, SubmitNodeCollector queue, int light,
			AvatarRenderState state, float limbAngle, float limbDistance) {
		if (!(state instanceof BackpackRenderData data)) {
			return;
		}
		ItemStack stack = data.workshop_utilities$backpack();
		if (!(stack.getItem() instanceof BackpackItem) || !data.workshop_utilities$visible()) {
			return;
		}
		ItemStack chest = data.workshop_utilities$realChest();
		float extraZ = 0.0F;
		if (chest.is(Items.ELYTRA) || !data.workshop_utilities$extraElytra().isEmpty()) {
			extraZ = ELYTRA_EXTRA_Z;
		} else if (!chest.isEmpty()) {
			extraZ = ARMOR_EXTRA_Z;
		}

		matrices.pushPose();
		// Mulai dari pivot badan (ikut pose sneak/berenang), lalu geser ke punggung.
		this.getParentModel().body.translateAndRotate(matrices);
		matrices.translate(TRANSLATE_X / 16.0F, TRANSLATE_Y / 16.0F, (TRANSLATE_Z + extraZ) / 16.0F);
		// Ruang model pemain berbalik (Y ke bawah); putar 180 derajat di sumbu Z agar model item tegak.
		matrices.rotateDegrees(Axis.ZP, 180.0F);
		Minecraft client = Minecraft.getInstance();
		// Sejak 1.21.9 item digambar lewat ItemStackRenderState + command queue; state baru per panggilan karena
		// command yang di-submit baru dieksekusi setelah tahap submit selesai.
		ItemStackRenderState itemState = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(itemState, stack, ItemDisplayContext.NONE, client.level, null,
				data.workshop_utilities$entityId());
		if (!itemState.isEmpty()) {
			itemState.submit(matrices, queue, light, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
		}
		matrices.popPose();
	}
}
