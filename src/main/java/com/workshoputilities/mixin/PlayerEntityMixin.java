package com.workshoputilities.mixin;

import net.minecraft.util.Prediction;
import com.workshoputilities.UnlimitedScope;
import com.workshoputilities.elytra.ElytraContext;
import com.workshoputilities.elytra.ElytraSlotData;
import com.workshoputilities.elytra.ElytraSlotHolder;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1) Unlimited: interaksi item dengan entity (memberi makan/menjinakkan hewan, lead, item frame, allay, mooshroom, dll)
 * mengurangi stack di Entity.interact, di luar ItemStack.useOnEntity. Dibungkus di sini agar ikut dibatalkan.
 * 2) Elytra Slot: penyimpanan (data tersinkron + NBT), drop saat mati, dan getEquippedStack(CHEST) yang
 * mempertimbangkan slot Elytra selama pengecekan terbang / render elytra.
 */
@Mixin(Player.class)
public abstract class PlayerEntityMixin implements ElytraSlotHolder {
	private int workshop_utilities$lastElytraDamage = -1;

	@Inject(method = "interactOn", at = @At("HEAD"))
	private void workshop_utilities$interactEnter(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.enter();
	}

	@Inject(method = "interactOn", at = @At("RETURN"))
	private void workshop_utilities$interactExit(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.exit();
	}

	// ---- Elytra Slot ----

	/** Mendaftarkan data slot Elytra tepat setelah static initializer Player selesai (lihat ElytraSlotData). */
	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void workshop_utilities$registerElytraData(CallbackInfo ci) {
		ElytraSlotData.register();
	}

	@Inject(method = "defineSynchedData", at = @At("TAIL"))
	private void workshop_utilities$initElytraData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(ElytraSlotData.ELYTRA, ItemStack.EMPTY);
	}

	@Override
	public ItemStack workshop_utilities$getElytraSlot() {
		return ((Player) (Object) this).getEntityData().get(ElytraSlotData.ELYTRA);
	}

	@Override
	public void workshop_utilities$setElytraSlot(ItemStack stack) {
		ItemStack copy = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
		workshop_utilities$lastElytraDamage = copy.isEmpty() ? -1 : copy.getDamageValue();
		((Player) (Object) this).getEntityData().set(ElytraSlotData.ELYTRA, copy);
	}

	@Override
	public void workshop_utilities$syncElytraSlot() {
		ItemStack current = workshop_utilities$getElytraSlot();
		if (current.isEmpty()) {
			// Elytra patah (jumlah jadi 0) tapi objeknya masih tersimpan: kosongkan dan sinkronkan.
			if (current != ItemStack.EMPTY) {
				workshop_utilities$setElytraSlot(ItemStack.EMPTY);
			}
		} else if (current.getDamageValue() != workshop_utilities$lastElytraDamage) {
			workshop_utilities$setElytraSlot(current);
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void workshop_utilities$writeElytra(ValueOutput view, CallbackInfo ci) {
		ItemStack stack = workshop_utilities$getElytraSlot();
		if (!stack.isEmpty()) {
			view.store("UncraftElytraSlot", ItemStack.CODEC, stack);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void workshop_utilities$readElytra(ValueInput view, CallbackInfo ci) {
		view.read("UncraftElytraSlot", ItemStack.CODEC).ifPresent(this::workshop_utilities$setElytraSlot);
	}

	/** Mati tanpa keepInventory: elytra di slot khusus ikut jatuh (kecuali terkena Curse of Vanishing). */
	@Inject(method = "dropEquipment", at = @At("TAIL"))
	private void workshop_utilities$dropElytra(CallbackInfo ci) {
		Player self = (Player) (Object) this;
		if (!(self.level() instanceof ServerLevel serverWorld) || serverWorld.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}
		ItemStack stack = workshop_utilities$getElytraSlot();
		if (!stack.isEmpty()) {
			if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
				self.drop(stack.copy(), true, Prediction.SERVER_ONLY);
			}
			workshop_utilities$setElytraSlot(ItemStack.EMPTY);
		}
	}

	/**
	 * Selama pengecekan terbang atau render elytra, slot dada "melihat" Elytra dari slot khusus bila ada.
	 * Sejak 1.21.5 equipment pemain disimpan di EntityEquipment (bukan lagi array armor di Inventory), sehingga
	 * getEquippedStack tidak lagi pasti di-override di Player. Karena itu hook yang sama juga dipasang di
	 * LivingEntityMixin (require = 0 di kedua tempat; hasilnya idempotent bila keduanya berjalan).
	 */
	@Inject(method = "getItemBySlot", at = @At("RETURN"), cancellable = true, require = 0)
	private void workshop_utilities$elytraSlotAsChest(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
		if (slot != EquipmentSlot.CHEST) {
			return;
		}
		ItemStack replaced = ElytraContext.resolveChest((Player) (Object) this, cir.getReturnValue());
		if (replaced != cir.getReturnValue()) {
			cir.setReturnValue(replaced);
		}
	}
}
