package com.workshoputilities.mixin;

import com.workshoputilities.UnlimitedScope;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unlimited: interaksi item dengan block (composter, pot bunga, lectern, jukebox, campfire, respawn anchor,
 * candle di kue, dye di sign, vault, dll) mengurangi stack di Block.onUseWithItem, yaitu sebelum ItemStack.useOnBlock.
 * Seluruh interactBlock dibungkus supaya pengurangan itu ikut dibatalkan untuk item ber-Unlimited.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerInteractionManagerMixin {
	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void workshop_utilities$interactBlockEnter(ServerPlayer player, Level world, ItemStack stack, InteractionHand hand,
			BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.enter();
	}

	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void workshop_utilities$interactBlockExit(ServerPlayer player, Level world, ItemStack stack, InteractionHand hand,
			BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.exit();
	}
}
