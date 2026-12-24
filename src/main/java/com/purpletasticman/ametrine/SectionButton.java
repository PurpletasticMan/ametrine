package com.purpletasticman.ametrine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// A line in the right hand list of the Wardrobe: name on the left, picture on the right
public class SectionButton extends Button {
	private final Identifier icon;
	private final boolean current;

	public SectionButton(int x, int y, int w, int h, String label, Identifier icon, boolean current, OnPress press) {
		super(x, y, w, h, Component.literal(label), press, DEFAULT_NARRATION);
		this.icon = icon;
		this.current = current;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		var font = Minecraft.getInstance().font;
		if (current) {
			g.fill(getX(), getY(), getX() + width, getY() + height, 0xFF680CBA);
		} else if (isHovered()) {
			g.fill(getX(), getY(), getX() + width, getY() + height, 0xFF4D0A8C);
		}
		String label = getMessage().getString();
		g.text(font, label, getX() + width - 28 - font.width(label), getY() + (height - 8) / 2, 0xFFFFFFFF, true);
		Tex.draw(g, icon, getX() + width - 22, getY() + (height - 16) / 2, 16);
	}
}
