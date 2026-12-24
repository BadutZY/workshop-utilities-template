package com.workshoputilities;

import com.workshoputilities.block.UpgradeEnchantingTableBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public final class ModBlockEntities {
    /** Hanya untuk animasi buku melayang di atas Upgrade Enchanting Table. */
    public static final BlockEntityType<UpgradeEnchantingTableBlockEntity> UPGRADE_ENCHANTING_TABLE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "upgrade_enchanting_table"),
            FabricBlockEntityTypeBuilder.create(UpgradeEnchantingTableBlockEntity::new, ModBlocks.UPGRADE_ENCHANTING_TABLE).build());

    private ModBlockEntities() {
    }

    /** Dipanggil (setelah ModBlocks.init) agar class ini dimuat dan block entity terdaftar. */
    public static void init() {
    }
}