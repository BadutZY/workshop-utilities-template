package com.workshoputilities;

import com.workshoputilities.backpack.BackpackTier;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Tiga tab creative khusus mod ini, terpisah dari tab vanilla:
 *  - MAIN  (itemGroup.workshop_utilities.main)  : hanya block meja (Uncrafting, Dis-Enchanting, Upgrade Table, Upgrade Enchanting).
 *  - BOOKS (itemGroup.workshop_utilities.books) : Upgrade Enchanted, Upgrade Book, Upgrade Tool, Fused Enchanted Book contoh, dan semua enchanted book buatan mod.
 *  - BACKPACKS (itemGroup.workshop_utilities.backpacks): lima Backpack dan enam modul Backpack.
 * Nama tab ada di folder lang.
 */
public final class ModItemGroups {
    public static final CreativeModeTab MAIN = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "main"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.workshop_utilities.main"))
                    .icon(() -> new ItemStack(ModBlocks.UNCRAFTING_TABLE))
                    .displayItems((params, output) -> {
                        output.accept(ModBlocks.UNCRAFTING_TABLE);
                        output.accept(ModBlocks.DISENCHANTING_TABLE);
                        output.accept(ModBlocks.UPGRADE_TABLE);
                        output.accept(ModBlocks.UPGRADE_ENCHANTING_TABLE);
                    })
                    .build());

    public static final CreativeModeTab BOOKS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "books"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.workshop_utilities.books"))
                    .icon(() -> new ItemStack(ModItems.UPGRADE_BOOK))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.UPGRADE_ENCHANTED);
                        output.accept(ModItems.UPGRADE_BOOK);
                        output.accept(ModItems.UPGRADE_TOOL);
                        // Fused Enchanted Book contoh (vanilla + mod) agar bisa dicoba di Creative.
                        params.holders().lookup(Registries.ENCHANTMENT).ifPresent(wrapper -> {
                            ItemEnchantments.Mutable fused =
                                    new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                            wrapper.get(ModEnchantments.INFINITE_DURABILITY).ifPresent(e -> fused.set(e, 1));
                            wrapper.get(Enchantments.MENDING).ifPresent(e -> fused.set(e, 1));
                            wrapper.get(Enchantments.UNBREAKING).ifPresent(e -> fused.set(e, 3));
                            ItemStack book = new ItemStack(ModItems.FUSED_ENCHANTED_BOOK);
                            book.set(DataComponents.STORED_ENCHANTMENTS, fused.toImmutable());
                            output.accept(book);
                        });
                        // Enchanted book untuk semua enchantment buatan mod ini.
                        for (ResourceKey<Enchantment> key : ModEnchantments.UPGRADE_OPTIONS) {
                            params.holders().lookup(Registries.ENCHANTMENT)
                                    .flatMap(wrapper -> wrapper.get(key))
                                    .ifPresent(entry -> output.accept(ModEnchantments.createBook(entry)));
                        }
                    })
                    .build());

    public static final CreativeModeTab BACKPACKS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "backpacks"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.workshop_utilities.backpacks"))
                    .icon(() -> new ItemStack(ModItems.backpack(BackpackTier.SMALL)))
                    .displayItems((params, output) -> {
                        for (BackpackTier tier : BackpackTier.values()) {
                            output.accept(ModItems.backpack(tier));
                        }
                        output.accept(ModItems.CRAFTING_MODULE);
                        output.accept(ModItems.FURNACE_MODULE);
                        output.accept(ModItems.BLAST_FURNACE_MODULE);
                        output.accept(ModItems.SMOKER_MODULE);
                        output.accept(ModItems.UNCRAFTING_MODULE);
                        output.accept(ModItems.BED_MODULE);
                        output.accept(ModItems.TOOLS_HOLDER_MODULE);
                    })
                    .build());

    private ModItemGroups() {
    }

    /** Dipanggil agar class ini dimuat dan tab terdaftar. */
    public static void init() {
    }
}
