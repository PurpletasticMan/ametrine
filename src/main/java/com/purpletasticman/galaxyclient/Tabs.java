package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class Tabs {
	private static final String[] NAMES = {"Favourites", "Featured", "Hosted"};

	private Tabs() {
	}

	// The current tab is greyed out so it's clear where you are
	public static List<Button> build(Screen multiplayer, int screenWidth, int active) {
		int w = 80;
		int gap = 4;
		int x = screenWidth / 2 - (NAMES.length * w + (NAMES.length - 1) * gap) / 2;

		List<Button> buttons = new ArrayList<>();
		for (int i = 0; i < NAMES.length; i++) {
			final int tab = i;
			var button = Button.builder(Component.literal(NAMES[i]), b -> open(multiplayer, tab))
					.bounds(x + i * (w + gap), 6, w, 20).build();
			button.active = i != active;
			buttons.add(button);
		}
		return buttons;
	}

	private static void open(Screen multiplayer, int tab) {
		var gui = Minecraft.getInstance().gui;
		switch (tab) {
			case 0 -> gui.setScreen(multiplayer);
			case 1 -> gui.setScreen(new FeaturedScreen(multiplayer));
			default -> gui.setScreen(new HostedScreen(multiplayer));
		}
	}
}
