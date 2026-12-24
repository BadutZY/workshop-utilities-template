package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Silent Step (menginjak langsung): sculk sensor, calibrated sculk sensor, dan sculk shrieker punya logika sendiri
 * saat diinjak (selain lewat getaran), jadi diblok di sini supaya pemakai leggings Silent Step tidak mengaktifkannya.
 */
@Mixin({SculkSensorBlock.class, SculkShriekerBlock.class})
public abstract class SculkTriggerBlockMixin {
	@Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$silentStep(Level world, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
		if (entity instanceof LivingEntity living && ModEnchantments.isSilentStepping(living)) {
			ci.cancel();
		}
	}
}
