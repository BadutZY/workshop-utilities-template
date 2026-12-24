package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ender Blind: pemain yang memakai helmet ber-Ender Blind tidak dianggap "menatap" Enderman,
 * persis seperti carved pumpkin, jadi Enderman tidak marah saat matanya dilihat.
 * (Enderman yang sudah marah ditenangkan oleh {@link com.workshoputilities.EnderBlind}.)
 */
@Mixin(Enderman.class)
public abstract class EndermanEntityMixin {
	// Nama method berubah: isLookingAtMe (lama) -> isBeingStaredBy (1.21.11+/26.1). Salah satunya pasti ada.
	@Inject(method = {"isBeingStaredBy", "isLookingAtMe"}, at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$enderBlind(Player player, CallbackInfoReturnable<Boolean> cir) {
		if (ModEnchantments.hasEnderBlind(player.getItemBySlot(EquipmentSlot.HEAD))) {
			cir.setReturnValue(false);
		}
	}
}
