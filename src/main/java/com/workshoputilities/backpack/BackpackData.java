package com.workshoputilities.backpack;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.NonNullList;

/** Baca/tulis isi tas ke custom_data milik ItemStack tas (key "BackpackInventory"). */
public final class BackpackData {
	private static final String KEY = "BackpackInventory";
	private static final String ITEMS = "Items";

	private BackpackData() {
	}

	public static void load(ItemStack backpack, NonNullList<ItemStack> out, HolderGetter.Provider lookup) {
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return;
		}
		CompoundTag root = data.copyTag();
		// 1.21.5: getter CompoundTag mengembalikan Optional (kosong bila key tidak ada / bukan compound).
		root.getCompound(KEY).ifPresent(inventory -> ContainerHelper.loadAllItems(TagValueInput.create(ProblemReporter.DISCARDING, lookup, inventory), out));
	}

	public static void save(ItemStack backpack, NonNullList<ItemStack> contents, HolderGetter.Provider lookup) {
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		CompoundTag root = data == null ? new CompoundTag() : data.copyTag();
		boolean empty = true;
		for (ItemStack stack : contents) {
			if (!stack.isEmpty()) {
				empty = false;
				break;
			}
		}
		if (empty) {
			root.remove(KEY);
		} else {
			TagValueOutput view = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, lookup);
			ContainerHelper.saveAllItems(view, contents);
			CompoundTag inventory = view.buildResult();
			root.put(KEY, inventory);
		}
		if (root.isEmpty()) {
			backpack.remove(DataComponents.CUSTOM_DATA);
		} else {
			backpack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
		}
	}

	/** Jumlah slot terisi (untuk tooltip), dihitung dari data tersimpan tanpa memuat item. */
	public static int usedSlots(ItemStack backpack) {
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return 0;
		}
		CompoundTag root = data.copyTag();
		return root.getCompound(KEY).map(inventory -> inventory.getListOrEmpty(ITEMS).size()).orElse(0);
	}
}
