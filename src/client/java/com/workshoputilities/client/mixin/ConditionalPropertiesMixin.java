package com.workshoputilities.client.mixin;

import com.mojang.serialization.MapCodec;
import com.workshoputilities.client.ModLoadedProperty;
import com.workshoputilities.client.StoresEnchantmentProperty;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mendaftarkan property kondisi item model milik mod ("workshop_utilities:stores_enchantment" dan "workshop_utilities:mod_loaded")
 * ke registry client CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE (menggantikan ID_MAPPER yang dihapus di 26.4).
 * Registry itu dibekukan sebelum ClientModInitializer berjalan, jadi pendaftaran dilakukan di akhir bootstrap vanilla.
 */
@Mixin(ConditionalItemModelProperties.class)
public abstract class ConditionalPropertiesMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void workshop_utilities$registerProperties(WritableRegistry<MapCodec<? extends ConditionalItemModelProperty>> registry, CallbackInfo ci) {
		Registry.register(registry, StoresEnchantmentProperty.ID, StoresEnchantmentProperty.CODEC);
		// Dipakai cabang ikon Enchanted Book Icons di enchanted_book.json (aktif hanya bila mod itu terpasang).
		Registry.register(registry, ModLoadedProperty.ID, ModLoadedProperty.CODEC);
	}
}
