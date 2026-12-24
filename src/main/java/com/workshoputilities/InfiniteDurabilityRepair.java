package com.workshoputilities;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.workshoputilities.elytra.ElytraSlotHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Memastikan item ber-Infinite Durability selalu kembali penuh durability-nya, dari sumber apa pun enchantment itu
 * didapat (anvil, enchanting table, /enchant, loot, trade, command block, dll).
 * Dicek tiap {@link #INTERVAL_TICKS} tick pada seluruh inventory pemain (termasuk armor, offhand, dan item di kursor).
 * Anvil ditangani juga secara langsung di {@link com.workshoputilities.mixin.AnvilScreenHandlerMixin}
 * sehingga hasil di slot output sudah tampil penuh sebelum diambil.
 */
public final class InfiniteDurabilityRepair {
    private static final int INTERVAL_TICKS = 5;

    private InfiniteDurabilityRepair() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(InfiniteDurabilityRepair::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % INTERVAL_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Inventory inventory = player.getInventory();
            // size() mencakup slot utama, armor, dan offhand.
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ModEnchantments.restoreIfInfinite(inventory.getItem(i));
            }
            ModEnchantments.restoreIfInfinite(player.containerMenu.getCarried());
            // Elytra di slot khusus juga ikut dipulihkan (lalu disinkronkan ke client).
            ElytraSlotHolder holder = ElytraSlotHolder.of(player);
            if (ModEnchantments.restoreIfInfinite(holder.workshop_utilities$getElytraSlot())) {
                holder.workshop_utilities$setElytraSlot(holder.workshop_utilities$getElytraSlot());
            }
        }
    }
}