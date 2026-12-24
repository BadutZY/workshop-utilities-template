package com.workshoputilities.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Membuka method protected ScreenHandler (addSlot, addProperties, insertItem) untuk {@link com.workshoputilities.screen.PanelSupport}. */
@Mixin(AbstractContainerMenu.class)
public interface ScreenHandlerInvoker {
	@Invoker("addSlot")
	Slot workshop_utilities$addSlot(Slot slot);

	@Invoker("addDataSlots")
	void workshop_utilities$addProperties(ContainerData delegate);

	@Invoker("moveItemStackTo")
	boolean workshop_utilities$insertItem(ItemStack stack, int startIndex, int endIndex, boolean fromLast);
}
