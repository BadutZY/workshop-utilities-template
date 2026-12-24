package com.workshoputilities.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.workshoputilities.WorkshopUtilitiesMod;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * DataSlot item model "workshop_utilities:stores_enchantment" (true bila enchanted book menyimpan enchantment
 * workshop_utilities:<enchantment>). Dipakai oleh assets/minecraft/items/enchanted_book.json sebagai pengganti
 * predicate model lama, dengan aturan yang sama persis seperti sebelumnya.
 */
public record StoresEnchantmentProperty(String enchantment) implements ConditionalItemModelProperty {
	public static final Identifier ID = Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "stores_enchantment");

	public static final MapCodec<StoresEnchantmentProperty> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("enchantment").forGetter(StoresEnchantmentProperty::enchantment)
	).apply(instance, StoresEnchantmentProperty::new));

	@Override
	public MapCodec<StoresEnchantmentProperty> type() {
		return CODEC;
	}

	@Override
	public boolean get(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity user, int seed,
			ItemDisplayContext itemDisplayContext) {
		ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT,
				Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, this.enchantment));
		return WorkshopUtilitiesClient.storesEnchantment(stack, key);
	}
}
