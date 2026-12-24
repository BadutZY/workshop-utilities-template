package com.workshoputilities.recipe;

import com.workshoputilities.ModItems;
import com.workshoputilities.ModRecipes;
import com.workshoputilities.backpack.BackpackTier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/**
 * Upgrade tas: tas di tengah grid 3x3, dikelilingi 8 bahan upgrade (lihat {@link BackpackTier#upgradeMaterial()}).
 * Hasilnya tas tier berikutnya dengan isi dan nama kustom yang sama.
 */
public class BackpackUpgradeRecipe extends CustomRecipe {
	/** Resep ini tidak punya data, jadi cukup satu instance yang dipakai codec disk dan jaringan. */
	public static final BackpackUpgradeRecipe INSTANCE = new BackpackUpgradeRecipe();

	public BackpackUpgradeRecipe() {
		super();
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		if (input.width() != 3 || input.height() != 3) {
			return false;
		}
		BackpackTier tier = ModItems.tierOf(input.getItem(4).getItem());
		if (tier == null || tier.next() == null) {
			return false;
		}
		Item material = tier.upgradeMaterial();
		for (int i = 0; i < 9; i++) {
			if (i != 4 && !input.getItem(i).is(material)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		ItemStack source = input.getItem(4);
		BackpackTier tier = ModItems.tierOf(source.getItem());
		if (tier == null || tier.next() == null) {
			return ItemStack.EMPTY;
		}
		ItemStack result = new ItemStack(ModItems.backpack(tier.next()));
		CustomData data = source.get(DataComponents.CUSTOM_DATA);
		if (data != null) {
			result.set(DataComponents.CUSTOM_DATA, data);
		}
		Component name = source.get(DataComponents.CUSTOM_NAME);
		if (name != null) {
			result.set(DataComponents.CUSTOM_NAME, name);
		}
		return result;
	}

	@Override
	public RecipeSerializer<BackpackUpgradeRecipe> getSerializer() {
		return ModRecipes.BACKPACK_UPGRADE;
	}
}
