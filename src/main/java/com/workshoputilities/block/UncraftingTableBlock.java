package com.workshoputilities.block;

import com.workshoputilities.screen.UncraftingScreenHandler;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class UncraftingTableBlock extends Block {
	private static final Component TITLE = Component.translatable("container.workshop_utilities.uncrafting_table");

	public UncraftingTableBlock(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		player.openMenu(new SimpleMenuProvider(
				(syncId, inventory, p) -> new UncraftingScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)),
				TITLE));
		return InteractionResult.CONSUME;
	}
}
