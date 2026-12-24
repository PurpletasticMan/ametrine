package com.purpletasticman.ametrine;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Screens that sit behind the Servers / Featured / Hosted tabs
public abstract class AmetrineTabScreen extends AmetrineScreen {
	private final int tab;

	protected AmetrineTabScreen(Component title, Screen multiplayer, int tab) {
		super(title, multiplayer);
		this.tab = tab;
	}

	@Override
	protected void init() {
		for (var button : Tabs.build(parent, this.width, tab)) {
			addRenderableWidget(button);
		}
	}
}
