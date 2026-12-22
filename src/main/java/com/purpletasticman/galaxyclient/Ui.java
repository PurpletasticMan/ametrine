package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.Font;

import java.util.ArrayList;
import java.util.List;

public final class Ui {
	private Ui() {
	}

	// cut a string so it fits, adding ... when something was dropped
	public static String fit(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String cut = text;
		while (cut.length() > 1 && font.width(cut + "...") > maxWidth) {
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut + "...";
	}

	public static List<String> wrap(Font font, String text, int maxWidth) {
		List<String> lines = new ArrayList<>();
		String line = "";
		for (String word : text.split(" ")) {
			String next = line.isEmpty() ? word : line + " " + word;
			if (font.width(next) > maxWidth && !line.isEmpty()) {
				lines.add(line);
				line = word;
			} else {
				line = next;
			}
		}
		if (!line.isEmpty()) {
			lines.add(line);
		}
		return lines;
	}
}
