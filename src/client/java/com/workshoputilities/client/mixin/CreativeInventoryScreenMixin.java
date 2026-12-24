package com.workshoputilities.client.mixin;

import com.workshoputilities.backpack.WornBackpackInventory;
import com.workshoputilities.backpack.WornBackpackSlot;
import com.workshoputilities.client.ExtraSlotRenderer;
import com.workshoputilities.elytra.ElytraSlot;
import com.workshoputilities.elytra.ElytraSlotInventory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Slot Backpack dan slot Elytra di inventory Creative (tab Survival Container). Layar Creative memakai ulang semua slot dari inventory
 * pemain dan menyusunnya sendiri; tanpa perlakuan khusus kedua slot jatuh menimpa slot hotbar. Di sini keduanya
 * dipindah ke kolom di kanan armor kanan (Backpack di atas, Elytra di bawah, seimbang dengan offhand di kiri),
 * lalu bingkai dan ikonnya digambar.
 * Klik pada slot diteruskan vanilla ke inventory pemain, jadi aturan slot (hanya Elytra, Curse of Binding) sama
 * dengan di inventory survival.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {
	@Shadow
	private static CreativeModeTab selectedTab;

	@Inject(method = "selectTab", at = @At("TAIL"))
	private void workshop_utilities$moveExtraSlots(CreativeModeTab group, CallbackInfo ci) {
		for (Slot slot : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots) {
			if (slot.container instanceof ElytraSlotInventory) {
				SlotAccessor accessor = (SlotAccessor) slot;
				accessor.workshop_utilities$setX(ElytraSlot.CREATIVE_X);
				accessor.workshop_utilities$setY(ElytraSlot.CREATIVE_Y);
			} else if (slot.container instanceof WornBackpackInventory) {
				SlotAccessor accessor = (SlotAccessor) slot;
				accessor.workshop_utilities$setX(WornBackpackSlot.CREATIVE_X);
				accessor.workshop_utilities$setY(WornBackpackSlot.CREATIVE_Y);
			}
		}
		// 26.4: SlotWidget dibangun dari posisi slot, jadi dibangun ulang setelah kedua slot dipindah.
		((HandledScreenAccessor) (AbstractContainerScreen<?>) (Object) this).workshop_utilities$updateSlotWidgets();
	}

	@Inject(method = "extractBackground", at = @At("TAIL"), require = 0)
	private void workshop_utilities$drawExtraSlots(GuiGraphicsExtractor context, CallbackInfo ci) {
		if (selectedTab == null || selectedTab.getType() != CreativeModeTab.Type.INVENTORY) {
			return;
		}
		HandledScreenAccessor screen = (HandledScreenAccessor) (AbstractContainerScreen<?>) (Object) this;
		ExtraSlotRenderer.drawAll(context, screen.workshop_utilities$getX(), screen.workshop_utilities$getY(), true);
	}
}
