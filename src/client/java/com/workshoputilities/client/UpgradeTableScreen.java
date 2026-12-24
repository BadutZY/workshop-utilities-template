package com.workshoputilities.client;

import com.workshoputilities.WorkshopUtilitiesMod;
import com.workshoputilities.screen.UpgradeTableScreenHandler;
import com.workshoputilities.upgrade.UpgradeTableLogic;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * GUI Upgrade Table: dua slot kosong polos di atas (item + bahan), satu slot Upgrade Tool (ikon outline) di bawahnya, panah, dan satu slot hasil.
 * Texture digambar oleh tools/generate_upgrade_table_textures.py (posisi slot sama dengan UpgradeTableScreenHandler).
 * Keterangan status (apa yang kurang / kenapa tidak valid) dihitung dari isi slot lewat {@link UpgradeTableLogic}.
 */
public class UpgradeTableScreen extends PanelHandledScreen<UpgradeTableScreenHandler> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/gui/container/upgrade_table.png");

	/** Panah (22x15) dan tanda silang merah yang menutupinya (sprite di sisi kanan texture). */
	private static final int ARROW_X = 101;
	private static final int ARROW_Y = 37;
	private static final int ARROW_W = 22;
	private static final int ARROW_H = 15;
	private static final int CROSS_U = 176;
	private static final int CROSS_V = 0;

	/** Area teks status di bawah slot hasil. Teks diperkecil 0.75x agar muat 3 baris. */
	private static final int STATUS_X = 98;
	private static final int STATUS_Y = 62;
	private static final float STATUS_SCALE = 0.75F;
	private static final int STATUS_WRAP = 100;
	private static final int STATUS_MAX_LINES = 3;

	private static final int COLOR_ERROR = 0xFFB03030;
	private static final int COLOR_HINT = 0xFF505050;
	private static final int COLOR_OK = 0xFF3F9F3F;

	public UpgradeTableScreen(UpgradeTableScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
	}

	private UpgradeTableLogic.Result evaluate() {
		return UpgradeTableLogic.evaluate(
				this.menu.getSlot(UpgradeTableScreenHandler.TARGET_SLOT).getItem(),
				this.menu.getSlot(UpgradeTableScreenHandler.MATERIAL_SLOT).getItem(),
				this.menu.getSlot(UpgradeTableScreenHandler.TOOL_SLOT).getItem());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor context) {
		super.extractBackground(context);
		// Panel samping (backpack / equipment) digambar lebih dulu; texture GUI di bawah menutup sambungannya.
		drawPanels(context);
		context.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		// Slot item dan bahan dibiarkan kosong polos (dipakai untuk tool/enchanted book maupun Backpack).
		// Hanya slot Upgrade Tool yang diberi petunjuk: outline gelap saja, seperti ikon slot armor kosong vanilla.
		if (this.menu.getSlot(UpgradeTableScreenHandler.TOOL_SLOT).getItem().isEmpty()) {
			GhostSlotIcon.drawOutline(context, GhostSlotIcon.UPGRADE_TOOL_OUTLINE,
					this.leftPos + UpgradeTableScreenHandler.TOOL_X, this.topPos + UpgradeTableScreenHandler.TOOL_Y);
		}

		// Kombinasi tidak valid: tanda silang merah di atas panah (seperti anvil/smithing table vanilla).
		if (evaluate().status().isError()) {
			context.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, CROSS_U, CROSS_V, ARROW_W, ARROW_H, 256, 256);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor context) {
		super.extractLabels(context);
		UpgradeTableLogic.Result result = evaluate();
		int color = result.status().isError() ? COLOR_ERROR
				: result.status() == UpgradeTableLogic.Status.OK ? COLOR_OK : COLOR_HINT;
		List<FormattedCharSequence> lines = this.font.split(result.message(), STATUS_WRAP);
		context.pose().pushMatrix();
		context.pose().translate(STATUS_X, STATUS_Y);
		context.pose().scale(STATUS_SCALE, STATUS_SCALE);
		for (int i = 0; i < lines.size() && i < STATUS_MAX_LINES; i++) {
			context.text(this.font, lines.get(i), 0, i * 9, color, false);
		}
		context.pose().popMatrix();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context) {
		super.extractRenderState(context);
	}
}
