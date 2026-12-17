package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ShopScreen extends GalaxyScreen {
	public ShopScreen(Screen parent) {
		super(Component.literal("Galaxy Shop"), parent);
	}

	@Override
	protected void init() {
		addBackButton("Back");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		centered(g, "GALAXY SHOP", 16, ACCENT);
		centered(g, "Cosmetics are coming soon.", 60, TEXT);
		centered(g, "Purple Coins and Amethyst will be used here.", 76, DIM);
	}
}
