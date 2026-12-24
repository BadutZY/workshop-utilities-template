package com.workshoputilities.client.mixin;

import com.workshoputilities.backpack.WornBackpackInventory;
import com.workshoputilities.backpack.WornBackpackSlot;
import com.workshoputilities.elytra.ElytraSlot;
import com.workshoputilities.elytra.ElytraSlotInventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Layar Creative membungkus setiap slot inventory pemain dengan SlotWrapper dan menghitung posisinya sendiri berdasarkan nomor slot.
 * Slot Elytra dan Backpack (nomor di luar slot vanilla) jatuh menimpa hotbar. Sejak 26.4 slot dibuatkan SlotWidget dari posisi
 * saat wrapper dibuat, jadi posisi slot khusus harus benar SEJAK wrapper dibuat, bukan digeser sesudahnya
 * (lihat juga {@link CreativeInventoryScreenMixin}).
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public abstract class CreativeSlotWrapperMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void workshop_utilities$placeExtraSlot(CallbackInfo ci) {
        Slot self = (Slot) (Object) this;
        SlotAccessor accessor = (SlotAccessor) self;
        if (self.container instanceof ElytraSlotInventory) {
            accessor.workshop_utilities$setX(ElytraSlot.CREATIVE_X);
            accessor.workshop_utilities$setY(ElytraSlot.CREATIVE_Y);
        } else if (self.container instanceof WornBackpackInventory) {
            accessor.workshop_utilities$setX(WornBackpackSlot.CREATIVE_X);
            accessor.workshop_utilities$setY(WornBackpackSlot.CREATIVE_Y);
        }
    }
}