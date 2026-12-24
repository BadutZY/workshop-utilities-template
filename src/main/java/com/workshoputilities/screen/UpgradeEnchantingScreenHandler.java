package com.workshoputilities.screen;

import com.workshoputilities.ModAdvancements;
import com.workshoputilities.ModBlocks;
import com.workshoputilities.ModEnchantments;
import com.workshoputilities.ModItems;
import com.workshoputilities.ModScreenHandlers;
import com.workshoputilities.block.UpgradeEnchantingTableBlock;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;

import java.util.Optional;

/**
 * Upgrade Enchanting Table: dua slot input (Upgrade Book di atas, Upgrade Enchanted di bawahnya), daftar pilihan
 * enchanted book, dan slot output.
 * Klik pilihan -> Upgrade Book dan Upgrade Enchanted terpakai dan enchanted book pilihan tersebut muncul di slot output.
 * Hanya berfungsi bila ada minimal {@link #REQUIRED_BOOKSHELVES} bookshelf di sekitar meja dan slot output kosong.
 * Setiap Upgrade Book yang dipakai juga memakan {@link #LEVEL_COST_PER_BOOK} level XP dari pemain (kecuali mode Creative).
 * Bila syarat belum terpenuhi (XP atau bookshelf kurang), pemain mendapat pemberitahuan di action bar.
 */
public class UpgradeEnchantingScreenHandler extends PanelScreenHandler {
	public static final int REQUIRED_BOOKSHELVES = 20;

	/** Biaya LEVEL XP untuk tiap Upgrade Book yang dipakai (15 level). Tidak berlaku di mode Creative. */
	public static final int LEVEL_COST_PER_BOOK = 15;

	/** Posisi slot (koordinat item di dalam GUI). Harus sama dengan konstanta di UpgradeEnchantingScreen dan texture GUI. */
	public static final int INPUT_X = 8;
	/** Dua slot input ditumpuk dan simetris terhadap garis tengah panel/slot output (y = 53): Book di atas, Upgrade Enchanted di bawah. */
	public static final int INPUT_Y = 34;
	public static final int MATERIAL_X = 8;
	public static final int MATERIAL_Y = 56;
	public static final int OUTPUT_X = 152;
	public static final int OUTPUT_Y = 45;
	/** GUI lebih tinggi dari biasa (184) supaya judul, panel, slot, dan inventory tidak berdesakan. */
	public static final int INVENTORY_Y = 102;
	public static final int HOTBAR_Y = 160;

	private static final int INPUT_SLOT = 0;
	private static final int OUTPUT_SLOT = 1;
	/** Slot Upgrade Enchanted (ditambahkan setelah output supaya indeks slot input/output lama tidak berubah). */
	public static final int MATERIAL_SLOT = 2;
	private static final int INV_START = 3;
	private static final int INV_END = 30;
	private static final int HOTBAR_END = 39;

	private final ContainerLevelAccess context;
	private final Container input;
	private final Container output;
	private final ContainerData properties = new SimpleContainerData(1);

	public UpgradeEnchantingScreenHandler(int syncId, Inventory playerInventory) {
		this(syncId, playerInventory, ContainerLevelAccess.NULL);
	}

	public UpgradeEnchantingScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
		super(ModScreenHandlers.UPGRADE_ENCHANTING, syncId);
		this.context = context;
		this.input = new SimpleContainer(2) {
			@Override
			public void setChanged() {
				super.setChanged();
				UpgradeEnchantingScreenHandler.this.slotsChanged(this);
			}
		};
		this.output = new SimpleContainer(1) {
			@Override
			public void setChanged() {
				super.setChanged();
				UpgradeEnchantingScreenHandler.this.slotsChanged(this);
			}
		};

