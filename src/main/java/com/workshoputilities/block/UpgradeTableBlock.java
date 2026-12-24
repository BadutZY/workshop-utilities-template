package com.workshoputilities.block;

import com.workshoputilities.screen.UpgradeTableScreenHandler;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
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
 * Upgrade Table adalah anvil vanilla dengan GUI sendiri. Semuanya diwarisi dari {@link AnvilBlock}:
 * jatuh seperti pasir/gravel bila tidak ada alas (FallingBlock), melukai makhluk yang tertimpa
 * (2 damage per blok jatuh, maksimal 40, sumber damage "anvil"), suara mendarat/hancur anvil, bentuk 3D,
 * dan arah hadap. Sifat block disalin dari {@code Blocks.ANVIL} di {@link com.workshoputilities.ModBlocks}.
 * Hanya cara membuka GUI yang berbeda.
 */
public class UpgradeTableBlock extends AnvilBlock {
	private static final Component TITLE = Component.translatable("container.workshop_utilities.upgrade_table");

	public UpgradeTableBlock(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		player.openMenu(new SimpleMenuProvider(
				(syncId, inventory, p) -> new UpgradeTableScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)),
				TITLE));
		player.awardStat(Stats.INTERACT_WITH_ANVIL);
		return InteractionResult.CONSUME;
	}
}
