package com.workshoputilities.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.Mutable;

/** Akses posisi panel (x, y) layar bertipe AbstractContainerScreen. */
@Mixin(AbstractContainerScreen.class)
public interface HandledScreenAccessor {
	@Accessor("leftPos")
	int workshop_utilities$getX();

	@Accessor("leftPos")
	void workshop_utilities$setX(int x);

	@Accessor("topPos")
	int workshop_utilities$getY();

	@Accessor("imageWidth")
	int workshop_utilities$getBackgroundWidth();

	@Accessor("imageHeight")
	int workshop_utilities$getBackgroundHeight();

	/** imageWidth/imageHeight bersifat final di 26.1; layar tas mengubah ukurannya secara dinamis. */
	@Mutable
	@Accessor("imageWidth")
	void workshop_utilities$setImageWidth(int width);

	@Mutable
	@Accessor("imageHeight")
	void workshop_utilities$setImageHeight(int height);

	/** 26.4: SlotWidget dibangun dari posisi slot; panggil setelah slot digeser supaya hover/klik mengikuti posisi baru. */
	@Invoker("updateSlotWidgets")
	void workshop_utilities$updateSlotWidgets();
}
