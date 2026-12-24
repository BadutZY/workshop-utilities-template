package com.workshoputilities;

/**
 * Pengganti Mth.clamp (dihapus di Minecraft 26.4). Perilakunya sama persis dengan Mth.clamp lama:
 * tidak melempar exception walau min > max (Math.clamp melempar).
 */
public final class ModMath {
	private ModMath() {
	}

	public static int clamp(int value, int min, int max) {
		return value < min ? min : Math.min(value, max);
	}

	public static float clamp(float value, float min, float max) {
		return value < min ? min : Math.min(value, max);
	}

	public static double clamp(double value, double min, double max) {
		return value < min ? min : Math.min(value, max);
	}
}
