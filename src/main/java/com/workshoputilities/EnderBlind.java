package com.workshoputilities;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Ender Blind (bagian "menenangkan"): selama pemain memakai helmet ber-Ender Blind, setiap Enderman di sekitarnya
 * yang sedang marah kepada pemain itu langsung dibuat normal lagi (target dan amarah dihapus).
 * Bagian "tidak marah saat dilihat" ada di {@link com.workshoputilities.mixin.EndermanEntityMixin}.
 */
public final class EnderBlind {
	private static final int INTERVAL_TICKS = 2;
	/** Jarak (blok) Enderman yang ditenangkan di sekitar pemain. */
	private static final double RANGE = 64.0;

	private EnderBlind() {
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(EnderBlind::onServerTick);
	}

	private static void onServerTick(MinecraftServer server) {
		if (server.getTickCount() % INTERVAL_TICKS != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || !ModEnchantments.hasEnderBlind(player.getItemBySlot(EquipmentSlot.HEAD))) {
				continue;
			}
			ServerLevel world = ((ServerLevel) player.level());
			AABB area = player.getBoundingBox().inflate(RANGE);
			List<Enderman> endermen = world.getEntitiesOfClass(Enderman.class, area,
					enderman -> enderman.getTarget() == player || player.getUUID().equals(enderman.getPersistentAngerTarget()));
			for (Enderman enderman : endermen) {
				enderman.stopBeingAngry();
				enderman.setTarget(null);
			}
		}
	}
}
