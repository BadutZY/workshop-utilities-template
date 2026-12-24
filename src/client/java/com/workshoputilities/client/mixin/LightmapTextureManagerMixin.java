package com.workshoputilities.client.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Night Vision: saat menghitung lightmap, pengecekan "pemain punya status effect Night Vision" dibuat bernilai true
 * bila pemain memakai helmet ber-Night Vision. Hanya pengecekan di dalam lightmap yang dialihkan; pemain tidak pernah
 * diberi status effect, jadi tidak ada ikon, partikel, atau efek lain. Kekuatannya diatur di {@link GameRendererMixin}.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapTextureManagerMixin {
	@Redirect(method = {"extract", "update"}, require = 0,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
	private boolean workshop_utilities$nightVision(LocalPlayer player, Holder<MobEffect> effect) {
		boolean real = player.hasEffect(effect);
		if (!real && effect == MobEffects.NIGHT_VISION
				&& ModEnchantments.hasNightVision(player.getItemBySlot(EquipmentSlot.HEAD))) {
			return true;
		}
		return real;
	}
}
