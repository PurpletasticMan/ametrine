package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FeaturedScreen extends GalaxyTabScreen {
	private int seenVersion = -1;
	private String notice = "";

	public FeaturedScreen(Screen multiplayer) {
		super(Component.literal("Featured"), multiplayer, 1);
	}

	@Override
	protected void init() {
		super.init();
		FeaturedList.refresh(false);
		seenVersion = FeaturedList.version();

		var list = FeaturedList.entries();
		int rows = Math.min(list.size(), Math.max(0, (this.height - 100) / 38));
		for (int i = 0; i < rows; i++) {
			var entry = list.get(i);
			String label = (entry.promoted ? "\u00a7d[Promoted]\u00a7r " : "") + entry.name;
			addRenderableWidget(Button.builder(Component.literal(label), b -> copyAddress(entry))
					.bounds(this.width / 2 - 130, 40 + i * 38, 260, 20).build());
		}
	}

	private void copyAddress(FeaturedList.Entry entry) {
		this.minecraft.keyboardHandler.setClipboard(entry.address);
		notice = "Copied " + entry.address + " - paste it in Direct Connection";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (seenVersion != FeaturedList.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g, mouseX, mouseY, delta);

		var list = FeaturedList.entries();
		int rows = Math.min(list.size(), Math.max(0, (this.height - 100) / 38));
		for (int i = 0; i < rows; i++) {
			var entry = list.get(i);
			String line = entry.description.isBlank() ? entry.address : entry.description + "  (" + entry.address + ")";
			centered(g, line, 40 + i * 38 + 23, DIM);
		}

		if (list.isEmpty()) {
			String text = switch (FeaturedList.status()) {
				case "failed" -> "Couldn't load the featured list. Check your connection.";
				case "ok" -> "Nothing is featured right now.";
				default -> "Loading...";
			};
			centered(g, text, 60, TEXT);
		}
		if (!notice.isEmpty()) {
			centered(g, notice, this.height - 44, ACCENT);
		}
	}
}
