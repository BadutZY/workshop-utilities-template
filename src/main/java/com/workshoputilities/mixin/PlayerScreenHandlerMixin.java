package com.workshoputilities.mixin;

import com.workshoputilities.backpack.WornBackpackInventory;
import com.workshoputilities.backpack.WornBackpackSlot;
import com.workshoputilities.elytra.ElytraSlot;
import com.workshoputilities.elytra.ElytraSlotInventory;
import com.workshoputilities.item.BackpackItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Menambah slot Elytra dan slot Backpack di inventory pemain. Keduanya ditaruh setelah offhand (indeks 46 dan 47)
 * supaya nomor slot vanilla tidak bergeser. Shift-click: Elytra / Backpack dari inventory masuk ke slotnya bila
 * kosong; dari slot khusus kembali ke inventory.
 */
@Mixin(InventoryMenu.class)
public abstract class PlayerScreenHandlerMixin extends AbstractContainerMenu {
	protected PlayerScreenHandlerMixin(MenuType<?> type, int syncId) {
		super(type, syncId);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void workshop_utilities$addExtraSlots(Inventory inventory, boolean onServer, Player owner, CallbackInfo ci) {
		this.addSlot(new ElytraSlot(new ElytraSlotInventory(owner), owner));
		this.addSlot(new WornBackpackSlot(new WornBackpackInventory(owner)));
	}

	private int workshop_utilities$indexOf(Class<? extends Slot> type) {
		for (int i = this.slots.size() - 1; i >= 0; i--) {
			if (type.isInstance(this.slots.get(i))) {
				return i;
			}
		}
		return -1;
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$quickMoveExtra(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
		if (slotIndex < 0 || slotIndex >= this.slots.size()) {
			return;
		}
		Slot slot = this.slots.get(slotIndex);
		if (!slot.hasItem()) {
			return;
		}
		ItemStack stack = slot.getItem();
		if (slot instanceof ElytraSlot || slot instanceof WornBackpackSlot) {
			// Dari slot khusus kembali ke inventory (9..44), dengan fallback ke offhand dihindari.
			ItemStack copy = stack.copy();
			if (!this.moveItemStackTo(stack, 9, 45, false)) {
				cir.setReturnValue(ItemStack.EMPTY);
				return;
			}
			slot.set(stack.isEmpty() ? ItemStack.EMPTY : stack);
			cir.setReturnValue(copy);
			return;
		}
		if (slotIndex < 9 || slotIndex > 45) {
			return;
		}
		int target = -1;
		if (stack.is(Items.ELYTRA)) {
			target = workshop_utilities$indexOf(ElytraSlot.class);
		} else if (stack.getItem() instanceof BackpackItem) {
			target = workshop_utilities$indexOf(WornBackpackSlot.class);
		}
		if (target < 0 || this.slots.get(target).hasItem()) {
			return;
		}
		ItemStack copy = stack.copy();
		if (this.moveItemStackTo(stack, target, target + 1, false)) {
			slot.set(stack.isEmpty() ? ItemStack.EMPTY : stack);
			cir.setReturnValue(copy);
		}
	}
}
