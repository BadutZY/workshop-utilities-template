package com.workshoputilities.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Sejak 26.3 FuelValues (Level#fuelValues) dihapus; waktu bakar kini dibaca dari item component COOKING_FUEL dan
 * di-resolve terhadap ServerLevel lewat AbstractFurnaceBlockEntity#getBurnDuration(ServerLevel, ItemStack).
 * Method itu protected, jadi dibuka di sini agar waktu bakar Furnace/Blast Furnace/Smoker Module tetap memakai
 * logika vanilla yang sama persis (termasuk bahan bakar dari datapack/mod lain).
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceInvoker {
	@Invoker("getBurnDuration")
	int workshop_utilities$getBurnDuration(ServerLevel level, ItemStack stack);
}
