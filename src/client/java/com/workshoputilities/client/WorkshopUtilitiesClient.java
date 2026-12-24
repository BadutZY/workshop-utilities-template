package com.workshoputilities.client;

import com.workshoputilities.ModBlockEntities;
import com.workshoputilities.backpack.BackpackSlotHolder;
import com.workshoputilities.backpack.BackpackTier;
import com.workshoputilities.screen.BackpackScreenHandler;
import com.workshoputilities.ModEnchantments;
import com.workshoputilities.ModItems;
import com.workshoputilities.ModScreenHandlers;
import com.workshoputilities.WorkshopUtilitiesMod;
import com.workshoputilities.UnlimitedScope;
import com.workshoputilities.elytra.ElytraContext;
import com.workshoputilities.item.BackpackItem;
import com.workshoputilities.network.OpenBackpackPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.locale.Language;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;

public class WorkshopUtilitiesClient implements ClientModInitializer {
	/** Tombol untuk membuka backpack yang sedang dipakai di punggung (default B, bisa diganti di Controls). */
	private static KeyMapping openBackpackKey;

	@Override
	public void onInitializeClient() {
		// Sejak 26.4 registrasi client memakai registry client (BuiltInClientRegistries); ModScreenHandlers/ModBlockEntities tetap sama.
		@SuppressWarnings("unchecked")
		WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> menuScreens =
				(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
		MenuScreens.register(menuScreens, ModScreenHandlers.UNCRAFTING, UncraftingScreen::new);
		MenuScreens.register(menuScreens, ModScreenHandlers.DISENCHANTING, DisenchantingScreen::new);
		MenuScreens.register(menuScreens, ModScreenHandlers.UPGRADE_ENCHANTING, UpgradeEnchantingScreen::new);
		MenuScreens.register(menuScreens, ModScreenHandlers.UPGRADE_TABLE, UpgradeTableScreen::new);
		for (BackpackTier tier : BackpackTier.values()) {
			MenuScreens.register(menuScreens, ModScreenHandlers.backpack(tier), backpackScreen(tier));
		}
		@SuppressWarnings("unchecked")
		WritableRegistry<BlockEntityRendererProvider<?, ?>> blockEntityRenderers =
				(WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
		BlockEntityRenderers.register(blockEntityRenderers, ModBlockEntities.UPGRADE_ENCHANTING_TABLE, UpgradeEnchantingTableRenderer::new);

		// Roda mouse di panel Backpack pada GUI block vanilla (Crafting Table, Furnace, Anvil, dst.).
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractContainerScreen<?> && screen instanceof PanelScreenAccess access) {
				PanelController controller = access.workshop_utilities$getPanelController();
				if (controller != null) {
					ScreenMouseEvents.allowMouseScroll(screen).register((s, mouseX, mouseY, horizontalAmount, verticalAmount) ->
							!controller.scrolled(mouseX, mouseY, verticalAmount));
				}
			}
		});

		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			UnlimitedScope.reset();
			ElytraContext.reset();
		});

		DoubleJump.init();
		registerUpgradeBookTextures();
		registerBookTooltips();
		registerWornBackpack();
	}

	/**
	 * Sejak 26.4 registry client menolak nilai yang sama didaftarkan dua kali. BackpackScreen::new adalah satu objek yang sama untuk semua tier,
	 * jadi tiap tier dibuatkan lambda sendiri (menangkap tier) agar objeknya berbeda.
	 */
	private static MenuScreens.ScreenConstructor<BackpackScreenHandler, BackpackScreen> backpackScreen(BackpackTier tier) {
		return (handler, inventory, title) -> {
			Objects.requireNonNull(tier);
			return new BackpackScreen(handler, inventory, title);
		};
	}

	/** Backpack 3D di punggung pemain (slot Backpack) + tombol untuk membukanya tanpa melepas. */
	private static void registerWornBackpack() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer playerRenderer) {
				registrationHelper.register(new BackpackFeatureRenderer(playerRenderer));
			}
		});

		openBackpackKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.workshop_utilities.open_backpack",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_B,
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "main"))));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openBackpackKey.consumeClick()) {
				if (client.player != null && BackpackSlotHolder.of(client.player)
						.workshop_utilities$getBackpackSlot().getItem() instanceof BackpackItem) {
					ClientPlayNetworking.send(new OpenBackpackPayload());
				}
			}
		});
	}

	/**
	 * Mendaftarkan property item model "workshop_utilities:stores_enchantment" (lihat {@link StoresEnchantmentProperty}).
	 * Tiap enchantment di {@link ModEnchantments#UPGRADE_OPTIONS} punya satu cabang kondisi di
	 * assets/minecraft/items/enchanted_book.json (true -> workshop_utilities:item/<nama>_book).
	 * Untuk enchanted book baru: tambahkan ke UPGRADE_OPTIONS, buat model + texture, lalu tambah satu cabang di JSON tsb.
	 * Glint tetap berasal dari enchanted book vanilla.
	 * Cabang terakhir (bukan enchantment mod ini) memakai property "workshop_utilities:mod_loaded" untuk meneruskan ke
	 * ikon Enchanted Book Icons bila mod itu ada, bila tidak ada tetap model vanilla.
	 * Bila Enchanted Book Icons menambah enchantment baru, salin cabang barunya ke JSON ini juga.
	 */
	private static void registerUpgradeBookTextures() {
		// Sejak 26.4 property kondisi item model didaftarkan lewat registry client yang dibekukan sebelum onInitializeClient,
		// jadi pendaftaran "stores_enchantment" dan "mod_loaded" dilakukan di ConditionalPropertiesMixin (akhir ConditionalItemModelProperties#bootstrap).
	}

	/**
	 * Tooltip enchanted book buatan mod ini di inventory: tanpa SHIFT hanya muncul petunjuk "Tahan Shift",
	 * dengan SHIFT tampil deskripsi fungsi dan item yang bisa dipasangi.
	 * Teks diambil dari lang: tooltip.workshop_utilities.<nama>.desc.1, .desc.2, ... dan tooltip.workshop_utilities.<nama>.applies.
	 */
	private static void registerBookTooltips() {
		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			if (stack.is(ModItems.FUSED_ENCHANTED_BOOK)) {
				lines.add(Component.translatable("tooltip." + WorkshopUtilitiesMod.MOD_ID + ".use_upgrade_table")
						.withColor(0xAA00AA));
				return;
			}
			if (!stack.is(Items.ENCHANTED_BOOK)) {
				return;
			}
			for (ResourceKey<Enchantment> key : ModEnchantments.UPGRADE_OPTIONS) {
				if (storesEnchantment(stack, key)) {
					addBookTooltip(lines, key.identifier().getPath());
					lines.add(Component.translatable("tooltip." + WorkshopUtilitiesMod.MOD_ID + ".use_upgrade_table")
							.withColor(0xAA00AA));
				}
			}
		});
	}

	/** Dipakai juga oleh UpgradeEnchantingScreen: petunjuk "Tahan Shift", atau deskripsi + item yang bisa dipasangi bila Shift ditekan. */
	static void addBookTooltip(List<Component> lines, String name) {
		String base = "tooltip." + WorkshopUtilitiesMod.MOD_ID + "." + name;
		if (!Minecraft.getInstance().hasShiftDown()) {
			lines.add(Component.translatable("tooltip." + WorkshopUtilitiesMod.MOD_ID + ".hold_shift")
					.withColor(0x555555).withStyle(style -> style.withItalic(true)));
			return;
		}
		for (int i = 1; i <= 8 && Language.getInstance().has(base + ".desc." + i); i++) {
			lines.add(Component.translatable(base + ".desc." + i).withColor(0xAAAAAA));
		}
		if (Language.getInstance().has(base + ".applies")) {
			lines.add(Component.translatable(base + ".applies").withColor(0x00AAAA));
		}
	}

	static boolean storesEnchantment(ItemStack stack, ResourceKey<Enchantment> key) {
		ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
		if (stored == null) {
			return false;
		}
		for (Holder<Enchantment> entry : stored.keySet()) {
			if (entry.is(key)) {
				return true;
			}
		}
		return false;
	}
}