package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;

// Small icons drawn in code. The picture icons are textures, see Tex.
public final class Icons {
	public static final String[] GEM = {
		"................",
		".....EEEEEE.....",
		"....EWWFFFFE....",
		"...EWWFFFFFME...",
		"..EEEEEEEEEEEE..",
		"..EWFFFFFFFFME..",
		"..EFFFFFFFFMME..",
		"...EFFFFFFMME...",
		"....EFFFFMME....",
		".....EFFFMME....",
		"......EFMME.....",
		".......EME......",
		"........E.......",
		"................",
		"................",
		"................"
	};

	public static final String[] COIN8 = {
		"..EEEE..",
		".EFFFFE.",
		"EFFWWFME",
		"EFWWWWME",
		"EFFWWFME",
		"EFFFFMME",
		".EMMMME.",
		"..EEEE.."
	};

	private Icons() {
	}

	public static void draw(GuiGraphicsExtractor g, String[] icon, int x, int y) {
		draw(g, icon, x, y, 1);
	}

	public static void draw(GuiGraphicsExtractor g, String[] icon, int x, int y, int scale) {
		for (int row = 0; row < icon.length; row++) {
			for (int col = 0; col < icon[row].length(); col++) {
				int color = color(icon[row].charAt(col));
				if (color != 0) {
					g.fill(x + col * scale, y + row * scale, x + (col + 1) * scale, y + (row + 1) * scale, color);
				}
			}
		}
	}

	// 8x8 currency icon: a coin for Purple Coins, the shard for Ametrine
	public static void currency(GuiGraphicsExtractor g, boolean ametrine, int x, int y) {
		if (ametrine) {
			Tex.draw(g, Tex.SHARD, x, y, 8);
		} else {
			draw(g, COIN8, x, y);
		}
	}

	// the green tick for things you own, about 11x9
	public static void check(GuiGraphicsExtractor g, int x, int y) {
		int[][] path = {{0, 4}, {1, 5}, {2, 6}, {3, 5}, {4, 4}, {5, 3}, {6, 2}, {7, 1}, {8, 0}};
		for (var p : path) {
			g.fill(x + p[0] - 1, y + p[1] - 1, x + p[0] + 3, y + p[1] + 3, 0xFF0B3D1E);
		}
		for (var p : path) {
			g.fill(x + p[0], y + p[1], x + p[0] + 2, y + p[1] + 2, 0xFF4CD964);
		}
	}

	private static int color(char c) {
		return switch (c) {
			case 'F' -> 0xFFC77DFF;
			case 'M' -> 0xFF9D4EDD;
			case 'E' -> 0xFF240046;
			case 'W' -> 0xFFFFF0FF;
			default -> 0;
		};
	}
}
