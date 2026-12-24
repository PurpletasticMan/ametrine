package com.purpletasticman.ametrine;

public final class Rarity {
	private static final String[] ORDER = {"common", "uncommon", "rare", "legendary", "mystical", "unobtainable"};
	private static final String[] LABELS = {"Common", "Uncommon", "Rare", "Legendary", "Mystical", "Unobtainable"};

	// card border, top of the gradient, bottom of the gradient
	private static final int[][] COLORS = {
			{0xFF8A8FA3, 0xFF4B4E60, 0xFF7C8096},
			{0xFF3BD16F, 0xFF1F7A3E, 0xFF54B676},
			{0xFF2669FF, 0xFF225BD7, 0xFF4B7CEB},
			{0xFFFFAF26, 0xFFFFB029, 0xFFFFD48A},
			{0xFFD426FF, 0xFF7A1BB8, 0xFFD060FF},
			{0xFFE0334C, 0xFF6E0F1E, 0xFFC03A52}
	};

	private Rarity() {
	}

	public static int rank(String rarity) {
		for (int i = 0; i < ORDER.length; i++) {
			if (ORDER[i].equals(rarity)) {
				return i;
			}
		}
		return 0;
	}

	public static int border(String rarity) {
		return COLORS[rank(rarity)][0];
	}

	public static int top(String rarity) {
		return COLORS[rank(rarity)][1];
	}

	public static int bottom(String rarity) {
		return COLORS[rank(rarity)][2];
	}

	public static String label(String rarity) {
		return LABELS[rank(rarity)];
	}

	public static int mix(int from, int to, float t) {
		int a = (int) (((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
		int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
		int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
		int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}
}
