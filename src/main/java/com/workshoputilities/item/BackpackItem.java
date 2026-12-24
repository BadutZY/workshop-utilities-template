package com.workshoputilities.item;

import com.workshoputilities.ModScreenHandlers;
import com.workshoputilities.backpack.BackpackData;
import com.workshoputilities.backpack.BackpackSlotHolder;
import com.workshoputilities.backpack.BackpackTier;
import com.workshoputilities.screen.BackpackScreenHandler;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Backpack: klik kanan untuk membuka. Isi disimpan di item itu sendiri, jadi ikut terbawa ke mana pun tasnya pergi.
 *
 * Tas dipakai di slot Backpack khusus (bukan slot chestplate), sehingga chestplate dan Elytra tetap bisa dipakai
 * bersamaan: Sneak + klik kanan, drag ke slot Backpack di inventory, atau Shift-click. Saat dipakai, tas tampil 3D
 * di punggung pemain (BackpackFeatureRenderer) dan dibuka dengan tombol B (bisa diganti di Controls),
 * lihat {@link #openWorn(ServerPlayer)}.
 */
public class BackpackItem extends Item {
	private final BackpackTier tier;

	public BackpackItem(Properties settings, BackpackTier tier) {
		super(settings);
		this.tier = tier;
	}

	public BackpackTier getTier() {
		return this.tier;
	}

	@Override
	public InteractionResult use(Level world, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		// Sneak + klik kanan: pakai di punggung (slot Backpack); bila slot terisi, isinya ditukar ke tangan.
		if (player.isShiftKeyDown()) {
			return this.wear(world, player, hand, stack);
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// Slot hotbar tas ini dikunci selama GUI terbuka (tangan kiri tidak punya slot di GUI).
		int lockedSlot = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : -1;
		openScreen(player, stack, this.tier, lockedSlot);
		return InteractionResult.CONSUME;
	}

	/** Memasang tas di slot Backpack. Perilakunya meniru Equipment.equipAndSwap vanilla, tetapi tidak memakai slot armor. */
	private InteractionResult wear(Level world, Player player, InteractionHand hand, ItemStack stack) {
		BackpackSlotHolder holder = BackpackSlotHolder.of(player);
		ItemStack worn = holder.workshop_utilities$getBackpackSlot();
		if (!player.isCreative() && !worn.isEmpty()
				&& EnchantmentHelper.has(worn, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
			return InteractionResult.FAIL;
		}
		// Bila slot kosong, hasilnya adalah stack di tangan itu sendiri (jadi kosong di Survival, tetap ada di Creative).
		ItemStack result = worn.isEmpty() ? stack : worn.copy();
		ItemStack toWear = player.isCreative() ? stack.copyWithCount(1) : stack.split(1);
		holder.workshop_utilities$setBackpackSlot(toWear);
		if (!world.isClientSide()) {
			world.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS.heldItemTransformedTo(result);
	}

	private static void openScreen(Player player, ItemStack stack, BackpackTier tier, int lockedSlot) {
		player.openMenu(new SimpleMenuProvider(
				(syncId, inventory, p) -> new BackpackScreenHandler(
						ModScreenHandlers.backpack(tier), syncId, inventory, tier, stack, lockedSlot),
				stack.getHoverName()));
	}

	/** Membuka tas yang sedang dipakai di slot Backpack (dipanggil dari paket tombol B). */
	public static void openWorn(ServerPlayer player) {
		ItemStack stack = BackpackSlotHolder.of(player).workshop_utilities$getBackpackSlot();
		if (!(stack.getItem() instanceof BackpackItem item)) {
			return;
		}
		// Jangan menimpa GUI lain yang sedang terbuka.
		if (player.containerMenu != player.inventoryMenu) {
			return;
		}
		openScreen(player, stack, item.tier, BackpackScreenHandler.WORN_SLOT);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay displayComponent,
			Consumer<Component> textConsumer, TooltipFlag type) {
		textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.capacity", this.tier.slots())
				.withColor(0xAAAAAA));
		textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.used",
				BackpackData.usedSlots(stack), this.tier.slots()).withColor(0x555555));
		BackpackTier next = this.tier.next();
		if (next != null) {
			// Dipecah jadi beberapa baris pendek supaya tooltip memanjang ke bawah, bukan ke samping.
			textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.upgrade",
					Component.translatable("item.workshop_utilities." + next.id())).withColor(0x00AAAA));
			textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.upgrade.table")
					.withColor(0x00AAAA));
			textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.upgrade.cost",
					this.tier.upgradeMaterial().getDefaultInstance().getHoverName()).withColor(0x00AAAA));
		} else {
			textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.max").withColor(0xFFAA00));
		}
		textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.open").withColor(0x555555).withStyle(style -> style.withItalic(true)));
		textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.wear").withColor(0x555555).withStyle(style -> style.withItalic(true)));
		textConsumer.accept(Component.translatable("tooltip.workshop_utilities.backpack.wear.back").withColor(0x555555).withStyle(style -> style.withItalic(true)));
	}
}
