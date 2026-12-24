package com.workshoputilities.mixin;

import com.workshoputilities.screen.PanelSupport;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Memberi panel Backpack (+ Tools Holder) ke GUI block vanilla yang memakai item dari luar: Crafting Table, Furnace,
 * Blast Furnace, Smoker, Anvil, Smithing Table, Grindstone, Stonecutter, Loom, Cartography Table, Enchanting Table,
 * Brewing Stand, Crafter, serta block penyimpanan: Dispenser, Dropper ({@link Generic3x3ContainerScreenHandler}), Hopper dan
 * Minecart Hopper ({@link HopperScreenHandler}), Chest, Trapped Chest, Double Chest, Minecart Chest, dan Barrel
 * ({@link GenericContainerScreenHandler}), Shulker Box ({@link ShulkerBoxScreenHandler}), jendela trading Villager / Wandering Trader
 * ({@link MerchantScreenHandler}), dan Beacon ({@link BeaconScreenHandler}). Block yang fungsi utamanya soal armor / tool / senjata (Anvil, Smithing Table, Grindstone, Enchanting
 * Table) juga mendapat panel equipment. Crafter ikut mendapat panel supaya semua block utility vanilla konsisten. Slot ditambahkan di akhir constructor, jadi nomor slot vanilla tidak bergeser.
 * Constructor yang saling memanggil ({@code this(...)}) aman: pemasangan kedua dilewati.
 */
@Mixin({CraftingMenu.class, AbstractFurnaceMenu.class, ItemCombinerMenu.class,
		GrindstoneMenu.class, StonecutterMenu.class, LoomMenu.class,
		CartographyTableMenu.class, EnchantmentMenu.class, BrewingStandMenu.class,
		CrafterMenu.class, DispenserMenu.class, HopperMenu.class,
		ChestMenu.class, ShulkerBoxMenu.class, MerchantMenu.class,
		BeaconMenu.class})
public abstract class VanillaHandlerPanelMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void workshop_utilities$attachPanel(CallbackInfo ci) {
		AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
		boolean equipment = PanelSupport.vanillaHasEquipment(self);
		PanelSupport.attachVanilla(self, equipment);
	}
}
