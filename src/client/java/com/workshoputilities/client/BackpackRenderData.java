package com.workshoputilities.client;

import net.minecraft.world.item.ItemStack;

/**
 * Data tambahan pada AvatarRenderState (diterapkan lewat mixin). Sejak 1.21.2 renderer tidak lagi menerima entity,
 * hanya "render state", jadi isi slot Backpack / Elytra pemain disalin ke sini saat state diperbarui.
 */
public interface BackpackRenderData {
	ItemStack workshop_utilities$backpack();

	ItemStack workshop_utilities$extraElytra();

	ItemStack workshop_utilities$realChest();

	boolean workshop_utilities$visible();

	int workshop_utilities$entityId();

	ItemStack workshop_utilities$savedChest();

	boolean workshop_utilities$swapped();

	void workshop_utilities$set(ItemStack backpack, ItemStack extraElytra, ItemStack realChest, boolean visible, int entityId);

	void workshop_utilities$setSwap(boolean swapped, ItemStack savedChest);
}
