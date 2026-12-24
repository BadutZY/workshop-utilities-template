package com.workshoputilities;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Logika empat enchantment alat:
 *  - Vein Miner (pickaxe)  : ore sejenis yang berdekatan ikut ditambang.
 *  - Woodcutter (axe)      : satu log dihancurkan -> seluruh pohon ikut tumbang.
 *  - More Harvest (hoe)    : klik kanan memanen tanaman matang 3x3 dan menanam ulang.
 *  - Anti-Gravity (shovel) : pengecekan untuk {@link com.workshoputilities.mixin.FallingBlockMixin}.
 *
 * Block tambahan dihancurkan lewat {@code interactionManager.tryBreakBlock}, jadi semua aturan vanilla tetap berlaku
 * (tool yang tepat untuk drop, durability berkurang per block, spawn protection, loot, XP, dll).
 */
public final class ToolEnchantments {
	/** Maksimal ore tambahan sekali tambang. */
	private static final int VEIN_MAX_BLOCKS = 64;
	/** Maksimal log tambahan sekali tebang. */
	private static final int TREE_MAX_BLOCKS = 256;
	/** Jarak (blok) pemain pemegang shovel Anti-Gravity yang melindungi block bergravitasi di sekitarnya. */
	private static final double ANTI_GRAVITY_RANGE = 8.0;

