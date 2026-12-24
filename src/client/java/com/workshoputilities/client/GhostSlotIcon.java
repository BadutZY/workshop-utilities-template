package com.workshoputilities.client;

import com.workshoputilities.WorkshopUtilitiesMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/**
 * Menggambar ikon "hantu" pada slot kosong memakai texture item ASLI (vanilla) dengan opacity dikurangi,
 * persis seperti ikon slot kosong bawaan Minecraft (mis. lapis pada enchanting table).
 * Texture yang dipakai adalah gambar mentah item, jadi tidak ada efek glint.
 */
public final class GhostSlotIcon {
	/** Opacity ikon (0..1). Semakin kecil semakin pudar; tetap terlihat jelas, tidak hilang total. */
	public static final float ALPHA = 0.3F;

	public static final Identifier BOOK = Identifier.fromNamespaceAndPath("minecraft", "textures/item/book.png");
	public static final Identifier ENCHANTED_BOOK = Identifier.fromNamespaceAndPath("minecraft", "textures/item/enchanted_book.png");
	public static final Identifier DIAMOND_PICKAXE = Identifier.fromNamespaceAndPath("minecraft", "textures/item/diamond_pickaxe.png");
	/** Texture Upgrade Tool milik mod (16x16), ikon hantu slot bawah Upgrade Table. */
	public static final Identifier UPGRADE_TOOL = Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/item/upgrade_tool.png");
	/** Texture Upgrade Book milik mod (16x16), dipakai sebagai ikon hantu slot input Upgrade Enchanting Table. */
	public static final Identifier UPGRADE_BOOK = Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/item/upgrade_book.png");

	/** Texture Upgrade Enchanted milik mod (16x16), ikon hantu slot bawah Upgrade Enchanting Table. */
	public static final Identifier UPGRADE_ENCHANTED =
			Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/item/upgrade_enchanted.png");

	/** Ikon outline Upgrade Tool (16x16, hanya garis tepi, tanpa isi) untuk slot bawah Upgrade Table. */
	public static final Identifier UPGRADE_TOOL_OUTLINE =
			Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/gui/upgrade_tool_slot_icon.png");

	private GhostSlotIcon() {
	}

	/**
	 * Menggambar texture 16x16 pada posisi item (x, y) layar dengan opacity {@link #ALPHA}.
	 * Sejak 1.21.2 GUI digambar bertumpuk (batch), jadi opacity diberikan lewat warna ARGB, bukan RenderSystem.setShaderColor.
	 */
	public static void drawVanilla(GuiGraphicsExtractor context, Identifier texture, int x, int y) {
		int color = ((int) (ALPHA * 255.0F) << 24) | 0x00FFFFFF;
		context.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, 16, 16, 16, 16, color);
	}

	/**
	 * Menggambar ikon outline (garis tepi gelap saja, bagian dalam transparan) pada posisi item (x, y) layar,
	 * seperti ikon slot armor kosong vanilla. Opacity penuh karena texture sudah berupa garis tepi.
	 */
	public static void drawOutline(GuiGraphicsExtractor context, Identifier texture, int x, int y) {
		context.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, 16, 16, 16, 16);
	}
}
