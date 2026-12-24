package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Anvil: enchantment buatan mod tidak boleh dipindah lewat Anvil, dan hasil anvil yang ber-Infinite Durability
 * langsung dikembalikan ke durability penuh. (Upgrade Book kini dibuat di crafting table, bukan di Anvil.)
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilScreenHandlerMixin {
	@Shadow
	private int repairItemCountCost;

	@Shadow
	@Final
	private DataSlot cost;

	/**
	 * Setelah anvil selesai menghitung hasil: bila item kanan (enchanted book atau item ber-enchant) membawa
	 * enchantment buatan mod yang belum dimiliki item kiri, hasil dikosongkan sehingga anvil menampilkan "X".
	 * Enchantment buatan mod hanya bisa dipasang lewat Upgrade Table. Berlaku juga di Creative.
	 * Selain itu, hasil anvil yang ter-enchant Infinite Durability langsung penuh durability-nya.
	 */
	@Inject(method = "createResult", at = @At("RETURN"))
	private void workshop_utilities$validateAndRestore(CallbackInfo ci) {
		AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
		ItemStack left = self.getSlot(0).getItem();
		ItemStack right = self.getSlot(1).getItem();
		if (!self.getSlot(2).getItem().isEmpty() && ModEnchantments.wouldTransferModEnchantment(left, right)) {
			self.getSlot(2).set(ItemStack.EMPTY);
			this.cost.set(0);
			this.repairItemCountCost = 0;
			self.broadcastChanges();
			return;
		}
		ModEnchantments.restoreIfInfinite(self.getSlot(2).getItem());
	}
}
