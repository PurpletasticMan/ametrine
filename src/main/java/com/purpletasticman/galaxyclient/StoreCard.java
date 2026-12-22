package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class StoreCard extends Button {
	private final StoreItem item;
	private final boolean selected;

	public StoreCard(int x, int y, int w, int h, StoreItem item, boolean selected, OnPress press) {
		super(x, y, w, h, Component.literal(item.name), press, DEFAULT_NARRATION);
		this.item = item;
		this.selected = selected;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		var font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();

		g.fill(x, y, x + width, y + height, isHovered() ? 0xFF2C1D42 : 0xFF1D1330);
		g.fill(x, y + height - 2, x + width, y + height, item.barColor());
		if (selected) {
			g.outline(x, y, width, height, 0xFFFFFFFF);
		} else if (isHovered()) {
			g.outline(x, y, width, height, 0xFF9D4EDD);
		}

		ItemArt.draw(g, item, x + (width - 32) / 2, y + 4);

		if (!item.badge.isBlank()) {
			int bw = font.width(item.badge) + 4;
			g.fill(x + 2, y + 2, x + 2 + bw, y + 12, item.badge.equalsIgnoreCase("NEW") ? 0xFF1FA34A : 0xFF7B2CBF);
			g.text(font, item.badge, x + 4, y + 3, 0xFFFFFFFF, false);
		}

		String name = Ui.fit(font, item.name, width - 6);
		g.text(font, name, x + (width - font.width(name)) / 2, y + 40, 0xFFFFFFFF, true);

		String price = String.valueOf(item.price);
		int px = x + (width - (font.width(price) + 11)) / 2;
		g.text(font, price, px, y + 50, item.priceColor(), true);
		Icons.draw(g, item.isAmethyst() ? Icons.GEM8 : Icons.COIN8, px + font.width(price) + 3, y + 49);
	}
}
