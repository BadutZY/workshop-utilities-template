package com.workshoputilities.client.mixin;

import com.workshoputilities.client.PanelController;
import com.workshoputilities.client.PanelScreenAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Menggambar panel Backpack untuk GUI block vanilla (Crafting Table, Furnace, Anvil, Smithing Table, Grindstone, Stonecutter,
 * Loom, Cartography Table, Enchanting Table, Brewing Stand, Crafter, Dispenser / Dropper, Hopper, Chest / Barrel, Shulker Box,
 * jendela trading Villager, dan Beacon): sesudah latar gelap / blur milik Minecraft, tetapi sebelum texture GUI utama, supaya
 * sambungan panel tertutup rapi (sama seperti GUI block mod ini).
 *
 * Sejak 26.1 method extractBackground di GUI vanilla memanggil super.extractBackground (latar gelap) lebih dulu, baru menggambar
 * texture GUI-nya. Menyisipkan panel di awal extractBackground milik GUI vanilla membuat panel tergambar SEBELUM latar gelap
 * sehingga terlihat hitam. Karena itu panel digambar di akhir Screen.extractBackground, yaitu tepat setelah latar gelap itu.
 * Hanya GUI yang punya PanelController (lihat HandledScreenPanelMixin) yang terpengaruh.
 */
@Mixin(Screen.class)
public abstract class VanillaScreenBackgroundMixin {
	@Inject(method = "extractBackground", at = @At("RETURN"), require = 0)
	private void workshop_utilities$drawPanels(GuiGraphicsExtractor context, CallbackInfo ci) {
		if ((Object) this instanceof PanelScreenAccess access) {
			PanelController controller = access.workshop_utilities$getPanelController();
			if (controller != null) {
				controller.draw(context);
			}
		}
	}
}