		this.addSlot(new Slot(this.input, 0, INPUT_X, INPUT_Y, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModItems.UPGRADE_BOOK);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});
		this.addSlot(new Slot(this.output, 0, OUTPUT_X, OUTPUT_Y, Slot.Section.RESULT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		this.addSlot(new Slot(this.input, 1, MATERIAL_X, MATERIAL_Y, Slot.Section.SECOND_INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModItems.UPGRADE_ENCHANTED);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INVENTORY_Y + row * 18, Slot.Section.INVENTORY));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y, Slot.Section.HOTBAR));
		}
		// Panel tambahan di samping GUI (backpack + equipment); ditaruh paling akhir agar nomor slot di atas tidak bergeser.
		this.addPanelSlots(playerInventory, false);
		this.addDataSlots(this.properties);
		updateBookshelves();
	}

	/** Biaya level XP untuk Upgrade Book yang sedang ada di slot input. Creative selalu gratis (0). */
	public static int levelCostFor(Player player, ItemStack stack) {
		if (player.isCreative()) {
			return 0;
		}
		return LEVEL_COST_PER_BOOK * Math.max(1, stack.getCount());
	}

	/** Jumlah bookshelf yang terhubung ke meja (disinkronkan server -> client). */
	public int getBookshelves() {
		return this.properties.get(0);
	}

	private void updateBookshelves() {
		this.context.execute((world, pos) -> {
			if (!world.isClientSide()) {
				this.properties.set(0, UpgradeEnchantingTableBlock.countBookshelves(world, pos));
			}
		});
	}

	@Override
	public void broadcastChanges() {
		// Dihitung ulang tiap tick selama GUI terbuka, jadi menaruh/mengambil bookshelf langsung terasa.
		updateBookshelves();
		super.broadcastChanges();
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id < 0 || id >= ModEnchantments.UPGRADE_OPTIONS.size()) {
			return false;
		}
		ItemStack stack = this.input.getItem(0);
		if (!stack.is(ModItems.UPGRADE_BOOK) || !this.output.getItem(0).isEmpty()) {
			return false;
		}
		if (!this.input.getItem(1).is(ModItems.UPGRADE_ENCHANTED)) {
			if (!player.level().isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.workshop_utilities.need_upgrade_enchanted")
						.withColor(0xFF5555));
			}
			return false;
		}
		updateBookshelves();
		if (getBookshelves() < REQUIRED_BOOKSHELVES) {
			if (!player.level().isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.workshop_utilities.bookshelves_not_enough",
						getBookshelves(), REQUIRED_BOOKSHELVES).withColor(0xFF5555));
			}
			return false;
		}
		// Di Creative biaya = 0: tidak ada pengecekan maupun pengurangan XP. Mode lain tetap membayar level XP.
		int levelCost = levelCostFor(player, stack);
		if (player.experienceLevel < levelCost) {
			if (!player.level().isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.workshop_utilities.xp_not_enough",
						levelCost, player.experienceLevel).withColor(0xFF5555));
			}
			return false;
		}
		if (player.level().isClientSide()) {
			return true;
		}

		ResourceKey<Enchantment> key = ModEnchantments.UPGRADE_OPTIONS.get(id);
		Optional<Holder.Reference<Enchantment>> entry =
				player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key);
		if (entry.isEmpty()) {
			return false;
		}

		// Bayar 15 level XP per Upgrade Book (sinkronisasi ke client ditangani vanilla), lalu Upgrade Book dan
		// Upgrade Enchanted terpakai dan hasilnya muncul di slot output. Creative tidak membayar apa pun.
		if (levelCost > 0) {
			player.giveExperienceLevels(-levelCost);
			player.sendOverlayMessage(Component.translatable("message.workshop_utilities.xp_spent", levelCost));
		}
		this.input.setItem(0, ItemStack.EMPTY);
		this.input.setItem(1, ItemStack.EMPTY);
		this.output.setItem(0, ModEnchantments.createBook(entry.get()));
		ModAdvancements.grant(player, "library_visit");
		this.input.setChanged();
		this.output.setChanged();
		this.context.execute((world, pos) -> world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE,
				SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.1F + 0.9F));
		this.broadcastChanges();
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		// Slot equipment (armor, tangan kiri, Elytra): shift-click mengembalikan ke inventory seperti vanilla.
		ItemStack equipMoved = this.quickMoveEquipment(player, slotIndex, INV_START, HOTBAR_END);
		if (equipMoved != null) {
			return equipMoved;
		}
		Slot slot = this.slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (slotIndex == INPUT_SLOT || slotIndex == OUTPUT_SLOT || slotIndex == MATERIAL_SLOT) {
			if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.is(ModItems.UPGRADE_BOOK)) {
			if (!this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.is(ModItems.UPGRADE_ENCHANTED)) {
			if (!this.moveItemStackTo(stack, MATERIAL_SLOT, MATERIAL_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (slotIndex < INV_END) {
			if (!this.moveItemStackTo(stack, INV_END, HOTBAR_END, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, INV_START, INV_END, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		if (stack.getCount() == original.getCount()) {
			return ItemStack.EMPTY;
		}
		slot.onTake(player, stack);
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.context, player, ModBlocks.UPGRADE_ENCHANTING_TABLE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.input);
			this.clearContainer(player, this.output);
		}
	}
}