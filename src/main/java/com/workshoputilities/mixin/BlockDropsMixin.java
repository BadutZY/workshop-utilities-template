package com.workshoputilities.mixin;

import com.workshoputilities.AutoSmelt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Auto Smelt: daftar drop sebuah block (loot table) dilewatkan ke {@link AutoSmelt} sebelum dijatuhkan.
 * Karena hook-nya di daftar drop, Vein Miner (yang memecah block lewat tryBreakBlock) otomatis ikut ter-smelt.
 */
@Mixin(Block.class)
public abstract class BlockDropsMixin {
	@Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;"
			+ "Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;"
			+ "Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;",
			at = @At("RETURN"), cancellable = true)
	private static void workshop_utilities$autoSmelt(BlockState state, ServerLevel world, BlockPos pos,
			BlockEntity blockEntity, Entity entity, ItemInstance tool, CallbackInfoReturnable<List<ItemStack>> cir) {
		// Sejak 26.1 parameter tool bertipe ItemInstance; hanya ItemStack asli yang relevan untuk enchantment Auto Smelt.
		if (tool instanceof ItemStack stack) {
			cir.setReturnValue(AutoSmelt.apply(world, state, stack, cir.getReturnValue()));
		}
	}
}
