package com.workshoputilities.client;

import com.workshoputilities.WorkshopUtilitiesMod;
import com.workshoputilities.screen.UncraftingScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class UncraftingScreen extends PanelHandledScreen<UncraftingScreenHandler> {
	private static final Identifier TEXTURE =
			Identifier.fromNamespaceAndPath(WorkshopUtilitiesMod.MOD_ID, "textures/gui/container/uncrafting_table.png");

	/** Kotak angka pilihan resep (digambar di texture), titik tengah horizontalnya relatif terhadap GUI. */
	private static final int COUNTER_CENTER_X = 36;
	private static final int COUNTER_TEXT_Y = 23;

	/** Posisi tombol < > tepat di bawah slot input. */
	private static final int BUTTON_Y = 55;
	private static final int PREV_BUTTON_X = 22;
	private static final int NEXT_BUTTON_X = 38;

	private ArrowButton prevButton;
	private ArrowButton nextButton;

	public UncraftingScreen(UncraftingScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
	}

	@Override
	protected void init() {
		super.init();
		this.prevButton = new ArrowButton(this.leftPos + PREV_BUTTON_X, this.topPos + BUTTON_Y, true,
				() -> click(this.minecraft.hasShiftDown() ? UncraftingScreenHandler.BUTTON_PREVIOUS_10 : UncraftingScreenHandler.BUTTON_PREVIOUS));
		this.prevButton.setTooltip(Tooltip.create(Component.translatable("gui.workshop_utilities.prev_recipe")));
		this.addRenderableWidget(this.prevButton);

		this.nextButton = new ArrowButton(this.leftPos + NEXT_BUTTON_X, this.topPos + BUTTON_Y, false,
				() -> click(this.minecraft.hasShiftDown() ? UncraftingScreenHandler.BUTTON_NEXT_10 : UncraftingScreenHandler.BUTTON_NEXT));
		this.nextButton.setTooltip(Tooltip.create(Component.translatable("gui.workshop_utilities.next_recipe")));
		this.addRenderableWidget(this.nextButton);
	}

	private void click(int id) {
		if (this.minecraft != null && this.minecraft.gameMode != null) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor context) {
		super.extractLabels(context);
		int total = this.menu.getTotal();
		String label = total > 0 ? (this.menu.getSelected() + 1) + "/" + total : "-";
		int w = this.font.width(label);
		context.text(this.font, label, COUNTER_CENTER_X - w / 2, COUNTER_TEXT_Y, 0xFFE0E0E0, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor context) {
		super.extractBackground(context);
		// Panel samping (backpack / equipment) digambar lebih dulu; texture GUI di bawah menutup sambungannya.
		drawPanels(context);
		context.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context) {
		// Tombol hanya aktif bila ada lebih dari satu pilihan resep.
		boolean enabled = this.menu.getTotal() > 1;
		if (this.prevButton != null) {
			this.prevButton.active = enabled;
		}
		if (this.nextButton != null) {
			this.nextButton.active = enabled;
		}
		super.extractRenderState(context);
	}

	/** Tombol panah 12x12 yang sprite-nya diambil dari texture GUI (u=176..211, v=0..23). */
	private static class ArrowButton extends AbstractButton {
		private final boolean left;
		private final Runnable action;

		ArrowButton(int x, int y, boolean left, Runnable action) {
			super(x, y, 12, 12, Component.literal(left ? "<" : ">"));
			this.left = left;
			this.action = action;
		}

		@Override
		public void onPress(InputWithModifiers input) {
			this.action.run();
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor context) {
			int u = !this.active ? 200 : (this.isHovered() ? 188 : 176);
			int v = this.left ? 0 : 12;
			context.blit(GuiPipeline.TEXTURED, TEXTURE, this.getX(), this.getY(), u, v, 12, 12, 256, 256);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput builder) {
			this.defaultButtonNarrationText(builder);
		}
	}
}