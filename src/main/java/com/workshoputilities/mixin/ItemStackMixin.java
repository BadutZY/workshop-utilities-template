package com.workshoputilities.mixin;

import com.workshoputilities.ModEnchantments;
import com.workshoputilities.UnlimitedScope;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unlimited: selama sebuah item dipakai (lihat {@link UnlimitedScope}), pengurangan jumlah pada stack ber-Unlimited
 * (yang tidak punya durability) dibatalkan. Ini mencakup block yang ditaruh, makanan, ender pearl/snowball/egg,
 * potion lempar, firework, bone meal, dan amunisi (arrow) yang ditembakkan.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "shrink", at = @At("HEAD"), cancellable = true)
	private void workshop_utilities$unlimitedDecrement(int amount, CallbackInfo ci) {
		if (amount <= 0 || !UnlimitedScope.isInUse()) {
			return;
		}
		ItemStack self = (ItemStack) (Object) this;
		if (!self.isDamageableItem() && ModEnchantments.hasUnlimited(self)) {
			UnlimitedScope.markSuppressed();
			ci.cancel();
		}
	}

	@Inject(method = "use", at = @At("HEAD"))
	private void workshop_utilities$useEnter(Level world, Player user, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.enter();
	}

	/**
	 * Keluar dari scope. Bila item ber-Unlimited masih ada tetapi use() mengembalikan stack LAIN (mis. water/lava
	 * bucket berubah jadi bucket kosong), stack asli dipertahankan supaya item tidak berubah/hilang.
	 * Satu handler saja karena handler cancellable kedua di titik yang sama bisa terlewat oleh Mixin.
	 */
	@Inject(method = "use", at = @At("RETURN"), cancellable = true)
	private void workshop_utilities$useExit(Level world, Player user, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.exit();
		ItemStack self = (ItemStack) (Object) this;
		// Sejak 1.21.2 stack pengganti di tangan dibawa oleh InteractionResult.Success (bukan TypedActionResult lagi).
		if (cir.getReturnValue() instanceof InteractionResult.Success success) {
			ItemStack replacement = success.heldItemTransformedTo();
			if (replacement != null && replacement != self && !self.isEmpty() && !self.isDamageableItem()
					&& ModEnchantments.hasUnlimited(self)) {
				cir.setReturnValue(success.heldItemTransformedTo(self));
			}
		}
	}

	@Inject(method = "useOn", at = @At("HEAD"))
	private void workshop_utilities$useOnBlockEnter(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.enter();
	}

	/**
	 * Powder snow bucket mengganti isi tangan dengan bucket kosong setelah ditaruh (setStackInHand, bukan decrement).
	 * Untuk item Unlimited, stack aslinya dikembalikan ke tangan.
	 */
	@Inject(method = "useOn", at = @At("RETURN"))
	private void workshop_utilities$useOnBlockExit(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.exit();
		ItemStack self = (ItemStack) (Object) this;
		Player player = context.getPlayer();
		if (player != null && !self.isEmpty() && !self.isDamageableItem() && ModEnchantments.hasUnlimited(self)) {
			InteractionHand hand = context.getHand();
			ItemStack inHand = player.getItemInHand(hand);
			if (inHand != self && UnlimitedScope.isEmptyContainer(inHand)) {
				player.setItemInHand(hand, self);
			}
		}
	}

	@Inject(method = "interactLivingEntity", at = @At("HEAD"))
	private void workshop_utilities$useOnEntityEnter(Player user, LivingEntity entity, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.enter();
	}

	@Inject(method = "interactLivingEntity", at = @At("RETURN"))
	private void workshop_utilities$useOnEntityExit(Player user, LivingEntity entity, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		UnlimitedScope.exit();
	}

	@Inject(method = "finishUsingItem", at = @At("HEAD"))
	private void workshop_utilities$finishEnter(Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
		UnlimitedScope.enter();
	}

	/** Sama seperti use(): sup/stew yang diganti mangkuk setelah dimakan tetap berupa item aslinya bila Unlimited. */
	@Inject(method = "finishUsingItem", at = @At("RETURN"), cancellable = true)
	private void workshop_utilities$finishExit(Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
		UnlimitedScope.exit();
		ItemStack self = (ItemStack) (Object) this;
		ItemStack result = cir.getReturnValue();
		if (result != self && !self.isEmpty() && !self.isDamageableItem() && ModEnchantments.hasUnlimited(self)) {
			cir.setReturnValue(self);
		}
	}

	@Inject(method = "releaseUsing", at = @At("HEAD"))
	private void workshop_utilities$stoppedEnter(Level world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
		UnlimitedScope.enter();
	}

	@Inject(method = "releaseUsing", at = @At("RETURN"))
	private void workshop_utilities$stoppedExit(Level world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
		UnlimitedScope.exit();
	}
}
