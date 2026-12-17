package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HostedScreen extends GalaxyTabScreen {
	public HostedScreen(Screen multiplayer) {
		super(Component.literal("Hosted"), multiplayer, 2);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		centered(g, "Public worlds that players host from their own PC will show up here.", 60, TEXT);
		centered(g, "Nobody is hosting yet - the Galaxy relay isn't up.", 76, DIM);
	}
}
