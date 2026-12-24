package com.workshoputilities.elytra;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Penanda "sedang mengecek terbang/render elytra". Selama penanda aktif, Player.getItemBySlot(CHEST)
 * juga mempertimbangkan Elytra di slot khusus (lihat PlayerEntityMixin). Dengan cara ini seluruh logika vanilla
 * (cek elytra layak pakai, damage durability, cek di client dan server, render) dipakai apa adanya,
 * tanpa menyalin kode vanilla. ThreadLocal karena thread client dan server terpisah.
 */
public final class ElytraContext {
	private static final ThreadLocal<int[]> GLIDE = ThreadLocal.withInitial(() -> new int[1]);
	private static final ThreadLocal<int[]> RENDER = ThreadLocal.withInitial(() -> new int[1]);

	private ElytraContext() {
	}

	public static void enterGlide() {
		GLIDE.get()[0]++;
	}

	public static void exitGlide() {
		int[] d = GLIDE.get();
		if (d[0] > 0) {
			d[0]--;
		}
	}

	public static void enterRender() {
		RENDER.get()[0]++;
	}

	public static void exitRender() {
		int[] d = RENDER.get();
		if (d[0] > 0) {
			d[0]--;
		}
	}

	public static boolean isGlide() {
		return GLIDE.get()[0] > 0;
	}

	public static boolean isRender() {
		return RENDER.get()[0] > 0;
	}

	/** Jaga-jaga bila ada scope yang tidak sempat keluar (mis. karena exception). */
	public static void reset() {
		GLIDE.get()[0] = 0;
		RENDER.get()[0] = 0;
	}

	/** Sama dengan ElytraItem.isUsable di versi lama (class itu dihapus di 1.21.2): elytra belum rusak total. */
	public static boolean isUsableElytra(ItemStack stack) {
		return stack.getDamageValue() < stack.getMaxDamage() - 1;
	}

	/**
	 * Isi slot dada yang "terlihat" oleh vanilla untuk pemain ini: selama pengecekan terbang atau render elytra, Elytra dari
	 * slot khusus ikut dipertimbangkan. Terbang: dipilih elytra yang masih layak pakai (dada diutamakan). Render:
	 * elytra apa pun yang terpasang. Di luar itu (atau bila tidak ada Elytra di slot khusus) {@code chest} dikembalikan apa adanya.
	 */
	public static ItemStack resolveChest(Player player, ItemStack chest) {
		if (!isGlide() && !isRender()) {
			return chest;
		}
		ItemStack extra = ElytraSlotHolder.of(player).workshop_utilities$getElytraSlot();
		if (extra.isEmpty() || !extra.is(Items.ELYTRA)) {
			return chest;
		}
		if (isGlide()) {
			if (!(chest.is(Items.ELYTRA) && isUsableElytra(chest)) && isUsableElytra(extra)) {
				return extra;
			}
		} else if (!chest.is(Items.ELYTRA)) {
			return extra;
		}
		return chest;
	}
}
