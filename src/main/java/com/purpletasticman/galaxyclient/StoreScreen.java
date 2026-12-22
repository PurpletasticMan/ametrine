package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// The Store. Player and item details on the left, tabs and the card grid on the right.
public class StoreScreen extends GalaxyScreen {
	private static final String[] TABS = {"Emotes", "Cosmetics", "Redeem"};
	private static final int PANEL = 0xFF14101C;
	private static final int EDGE = 0xFF3C2A57;
	private static final int HEADER_H = 16;
	private static final int CARD_H = 62;
	private static final int CARD_ROW_H = CARD_H + 4;
	private static final Emote IDLE = new Emote();

	// a heading, or a row of up to three cards
	private static class Row {
		final String heading;
		final List<StoreItem> items;

		Row(String heading, List<StoreItem> items) {
			this.heading = heading;
			this.items = items;
		}

		int height() {
			return heading != null ? HEADER_H : CARD_ROW_H;
		}
	}

	private int tab;
	private int scroll;
	private int seenVersion = -1;
	private StoreItem selected;
	private long idleSince;

	private int x0;
	private int leftW;
	private int rightX;
	private int rightW;
	private int gridTop;
	private int gridBottom;
	private int panelBottom;

	private final List<String> headingText = new ArrayList<>();
	private final List<Integer> headingY = new ArrayList<>();

	public StoreScreen(Screen parent) {
		super(Component.literal("Galaxy Store"), parent);
	}

	private List<Row> rows() {
		String kind = tab == 0 ? "emote" : "cosmetic";
		Map<String, List<StoreItem>> sections = new LinkedHashMap<>();
		for (var item : Catalog.items()) {
			if (kind.equals(item.kind)) {
				sections.computeIfAbsent(item.sectionName(), k -> new ArrayList<>()).add(item);
			}
		}
		List<Row> rows = new ArrayList<>();
		for (var section : sections.entrySet()) {
			rows.add(new Row(section.getKey(), null));
			var list = section.getValue();
			for (int i = 0; i < list.size(); i += 3) {
				rows.add(new Row(null, list.subList(i, Math.min(i + 3, list.size()))));
			}
		}
		return rows;
	}

	// the first row we can start from and still have everything below it fit
	private int maxScroll(List<Row> rows) {
		int room = gridBottom - gridTop;
		int used = 0;
		int index = rows.size();
		while (index > 0 && used + rows.get(index - 1).height() <= room) {
			index--;
			used += rows.get(index).height();
		}
		return index;
	}

	@Override
	protected void init() {
		Catalog.refresh(false);
		seenVersion = Catalog.version();

		int total = Math.min(this.width - 20, 440);
		x0 = (this.width - total) / 2;
		leftW = 138;
		rightX = x0 + leftW + 6;
		rightW = total - leftW - 6;
		gridTop = 54;
		gridBottom = this.height - 14;
		panelBottom = this.height - 12;

		addRenderableWidget(new Panel(x0, 32, leftW, panelBottom - 32, PANEL, EDGE));
		addRenderableWidget(new Panel(rightX, 32, rightW, panelBottom - 32, PANEL, EDGE));
		addRenderableWidget(new Panel(rightX, 32, rightW, 18, 0xFF1C1428, 0));

		addRenderableWidget(new FlatButton(x0, 8, 20, 20, "<", b -> onClose(), FlatButton.Style.PANEL));
		int tx = rightX;
		for (int i = 0; i < TABS.length; i++) {
			final int index = i;
			int w = this.font.width(TABS[i]) + 14;
			var button = new FlatButton(tx, 8, w, 20, TABS[i], b -> {
				tab = index;
				scroll = 0;
				selected = null;
				EmotePlayer.stopPreview();
				rebuildWidgets();
			}, FlatButton.Style.TAB);
			button.setSelected(i == tab);
			addRenderableWidget(button);
			tx += w + 4;
		}

		if (tab < 2) {
			buildGrid();
		}

		var buy = new FlatButton(x0 + 6, panelBottom - 26, leftW - 12, 20, "Buy", b -> { }, FlatButton.Style.PANEL);
		buy.active = false; // buying needs the player signed in, that comes later
		addRenderableWidget(buy);
	}

	private void buildGrid() {
		headingText.clear();
		headingY.clear();

		var rows = rows();
		scroll = Math.max(0, Math.min(scroll, maxScroll(rows)));
		int cardW = (rightW - 12 - 10) / 3;
		int y = gridTop;

		for (int i = scroll; i < rows.size(); i++) {
			var row = rows.get(i);
			if (y + row.height() > gridBottom + 4) {
				break;
			}
			if (row.heading != null) {
				headingText.add(row.heading);
				headingY.add(y);
			} else {
				for (int c = 0; c < row.items.size(); c++) {
					var item = row.items.get(c);
					boolean picked = selected != null && selected.id.equals(item.id);
					addRenderableWidget(new StoreCard(rightX + 6 + c * (cardW + 5), y, cardW, CARD_H, item, picked, b -> select(item)));
				}
			}
			y += row.height();
		}
	}

	private void select(StoreItem item) {
		selected = item;
		var emote = EmoteLibrary.forItem(item.id);
		if (item.isEmote() && emote != null && this.minecraft.player != null) {
			EmotePlayer.startPreview(emote);
		} else {
			EmotePlayer.stopPreview();
		}
		rebuildWidgets();
	}

