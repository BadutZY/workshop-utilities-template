package com.workshoputilities.client.mixin;

import com.workshoputilities.backpack.BackpackSlotHolder;
import com.workshoputilities.client.BackpackRenderData;
import com.workshoputilities.elytra.ElytraSlotHolder;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Menyalin isi slot Backpack dan Elytra pemain ke render state, karena renderer 1.21.2 hanya menerima state. */
@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
			+ "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void workshop_utilities$copyExtraSlots(Avatar avatar, AvatarRenderState state,
			float tickDelta, CallbackInfo ci) {
		// Sejak 1.21.9 renderer ini juga dipakai entity selain pemain (mis. Mannequin); hanya pemain yang punya slot ekstra.
		if (avatar instanceof Player player && state instanceof BackpackRenderData data) {
			data.workshop_utilities$set(
					BackpackSlotHolder.of(player).workshop_utilities$getBackpackSlot(),
					ElytraSlotHolder.of(player).workshop_utilities$getElytraSlot(),
					player.getItemBySlot(EquipmentSlot.CHEST),
					!player.isSpectator() && !player.isInvisible(),
					player.getId());
		}
	}
}
