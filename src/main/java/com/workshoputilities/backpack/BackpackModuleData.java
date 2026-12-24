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

/**
 * Data modul Backpack (Crafting Table, Furnace, Blast Furnace, Smoker) di custom_data milik ItemStack tas
 * (key "BackpackModules"), terpisah dari isi tas ("BackpackInventory").
 *
 * Yang disimpan: 5 slot modul + 1 slot modul samping (Bed Module) + 9 slot furnace (input / bahan bakar / hasil untuk 3 furnace), timer tiap furnace
 * (burnTime, fuelTime, cookTime, cookTimeTotal), XP hasil smelting yang belum diambil, dan waktu dunia saat terakhir
 * disimpan. Waktu itu dipakai untuk menyusul smelting yang berjalan selagi tas ditutup (lihat BackpackScreenHandler).
 */
public final class BackpackModuleData {
	private static final String KEY = "BackpackModules";
	private static final String INV = "Inv";
	private static final String TIMERS = "Timers";
	private static final String TOOLS_SHOWN = "ToolsShown";
	private static final String XP = "Xp";
	private static final String TIME = "Time";

	/** Jumlah slot modul: Crafting, Furnace, Blast Furnace, Smoker, dan Uncrafting. */
	public static final int MODULES = 5;
	/**
	 * Slot modul versi lama (4 slot). Tas yang disimpan sebelum ada slot Uncrafting menaruh 9 slot furnace tepat setelah
	 * 4 slot ini, jadi urutan itu tidak boleh berubah. Slot modul ke-5 dan seterusnya ditaruh PALING AKHIR.
	 */
	public static final int LEGACY_MODULES = 4;
	public static final int FURNACES = 3;
	public static final int SMELT_SLOTS = FURNACES * 3;
	/**
	 * Slot modul samping (di kiri GUI): slot 0 = Bed Module, slot 1 = Tools Holder Module. Ditaruh PALING AKHIR agar data
	 * tas lama tetap utuh (tas lama hanya punya slot samping 0, indeks lainnya kosong).
	 */
	public static final int SIDE_MODULES = 2;
	/** Jumlah slot isi Tools Holder Module (tools, senjata, dan sejenisnya). Ditaruh setelah slot modul samping. */
	public static final int TOOL_SLOTS = 7;
	public static final int TOTAL_ITEMS = MODULES + SMELT_SLOTS + SIDE_MODULES + TOOL_SLOTS;
	public static final int TIMER_COUNT = FURNACES * 4;

	private BackpackModuleData() {
	}

	/** Indeks di {@link State#items} untuk slot modul ke-{@code cell} (0..MODULES-1). */
	public static int moduleIndex(int cell) {
		return cell < LEGACY_MODULES ? cell : LEGACY_MODULES + SMELT_SLOTS + (cell - LEGACY_MODULES);
	}

	/** Indeks di {@link State#items} untuk slot modul samping ke-{@code cell} (0..SIDE_MODULES-1), setelah semua slot lain. */
	public static int sideIndex(int cell) {
		return MODULES + SMELT_SLOTS + cell;
	}

	/** Indeks di {@link State#items} untuk slot isi Tools Holder ke-{@code cell} (0..TOOL_SLOTS-1), setelah slot modul samping. */
	public static int toolIndex(int cell) {
		return MODULES + SMELT_SLOTS + SIDE_MODULES + cell;
	}

	/** Indeks di {@link State#items} untuk slot furnace ke-{@code slot} (0..SMELT_SLOTS-1: furnace x input/bahan bakar/hasil). */
	public static int smeltIndex(int slot) {
		return LEGACY_MODULES + slot;
	}

	/** Isi data modul: item (4 modul lama, 9 slot furnace, lalu modul ke-5; lihat {@link #moduleIndex}/{@link #smeltIndex}), timer, XP tertunda, dan waktu simpan (-1 = belum ada). */
	public static final class State {
		public final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_ITEMS, ItemStack.EMPTY);
		public final int[] timers = new int[TIMER_COUNT];
		/** Apakah slot isi Tools Holder ditampilkan di GUI (pilihan pemain lewat tombol di bawah modulnya; bawaan: tampil). */
		public boolean toolsShown = true;
		public final float[] xp = new float[FURNACES];
		public long time = -1L;
	}

	public static State load(ItemStack backpack, HolderGetter.Provider lookup) {
		State state = new State();
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return state;
		}
		CompoundTag root = data.copyTag();
		CompoundTag tag = root.getCompound(KEY).orElse(null);
		if (tag == null) {
			return state;
		}
		tag.getCompound(INV).ifPresent(inventory -> ContainerHelper.loadAllItems(TagValueInput.create(ProblemReporter.DISCARDING, lookup, inventory), state.items));
		int[] timers = tag.getIntArray(TIMERS).orElse(new int[0]);
		for (int i = 0; i < Math.min(timers.length, state.timers.length); i++) {
			state.timers[i] = timers[i];
		}
		int[] xp = tag.getIntArray(XP).orElse(new int[0]);
		for (int i = 0; i < Math.min(xp.length, state.xp.length); i++) {
			state.xp[i] = Float.intBitsToFloat(xp[i]);
		}
		tag.getLong(TIME).ifPresent(time -> state.time = time);
		tag.getLong(TOOLS_SHOWN).ifPresent(shown -> state.toolsShown = shown != 0L);
		return state;
	}

	public static void save(ItemStack backpack, State state, HolderGetter.Provider lookup) {
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		CompoundTag root = data == null ? new CompoundTag() : data.copyTag();
		boolean empty = true;
		for (ItemStack stack : state.items) {
			if (!stack.isEmpty()) {
				empty = false;
				break;
			}
		}
		if (empty) {
			root.remove(KEY);
		} else {
			CompoundTag tag = new CompoundTag();
			TagValueOutput view = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, lookup);
			ContainerHelper.saveAllItems(view, state.items);
			CompoundTag inventory = view.buildResult();
			tag.put(INV, inventory);
			tag.putIntArray(TIMERS, state.timers.clone());
			int[] xp = new int[state.xp.length];
			for (int i = 0; i < xp.length; i++) {
				xp[i] = Float.floatToIntBits(state.xp[i]);
			}
			tag.putIntArray(XP, xp);
			tag.putLong(TIME, state.time);
			tag.putBoolean(TOOLS_SHOWN, state.toolsShown);
			root.put(KEY, tag);
		}
		if (root.isEmpty()) {
			backpack.remove(DataComponents.CUSTOM_DATA);
		} else {
			backpack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
		}
	}

	/** True bila ada item di slot modul / furnace (tas seperti ini tidak boleh di-uncraft karena isinya akan hilang). */
	public static boolean hasContents(ItemStack backpack) {
		CustomData data = backpack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return false;
		}
		CompoundTag root = data.copyTag();
		return root.getCompound(KEY)
				.flatMap(tag -> tag.getCompound(INV))
				.map(inventory -> inventory.getListOrEmpty("Items").size() > 0)
				.orElse(false);
	}
}
