package com.workshoputilities.screen;

import com.workshoputilities.ModBlocks;
import com.workshoputilities.ModEnchantments;
import com.workshoputilities.ModItems;
import com.workshoputilities.ModScreenHandlers;
import com.workshoputilities.backpack.BackpackTier;
import com.workshoputilities.upgrade.UpgradeTableLogic;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;

/**
 * Upgrade Table: 3 slot input (kiri atas = item / Backpack, kanan atas = enchanted book mod atau bahan Backpack,
 * bawah = Upgrade Tool) dan 1 slot output. Aturan upgrade ada di {@link UpgradeTableLogic}.
 *
 * Output hanyalah preview: input baru dipakai saat output diambil (klik biasa maupun shift-click).
 * Perilakunya mengikuti Anvil: hanya perubahan slot input yang memicu penghitungan ulang hasil.
 */
public class UpgradeTableScreenHandler extends PanelScreenHandler {
	/** Posisi slot (koordinat item di dalam GUI). Harus sama dengan texture GUI (tools/generate_upgrade_table_textures.py). */
	public static final int TARGET_X = 30;
	public static final int TARGET_Y = 22;
	public static final int MATERIAL_X = 74;
	public static final int MATERIAL_Y = 22;
	public static final int TOOL_X = 52;
	public static final int TOOL_Y = 50;
	public static final int OUTPUT_X = 138;
	public static final int OUTPUT_Y = 36;

	public static final int TARGET_SLOT = 0;
	public static final int MATERIAL_SLOT = 1;
	public static final int TOOL_SLOT = 2;
	private static final int OUTPUT_SLOT = 3;
	private static final int INV_START = 4;
	private static final int INV_END = 31;
	private static final int HOTBAR_END = 40;

	private final ContainerLevelAccess context;
	private final Player player;
	private final Container input;
	/** Output sengaja SimpleContainer biasa (tanpa markDirty khusus) supaya mengambil hasil tidak memicu hitung ulang di tengah klik. */
	private final Container output = new SimpleContainer(1);

	public UpgradeTableScreenHandler(int syncId, Inventory playerInventory) {
		this(syncId, playerInventory, ContainerLevelAccess.NULL);
	}

	public UpgradeTableScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
		super(ModScreenHandlers.UPGRADE_TABLE, syncId);
		this.context = context;
		this.player = playerInventory.player;
		this.input = new SimpleContainer(3) {
			@Override
			public void setChanged() {
				super.setChanged();
				UpgradeTableScreenHandler.this.slotsChanged(this);
			}
		};

		this.addSlot(new Slot(this.input, TARGET_SLOT, TARGET_X, TARGET_Y, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !stack.is(Items.ENCHANTED_BOOK) && !stack.is(ModItems.FUSED_ENCHANTED_BOOK)
						&& !stack.is(ModItems.UPGRADE_TOOL);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});
		this.addSlot(new Slot(this.input, MATERIAL_SLOT, MATERIAL_X, MATERIAL_Y, Slot.Section.SECOND_INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return isMaterial(stack);
			}
		});
		this.addSlot(new Slot(this.input, TOOL_SLOT, TOOL_X, TOOL_Y, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModItems.UPGRADE_TOOL);
			}
		});
		this.addSlot(new OutputSlot(this.output, 0, OUTPUT_X, OUTPUT_Y));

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

	/** Enchanted book buatan mod atau bahan upgrade Backpack (iron/gold ingot, diamond, netherite ingot). */
	private static boolean isMaterial(ItemStack stack) {
		if (!ModEnchantments.storedModEnchantments(stack).isEmpty()) {
			return true;
		}
		for (BackpackTier tier : BackpackTier.values()) {
			if (tier.upgradeMaterial() != null && stack.is(tier.upgradeMaterial())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void slotsChanged(Container inventory) {
		super.slotsChanged(inventory);
		if (inventory == this.input) {
			updateResult();
		}
	}

	private void updateResult() {
		if (this.player.level().isClientSide()) {
			return;
		}
		UpgradeTableLogic.Result result = UpgradeTableLogic.evaluate(
				this.input.getItem(TARGET_SLOT), this.input.getItem(MATERIAL_SLOT), this.input.getItem(TOOL_SLOT));
		this.output.setItem(0, result.status() == UpgradeTableLogic.Status.OK ? result.output().copy() : ItemStack.EMPTY);
		this.broadcastChanges();
	}

	/** Dipanggil saat pemain mengambil output: item, bahan, dan 1 Upgrade Tool terpakai. */
	private void onOutputTaken() {
		if (this.player.level().isClientSide()) {
			return;
		}
		UpgradeTableLogic.Result result = UpgradeTableLogic.evaluate(
				this.input.getItem(TARGET_SLOT), this.input.getItem(MATERIAL_SLOT), this.input.getItem(TOOL_SLOT));
		if (result.status() != UpgradeTableLogic.Status.OK) {
			return;
		}
		boolean enchanting = result.materialCost() == 1
				&& !ModEnchantments.storedModEnchantments(this.input.getItem(MATERIAL_SLOT)).isEmpty();
		this.input.getItem(TARGET_SLOT).shrink(1);
		this.input.getItem(MATERIAL_SLOT).shrink(result.materialCost());
		this.input.getItem(TOOL_SLOT).shrink(1);
		for (int i = 0; i < this.input.getContainerSize(); i++) {
			if (this.input.getItem(i).isEmpty()) {
				this.input.setItem(i, ItemStack.EMPTY);
			}
		}
		// Memicu hitung ulang hasil (bisa ada upgrade berikutnya bila bahan masih cukup).
		this.input.setChanged();
		this.context.execute((world, pos) -> {
			world.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F,
					world.getRandom().nextFloat() * 0.1F + 0.9F);
			if (enchanting) {
				world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6F,
						world.getRandom().nextFloat() * 0.1F + 1.1F);
			}
		});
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

		if (slotIndex == OUTPUT_SLOT) {
			if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
				return ItemStack.EMPTY;
			}
		} else if (slotIndex < OUTPUT_SLOT) {
			if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
				return ItemStack.EMPTY;
			}
		} else {
			boolean moved = false;
			if (this.slots.get(TOOL_SLOT).mayPlace(stack)) {
				moved = this.moveItemStackTo(stack, TOOL_SLOT, TOOL_SLOT + 1, false);
			} else if (this.slots.get(MATERIAL_SLOT).mayPlace(stack)) {
				moved = this.moveItemStackTo(stack, MATERIAL_SLOT, MATERIAL_SLOT + 1, false);
			}
			if (!moved && this.slots.get(TARGET_SLOT).mayPlace(stack)) {
				moved = this.moveItemStackTo(stack, TARGET_SLOT, TARGET_SLOT + 1, false);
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
		return stillValid(this.context, player, ModBlocks.UPGRADE_TABLE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) {
			// Output hanya preview, jadi hanya input yang dikembalikan.
			this.clearContainer(player, this.input);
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
			UpgradeTableScreenHandler.this.onOutputTaken();
			super.onTake(player, stack);
		}
	}
}
