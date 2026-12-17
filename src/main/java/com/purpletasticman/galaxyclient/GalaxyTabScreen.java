package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Screens that sit behind the Servers / Featured / Hosted tabs
public abstract class GalaxyTabScreen extends GalaxyScreen {
	private final int tab;

	protected GalaxyTabScreen(Component title, Screen multiplayer, int tab) {
		super(title, multiplayer);
		this.tab = tab;
	}

	@Override
	protected void init() {
		for (var button : Tabs.build(parent, this.width, tab)) {
			addRenderableWidget(button);
		}
		addBackButton("Back");
	}
}
