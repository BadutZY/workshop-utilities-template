package com.workshoputilities.backpack;

import com.workshoputilities.ModAdvancements;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tidur di lantai untuk Bed Module (spawn point tidak berubah, bed tidak tersisa).
 *
 * Cara kerjanya: sebuah bed ASLI dipasang sementara di lantai tempat pemain berdiri (2 blok), lalu pemain ditidurkan
 * lewat jalur tidur vanilla ({@code LivingEntity.sleep}) sehingga animasi tidur, kamera terkunci, layar menggelap, dan
 * tombol "Leave Bed" semuanya persis seperti tidur di bed biasa. Yang TIDAK dipakai: {@code trySleep} vanilla, jadi
 * spawn point tidak berubah. Begitu pemain bangun, bed langsung dihapus dan blok lama (udara / rumput) dikembalikan
 * tanpa drop apa pun.
 *
 * Waktu dunia berjalan persis seperti tidur di bed biasa: layar menggelap perlahan selama 100 tick, lalu waktu
 * langsung ke pagi berikutnya dan pemain bangun (tanpa animasi waktu tambahan).
 *
 * Tidur berhenti (waktu tidak dilompati, bed dihapus) bila pemain menekan Leave Bed, terluka, mati, keluar dari game,
 * atau server berhenti.
 */
public final class FloorSleep {
	/** Tick pertama: layar tas ditutup. Tick kedua: bed dipasang dan pemain tidur. */
	private static final int BEGIN_AGE = 2;
	/** Lama tidur sebelum pagi, sama dengan timer tidur vanilla (tick). */
	public static final int SLEEP_TICKS = 100;

	/** Pasang / hapus blok tanpa memicu update tetangga (agar bed tidak pecah menjadi item). */
	private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

	private static final class Session {
		final ServerLevel world;
		final long target;
		int age;
		boolean begun;
		final List<BlockPos> bedPositions = new ArrayList<>();
		final List<BlockState> oldStates = new ArrayList<>();

		Session(ServerLevel world, long target) {
			this.world = world;
			this.target = target;
		}
	}

