package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Hunger Saver: semua exhaustion yang masuk lewat {@code Player.addExhaustion} (lari, lompat, berenang,
 * menambang, menyerang, dll) dikalikan {@link ModEnchantments#HUNGER_SAVER_FACTOR} selama pemain memakai
 * leggings ber-Hunger Saver, sehingga hunger bar dan saturation berkurang lebih lambat.
 */
@Mixin(Player.class)
public abstract class PlayerHungerMixin {
	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float workshop_utilities$hungerSaver(float exhaustion) {
		Player self = (Player) (Object) this;
		if (exhaustion > 0.0F && ModEnchantments.hasHungerSaver(self.getItemBySlot(EquipmentSlot.LEGS))) {
			return exhaustion * ModEnchantments.HUNGER_SAVER_FACTOR;
		}
		return exhaustion;
	}
}
