package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

// One line in the Featured list, drawn like a line in the normal server list
public class ServerRow extends Button {
	private final FeaturedList.Entry entry;
	private final boolean selected;

	public ServerRow(int x, int y, int w, int h, FeaturedList.Entry entry, boolean selected, OnPress press) {
		super(x, y, w, h, Component.literal(entry.name), press, DEFAULT_NARRATION);
		this.entry = entry;
		this.selected = selected;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		var font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();

		if (selected) {
			g.fill(x, y, x + width, y + height, 0xFF000000);
			g.outline(x, y, width, height, 0xFF808080);
		} else if (isHovered()) {
			g.fill(x, y, x + width, y + height, 0x30FFFFFF);
		}

		// no server icon to show, so a gem on a dark tile
		g.fill(x + 2, y + 2, x + 34, y + 34, 0xFF1D1330);
		Icons.draw(g, Icons.GEM, x + 2, y + 2, 2);

		int tx = x + 38;
		int room = width - 42;
		g.text(font, Ui.fit(font, entry.name, room), tx, y + 3, 0xFFFFFFFF, true);
		g.text(font, Ui.fit(font, entry.description, room), tx, y + 14, 0xFFAAAAAA, true);
		g.text(font, Ui.fit(font, entry.address, room), tx, y + 25, 0xFF707070, true);

		if (entry.promoted) {
			String tag = "Promoted";
			int tw = font.width(tag);
			g.text(font, tag, x + width - tw - 4, y + 3, 0xFFFF55FF, true);
		}
	}
}
