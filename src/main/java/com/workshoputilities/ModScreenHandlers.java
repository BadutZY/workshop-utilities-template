package com.workshoputilities;

import com.workshoputilities.backpack.BackpackTier;
import com.workshoputilities.screen.BackpackScreenHandler;
import com.workshoputilities.screen.DisenchantingScreenHandler;
import com.workshoputilities.screen.UncraftingScreenHandler;
import com.workshoputilities.screen.UpgradeEnchantingScreenHandler;
import com.workshoputilities.screen.UpgradeTableScreenHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Map;

public final class ModScreenHandlers {
	public static final MenuType<UncraftingScreenHandler> UNCRAFTING =
			register("uncrafting_table", UncraftingScreenHandler::new);

	public static final MenuType<DisenchantingScreenHandler> DISENCHANTING =
			register("disenchanting_table", DisenchantingScreenHandler::new);

	public static final MenuType<UpgradeEnchantingScreenHandler> UPGRADE_ENCHANTING =
			register("upgrade_enchanting_table", UpgradeEnchantingScreenHandler::new);

	public static final MenuType<UpgradeTableScreenHandler> UPGRADE_TABLE =
			register("upgrade_table", UpgradeTableScreenHandler::new);

	/** Satu tipe screen per tier Backpack (ukuran GUI berbeda-beda). */
	private static final Map<BackpackTier, MenuType<BackpackScreenHandler>> BACKPACKS = new EnumMap<>(BackpackTier.class);

	static {
		for (BackpackTier tier : BackpackTier.values()) {
			BACKPACKS.put(tier, register(tier.id(),
					(syncId, inventory) -> new BackpackScreenHandler(BACKPACKS.get(tier), syncId, inventory, tier)));
		}
	}

	private ModScreenHandlers() {
	}

	public static MenuType<BackpackScreenHandler> backpack(BackpackTier tier) {
		return BACKPACKS.get(tier);
	}

	private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> factory) {
		return Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, name),
				new MenuType<>(factory, FeatureFlags.VANILLA_SET));
	}

	public static void init() {
	}
}
