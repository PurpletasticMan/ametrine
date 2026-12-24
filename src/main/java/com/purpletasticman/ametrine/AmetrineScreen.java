package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Base for our own screens: remembers where we came from and goes back on close
public abstract class AmetrineScreen extends Screen {
	protected static final int ACCENT = 0xFFC77DFF;
	protected static final int TEXT = 0xFFE0AAFF;
	protected static final int DIM = 0xFFAAAAAA;

	protected final Screen parent;

	protected AmetrineScreen(Component title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	protected void centered(GuiGraphicsExtractor g, String text, int y, int color) {
		g.text(this.font, text, this.width / 2 - this.font.width(text) / 2, y, color, true);
	}

	protected void addBackButton(String label) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> onClose())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
	}
}
