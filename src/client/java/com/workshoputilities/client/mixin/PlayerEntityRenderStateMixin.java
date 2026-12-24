package com.workshoputilities.client.mixin;

import com.workshoputilities.client.BackpackRenderData;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Menambah penyimpanan data Backpack/Elytra pada render state pemain (lihat {@link BackpackRenderData}). */
@Mixin(AvatarRenderState.class)
public abstract class PlayerEntityRenderStateMixin implements BackpackRenderData {
	@Unique
	private ItemStack workshop_utilities$backpack = ItemStack.EMPTY;
	@Unique
	private ItemStack workshop_utilities$extraElytra = ItemStack.EMPTY;
	@Unique
	private ItemStack workshop_utilities$realChest = ItemStack.EMPTY;
	@Unique
	private ItemStack workshop_utilities$savedChest = ItemStack.EMPTY;
	@Unique
	private boolean workshop_utilities$visible;
	@Unique
	private boolean workshop_utilities$swapped;
	@Unique
	private int workshop_utilities$entityId;

	@Override
	public ItemStack workshop_utilities$backpack() {
		return this.workshop_utilities$backpack;
	}

	@Override
	public ItemStack workshop_utilities$extraElytra() {
		return this.workshop_utilities$extraElytra;
	}

	@Override
	public ItemStack workshop_utilities$realChest() {
		return this.workshop_utilities$realChest;
	}

	@Override
	public boolean workshop_utilities$visible() {
		return this.workshop_utilities$visible;
	}

	@Override
	public int workshop_utilities$entityId() {
		return this.workshop_utilities$entityId;
	}

	@Override
	public ItemStack workshop_utilities$savedChest() {
		return this.workshop_utilities$savedChest;
	}

	@Override
	public boolean workshop_utilities$swapped() {
		return this.workshop_utilities$swapped;
	}

	@Override
	public void workshop_utilities$set(ItemStack backpack, ItemStack extraElytra, ItemStack realChest, boolean visible,
			int entityId) {
		this.workshop_utilities$backpack = backpack;
		this.workshop_utilities$extraElytra = extraElytra;
		this.workshop_utilities$realChest = realChest;
		this.workshop_utilities$visible = visible;
		this.workshop_utilities$entityId = entityId;
	}

	@Override
	public void workshop_utilities$setSwap(boolean swapped, ItemStack savedChest) {
		this.workshop_utilities$swapped = swapped;
		this.workshop_utilities$savedChest = savedChest;
	}
}
