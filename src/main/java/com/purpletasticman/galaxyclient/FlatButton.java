package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

// Buttons for the Store: plain purple tabs and dark boxes instead of the stone buttons
public class FlatButton extends Button {
	public enum Style { TAB, PANEL }

	private final Style style;
	private boolean selected;

	public FlatButton(int x, int y, int w, int h, String label, OnPress press, Style style) {
		super(x, y, w, h, Component.literal(label), press, DEFAULT_NARRATION);
		this.style = style;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		var font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();
		String label = getMessage().getString();
		int tx = x + (width - font.width(label)) / 2;
		int ty = y + (height - 8) / 2;

		if (style == Style.TAB) {
			int color = selected ? 0xFFE0AAFF : isHovered() ? 0xFFC77DFF : 0xFF9D4EDD;
			g.text(font, label, tx, ty, color, true);
			if (selected) {
				g.fill(x + 2, y + height - 2, x + width - 2, y + height, 0xFFC77DFF);
			}
			return;
		}

		int fill = !active ? 0xFF1A1424 : isHovered() ? 0xFF3A2556 : 0xFF281A3C;
		g.fill(x, y, x + width, y + height, fill);
		g.outline(x, y, width, height, active ? 0xFF7B2CBF : 0xFF3A2B50);
		g.text(font, label, tx, ty, active ? 0xFFE0AAFF : 0xFF7A6A90, true);
	}
}
