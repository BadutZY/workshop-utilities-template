package com.workshoputilities.block;

import com.workshoputilities.screen.DisenchantingScreenHandler;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.stats.Stats;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Dis-Enchanting Table adalah grindstone vanilla dengan GUI sendiri. Semuanya diwarisi dari {@link GrindstoneBlock}:
 * bisa menempel di lantai, dinding, dan langit-langit (properti face + facing), bentuk tabrakan/outline,
 * penempatan, rotasi/mirror, dan tidak ikut lepas bila penyangganya hilang. Sifat block (kekerasan, suara batu,
 * butuh tool, piston) disalin dari {@code Blocks.GRINDSTONE} di {@link com.workshoputilities.ModBlocks}.
 * Hanya cara membuka GUI yang berbeda.
 */
public class DisenchantingTableBlock extends GrindstoneBlock {
	private static final Component TITLE = Component.translatable("container.workshop_utilities.disenchanting_table");

	public DisenchantingTableBlock(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		player.openMenu(new SimpleMenuProvider(
				(syncId, inventory, p) -> new DisenchantingScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)),
				TITLE));
		player.awardStat(Stats.INTERACT_WITH_GRINDSTONE);
		return InteractionResult.CONSUME;
	}
}
