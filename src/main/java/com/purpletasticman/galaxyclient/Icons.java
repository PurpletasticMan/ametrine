package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;

// The two menu button icons, drawn pixel by pixel so they don't need a texture
public final class Icons {
	public static final String[] SHOP = {
		"................",
		".......EE.......",
		".....EEFFEE.....",
		"....EFFFFFFE....",
		"...EFFMMMMFFE...",
		"..EFFMMWMMMFFE..",
		"..EFMMWWWMMMFE..",
		".EFFMWWWWWMMFFE.",
		".EFFMMWWWMMMFFE.",
		"..EFMMWMWMMMFE..",
		"..EFFMMMMMMFFE..",
		"...EFFMMMMFFE...",
		"....EFFFFFFE....",
		".....EEFFEE.....",
		".......EE.......",
		"................"
	};

	public static final String[] CONFIG = {
		"................",
		"......EEEE......",
		"....EEFFFFEE....",
		"...EFEFFFFEFE...",
		"..EFFFFFFFFFFE..",
		"..EEFFMMMMFFEE..",
		".EFFFMMEEMMFFFE.",
		".EFFFME..EMFFFE.",
		".EFFFME..EMFFFE.",
		".EFFFMMEEMMFFFE.",
		"..EEFFMMMMFFEE..",
		"..EFFFFFFFFFFE..",
		"...EFEFFFFEFE...",
		"....EEFFFFEE....",
		"......EEEE......",
		"................"
	};

	private Icons() {
	}

	public static void draw(GuiGraphicsExtractor g, String[] icon, int x, int y) {
		for (int row = 0; row < icon.length; row++) {
			for (int col = 0; col < icon[row].length(); col++) {
				int color = color(icon[row].charAt(col));
				if (color != 0) {
					g.fill(x + col, y + row, x + col + 1, y + row + 1, color);
				}
			}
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
