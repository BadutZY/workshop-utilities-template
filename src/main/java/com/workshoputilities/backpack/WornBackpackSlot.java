package com.workshoputilities.backpack;

import com.workshoputilities.item.BackpackItem;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;

/** Slot Backpack di inventory pemain: hanya menerima Backpack, maksimal 1, dan terkunci oleh Curse of Binding. */
public class WornBackpackSlot extends Slot {
	/** Posisi item di inventory survival (koordinat relatif panel): kolom kanan model pemain, di atas slot Elytra. */
	public static final int X = 77;
	public static final int Y = 26;

	/** Posisi di tab Survival Container pada layar Creative: kolom kanan, tepat di atas slot Elytra. */
	public static final int CREATIVE_X = 127;
	public static final int CREATIVE_Y = 11;

	public WornBackpackSlot(WornBackpackInventory inventory) {
		super(inventory, 0, X, Y, Slot.Section.EQUIPMENT);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.getItem() instanceof BackpackItem;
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
