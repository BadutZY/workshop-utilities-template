package com.workshoputilities.client.mixin;

import com.workshoputilities.client.BackpackRenderData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elytra Slot: sayap elytra dari slot khusus digambar di punggung pemain, di atas armor dada. Selama renderer sayap
 * berjalan, "stack dada" pada render state diganti sementara dengan Elytra dari slot khusus (bila dada bukan Elytra),
 * lalu dikembalikan; armor dada tetap digambar normal oleh renderer armor.
 */
@Mixin(WingsLayer.class)
public abstract class ElytraFeatureRendererMixin {
	private static final String RENDER = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;"
			+ "Lnet/minecraft/client/renderer/SubmitNodeCollector;I"
			+ "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V";

	@Inject(method = RENDER, at = @At("HEAD"))
	private void workshop_utilities$renderEnter(PoseStack matrices, SubmitNodeCollector queue, int light,
			HumanoidRenderState state, float limbAngle, float limbDistance, CallbackInfo ci) {
		if (state instanceof BackpackRenderData data) {
			ItemStack extra = data.workshop_utilities$extraElytra();
			if (!extra.isEmpty() && extra.is(Items.ELYTRA) && !state.chestEquipment.is(Items.ELYTRA)) {
				data.workshop_utilities$setSwap(true, state.chestEquipment);
				state.chestEquipment = extra;
			}
		}
	}

	@Inject(method = RENDER, at = @At("RETURN"))
	private void workshop_utilities$renderExit(PoseStack matrices, SubmitNodeCollector queue, int light,
			HumanoidRenderState state, float limbAngle, float limbDistance, CallbackInfo ci) {
		if (state instanceof BackpackRenderData data && data.workshop_utilities$swapped()) {
			state.chestEquipment = data.workshop_utilities$savedChest();
			data.workshop_utilities$setSwap(false, ItemStack.EMPTY);
		}
	}
}
