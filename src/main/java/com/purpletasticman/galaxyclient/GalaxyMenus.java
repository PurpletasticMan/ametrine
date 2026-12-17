package com.purpletasticman.galaxyclient;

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
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Adds the Shop and Configuration buttons to the title and pause menus,
// and the Servers / Featured / Hosted tabs to the multiplayer screen.
public final class GalaxyMenus {
	private static final Identifier SHOP_ICON = Identifier.fromNamespaceAndPath(GalaxyClient.MOD_ID, "textures/gui/shop.png");
	private static final Identifier CONFIG_ICON = Identifier.fromNamespaceAndPath(GalaxyClient.MOD_ID, "textures/gui/config.png");

	private GalaxyMenus() {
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
			GalaxyClient.LOGGER.warn("Couldn't find the icon row on {}, putting the buttons in the corner", screen.getClass().getSimpleName());
			shopX = 4;
			configX = 28;
			y = screen.height - 24;
		}
		final int sx = shopX;
		final int cx = configX;
		final int by = y;

		widgets.add(Button.builder(Component.empty(), b -> client.gui.setScreen(new ShopScreen(screen)))
				.bounds(sx, by, 20, 20).tooltip(Tooltip.create(Component.literal("Galaxy Shop"))).build());
		widgets.add(Button.builder(Component.empty(), b -> client.gui.setScreen(new GalaxyConfigScreen(screen)))
				.bounds(cx, by, 20, 20).tooltip(Tooltip.create(Component.literal("Galaxy Client settings"))).build());

		ScreenEvents.afterExtract(screen).register((s, g) -> {
			g.blit(RenderPipelines.GUI_TEXTURED, SHOP_ICON, sx + 2, by + 2, 0f, 0f, 16, 16, 16, 16);
			g.blit(RenderPipelines.GUI_TEXTURED, CONFIG_ICON, cx + 2, by + 2, 0f, 0f, 16, 16, 16, 16);
		});
	}
}
