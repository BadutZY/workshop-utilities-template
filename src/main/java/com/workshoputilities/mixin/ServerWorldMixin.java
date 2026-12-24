package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Silent Step (getaran): semua game event bergetar (langkah, mendarat setelah loncat, memasang/menghancurkan block,
 * menyerang, dll; yaitu tag {@code #minecraft:vibrations}) yang dipicu makhluk berleggings Silent Step dibuang sebelum
 * dikirim ke listener. Akibatnya sculk sensor, calibrated sculk sensor, sculk shrieker, dan Warden tidak mendeteksinya sama sekali.
 * Game event non-getaran (misalnya yang dipakai Allay atau sculk catalyst) tidak disentuh.
 */
@Mixin(ServerLevel.class)
public abstract class ServerWorldMixin {
	private static final TagKey<GameEvent> VIBRATIONS =
			TagKey.create(Registries.GAME_EVENT, Identifier.fromNamespaceAndPath("minecraft", "vibrations"));

	@Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
			at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$silentStep(Holder<GameEvent> event, Vec3 emitterPos, GameEvent.Context emitter,
			CallbackInfo ci) {
		Entity source = emitter.sourceEntity();
		if (source instanceof LivingEntity living && event.is(VIBRATIONS) && ModEnchantments.isSilentStepping(living)) {
			ci.cancel();
		}
	}
}
