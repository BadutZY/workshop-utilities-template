package com.workshoputilities.client;

import com.workshoputilities.screen.PanelScreenHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Dasar untuk keempat GUI block mod ini (Uncrafting Table, Upgrade Table, Dis-Enchanting Table, Upgrade Enchanting Table)
 * yang punya panel tambahan di sampingnya. Semua tampilan dan penempatan slot panel ada di {@link PanelController}
 * (dipakai juga oleh GUI block vanilla); GUI utama block tidak diubah.
 *
 * Subclass wajib memanggil {@link #drawPanels(DrawContext)} di awal drawBackground (sebelum menggambar texture GUI utama,
 * supaya sambungan panel dengan GUI utama tertutup rapi), dan memanggil super.init() sebelum membuat widget sendiri
 * karena posisi GUI bisa digeser agar panel muat di layar.
 */
public abstract class PanelHandledScreen<T extends PanelScreenHandler> extends AbstractContainerScreen<T> {
	private PanelController panel;

	protected PanelHandledScreen(T handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
	}

	/** Untuk GUI dengan ukuran sendiri: imageWidth/imageHeight kini final di vanilla, jadi diberikan lewat constructor. */
	protected PanelHandledScreen(T handler, Inventory inventory, Component title, int imageWidth, int imageHeight) {
		super(handler, inventory, title, imageWidth, imageHeight);
	}

	@Override
	protected void init() {
		super.init();
		this.panel = new PanelController(this, this.menu.panelSupport(), true);
		this.panel.init();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		this.panel.tick();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context) {
		if (this.panel.consumeReinit() && this.minecraft != null) {
			// Menjalankan init() ulang (lewat resize) supaya widget subclass ikut menyesuaikan posisi GUI yang bergeser.
			this.resize(this.width, this.height);
		}
		super.extractRenderState(context);
	}

	/**
	 * Area di luar GUI utama yang ditempati panel ini, dalam koordinat layar: {x, y, lebar, tinggi}. Dipakai REI / JEI agar
	 * daftar item mereka tidak menimpa panel.
	 */
	public List<int[]> extraAreas() {
		return this.panel.extraAreas();
	}

	/** Klik di panel / tombol bukan klik di luar GUI (kalau tidak, item di kursor akan terbuang). */
	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY) {
		return super.hasClickedOutside(mouseX, mouseY) && !this.panel.isOverExtraArea(mouseX, mouseY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (this.panel.scrolled(mouseX, mouseY, verticalAmount)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		if (this.panel.mouseClicked(click.x(), click.y(), click.button())) {
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
		if (this.panel.mouseDragged(click.y())) {
			return true;
		}
		return super.mouseDragged(click, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		if (this.panel.mouseReleased(click.button())) {
			return true;
		}
		return super.mouseReleased(click);
	}

	/**
	 * Gambar kedua panel. Panggil di AWAL drawBackground subclass, sebelum texture GUI utama: texture utama lalu menutupi
	 * sambungan sehingga panel tampak menempel rapi ke GUI.
	 */
	protected final void drawPanels(GuiGraphicsExtractor context) {
		this.panel.draw(context);
	}
}
