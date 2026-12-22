package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HostedScreen extends GalaxyTabScreen {
	public HostedScreen(Screen multiplayer) {
		super(Component.literal("Hosted"), multiplayer, 2);
	}

	@Override
	protected void init() {
		super.init();
		addBackButton("Back");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, "Public worlds that players host from their own PC will show up here.", 60, TEXT);
		centered(g, "Nobody is hosting yet - the Galaxy relay isn't up.", 76, DIM);
	}
}
