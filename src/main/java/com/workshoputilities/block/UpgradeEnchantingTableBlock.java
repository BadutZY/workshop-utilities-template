package com.workshoputilities.block;

import com.workshoputilities.ModBlockEntities;
import com.workshoputilities.screen.UpgradeEnchantingScreenHandler;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Upgrade Enchanting Table: bentuk dan efek partikel seperti enchanting table vanilla,
 * tetapi baru bisa dipakai bila ada minimal {@link UpgradeEnchantingScreenHandler#REQUIRED_BOOKSHELVES} bookshelf di sekitarnya.
 * Block entity-nya hanya dipakai untuk animasi buku melayang di atas meja (dirender di sisi client).
 */
public class UpgradeEnchantingTableBlock extends Block implements EntityBlock {
	private static final Component TITLE = Component.translatable("container.workshop_utilities.upgrade_enchanting_table");
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

	// Memakai tag vanilla yang sama dengan enchanting table, jadi aturan "penghalang" tetap sama.
	private static final TagKey<Block> POWER_PROVIDER =
			TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("minecraft", "enchantment_power_provider"));
	private static final TagKey<Block> POWER_TRANSMITTER =
			TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("minecraft", "enchantment_power_transmitter"));

	/** 32 posisi bookshelf yang mungkin: cincin jarak 2 di sekeliling meja, setinggi meja dan satu blok di atasnya. */
	public static final List<BlockPos> SHELF_OFFSETS = buildOffsets();

	private static List<BlockPos> buildOffsets() {
		List<BlockPos> list = new ArrayList<>();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (Math.max(Math.abs(dx), Math.abs(dz)) == 2) {
					for (int dy = 0; dy <= 1; dy++) {
						list.add(new BlockPos(dx, dy, dz));
					}
				}
			}
		}
		return List.copyOf(list);
	}

	public UpgradeEnchantingTableBlock(Properties settings) {
		super(settings);
	}

	/** Bookshelf dihitung hanya bila blok di antaranya kosong (tidak terhalang), sama seperti enchanting table vanilla. */
	public static boolean isShelfConnected(Level world, BlockPos tablePos, BlockPos offset) {
		return world.getBlockState(tablePos.offset(offset)).is(POWER_PROVIDER)
				&& world.getBlockState(tablePos.offset(offset.getX() / 2, offset.getY(), offset.getZ() / 2)).is(POWER_TRANSMITTER);
	}

	public static int countBookshelves(Level world, BlockPos tablePos) {
		int count = 0;
		for (BlockPos offset : SHELF_OFFSETS) {
			if (isShelfConnected(world, tablePos, offset)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new UpgradeEnchantingTableBlockEntity(pos, state);
	}

	/** Animasi buku hanya perlu dijalankan di client. */
	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		if (!world.isClientSide() || type != ModBlockEntities.UPGRADE_ENCHANTING_TABLE) {
			return null;
		}
		BlockEntityTicker<UpgradeEnchantingTableBlockEntity> ticker = UpgradeEnchantingTableBlockEntity::tick;
		return (BlockEntityTicker<T>) ticker;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		super.animateTick(state, world, pos, random);
		for (BlockPos offset : SHELF_OFFSETS) {
			if (random.nextInt(16) == 0 && isShelfConnected(world, pos, offset)) {
				world.addParticle(ParticleTypes.ENCHANT,
						pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5,
						(double) (offset.getX() + random.nextFloat() - 0.5F),
						(double) (offset.getY() - random.nextFloat() - 1.0F),
						(double) (offset.getZ() + random.nextFloat() - 0.5F));
			}
		}
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		player.openMenu(new SimpleMenuProvider(
				(syncId, inventory, p) -> new UpgradeEnchantingScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)),
				TITLE));
		return InteractionResult.CONSUME;
	}
}