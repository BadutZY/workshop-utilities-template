package com.workshoputilities.mixin;

import net.minecraft.util.Prediction;
import com.workshoputilities.backpack.BackpackSlotData;
import com.workshoputilities.backpack.BackpackSlotHolder;
import com.workshoputilities.item.BackpackItem;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Slot Backpack khusus (terpisah dari slot chestplate dan slot Elytra): penyimpanan (data tersinkron + NBT),
 * drop saat mati, dan migrasi tas lama yang dulu dipakai di slot chestplate.
 */
@Mixin(Player.class)
public abstract class PlayerBackpackSlotMixin implements BackpackSlotHolder {
	private static final String NBT_KEY = "UncraftBackpackSlot";
	private static final int CHEST_INVENTORY_SLOT = 38;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void workshop_utilities$registerBackpackData(CallbackInfo ci) {
		BackpackSlotData.register();
	}

	@Inject(method = "defineSynchedData", at = @At("TAIL"))
	private void workshop_utilities$initBackpackData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(BackpackSlotData.BACKPACK, ItemStack.EMPTY);
	}

	@Override
	public ItemStack workshop_utilities$getBackpackSlot() {
		return ((Player) (Object) this).getEntityData().get(BackpackSlotData.BACKPACK);
	}

	@Override
	public void workshop_utilities$setBackpackSlot(ItemStack stack) {
		// Selalu disalin: objek baru membuat SynchedEntityData menganggap data berubah dan mengirimnya ke client.
		ItemStack copy = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
		((Player) (Object) this).getEntityData().set(BackpackSlotData.BACKPACK, copy);
	}

	@Override
	public void workshop_utilities$syncBackpackSlot() {
		ItemStack current = workshop_utilities$getBackpackSlot();
		workshop_utilities$setBackpackSlot(current.isEmpty() ? ItemStack.EMPTY : current);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void workshop_utilities$writeBackpack(ValueOutput view, CallbackInfo ci) {
		ItemStack stack = workshop_utilities$getBackpackSlot();
		if (!stack.isEmpty()) {
			view.store(NBT_KEY, ItemStack.CODEC, stack);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void workshop_utilities$readBackpack(ValueInput view, CallbackInfo ci) {
		Player self = (Player) (Object) this;
		view.read(NBT_KEY, ItemStack.CODEC).ifPresent(this::workshop_utilities$setBackpackSlot);
		// Migrasi: versi lama memakai slot chestplate untuk tas. Pindahkan ke slot Backpack bila masih kosong
		// (bila sudah terisi, tas tetap di slot dada sebagai item biasa dan bisa diambil pemain).
		// Sejak 1.21.5 armor tidak lagi berupa list di Inventory (equipment ada di EntityEquipment). Slot dada punya nomor
		// tetap 38 di inventory pemain (0-35 utama, 36 sepatu, 37 celana, 38 dada, 39 helm, 40 offhand); setStack tidak memicu efek equip.
		Inventory inventory = self.getInventory();
		ItemStack chest = inventory.getItem(CHEST_INVENTORY_SLOT);
		if (chest.getItem() instanceof BackpackItem && workshop_utilities$getBackpackSlot().isEmpty()) {
			workshop_utilities$setBackpackSlot(chest);
			inventory.setItem(CHEST_INVENTORY_SLOT, ItemStack.EMPTY);
		}
	}

	/** Mati tanpa keepInventory: tas di slot khusus ikut jatuh (kecuali terkena Curse of Vanishing). */
	@Inject(method = "dropEquipment", at = @At("TAIL"))
	private void workshop_utilities$dropBackpack(CallbackInfo ci) {
		Player self = (Player) (Object) this;
		if (!(self.level() instanceof ServerLevel serverWorld) || serverWorld.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}
		ItemStack stack = workshop_utilities$getBackpackSlot();
		if (!stack.isEmpty()) {
			if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
				self.drop(stack.copy(), true, Prediction.SERVER_ONLY);
			}
			workshop_utilities$setBackpackSlot(ItemStack.EMPTY);
		}
	}
}
