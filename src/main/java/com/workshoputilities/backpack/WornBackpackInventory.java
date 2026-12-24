package com.workshoputilities.backpack;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Container satu slot yang membungkus slot Backpack milik pemain, dipakai oleh {@link WornBackpackSlot}. */
public class WornBackpackInventory implements Container {
	private final Player player;

	public WornBackpackInventory(Player player) {
		this.player = player;
	}

	private BackpackSlotHolder holder() {
		return BackpackSlotHolder.of(player);
	}

	@Override
	public int getContainerSize() {
		return 1;
	}

	@Override
	public boolean isEmpty() {
		return holder().workshop_utilities$getBackpackSlot().isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return holder().workshop_utilities$getBackpackSlot();
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack current = holder().workshop_utilities$getBackpackSlot();
		if (current.isEmpty() || amount <= 0) {
			return ItemStack.EMPTY;
		}
		ItemStack taken = current.split(amount);
		holder().workshop_utilities$setBackpackSlot(current.isEmpty() ? ItemStack.EMPTY : current);
		return taken;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack current = holder().workshop_utilities$getBackpackSlot();
		holder().workshop_utilities$setBackpackSlot(ItemStack.EMPTY);
		return current;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		holder().workshop_utilities$setBackpackSlot(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public void setChanged() {
		// Perubahan isi tas disinkronkan oleh BackpackScreenHandler; slot ini tidak perlu berbuat apa-apa.
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		holder().workshop_utilities$setBackpackSlot(ItemStack.EMPTY);
	}
}
