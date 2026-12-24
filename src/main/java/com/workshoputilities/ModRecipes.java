package com.workshoputilities;

import com.mojang.serialization.MapCodec;
import com.workshoputilities.recipe.BackpackUpgradeRecipe;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public final class ModRecipes {
	public static final RecipeSerializer<BackpackUpgradeRecipe> BACKPACK_UPGRADE = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "backpack_upgrade"),
			new RecipeSerializer<>(MapCodec.unit(BackpackUpgradeRecipe.INSTANCE), StreamCodec.unit(BackpackUpgradeRecipe.INSTANCE)));

	private ModRecipes() {
	}

	/** Dipanggil agar class ini dimuat dan serializer resep terdaftar. */
	public static void init() {
	}
}
