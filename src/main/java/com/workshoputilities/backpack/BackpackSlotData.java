package com.workshoputilities.backpack;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Data tersinkron slot Backpack (server ke client sendiri dan semua pemain di sekitar), sehingga tas tampil di
 * punggung pemain lain. Didaftarkan di akhir static initializer Player (lihat PlayerBackpackSlotMixin),
 * alasannya sama dengan ElytraSlotData: harus sebelum pemain mana pun dibuat.
 */
public final class BackpackSlotData {
	public static EntityDataAccessor<ItemStack> BACKPACK;

	public static void register() {
		BACKPACK = SynchedEntityData.defineId(Player.class, EntityDataSerializers.ITEM_STACK);
	}

	private BackpackSlotData() {
	}
}