	private FloorSleep() {
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (SESSIONS.isEmpty()) {
				return;
			}
			Iterator<Map.Entry<UUID, Session>> it = SESSIONS.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<UUID, Session> entry = it.next();
				Session session = entry.getValue();
				ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
				if (player == null || !player.isAlive() || player.isRemoved() || ((ServerLevel) player.level()) != session.world) {
					restoreBlocks(session);
					it.remove();
					continue;
				}
				if (!tick(player, session)) {
					it.remove();
				}
			}
		});
		// Keluar dari game saat tidur: bangunkan dulu (sebelum data pemain disimpan), lalu hapus bed.
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			Session session = SESSIONS.remove(handler.player.getUUID());
			if (session != null) {
				wake(handler.player);
				restoreBlocks(session);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			for (Map.Entry<UUID, Session> entry : SESSIONS.entrySet()) {
				ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
				if (player != null) {
					wake(player);
				}
				restoreBlocks(entry.getValue());
			}
			SESSIONS.clear();
		});
	}

	public static boolean isSleeping(ServerPlayer player) {
		return SESSIONS.containsKey(player.getUUID());
	}

	/** Mulai tidur di lantai; {@code targetTime} = waktu dunia pagi berikutnya (kelipatan 24000). */
	public static void start(ServerPlayer player, long targetTime) {
		if (isSleeping(player)) {
			return;
		}
		if (!player.onGround() || findSpot(player) == null) {
			player.sendOverlayMessage(Component.translatable("message.workshop_utilities.sleep.no_space"));
			return;
		}
		SESSIONS.put(player.getUUID(), new Session(((ServerLevel) player.level()), targetTime));
	}

	/** Cari arah bed (kaki di blok pemain, kepala di sebelahnya) yang muat. Null bila tidak ada tempat. */
	private static Direction findSpot(ServerPlayer player) {
		ServerLevel world = ((ServerLevel) player.level());
		BlockPos foot = player.blockPosition();
		Direction first = player.getDirection();
		Direction[] order = {first, first.getClockWise(), first.getCounterClockWise(), first.getOpposite()};
		for (Direction dir : order) {
			BlockPos head = foot.relative(dir);
			if (canHold(world, foot) && canHold(world, head)
					&& world.getBlockState(head.below()).isFaceSturdy(world, head.below(), Direction.UP)) {
				return dir;
			}
		}
		return null;
	}

	private static boolean canHold(ServerLevel world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		BlockState above = world.getBlockState(pos.above());
		return (state.isAir() || state.canBeReplaced()) && state.getFluidState().isEmpty()
				&& above.getCollisionShape(world, pos.above()).isEmpty() && above.getFluidState().isEmpty();
	}

	/** @return false bila sesi selesai / dibatalkan. */
	private static boolean tick(ServerPlayer player, Session session) {
		ServerLevel world = session.world;
		session.age++;

		if (!session.begun) {
			if (session.age == 1) {
				// Layar tas ditutup dulu agar kamera tidur dan tombol Leave Bed bisa tampil.
				if (player.containerMenu != player.inventoryMenu) {
					player.closeContainer();
				}
				return true;
			}
			if (session.age < BEGIN_AGE) {
				return true;
			}
			if (!begin(player, session)) {
				player.sendOverlayMessage(Component.translatable("message.workshop_utilities.sleep.no_space"));
				return false;
			}
			return true;
		}

		int sleepAge = session.age - BEGIN_AGE;

		// Pemain bangun sendiri (Leave Bed, terluka, dll): berhenti, malam tidak dilewati.
		if (!player.isSleeping() || !world.getGameRules().get(GameRules.ADVANCE_TIME)) {
			wake(player);
			restoreBlocks(session);
			player.sendOverlayMessage(Component.translatable("message.workshop_utilities.sleep.interrupted"));
			return false;
		}

		// Sama seperti tidur di bed biasa: layar menggelap selama 100 tick, lalu waktu langsung pagi dan pemain bangun.
		if (sleepAge >= SLEEP_TICKS) {
			// 26.1: waktu tidak lagi diatur lewat setTimeOfDay, tetapi lewat world clock dan time marker bawaan
			// (sama seperti vanilla saat semua pemain bangun dari tidur).
			world.dimensionType().defaultClock().ifPresent(clock ->
					world.getServer().clockManager().moveToTimeMarker(clock, ClockTimeMarkers.WAKE_UP_FROM_SLEEP));
			finish(player, session);
			return false;
		}
		return true;
	}

	/** Pasang bed sementara dan tidurkan pemain lewat jalur tidur vanilla. */
	private static boolean begin(ServerPlayer player, Session session) {
		ServerLevel world = session.world;
		Direction dir = findSpot(player);
		if (dir == null) {
			return false;
		}
		BlockPos foot = player.blockPosition();
		BlockPos head = foot.relative(dir);
		session.bedPositions.add(foot);
		session.bedPositions.add(head);
		session.oldStates.add(world.getBlockState(foot));
		session.oldStates.add(world.getBlockState(head));

		BlockState bed = Blocks.BED.pick(DyeColor.RED).defaultBlockState().setValue(BedBlock.FACING, dir);
		world.setBlock(foot, bed.setValue(BedBlock.PART, BedPart.FOOT), SILENT);
		world.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD), SILENT);
		session.begun = true;

		if (player.isPassenger()) {
			player.stopRiding();
		}
		player.startSleeping(head);
		player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
		world.playSound(null, head, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
		return true;
	}

	private static void finish(ServerPlayer player, Session session) {
		ServerLevel world = session.world;
		if (world.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
			world.getServer().setWeatherParameters(0, 0, false, false);
		}
		// Tidur membuat Phantom tidak muncul (hitung mundur insomnia diulang), seperti tidur di bed.
		player.getStats().setValue(player, Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 0);
		wake(player);
		restoreBlocks(session);
		ModAdvancements.grant(player, "sleep_anywhere");
		player.sendOverlayMessage(Component.translatable("message.workshop_utilities.sleep.done"));
	}

	private static void wake(ServerPlayer player) {
		if (player.isSleeping()) {
			player.stopSleepInBed(false, true);
		}
	}

	/** Hapus bed dan kembalikan blok lama, tanpa drop dan tanpa update tetangga. */
	private static void restoreBlocks(Session session) {
		for (int i = 0; i < session.bedPositions.size(); i++) {
			BlockPos pos = session.bedPositions.get(i);
			if (session.world.getBlockState(pos).getBlock() instanceof BedBlock) {
				session.world.setBlock(pos, session.oldStates.get(i), SILENT);
			}
		}
		session.bedPositions.clear();
		session.oldStates.clear();
	}
}