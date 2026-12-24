package com.workshoputilities.client;

import com.workshoputilities.WorkshopUtilitiesMod;
import com.workshoputilities.screen.DisenchantingScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class DisenchantingScreen extends PanelHandledScreen<DisenchantingScreenHandler> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/gui/container/disenchanting_table.png");

	/** Slot book = slot index 1 (posisi item 36,48). Ikon hantu = texture item book vanilla dengan opacity dikurangi. */
	private static final int BOOK_SLOT_INDEX = 1;
	private static final int BOOK_SLOT_X = 36;
	private static final int BOOK_SLOT_Y = 48;

	public DisenchantingScreen(DisenchantingScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor context) {
		super.extractBackground(context);
		// Panel samping (backpack / equipment) digambar lebih dulu; texture GUI di bawah menutup sambungannya.
		drawPanels(context);
		context.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		// Ikon book asli (vanilla) yang dipudarkan, hanya tampil saat slot book kosong dan pas di dalam slot.
		if (this.menu.getSlot(BOOK_SLOT_INDEX).getItem().isEmpty()) {
			GhostSlotIcon.drawVanilla(context, GhostSlotIcon.BOOK, this.leftPos + BOOK_SLOT_X, this.topPos + BOOK_SLOT_Y);
		}
	}

	/** Menampilkan level XP yang akan didapat (rata kanan di baris judul) selama ada item ter-enchant di slot input. Disembunyikan di Creative. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor context) {
		super.extractLabels(context);
		if (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative()) {
			return;
		}
		ItemStack input = this.menu.getSlot(0).getItem();
		int levels = DisenchantingScreenHandler.calculateLevels(input);
		if (levels > 0) {
			Component label = Component.translatable("gui.workshop_utilities.xp_reward", levels);
			int width = this.font.width(label);
			context.text(this.font, label, this.imageWidth - 8 - width, this.titleLabelY, 0xFF3F9F3F, false);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context) {
		super.extractRenderState(context);
	}
}