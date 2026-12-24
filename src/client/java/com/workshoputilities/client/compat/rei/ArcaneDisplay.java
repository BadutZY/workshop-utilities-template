package com.workshoputilities.client.compat.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;

import java.util.List;

/**
 * Satu display REI untuk semua kategori Workshop Utilities. Data aslinya ({@link #data()}) berasal dari
 * {@link com.workshoputilities.client.compat.ArcaneCompat}; tiap kategori di {@link ReiCategories} tahu tipe data miliknya.
 */
public class ArcaneDisplay extends BasicDisplay {
	private final CategoryIdentifier<ArcaneDisplay> category;
	private final Object data;

	public ArcaneDisplay(CategoryIdentifier<ArcaneDisplay> category, List<EntryIngredient> inputs,
			List<EntryIngredient> outputs, Object data) {
		super(inputs, outputs);
		this.category = category;
		this.data = data;
	}

	public Object data() {
		return this.data;
	}

	@Override
	public CategoryIdentifier<?> getCategoryIdentifier() {
		return this.category;
	}

	/**
	 * REI 17 mewajibkan method ini. Display kita hanya dibuat di client dari data ArcaneCompat dan tidak pernah
	 * dikirim lewat jaringan atau disimpan, jadi tidak butuh serializer (null = tidak bisa diserialisasi).
	 */
	@Override
	public me.shedaniel.rei.api.common.display.DisplaySerializer<? extends me.shedaniel.rei.api.common.display.Display> getSerializer() {
		return null;
	}
}
