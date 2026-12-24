package com.purpletasticman.ametrine;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Adds the Shop and Configuration buttons to the title and pause menus,
// and the Servers / Featured / Hosted tabs to the multiplayer screen.
public final class AmetrineMenus {
	private AmetrineMenus() {
	}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
				addIconButtons(client, screen);
			} else if (screen instanceof JoinMultiplayerScreen) {
				Screens.getWidgets(screen).addAll(Tabs.build(screen, width, 0));
			}
		});
	}

	private static void addIconButtons(Minecraft client, Screen screen) {
		var widgets = Screens.getWidgets(screen);

		// the row of small 20x20 icon buttons the game already has
		Map<Integer, List<AbstractWidget>> rows = new HashMap<>();
		for (var w : widgets) {
			if (w.getWidth() == 20 && w.getHeight() == 20) {
				rows.computeIfAbsent(w.getY(), k -> new ArrayList<>()).add(w);
			}
		}
		List<AbstractWidget> best = null;
		for (var row : rows.values()) {
			if (row.size() >= 2 && (best == null || row.size() > best.size())) {
				best = row;
			}
		}

		int shopX;
		int configX;
		int y;
		if (best != null) {
			int minX = Integer.MAX_VALUE;
			int maxX = Integer.MIN_VALUE;
			for (var w : best) {
				minX = Math.min(minX, w.getX());
				maxX = Math.max(maxX, w.getX());
			}
			shopX = minX - 24;
			configX = maxX + 24;
			y = best.get(0).getY();
		} else {
			AmetrineClient.LOGGER.warn("Couldn't find the icon row on {}, putting the buttons in the corner", screen.getClass().getSimpleName());
			shopX = 4;
			configX = 28;
			y = screen.height - 24;
		}
		final int sx = shopX;
		final int cx = configX;
		final int by = y;

		widgets.add(Button.builder(Component.empty(), b -> client.gui.setScreen(new WardrobeScreen(screen)))
				.bounds(sx, by, 20, 20).tooltip(Tooltip.create(Component.literal("Wardrobe"))).build());
		widgets.add(Button.builder(Component.empty(), b -> client.gui.setScreen(new AmetrineConfigScreen(screen)))
				.bounds(cx, by, 20, 20).tooltip(Tooltip.create(Component.literal("Ametrine settings"))).build());

		ScreenEvents.afterExtract(screen).register((s, g) -> {
			Tex.draw(g, Tex.WARDROBE, sx + 2, by + 2, 16);
			Tex.draw(g, Tex.SETTINGS, cx + 2, by + 2, 16);
		});
	}
}
