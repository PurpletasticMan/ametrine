package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class StoreScreen extends GalaxyScreen {
	private static final String[] TABS = {"Cosmetics", "Emotes", "Redeem Code"};

	private int tab;
	private int page;
	private int seenVersion = -1;
	private StoreItem selected;
	private Button previewButton;

	public StoreScreen(Screen parent) {
		super(Component.literal("Galaxy Store"), parent);
	}

	private List<StoreItem> shown() {
		String kind = tab == 0 ? "cosmetic" : "emote";
		List<StoreItem> out = new ArrayList<>();
		for (var item : Catalog.items()) {
			if (kind.equals(item.kind)) {
				out.add(item);
			}
		}
		return out;
	}

	private int perPage() {
		return Math.max(2, ((this.height - 162) / 38) * 2);
	}

	@Override
	protected void init() {
		Catalog.refresh(false);
		seenVersion = Catalog.version();

		int tabWidth = 90;
		int tabX = this.width / 2 - (TABS.length * tabWidth + (TABS.length - 1) * 4) / 2;
		for (int i = 0; i < TABS.length; i++) {
			final int index = i;
			var button = Button.builder(Component.literal(TABS[i]), b -> {
				tab = index;
				page = 0;
				selected = null;
				rebuildWidgets();
			}).bounds(tabX + i * (tabWidth + 4), 24, tabWidth, 20).build();
			button.active = i != tab;
			addRenderableWidget(button);
		}

		if (tab < 2) {
			buildItems();
			if (Catalog.status().equals("failed")) {
				addRenderableWidget(Button.builder(Component.literal("Retry"), b -> {
					Catalog.refresh(true);
					rebuildWidgets();
				}).bounds(this.width / 2 - 50, 110, 100, 20).build());
			}
		}
		addBackButton("Back");
	}

	private void buildItems() {
		var list = shown();
		int perPage = perPage();
		int start = page * perPage;

		for (int k = 0; k < perPage && start + k < list.size(); k++) {
			var item = list.get(start + k);
			int x = this.width / 2 - 156 + (k % 2) * 162;
			int y = 52 + (k / 2) * 38;
			addRenderableWidget(Button.builder(Component.literal(item.rarityCode() + item.name), b -> {
						selected = item;
						updatePreviewButton();
					})
					.bounds(x, y, 150, 20).build());
		}

		int pages = Math.max(1, (list.size() + perPage - 1) / perPage);
		if (pages > 1) {
			var prev = Button.builder(Component.literal("< Prev"), b -> {
				page--;
				rebuildWidgets();
			}).bounds(this.width / 2 - 104, this.height - 62, 60, 20).build();
			prev.active = page > 0;
			addRenderableWidget(prev);

			var next = Button.builder(Component.literal("Next >"), b -> {
				page++;
				rebuildWidgets();
			}).bounds(this.width / 2 + 44, this.height - 62, 60, 20).build();
			next.active = page < pages - 1;
			addRenderableWidget(next);
		}

		previewButton = Button.builder(Component.literal("Preview"), b -> {
			var emote = selected == null ? null : EmoteLibrary.forItem(selected.id);
			if (emote != null) {
				this.minecraft.gui.setScreen(new EmotePreviewScreen(this, emote));
			}
		}).bounds(this.width / 2 + 56, this.height - 108, 100, 20).build();
		addRenderableWidget(previewButton);
		updatePreviewButton();

		// buying needs the player signed in, which comes in the next update
		var buy = Button.builder(Component.literal("Buy"), b -> { })
				.bounds(this.width / 2 + 56, this.height - 84, 100, 20).build();
		buy.active = false;
		addRenderableWidget(buy);
	}

	private void updatePreviewButton() {
		if (previewButton != null) {
			previewButton.active = selected != null && EmoteLibrary.forItem(selected.id) != null;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (seenVersion != Catalog.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g);

		centered(g, "GALAXY STORE", 8, ACCENT);
		String balance = "Purple Coins --   Amethyst --";
		g.text(this.font, balance, this.width - this.font.width(balance) - 8, 8, DIM, true);

		if (tab == 2) {
			centered(g, "Redeem a code for Purple Coins or Amethyst.", 70, TEXT);
			centered(g, "Entering codes opens up once sign-in is set up.", 86, DIM);
			return;
		}

		var list = shown();
		int perPage = perPage();
		int start = page * perPage;
		for (int k = 0; k < perPage && start + k < list.size(); k++) {
			var item = list.get(start + k);
			int x = this.width / 2 - 156 + (k % 2) * 162;
			int y = 52 + (k / 2) * 38;
			g.text(this.font, item.priceText(), x + 2, y + 23, item.priceColor(), true);
		}

		if (list.isEmpty()) {
			String text = switch (Catalog.status()) {
				case "failed" -> "Couldn't load the store.";
				case "loading", "idle" -> "Loading the store...";
				default -> "Nothing here yet.";
			};
			centered(g, text, 70, TEXT);
			if (Catalog.status().equals("failed")) {
				String why = Catalog.error().replace('\n', ' ');
				centered(g, why.length() > 70 ? why.substring(0, 70) + "..." : why, 86, DIM);
			}
		}

		int left = this.width / 2 - 156;
		if (selected != null) {
			g.text(this.font, selected.name, left, this.height - 104, selected.rarityColor(), true);
			g.text(this.font, selected.description, left, this.height - 92, DIM, true);
			g.text(this.font, selected.priceText(), left, this.height - 80, selected.priceColor(), true);
		} else if (!list.isEmpty()) {
			g.text(this.font, "Pick something to see the details.", left, this.height - 92, DIM, true);
		}

		int pages = Math.max(1, (list.size() + perPage - 1) / perPage);
		if (pages > 1) {
			centered(g, (page + 1) + " / " + pages, this.height - 56, TEXT);
		}
		if (Catalog.status().equals("preview")) {
			centered(g, "Preview items - the store isn't connected to the server yet.", this.height - 38, DIM);
		}
	}
}
