package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class IconButton extends Button {
	private final Identifier icon;

	public IconButton(int x, int y, Identifier icon, OnPress press) {
		super(x, y, 16, 16, Component.empty(), press, DEFAULT_NARRATION);
		this.icon = icon;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		if (isHovered()) {
			g.fill(getX() - 1, getY() - 1, getX() + 17, getY() + 17, 0x40FFFFFF);
		}
		Tex.draw(g, icon, getX(), getY(), 16);
	}
}
