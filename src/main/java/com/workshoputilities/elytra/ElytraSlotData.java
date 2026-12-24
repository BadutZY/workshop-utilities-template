package com.workshoputilities.elytra;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Data yang ikut tersinkron otomatis (server ke client pemain itu sendiri dan semua pemain di sekitarnya),
 * sehingga elytra di slot khusus ikut tampil di model pemain dan dipakai untuk terbang di kedua sisi.
 * Didaftarkan di akhir static initializer Player (lihat PlayerEntityMixin): setelah data vanilla selesai
 * terdaftar, tetapi SEBELUM pemain mana pun dibuat. Bila didaftarkan lebih lambat (mis. saat pemain pertama dibuat),
 * array SynchedEntityData.Builder sudah terlanjur dibuat dengan ukuran lama dan terjadi ArrayIndexOutOfBoundsException.
 */
public final class ElytraSlotData {
	public static EntityDataAccessor<ItemStack> ELYTRA;

	public static void register() {
		ELYTRA = SynchedEntityData.defineId(Player.class, EntityDataSerializers.ITEM_STACK);
	}

	private ElytraSlotData() {
	}
}
