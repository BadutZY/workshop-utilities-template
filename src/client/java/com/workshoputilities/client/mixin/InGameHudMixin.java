package com.workshoputilities.client.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Water Breathing: sembunyikan bar gelembung oksigen di HUD selama helmet ber-Water Breathing dipakai.
 * HUD vanilla menggambar bubble bila pemain terendam air atau oksigen kurang dari penuh; kita membuat cek "terendam"
 * di HUD saja menjadi false (oksigen sendiri sudah selalu penuh karena Water Breathing). Tidak mengubah fisika/renang,
 * karena hanya panggilan di dalam Hud yang dialihkan.
 * Sejak 26.2 kode HUD dalam game dipindah dari Gui ke kelas Hud; Gui tetap dicantumkan sebagai cadangan (require = 0).
 */
@Mixin({Hud.class, Gui.class})
public abstract class InGameHudMixin {
	@Redirect(method = {"extractPlayerHealth", "extractAirBubbles", "extractAirLevel", "/^extract.*(Health|Air).*$/"}, require = 0,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean workshop_utilities$hideAirBubbles(Player player, TagKey<Fluid> fluid) {
		if (ModEnchantments.hasWaterBreathing(player.getItemBySlot(EquipmentSlot.HEAD))) {
			return false;
		}
		return player.isEyeInFluid(fluid);
	}

	/**
	 * HUD juga menggambar bubble bila oksigen kurang dari penuh (mis. baru naik dari menyelam tanpa helmet).
	 * Selama helmet Water Breathing dipakai, HUD diberi nilai oksigen penuh sehingga bubble tidak pernah tampil,
	 * dalam keadaan apa pun.
	 */
	@Redirect(method = {"extractPlayerHealth", "extractAirBubbles", "extractAirLevel", "/^extract.*(Health|Air).*$/"}, require = 0,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Player;getAirSupply()I"))
	private int workshop_utilities$fullAirForHud(Player player) {
		if (ModEnchantments.hasWaterBreathing(player.getItemBySlot(EquipmentSlot.HEAD))) {
			return player.getMaxAirSupply();
		}
		return player.getAirSupply();
	}
}
