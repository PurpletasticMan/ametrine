package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

// A flat box. It's a widget so it draws under the buttons that get added after it.
public class Panel extends Button {
	private final int fill;
	private final int edge;

	public Panel(int x, int y, int w, int h, int fill, int edge) {
		super(x, y, w, h, Component.empty(), b -> { }, DEFAULT_NARRATION);
		this.fill = fill;
		this.edge = edge;
		this.active = false;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		g.fill(getX(), getY(), getX() + width, getY() + height, fill);
		if (edge != 0) {
			g.outline(getX(), getY(), width, height, edge);
		}
	}
}
