package com.workshoputilities.item;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Item biasa dengan satu baris keterangan abu-abu di tooltip, dan (opsional) kilau enchanted seperti enchanted book. */
public class LoreItem extends Item {
	private final String loreKey;
	private final boolean glint;

	public LoreItem(Properties settings, String loreKey) {
		this(settings, loreKey, false);
	}

	public LoreItem(Properties settings, String loreKey, boolean glint) {
		super(settings);
		this.loreKey = loreKey;
		this.glint = glint;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return this.glint || super.isFoil(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay displayComponent,
			Consumer<Component> textConsumer, TooltipFlag type) {
		textConsumer.accept(Component.translatable(this.loreKey).withColor(0xAAAAAA));
	}
}