package com.workshoputilities.mixin;

import com.workshoputilities.ToolEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Anti-Gravity: block bergravitasi (sand, gravel, concrete powder, dll) tidak jadi jatuh bila ada pemain yang
 * memegang shovel ber-Anti-Gravity di dekatnya. Cukup membatalkan tick jatuhnya; block tetap di tempatnya.
 */
@Mixin(FallingBlock.class)
public abstract class FallingBlockMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$antiGravity(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (ToolEnchantments.isAntiGravityActive(world, pos)) {
			ci.cancel();
		}
	}
}
