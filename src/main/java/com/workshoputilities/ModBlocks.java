package com.workshoputilities;

import com.workshoputilities.block.DisenchantingTableBlock;
import com.workshoputilities.block.UncraftingTableBlock;
import com.workshoputilities.block.UpgradeEnchantingTableBlock;
import com.workshoputilities.block.UpgradeTableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

public final class ModBlocks {
	public static final Block UNCRAFTING_TABLE = register("uncrafting_table",
			new UncraftingTableBlock(settings("uncrafting_table", Blocks.CRAFTING_TABLE)));

	/**
	 * Grindstone vanilla: semua sifat (kekerasan, suara batu saat ditaruh/dipecah/dipijak, butuh tool, piston) disalin
	 * dari Blocks.GRINDSTONE, jadi sama persis. Bisa menempel di lantai, dinding, dan langit-langit.
	 */
	public static final Block DISENCHANTING_TABLE = register("disenchanting_table",
			new DisenchantingTableBlock(settings("disenchanting_table", Blocks.GRINDSTONE)));

	/**
	 * Anvil vanilla: sifat disalin dari Blocks.ANVIL (suara anvil, kekerasan 5, ketahanan ledakan 1200), hanya warna peta
	 * yang berbeda. Jatuh bila tanpa alas dan melukai makhluk yang tertimpa seperti anvil.
	 */
	public static final Block UPGRADE_TABLE = register("upgrade_table",
			new UpgradeTableBlock(settings("upgrade_table", Blocks.ANVIL).mapColor(MapColor.COLOR_PURPLE)));

	/** Sifat block mengikuti enchanting table vanilla (kekerasan, cahaya level 7), hanya warna peta yang berbeda. */
	public static final Block UPGRADE_ENCHANTING_TABLE = register("upgrade_enchanting_table",
			new UpgradeEnchantingTableBlock(settings("upgrade_enchanting_table", Blocks.ENCHANTING_TABLE)
					.mapColor(MapColor.COLOR_BLUE)));

	private ModBlocks() {
	}

	/** Sejak 1.21.2 Block.Settings wajib membawa registry key block-nya (dipakai juga untuk loot table dan nama). */
	private static BlockBehaviour.Properties settings(String name, Block copyFrom) {
		return BlockBehaviour.Properties.ofFullCopy(copyFrom)
				.setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, name)));
	}

	private static Block register(String name, Block block) {
		Identifier id = Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, name);
		// BlockItem wajib punya registry key item dan memakai kunci terjemahan "block.<mod>.<nama>" seperti sebelumnya.
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	/** Dipanggil agar class ini dimuat dan block terdaftar. Tab creative ada di {@link ModItemGroups}. */
	public static void init() {
	}
}
