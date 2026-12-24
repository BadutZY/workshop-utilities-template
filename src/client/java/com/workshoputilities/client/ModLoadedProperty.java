package com.workshoputilities.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.workshoputilities.WorkshopUtilitiesMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Property item model "workshop_utilities:mod_loaded" (true bila mod dengan id tersebut sedang dimuat).
 * Dipakai assets/minecraft/items/enchanted_book.json supaya ikon dari mod Enchanted Book Icons
 * (id "enchantbookicons") hanya dipakai bila mod itu memang terpasang. Kedua mod sama-sama menimpa
 * assets/minecraft/items/enchanted_book.json, dan file milik workshop_utilities yang dibaca terakhir,
 * jadi file ini sudah memuat cabang ikon Enchanted Book Icons sebagai pengganti vanilla.
 */
public record ModLoadedProperty(String mod) implements ConditionalItemModelProperty {
	public static final Identifier ID = Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "mod_loaded");

	public static final MapCodec<ModLoadedProperty> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("mod").forGetter(ModLoadedProperty::mod)
	).apply(instance, ModLoadedProperty::new));

	@Override
	public MapCodec<ModLoadedProperty> type() {
		return CODEC;
	}

	@Override
	public boolean get(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity user, int seed,
			ItemDisplayContext itemDisplayContext) {
		return FabricLoader.getInstance().isModLoaded(this.mod);
	}
}
