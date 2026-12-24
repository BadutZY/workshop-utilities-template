package com.workshoputilities.elytra;

import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.Slot;

/** Slot Elytra di inventory pemain: hanya menerima Elytra, maksimal 1, dan terkunci oleh Curse of Binding. */
public class ElytraSlot extends Slot {
	/** Posisi item di layar inventory (koordinat relatif panel): tepat di atas slot offhand. */
	public static final int X = 77;
	public static final int Y = 44;

	/** Posisi di tab Survival Container pada layar Creative: di kanan kolom armor kanan, tepat di bawah slot Backpack. */
	public static final int CREATIVE_X = 127;
	public static final int CREATIVE_Y = 29;

	private final Player owner;

	public ElytraSlot(ElytraSlotInventory inventory, Player owner) {
		this(inventory, owner, X, Y);
	}

	/** Slot Elytra di posisi lain (dipakai panel equipment di Upgrade Table, Dis-Enchanting Table, dan Upgrade Enchanting Table). */
	public ElytraSlot(ElytraSlotInventory inventory, Player owner, int x, int y) {
		super(inventory, 0, x, y, Slot.Section.EQUIPMENT);
		this.owner = owner;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.is(Items.ELYTRA);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean mayPickup(Player player) {
		ItemStack stack = getItem();
		if (!stack.isEmpty() && !player.isCreative()
				&& EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
			return false;
		}
		return super.mayPickup(player);
	}
}
