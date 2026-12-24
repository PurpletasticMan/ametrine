package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

// One big widget that covers the card grid. The Wardrobe paints the cards into it
// and decides which card was clicked.
public class GridArea extends Button {
	private final Consumer<GuiGraphicsExtractor> painter;

	public GridArea(int x, int y, int w, int h, OnPress press, Consumer<GuiGraphicsExtractor> painter) {
		super(x, y, w, h, Component.empty(), press, DEFAULT_NARRATION);
		this.painter = painter;
	}

	@Override
	public void extractContents(GuiGraphicsExtractor g) {
		painter.accept(g);
	}
}