	/**
	 * Sejak 26.2 tag yang ada di block sekaligus item (ores) dipindah dari BlockTags, jadi TagKey dibuat langsung
	 * dari id tag vanilla-nya ({@code #minecraft:coal_ores}, dst). Isi tag dan perilakunya sama persis.
	 */
	private static TagKey<Block> oreTag(String name) {
		return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name));
	}

	private static final List<TagKey<Block>> ORE_TAGS = List.of(
			oreTag("coal_ores"), oreTag("iron_ores"), oreTag("copper_ores"), oreTag("gold_ores"),
			oreTag("redstone_ores"), oreTag("lapis_ores"), oreTag("diamond_ores"), oreTag("emerald_ores"));

	/** Mencegah pemicu berantai: tryBreakBlock memanggil event yang sama lagi untuk tiap block tambahan. */
	private static boolean breaking = false;

	private ToolEnchantments() {
	}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register(ToolEnchantments::onBlockBroken);
		UseBlockCallback.EVENT.register(ToolEnchantments::onUseBlock);
	}

	// ---------------------------------------------------------------- Vein Miner & Woodcutter

	private static void onBlockBroken(Level world, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (breaking || world.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
			return;
		}
		ItemStack tool = player.getMainHandItem();
		if (tool.isEmpty()) {
			return;
		}
		List<BlockPos> targets;
		if (ModEnchantments.hasVeinMiner(tool) && isOre(state)) {
			targets = collectVein(world, pos, state);
		} else if (ModEnchantments.hasWoodcutter(tool) && state.is(BlockTags.LOGS)) {
			targets = collectTree(world, pos);
		} else {
			return;
		}
		breakAll(serverPlayer, tool, targets);
	}

	private static void breakAll(ServerPlayer player, ItemStack tool, List<BlockPos> targets) {
		breaking = true;
		try {
			for (BlockPos target : targets) {
				// Berhenti bila tool sudah hancur (stack jadi kosong).
				if (tool.isEmpty()) {
					break;
				}
				player.gameMode.destroyBlock(target);
			}
		} finally {
			breaking = false;
		}
	}

	public static boolean isOre(BlockState state) {
		if (state.is(Blocks.NETHER_QUARTZ_ORE) || state.is(Blocks.NETHER_GOLD_ORE) || state.is(Blocks.ANCIENT_DEBRIS)) {
			return true;
		}
		for (TagKey<Block> tag : ORE_TAGS) {
			if (state.is(tag)) {
				return true;
			}
		}
		return false;
	}

	/** Ore dianggap sejenis bila blocknya sama, atau sama-sama masuk satu tag ore (mis. iron ore dan deepslate iron ore). */
	private static boolean sameVein(BlockState origin, BlockState other) {
		if (other.isAir()) {
			return false;
		}
		if (other.is(origin.getBlock())) {
			return true;
		}
		for (TagKey<Block> tag : ORE_TAGS) {
			if (origin.is(tag) && other.is(tag)) {
				return true;
			}
		}
		return false;
	}

	/** Flood fill 26 arah dari block yang dihancurkan; origin sudah hancur sehingga tidak ikut dimasukkan. */
	private static List<BlockPos> collectVein(Level world, BlockPos origin, BlockState originState) {
		List<BlockPos> result = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		while (!queue.isEmpty() && result.size() < VEIN_MAX_BLOCKS) {
			BlockPos current = queue.poll();
			for (int dx = -1; dx <= 1 && result.size() < VEIN_MAX_BLOCKS; dx++) {
				for (int dy = -1; dy <= 1 && result.size() < VEIN_MAX_BLOCKS; dy++) {
					for (int dz = -1; dz <= 1 && result.size() < VEIN_MAX_BLOCKS; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) {
							continue;
						}
						BlockPos next = current.offset(dx, dy, dz);
						if (seen.add(next) && sameVein(originState, world.getBlockState(next))) {
							result.add(next);
							queue.add(next);
						}
					}
				}
			}
		}
		return result;
	}

	/**
	 * Mencari semua log yang tersambung (26 arah) dari log yang ditebang, hanya ke atas atau samping (bagian bawah
	 * yang tidak ikut dipukul tidak disentuh). Baru dianggap pohon bila ada daun alami (atau wart block) menempel,
	 * supaya rumah/bangunan dari log buatan pemain tidak ikut runtuh.
	 */
	private static List<BlockPos> collectTree(Level world, BlockPos origin) {
		List<BlockPos> logs = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		boolean isTree = touchesNaturalLeaves(world, origin);
		while (!queue.isEmpty() && logs.size() < TREE_MAX_BLOCKS) {
			BlockPos current = queue.poll();
			for (int dx = -1; dx <= 1 && logs.size() < TREE_MAX_BLOCKS; dx++) {
				for (int dy = -1; dy <= 1 && logs.size() < TREE_MAX_BLOCKS; dy++) {
					for (int dz = -1; dz <= 1 && logs.size() < TREE_MAX_BLOCKS; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) {
							continue;
						}
						BlockPos next = current.offset(dx, dy, dz);
						if (next.getY() < origin.getY() || !seen.add(next)) {
							continue;
						}
						if (world.getBlockState(next).is(BlockTags.LOGS)) {
							logs.add(next);
							queue.add(next);
							isTree |= touchesNaturalLeaves(world, next);
						}
					}
				}
			}
		}
		return isTree ? logs : List.of();
	}

	private static boolean touchesNaturalLeaves(Level world, BlockPos pos) {
		for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
			BlockState neighbor = world.getBlockState(pos.relative(direction));
			if (neighbor.is(BlockTags.LEAVES)) {
				if (!neighbor.hasProperty(LeavesBlock.PERSISTENT) || !neighbor.getValue(LeavesBlock.PERSISTENT)) {
					return true;
				}
			} else if (neighbor.is(BlockTags.WART_BLOCKS)) {
				return true;
			}
		}
		return false;
	}

	// ---------------------------------------------------------------- More Harvest

	private static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
		if (world.isClientSide() || !(world instanceof ServerLevel serverWorld) || player.isSpectator()) {
			return InteractionResult.PASS;
		}
		ItemStack tool = player.getItemInHand(hand);
		if (!ModEnchantments.hasMoreHarvest(tool)) {
			return InteractionResult.PASS;
		}
		BlockPos clicked = hit.getBlockPos();
		BlockPos center;
		if (isHarvestable(world.getBlockState(clicked))) {
			center = clicked;
		} else if (world.getBlockState(clicked).is(Blocks.FARMLAND) && isHarvestable(world.getBlockState(clicked.above()))) {
			center = clicked.above();
		} else {
			return InteractionResult.PASS;
		}

		int harvested = 0;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos pos = center.offset(dx, 0, dz);
				BlockState state = world.getBlockState(pos);
				if (isMature(state) && world.mayInteract(player, pos)) {
					harvest(serverWorld, player, tool, pos, state);
					harvested++;
				}
			}
		}
		if (harvested == 0) {
			return InteractionResult.PASS;
		}
		tool.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		return InteractionResult.SUCCESS;
	}

	private static boolean isHarvestable(BlockState state) {
		return state.getBlock() instanceof CropBlock || state.is(Blocks.NETHER_WART);
	}

	private static boolean isMature(BlockState state) {
		if (state.getBlock() instanceof CropBlock crop) {
			return crop.isMaxAge(state);
		}
		return state.is(Blocks.NETHER_WART) && state.getValue(NetherWartBlock.AGE) >= 3;
	}

	/** Drop semua hasil panen, ambil satu bibit dari drop itu untuk menanam ulang (seperti replant vanilla). */
	private static void harvest(ServerLevel world, Player player, ItemStack tool, BlockPos pos, BlockState state) {
		List<ItemStack> drops = Block.getDrops(state, world, pos, null, player, tool);
		ItemStack seed = state.getCloneItemStack(world, pos, false);
		boolean replant = seed.isEmpty();
		if (!replant) {
			for (ItemStack drop : drops) {
				if (!drop.isEmpty() && drop.is(seed.getItem())) {
					drop.shrink(1);
					replant = true;
					break;
				}
			}
		}
		for (ItemStack drop : drops) {
			if (!drop.isEmpty()) {
				Block.popResource(world, pos, drop);
			}
		}
		if (replant) {
			BlockState fresh = state.getBlock() instanceof CropBlock crop
					? crop.getStateForAge(0)
					: state.setValue(NetherWartBlock.AGE, 0);
			world.setBlock(pos, fresh, Block.UPDATE_ALL);
		} else {
			world.removeBlock(pos, false);
		}
		world.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	// ---------------------------------------------------------------- Anti-Gravity

	/** True bila ada pemain yang memegang shovel Anti-Gravity di dekat {@code pos}. */
	public static boolean isAntiGravityActive(ServerLevel world, BlockPos pos) {
		double maxSq = ANTI_GRAVITY_RANGE * ANTI_GRAVITY_RANGE;
		for (ServerPlayer player : world.players()) {
			if (player.isSpectator() || !ModEnchantments.hasAntiGravity(player.getMainHandItem())) {
				continue;
			}
			if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= maxSq) {
				return true;
			}
		}
		return false;
	}
}
