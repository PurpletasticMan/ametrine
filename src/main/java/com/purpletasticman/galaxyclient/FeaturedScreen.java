package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

import java.util.Locale;

// Featured servers laid out like the normal server list.
// Click one to select it, click it again quickly (or press Join) to connect.
public class FeaturedScreen extends GalaxyTabScreen {
	private static final int ROW_H = 36;

	private int scroll;
	private int selected = -1;
	private int seenVersion = -1;
	private int lastClicked = -1;
	private long lastClickAt;
	private String notice = "";

	private int listLeft;
	private int listWidth;
	private int listTop;
	private int listBottom;

	public FeaturedScreen(Screen multiplayer) {
		super(Component.literal("Featured"), multiplayer, 1);
	}

	private int visibleRows() {
		return Math.max(1, (listBottom - listTop) / ROW_H);
	}

	@Override
	protected void init() {
		listWidth = Math.min(this.width - 24, 320);
		listLeft = (this.width - listWidth) / 2;
		listTop = 36;
		listBottom = this.height - 66;

		addRenderableWidget(new Panel(0, listTop - 2, this.width, listBottom - listTop + 4, 0x80000000, 0));
		super.init();

		FeaturedList.refresh(false);
		seenVersion = FeaturedList.version();

		var list = FeaturedList.entries();
		int maxScroll = Math.max(0, list.size() - visibleRows());
		scroll = Math.max(0, Math.min(scroll, maxScroll));
		for (int k = 0; k < visibleRows() && scroll + k < list.size(); k++) {
			final int index = scroll + k;
			var entry = list.get(index);
			addRenderableWidget(new ServerRow(listLeft, listTop + k * ROW_H, listWidth - 6, ROW_H - 2, entry, index == selected, b -> {
				long now = System.currentTimeMillis();
				if (lastClicked == index && now - lastClickAt < 400) {
					join(entry);
				}
				lastClicked = index;
				lastClickAt = now;
				selected = index;
				rebuildWidgets();
			}));
		}

		boolean picked = selected >= 0 && selected < list.size();
		int left = this.width / 2 - 154;
		var joinButton = Button.builder(Component.literal("Join Server"), b -> join(list.get(selected)))
				.bounds(left, this.height - 52, 100, 20).build();
		var addButton = Button.builder(Component.literal("Add to Favourites"), b -> addToFavourites(list.get(selected)))
				.bounds(left + 104, this.height - 52, 100, 20).build();
		var copyButton = Button.builder(Component.literal("Copy IP"), b -> copyAddress(list.get(selected)))
				.bounds(left + 208, this.height - 52, 100, 20).build();
		joinButton.active = picked;
		addButton.active = picked;
		copyButton.active = picked;
		addRenderableWidget(joinButton);
		addRenderableWidget(addButton);
		addRenderableWidget(copyButton);

		addRenderableWidget(Button.builder(Component.literal("Refresh"), b -> {
			FeaturedList.refresh(true);
			rebuildWidgets();
		}).bounds(left, this.height - 28, 152, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(left + 156, this.height - 28, 152, 20).build());
	}

	private void join(FeaturedList.Entry entry) {
		var data = new ServerData(entry.name, entry.address, ServerData.Type.OTHER);
		ConnectScreen.startConnecting(parent, this.minecraft, ServerAddress.parseString(entry.address), data, false, null);
	}

	private void copyAddress(FeaturedList.Entry entry) {
		this.minecraft.keyboardHandler.setClipboard(entry.address);
		notice = "Copied " + entry.address;
	}

	// goes into the normal server list, which is what the Favourites tab shows
	private void addToFavourites(FeaturedList.Entry entry) {
		var servers = new ServerList(this.minecraft);
		servers.load();
		for (int i = 0; i < servers.size(); i++) {
			var existing = servers.get(i);
			if (existing != null && existing.ip != null && same(existing.ip, entry.address)) {
				notice = entry.name + " is already in your Favourites";
				return;
			}
		}
		servers.add(new ServerData(entry.name, entry.address, ServerData.Type.OTHER), false);
		servers.save();
		notice = "Added " + entry.name + " to your Favourites";
	}

	private static boolean same(String a, String b) {
		String left = a.strip().toLowerCase(Locale.ROOT);
		String right = b.strip().toLowerCase(Locale.ROOT);
		return left.equals(right) || left.equals(right + ":25565") || right.equals(left + ":25565");
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int max = Math.max(0, FeaturedList.entries().size() - visibleRows());
		if (max > 0 && mouseY >= listTop && mouseY <= listBottom) {
			int next = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
			if (next != scroll) {
				scroll = next;
				rebuildWidgets();
			}
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (seenVersion != FeaturedList.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g);

		var list = FeaturedList.entries();
		if (list.isEmpty()) {
			String text = switch (FeaturedList.status()) {
				case "failed" -> "Couldn't load the featured list.";
				case "ok" -> "Nothing is featured right now.";
				default -> "Loading...";
			};
			centered(g, text, listTop + 20, TEXT);
			if (FeaturedList.status().equals("failed")) {
				centered(g, Ui.fit(this.font, FeaturedList.error().replace('\n', ' '), listWidth), listTop + 34, DIM);
			}
		} else if (list.size() > visibleRows()) {
			int max = list.size() - visibleRows();
			int track = listBottom - listTop;
			int thumb = Math.max(14, track * visibleRows() / list.size());
			int top = listTop + (track - thumb) * scroll / max;
			g.fill(listLeft + listWidth - 3, top, listLeft + listWidth - 1, top + thumb, 0xFF808080);
		}

		if (!notice.isEmpty()) {
			centered(g, notice, listBottom + 6, ACCENT);
		}
	}
}
