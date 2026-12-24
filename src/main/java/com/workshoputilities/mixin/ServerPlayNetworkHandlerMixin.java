package com.workshoputilities.mixin;

import com.workshoputilities.backpack.BackpackSlotHolder;
import com.workshoputilities.backpack.WornBackpackSlot;
import com.workshoputilities.elytra.ElytraContext;
import com.workshoputilities.elytra.ElytraSlot;
import com.workshoputilities.elytra.ElytraSlotHolder;
import com.workshoputilities.item.BackpackItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elytra Slot (server): (1) saat client meminta mulai terbang (tekan lompat di udara), server mengecek elytra di slot dada.
 * Dibungkus supaya elytra di slot khusus ikut dipertimbangkan. Hanya aktif di thread server (paket diproses ulang
 * di thread utama; panggilan pertama dari thread jaringan tidak boleh membuka scope).
 * (2) Mode Creative (slot Elytra dan slot Backpack): perubahan isi inventory dikirim client lewat ServerboundSetCreativeModeSlotPacket, dan vanilla di
 * server HANYA menerima nomor slot 1..45. Slot khusus bernomor 46 dan 47, jadi dulu perubahannya ditolak diam-diam: client
 * mengira elytra sudah dilepas, server masih menyimpannya, sehingga saat masuk game lagi elytra muncul dobel.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPlayNetworkHandlerMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handlePlayerCommand", at = @At("HEAD"))
	private void workshop_utilities$commandEnter(ServerboundPlayerCommandPacket packet, CallbackInfo ci) {
		if (player != null && player.level().getServer().isSameThread()) {
			ElytraContext.enterGlide();
		}
	}

	@Inject(method = "handlePlayerCommand", at = @At("RETURN"))
	private void workshop_utilities$commandExit(ServerboundPlayerCommandPacket packet, CallbackInfo ci) {
		if (player != null && player.level().getServer().isSameThread()) {
			ElytraContext.exitGlide();
		}
	}

	/**
	 * Creative: terima perubahan slot Elytra dan slot Backpack dari client. Paket untuk slot lain tetap diproses vanilla.
	 * Isi paket divalidasi (kosong, atau satu item yang sesuai) supaya aturan slot sama dengan di mode Survival; bila
	 * ditolak, isi slot yang sebenarnya dikirim ulang ke client agar kedua sisi tidak berbeda.
	 */
	@Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$creativeExtraSlots(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
		// Panggilan pertama datang dari thread jaringan; vanilla menjadwalkannya ulang ke thread server.
		if (player == null || !player.level().getServer().isSameThread()) {
			return;
		}
		AbstractContainerMenu handler = player.inventoryMenu;
		int slotId = packet.slotNum();
		if (slotId < 0 || slotId >= handler.slots.size()) {
			return;
		}
		Slot slot = handler.slots.get(slotId);
		ItemStack incoming = packet.itemStack();
		boolean creative = player.gameMode.isCreative();
		if (slot instanceof ElytraSlot) {
			ci.cancel();
			ElytraSlotHolder holder = ElytraSlotHolder.of(player);
			boolean valid = creative
					&& (incoming.isEmpty() || (incoming.is(Items.ELYTRA) && incoming.getCount() <= 1));
			// setElytraSlot menyalin stack, jadi selalu tersinkron ke client (juga saat hanya "mengirim ulang").
			holder.workshop_utilities$setElytraSlot(valid ? incoming : holder.workshop_utilities$getElytraSlot());
			handler.broadcastChanges();
		} else if (slot instanceof WornBackpackSlot) {
			ci.cancel();
			BackpackSlotHolder holder = BackpackSlotHolder.of(player);
			boolean valid = creative
					&& (incoming.isEmpty() || (incoming.getItem() instanceof BackpackItem && incoming.getCount() <= 1));
			holder.workshop_utilities$setBackpackSlot(valid ? incoming : holder.workshop_utilities$getBackpackSlot());
			handler.broadcastChanges();
		}
	}
}
