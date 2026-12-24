package com.workshoputilities.screen;

import net.minecraft.world.SimpleContainer;

/**
 * Pengganti {@code SimpleContainer#addListener} yang dihapus di Minecraft 26.1.
 * Callback dipanggil setiap kali isi container berubah ({@link #setChanged()}).
 */
public class NotifyingContainer extends SimpleContainer {
	private Runnable changeListener;

	public NotifyingContainer(int size) {
		super(size);
	}

	public void setChangeListener(Runnable changeListener) {
		this.changeListener = changeListener;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (this.changeListener != null) {
			this.changeListener.run();
		}
	}
}
