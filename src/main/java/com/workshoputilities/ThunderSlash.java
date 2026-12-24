package com.workshoputilities;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Thunder Slash: setiap serangan ketiga yang berhasil mengenai makhluk lain (dengan sword ber-Thunder Slash di tangan)
 * memanggil petir ke target dan memberi bonus damage. Petir dibuat kosmetik supaya tidak ikut menyambar pemain yang
 * berdiri dekat target; damage petir (5) dan api diberikan langsung ke target lewat {@code onStruckByLightning}.
 * Hook-nya ada di {@link com.workshoputilities.mixin.LivingEntityMixin}.
 */
public final class ThunderSlash {
	/** Serangan ke-berapa yang memicu petir. */
	private static final int HITS_REQUIRED = 3;
	/** Bonus damage tambahan di luar damage petir bawaan (5). 2 damage = 1 hati. */
	private static final float BONUS_DAMAGE = 4.0F;

	private static final Map<UUID, Integer> HITS = new HashMap<>();

	private ThunderSlash() {
	}

	public static void init() {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HITS.remove(handler.getPlayer().getUUID()));
	}

	public static void onHit(LivingEntity victim, DamageSource source) {
		if (victim.level().isClientSide() || !source.is(DamageTypes.PLAYER_ATTACK)) {
			return;
		}
		if (!(source.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		UUID id = player.getUUID();
		if (!ModEnchantments.hasThunderSlash(player.getMainHandItem())) {
			HITS.remove(id);
			return;
		}
		int count = HITS.merge(id, 1, Integer::sum);
		if (count < HITS_REQUIRED) {
			return;
		}
		HITS.put(id, 0);

		ServerLevel world = (ServerLevel) victim.level();
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(world, EntitySpawnReason.TRIGGERED);
		if (bolt != null) {
			bolt.snapTo(victim.position());
			bolt.setVisualOnly(true);
			bolt.setCause(player);
			world.addFreshEntity(bolt);
			// Hapus invulnerability frame supaya damage petir dan bonus tidak tertelan oleh pukulan sword barusan.
			victim.damageCooldownTime = 0;
			victim.thunderHit(world, bolt);
		}
		victim.damageCooldownTime = 0;
		victim.hurtServer(world, world.damageSources().indirectMagic(player, player), BONUS_DAMAGE);
	}
}