	@Override
	public void onClose() {
		EmotePlayer.stopPreview();
		super.onClose();
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (tab < 2 && mouseX >= rightX && mouseX <= rightX + rightW) {
			int next = Math.max(0, Math.min(maxScroll(rows()), scroll - (int) Math.signum(scrollY)));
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
		if (seenVersion != Catalog.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g);

		g.text(this.font, TABS[tab], rightX + 8, 37, 0xFFFFFFFF, true);
		int edge = rightX + rightW - 8;
		edge = chip(g, Icons.GEM8, "--", edge);
		chip(g, Icons.COIN8, "--", edge);

		if (tab < 2) {
			drawGrid(g);
		} else {
			centeredIn(g, "Redeem a code for Purple Coins or Amethyst.", gridTop + 30, TEXT);
			centeredIn(g, "Entering codes opens up once sign-in is set up.", gridTop + 44, DIM);
		}
		drawPreview(g);
		keepPreviewGoing();
	}

	private int chip(GuiGraphicsExtractor g, String[] icon, String text, int rightEdge) {
		int w = this.font.width(text);
		int x = rightEdge - w - 11;
		g.text(this.font, text, x, 37, TEXT, true);
		Icons.draw(g, icon, x + w + 3, 36);
		return x - 10;
	}

	private void centeredIn(GuiGraphicsExtractor g, String text, int y, int color) {
		g.text(this.font, text, rightX + rightW / 2 - this.font.width(text) / 2, y, color, true);
	}

	private void drawGrid(GuiGraphicsExtractor g) {
		for (int i = 0; i < headingText.size(); i++) {
			g.text(this.font, headingText.get(i), rightX + 8, headingY.get(i) + 4, ACCENT, true);
			g.fill(rightX + 8 + this.font.width(headingText.get(i)) + 6, headingY.get(i) + 8, rightX + rightW - 10, headingY.get(i) + 9, 0xFF2E2145);
		}

		var rows = rows();
		if (rows.isEmpty()) {
			String text = switch (Catalog.status()) {
				case "failed" -> "Couldn't load the store.";
				case "loading", "idle" -> "Loading the store...";
				default -> "Nothing here yet.";
			};
			centeredIn(g, text, gridTop + 30, TEXT);
			if (Catalog.status().equals("failed")) {
				String why = Catalog.error().replace('\n', ' ');
				centeredIn(g, Ui.fit(this.font, why, rightW - 16), gridTop + 44, DIM);
			}
			return;
		}

		int max = maxScroll(rows);
		if (max > 0) {
			int track = gridBottom - gridTop;
			int thumb = Math.max(14, track * (rows.size() - max) / rows.size());
			int top = gridTop + (track - thumb) * scroll / max;
			g.fill(rightX + rightW - 4, top, rightX + rightW - 2, top + thumb, 0xFF6A3FA0);
		}
	}

	private void drawPreview(GuiGraphicsExtractor g) {
		int textTop = panelBottom - 96;
		int boxTop = 36;
		int boxBottom = textTop - 4;
		int boxH = boxBottom - boxTop;

		var emote = selected == null ? null : EmoteLibrary.forItem(selected.id);
		if (this.minecraft.player != null) {
			// emotes are applied to the player model by PlayerModelMixin
			EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
					g, x0 + 6, boxTop, x0 + leftW - 6, boxBottom, (int) (boxH * 0.43f), 0.0625F, this.minecraft.player);
		} else {
			int u = Math.max(2, Math.min(5, boxH / 38));
			float tick = emote == null ? 0 : ((System.currentTimeMillis() / 50f) % (emote.length + 15));
			Mannequin.draw(g, emote == null ? IDLE : emote, Math.min(tick, emote == null ? 0 : emote.length),
					x0 + leftW / 2, boxTop + 8 + 3 * u, u);
		}

		if (selected == null) {
			g.text(this.font, "Pick something to look at.", x0 + 8, textTop + 4, DIM, true);
			return;
		}
		if (!selected.isEmote()) {
			String note = "Preview on your player is coming";
			g.text(this.font, note, x0 + leftW / 2 - this.font.width(note) / 2, boxTop + 3, DIM, true);
		}

		int tx = x0 + 8;
		g.text(this.font, Ui.fit(this.font, selected.name, leftW - 16), tx, textTop, selected.rarityColor(), true);
		g.text(this.font, selected.sectionName() + (selected.isEmote() ? " emote" : ""), tx, textTop + 11, DIM, true);
		var lines = Ui.wrap(this.font, selected.description, leftW - 16);
		for (int i = 0; i < Math.min(3, lines.size()); i++) {
			g.text(this.font, lines.get(i), tx, textTop + 24 + i * 10, TEXT, true);
		}
		String price = String.valueOf(selected.price);
		g.text(this.font, price, tx, textTop + 62, selected.priceColor(), true);
		Icons.draw(g, selected.isAmethyst() ? Icons.GEM8 : Icons.COIN8, tx + this.font.width(price) + 3, textTop + 61);
	}

	// non-looping emotes end, so start them again after a short pause
	private void keepPreviewGoing() {
		var emote = selected == null ? null : EmoteLibrary.forItem(selected.id);
		if (emote != null && selected.isEmote() && this.minecraft.player != null && !EmotePlayer.previewing()) {
			long now = System.currentTimeMillis();
			if (idleSince == 0) {
				idleSince = now;
			} else if (now - idleSince > 800) {
				EmotePlayer.startPreview(emote);
				idleSince = 0;
			}
		} else {
			idleSince = 0;
		}
	}
}
