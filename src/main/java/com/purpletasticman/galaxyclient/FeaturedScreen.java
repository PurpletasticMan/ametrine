package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

public class FeaturedScreen extends GalaxyTabScreen {
	private int seenVersion = -1;
	private String notice = "";

	public FeaturedScreen(Screen multiplayer) {
		super(Component.literal("Featured"), multiplayer, 1);
	}

	private int rows() {
		return Math.min(FeaturedList.entries().size(), Math.max(0, (this.height - 100) / 38));
	}

	@Override
	protected void init() {
		super.init();
		FeaturedList.refresh(false);
		seenVersion = FeaturedList.version();

		var list = FeaturedList.entries();
		for (int i = 0; i < rows(); i++) {
			var entry = list.get(i);
			String label = (entry.promoted ? "\u00a7d[Promoted]\u00a7r " : "") + entry.name;
			int y = 40 + i * 38;
			addRenderableWidget(Button.builder(Component.literal(label), b -> join(entry))
					.bounds(this.width / 2 - 130, y, 196, 20).build());
			addRenderableWidget(Button.builder(Component.literal("Copy IP"), b -> copyAddress(entry))
					.bounds(this.width / 2 + 70, y, 60, 20).build());
		}

		if (FeaturedList.status().equals("failed")) {
			addRenderableWidget(Button.builder(Component.literal("Retry"), b -> {
				FeaturedList.refresh(true);
				rebuildWidgets();
			}).bounds(this.width / 2 - 50, 110, 100, 20).build());
		}
	}

	private void join(FeaturedList.Entry entry) {
		var data = new ServerData(entry.name, entry.address, ServerData.Type.OTHER);
		ConnectScreen.startConnecting(parent, this.minecraft, ServerAddress.parseString(entry.address), data, false, null);
	}

	private void copyAddress(FeaturedList.Entry entry) {
		this.minecraft.keyboardHandler.setClipboard(entry.address);
		notice = "Copied " + entry.address;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (seenVersion != FeaturedList.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g);

		var list = FeaturedList.entries();
		for (int i = 0; i < rows(); i++) {
			var entry = list.get(i);
			String line = entry.description.isBlank() ? entry.address : entry.description + "  (" + entry.address + ")";
			centered(g, line, 40 + i * 38 + 23, DIM);
		}

		if (list.isEmpty()) {
			String text = switch (FeaturedList.status()) {
				case "failed" -> "Couldn't load the featured list.";
				case "ok" -> "Nothing is featured right now.";
				default -> "Loading...";
			};
			centered(g, text, 60, TEXT);
			if (FeaturedList.status().equals("failed")) {
				String why = FeaturedList.error().replace('\n', ' ');
				centered(g, why.length() > 70 ? why.substring(0, 70) + "..." : why, 76, DIM);
			}
		}
		if (!notice.isEmpty()) {
			centered(g, notice, this.height - 44, ACCENT);
		}
	}
}
