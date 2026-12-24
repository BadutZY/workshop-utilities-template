package com.workshoputilities.elytra;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Container satu slot yang membungkus slot Elytra milik pemain, dipakai oleh {@link ElytraSlot}. */
public class ElytraSlotInventory implements Container {
	private final Player player;

	public ElytraSlotInventory(Player player) {
		this.player = player;
	}

	private ElytraSlotHolder holder() {
		return ElytraSlotHolder.of(player);
	}

	@Override
	public int getContainerSize() {
		return 1;
	}

	@Override
	public boolean isEmpty() {
		return holder().workshop_utilities$getElytraSlot().isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return holder().workshop_utilities$getElytraSlot();
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack current = holder().workshop_utilities$getElytraSlot();
		if (current.isEmpty() || amount <= 0) {
			return ItemStack.EMPTY;
		}
		ItemStack taken = current.split(amount);
		holder().workshop_utilities$setElytraSlot(current.isEmpty() ? ItemStack.EMPTY : current);
		return taken;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack current = holder().workshop_utilities$getElytraSlot();
		holder().workshop_utilities$setElytraSlot(ItemStack.EMPTY);
		return current;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		holder().workshop_utilities$setElytraSlot(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public void setChanged() {
		holder().workshop_utilities$syncElytraSlot();
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		holder().workshop_utilities$setElytraSlot(ItemStack.EMPTY);
	}
}
