package com.workshoputilities.screen;

import com.workshoputilities.ModAdvancements;
import com.workshoputilities.ModBlocks;
import com.workshoputilities.ModEnchantments;
import com.workshoputilities.ModScreenHandlers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;

import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Dis-Enchanting Table.
 * Input: slot 0 = item ter-enchant, slot 1 = book (opsional).
 * Output: slot 2 = item tanpa enchantment, slot 3 = enchanted book berisi SEMUA enchantment item tersebut.
 *
 * Pemain mendapat LEVEL XP kembali sesuai enchantment pada item (lihat {@link #calculateLevels}).
 * Level diberikan sekali, saat output pertama kali diambil. Di mode Creative tidak ada level XP yang diberikan.
 *
 * Seperti Uncrafting Table, output awalnya preview. Mengambil salah satu output akan mengonsumsi
 * 1 item (dan 1 book bila ada), sedangkan output lainnya tetap bisa diambil.
 */
public class DisenchantingScreenHandler extends PanelScreenHandler {
	private static final int OUT_ITEM = 2;
	private static final int OUT_BOOK = 3;
	private static final int INV_START = 4;
	private static final int INV_END = 31;
	private static final int HOTBAR_END = 40;

	/** Pembagi level: total "min power" semua enchantment dibagi nilai ini (dibulatkan ke atas) = level XP yang didapat. */
	private static final double LEVEL_DIVISOR = 5.0;

	private final ContainerLevelAccess context;
	private final Player player;
	private final Container input;
	private final Container output = new SimpleContainer(2);

	private boolean committed = false;
	private boolean suppress = false;
	private boolean previewBook = false;
	private long lastSoundTime = -1;

	public DisenchantingScreenHandler(int syncId, Inventory playerInventory) {
		this(syncId, playerInventory, ContainerLevelAccess.NULL);
	}

	public DisenchantingScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
		super(ModScreenHandlers.DISENCHANTING, syncId);
		this.context = context;
		this.player = playerInventory.player;
		this.input = new SimpleContainer(2) {
			@Override
			public void setChanged() {
				super.setChanged();
				DisenchantingScreenHandler.this.slotsChanged(this);
			}
		};

		this.addSlot(new Slot(this.input, 0, 36, 22, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
			}
		});
		this.addSlot(new Slot(this.input, 1, 36, 48, Slot.Section.SECOND_INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.BOOK);
			}
		});
		this.addSlot(new OutputSlot(this.output, 0, 122, 22));
		this.addSlot(new OutputSlot(this.output, 1, 122, 48));

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
		}
		// Panel tambahan di samping GUI (backpack + equipment); ditaruh paling akhir agar nomor slot di atas tidak bergeser.
		this.addPanelSlots(playerInventory, true);
	}

	/**
	 * Menghitung LEVEL XP yang didapat dari membuang semua enchantment pada item.
	 * Tiap enchantment (kecuali curse) dihitung dari min power pada levelnya (nilai yang sama dengan Grindstone),
	 * jadi enchantment yang lebih tinggi/langka memberi level lebih banyak. Totalnya dibagi {@link #LEVEL_DIVISOR}
	 * dan dibulatkan ke atas (contoh: Infinite Durability = 5 level, Sharpness V = 9 level).
	 * Deterministik (tanpa random) sehingga client menampilkan angka yang sama dengan server.
	 */
	public static int calculateLevels(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		ItemEnchantments enchantments =
				stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		int total = 0;
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
			Holder<Enchantment> enchantment = entry.getKey();
			if (enchantment.is(EnchantmentTags.CURSE)) {
				continue;
			}
			total += enchantment.value().getMinCost(entry.getIntValue());
		}
		if (total <= 0) {
			return 0;
		}
		return (int) Math.ceil(total / LEVEL_DIVISOR);
	}

	@Override
	public void slotsChanged(Container inventory) {
		super.slotsChanged(inventory);
		if (!this.suppress) {
			refresh();
		}
	}

	private boolean outputsEmpty() {
		return this.output.getItem(0).isEmpty() && this.output.getItem(1).isEmpty();
	}

	private void refresh() {
		if (this.player.level().isClientSide()) {
			return;
		}
		if (this.committed) {
			if (!outputsEmpty()) {
				return;
			}
			this.committed = false;
		}
		this.output.setItem(0, ItemStack.EMPTY);
		this.output.setItem(1, ItemStack.EMPTY);
		this.previewBook = false;

		ItemStack item = this.input.getItem(0);
		if (item.isEmpty()) {
			return;
		}
		ItemEnchantments enchantments =
				item.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		if (enchantments.isEmpty()) {
			return;
		}

		ItemStack clean = item.copyWithCount(1);
		clean.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		this.output.setItem(0, clean);

		ItemStack book = this.input.getItem(1);
		if (!book.isEmpty() && book.is(Items.BOOK)) {
			// Satu book menampung semua enchantment sekaligus. Bila campuran vanilla + mod, hasilnya Fused Enchanted Book
			// (item khusus) supaya Upgrade Table memasang semuanya dan enchantment vanilla tidak hilang.
			this.output.setItem(1, ModEnchantments.createDisenchantBook(enchantments));
			this.previewBook = true;
		}
	}

	/** Suara grindstone vanilla saat output diambil. Satu suara per tick agar shift-click (2 output sekaligus) tidak dobel. */
	private void playGrindstoneSound() {
		long now = this.player.level().getGameTime();
		if (now == this.lastSoundTime) {
			return;
		}
		this.lastSoundTime = now;
		this.context.execute((world, pos) -> world.playSound(null, pos, SoundEvents.GRINDSTONE_USE,
				SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.1F + 0.9F));
	}

	/** Menambah level XP pemain langsung (disinkronkan ke client oleh vanilla), disertai suara dan pesan action bar. */
	private void giveLevels(int levels) {
		if (levels <= 0 || this.player.isCreative()) {
			return;
		}
		this.player.giveExperienceLevels(levels);
		this.player.level().playSound(null, this.player.getX(), this.player.getY(), this.player.getZ(),
				SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F);
		this.player.sendOverlayMessage(Component.translatable("message.workshop_utilities.xp_gained", levels));
	}

	private void onOutputTaken() {
		if (this.player.level().isClientSide()) {
			return;
		}
		playGrindstoneSound();
		if (!this.committed) {
			this.suppress = true;
			ItemStack item = this.input.getItem(0);
			// Level dihitung dari item sebelum dikurangi, lalu diberikan sekali per proses dis-enchant.
			giveLevels(calculateLevels(item));
			item.shrink(1);
			if (item.isEmpty()) {
				this.input.setItem(0, ItemStack.EMPTY);
			}
			if (this.previewBook) {
				ItemStack book = this.input.getItem(1);
				book.shrink(1);
				if (book.isEmpty()) {
					this.input.setItem(1, ItemStack.EMPTY);
				}
			}
			this.suppress = false;
			this.committed = true;
			this.previewBook = false;
			ModAdvancements.grant(this.player, "disenchant_item");
		}
		if (outputsEmpty()) {
			this.committed = false;
			refresh();
		}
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

		if (slotIndex == OUT_ITEM || slotIndex == OUT_BOOK) {
			List<Integer> targets = new ArrayList<>();
			for (int i = OUT_ITEM; i <= OUT_BOOK; i++) {
				if (this.slots.get(i).hasItem()) {
					targets.add(i);
				}
			}
			ItemStack moved = ItemStack.EMPTY;
			for (int i : targets) {
				Slot s = this.slots.get(i);
				ItemStack st = s.getItem();
				if (st.isEmpty()) {
					continue;
				}
				ItemStack before = st.copy();
				if (!this.moveItemStackTo(st, INV_START, HOTBAR_END, true)) {
					continue;
				}
				if (st.isEmpty()) {
					s.set(ItemStack.EMPTY);
				} else {
					s.setChanged();
				}
				s.onTake(player, before);
				if (moved.isEmpty()) {
					moved = before;
				}
			}
			return moved;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		if (slotIndex < 2) {
			if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}
		} else {
			boolean moved = false;
			if (this.slots.get(0).mayPlace(stack)) {
				moved = this.moveItemStackTo(stack, 0, 1, false);
			}
			if (!moved && this.slots.get(1).mayPlace(stack)) {
				moved = this.moveItemStackTo(stack, 1, 2, false);
			}
			if (!moved) {
				if (slotIndex < INV_END) {
					if (!this.moveItemStackTo(stack, INV_END, HOTBAR_END, false)) {
						return ItemStack.EMPTY;
					}
				} else if (!this.moveItemStackTo(stack, INV_START, INV_END, false)) {
					return ItemStack.EMPTY;
				}
			}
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
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
		return !(slot instanceof OutputSlot);
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.context, player, ModBlocks.DISENCHANTING_TABLE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.input);
			if (this.committed) {
				this.clearContainer(player, this.output);
			}
		}
	}

	private class OutputSlot extends Slot {
		OutputSlot(Container inventory, int index, int x, int y) {
			super(inventory, index, x, y, Slot.Section.RESULT);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}

		@Override
		public void onTake(Player player, ItemStack stack) {
			DisenchantingScreenHandler.this.onOutputTaken();
			super.onTake(player, stack);
		}
	}
}