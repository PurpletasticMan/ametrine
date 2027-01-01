package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// The Wardrobe: your player on the left, cards in the middle, sections on the right.
public class WardrobeScreen extends AmetrineScreen {
	private enum Section {
		OUTFITS("Outfits", "outfit", Tex.OUTFITS),
		SKINS("Skins", "skin", Tex.SKINS),
		EMOTES("Emotes", "emote", Tex.EMOTES),
		COSMETICS("Cosmetics", "cosmetic", Tex.COSMETICS);

		final String label;
		final String kind;
		final Identifier icon;

		Section(String label, String kind, Identifier icon) {
			this.label = label;
			this.kind = kind;
			this.icon = icon;
		}
	}

	private static final String[] SORTS = {"Default", "Name", "Price: low to high", "Price: high to low", "Rarity"};
	private static final int PURPLE = 0xFF680CBA;
	private static final int DARK = 0xFF390666;
	private static final int STRIP = 0xFF600CAB;
	private static final int COINS = 0xFFD426FF;
	private static final int AMETRINE = 0xFFFF9526;
	private static final int CHIP_W = 46;
	private static final Emote IDLE = new Emote();

	private static Section lastSection = Section.COSMETICS;

	private Section section = lastSection;
	private int sort;
	private String query = "";
	private boolean searching;
	private StoreItem selected;
	private StoreItem hovered;
	private int scroll;
	private int maxScroll;
	private long idleSince;

	private int x0;
	private int y0;
	private int w;
	private int h;
	private int previewW;
	private int rightW;
	private int centerX;
	private int centerW;
	private int gx;
	private int gy;
	private int gw;
	private int gh;
	private int coinsX;
	private int ametrineX;

	private FlatButton buyButton;
	private IconButton sortButton;

	public WardrobeScreen(Screen parent) {
		super(Component.literal("Wardrobe"), parent);
		PreviewAvatar.resetRotation();
	}

	@Override
	protected void init() {
		Catalog.refresh(false);
		if (Account.state() == Account.State.SIGNED_OUT) {
			Account.refresh();
		}

		w = Math.min(this.width - 12, 520);
		h = Math.min(this.height - 12, 330);
		x0 = (this.width - w) / 2;
		y0 = (this.height - h) / 2;
		previewW = Math.max(112, w / 4);
		rightW = Math.max(100, w * 26 / 100);
		centerX = x0 + previewW;
		centerW = w - previewW - rightW;
		int rx = centerX + centerW;
		int header = 24;
		gx = centerX;
		gy = y0 + header;
		gw = centerW - 6;
		gh = h - header;

		addRenderableWidget(new Panel(x0 + 4, y0 + 4, w, h, 0x66000000, 0));
		addRenderableWidget(new Panel(x0, y0, previewW, h, PURPLE, 0));
		addRenderableWidget(new Panel(centerX, y0, centerW, h, DARK, 0));
		addRenderableWidget(new Panel(centerX, y0, centerW, header, PURPLE, 0));
		addRenderableWidget(new Panel(centerX + centerW - 6, y0, 6, h, STRIP, 0));
		addRenderableWidget(new Panel(rx, y0, rightW, h, DARK, 0));

		int rowY = y0 + 30;
		for (var s : Section.values()) {
			addRenderableWidget(new SectionButton(rx, rowY, rightW, 22, s.label, s.icon, s == section, b -> chooseSection(s)));
			rowY += 22;
		}
		addRenderableWidget(new FlatButton(rx + 8, y0 + h - 28, rightW - 16, 20, "Redeem code",
				b -> this.minecraft.gui.setScreen(new RedeemScreen(this)), FlatButton.Style.PANEL));

		ametrineX = centerX + centerW - 6 - 8 - CHIP_W;
		coinsX = ametrineX - 4 - CHIP_W;
		int searchX = coinsX - 6 - 16;
		int sortX = searchX - 2 - 16;

		sortButton = new IconButton(sortX, y0 + 4, Tex.SORT, b -> {
			sort = (sort + 1) % SORTS.length;
			scroll = 0;
			sortTip();
		});
		sortTip();
		addRenderableWidget(sortButton);

		var searchButton = new IconButton(searchX, y0 + 4, Tex.SEARCH, b -> {
			searching = !searching;
			if (!searching) {
				query = "";
			}
			scroll = 0;
			rebuildWidgets();
		});
		searchButton.setTooltip(Tooltip.create(Component.literal("Search")));
		addRenderableWidget(searchButton);

		if (searching) {
			var box = new EditBox(this.font, centerX + 6, y0 + 4, Math.max(40, sortX - centerX - 12), 16, Component.literal("Search"));
			box.setMaxLength(24);
			box.setHint(Component.literal("Search"));
			box.setValue(query);
			box.setResponder(text -> {
				query = text;
				scroll = 0;
			});
			addRenderableWidget(box);
			setFocused(box);
		}

		addRenderableWidget(new GridArea(gx, gy, gw, gh, b -> {
			if (hovered != null) {
				select(hovered);
			}
		}, this::drawGrid));

		addRenderableWidget(new FlatButton(x0 + 4, y0 + 4, 16, 16, "<", b -> onClose(), FlatButton.Style.PANEL));
		buyButton = new FlatButton(x0 + 6, y0 + h - 28, previewW - 12, 20, "Buy", b -> buy(), FlatButton.Style.PANEL);
		buyButton.active = false;
		addRenderableWidget(buyButton);
	}

	private void sortTip() {
		sortButton.setTooltip(Tooltip.create(Component.literal("Sort: " + SORTS[sort])));
	}

	private void chooseSection(Section next) {
		section = next;
		lastSection = next;
		scroll = 0;
		selected = null;
		EmotePlayer.stopPreview();
		rebuildWidgets();
	}

	private void select(StoreItem item) {
		selected = item;
		var emote = EmoteLibrary.forItem(item.id);
		if (item.isEmote() && emote != null) {
			EmotePlayer.startPreview(emote);
		} else {
			EmotePlayer.stopPreview();
		}
	}

	private void buy() {
		if (selected == null) {
			return;
		}
		if (Account.owns(selected.id) && Capes.exists(selected.id)) {
			var config = AmetrineConfig.get();
			config.equippedCape = selected.id.equals(config.equippedCape) ? "" : selected.id;
			config.save();
			return;
		}
		Account.buy(selected.id);
	}

	@Override
	public void onClose() {
		EmotePlayer.stopPreview();
		super.onClose();
	}

	// dragging anywhere that isn't a button turns your player
	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (super.mouseDragged(event, dragX, dragY)) {
			return true;
		}
		PreviewAvatar.rotate((float) dragX * 1.5f);
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (mouseX >= gx && mouseX <= gx + gw && mouseY >= gy && mouseY <= gy + gh) {
			scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(scrollY) * 20));
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	// ---- what's shown ----

	private Map<String, List<StoreItem>> visible() {
		String q = query.strip().toLowerCase(Locale.ROOT);
		List<StoreItem> items = new ArrayList<>();
		for (var item : Catalog.items()) {
			if (!section.kind.equals(item.kind)) {
				continue;
			}
			if (!q.isEmpty() && !item.name.toLowerCase(Locale.ROOT).contains(q)) {
				continue;
			}
			items.add(item);
		}
		switch (sort) {
			case 1 -> items.sort(Comparator.comparing((StoreItem i) -> i.name.toLowerCase(Locale.ROOT)));
			case 2 -> items.sort(Comparator.comparingInt((StoreItem i) -> i.price));
			case 3 -> items.sort(Comparator.comparingInt((StoreItem i) -> i.price).reversed());
			case 4 -> items.sort(Comparator.comparingInt((StoreItem i) -> Rarity.rank(i.rarity)).reversed());
			default -> { }
		}
		Map<String, List<StoreItem>> sections = new LinkedHashMap<>();
		for (var item : items) {
			sections.computeIfAbsent(item.sectionName(), k -> new ArrayList<>()).add(item);
		}
		return sections;
	}

	private void drawGrid(GuiGraphicsExtractor g) {
		int pad = 8;
		int gap = 6;
		int innerW = gw - pad * 2;
		int cols = Math.max(2, (innerW + gap) / (84 + gap));
		int side = (innerW - (cols - 1) * gap) / cols;
		int rowH = side + 20;

		var sections = visible();
		int content = 0;
		for (var list : sections.values()) {
			content += 16 + ((list.size() + cols - 1) / cols) * rowH + 4;
		}
		maxScroll = Math.max(0, content - (gh - pad * 2));
		scroll = Math.max(0, Math.min(scroll, maxScroll));

		hovered = null;
		g.enableScissor(gx, gy, gx + gw, gy + gh);
		int y = gy + pad - scroll;
		int mx = g.mouseX();
		int my = g.mouseY();
		for (var entry : sections.entrySet()) {
			g.text(this.font, entry.getKey(), gx + pad, y + 3, TEXT, true);
			g.fill(gx + pad + this.font.width(entry.getKey()) + 6, y + 7, gx + gw - pad, y + 8, 0xFF5A1F96);
			y += 16;
			var list = entry.getValue();
			for (int i = 0; i < list.size(); i++) {
				int cx = gx + pad + (i % cols) * (side + gap);
				int cy = y + (i / cols) * rowH;
				if (cy + rowH >= gy && cy <= gy + gh) {
					drawCard(g, list.get(i), cx, cy, side, mx, my);
				}
			}
			y += ((list.size() + cols - 1) / cols) * rowH + 4;
		}
		g.disableScissor();

		if (sections.isEmpty()) {
			String text = !query.isBlank() ? "Nothing matches your search."
					: switch (Catalog.status()) {
						case "failed" -> "Couldn't load the Wardrobe.";
						case "loading", "idle" -> "Loading...";
						default -> "Nothing here yet.";
					};
			g.text(this.font, text, gx + gw / 2 - this.font.width(text) / 2, gy + 40, TEXT, true);
			if (Catalog.status().equals("failed")) {
				String why = Ui.fit(this.font, Catalog.error().replace('\n', ' '), gw - 16);
				g.text(this.font, why, gx + gw / 2 - this.font.width(why) / 2, gy + 54, DIM, true);
			}
		}
		if (maxScroll > 0) {
			int track = gh - 8;
			int thumb = Math.max(14, track * (gh - pad * 2) / content);
			int top = gy + 4 + (track - thumb) * scroll / maxScroll;
			g.fill(gx + gw - 4, top, gx + gw - 2, top + thumb, 0xFF9D4EDD);
		}
	}

	private void drawCard(GuiGraphicsExtractor g, StoreItem item, int x, int y, int s, int mx, int my) {
		boolean over = mx >= x && mx < x + s && my >= y && my < y + s
				&& mx >= gx && mx < gx + gw && my >= gy && my < gy + gh;
		if (over) {
			hovered = item;
		}
		boolean picked = selected != null && selected.id.equals(item.id);

		// rarity: coloured border and a gradient inside
		g.fill(x, y, x + s, y + s, Rarity.border(item.rarity));
		int inner = s - 6;
		for (int i = 0; i < inner; i++) {
			int color = Rarity.mix(Rarity.top(item.rarity), Rarity.bottom(item.rarity), i / (float) Math.max(1, inner - 1));
			g.fill(x + 3, y + 3 + i, x + s - 3, y + 4 + i, color);
		}

		int u = Math.max(1, (s - 24) / 32);
		int art = 32 * u;
		ItemArt.draw(g, item, x + (s - art) / 2, y + (s - art) / 2 - 2, u);

		if (over || picked) {
			g.outline(x - 1, y - 1, s + 2, s + 2, 0xFFFFFFFF);
		}
		if (picked) {
			g.outline(x - 2, y - 2, s + 4, s + 4, 0xFFFFFFFF);
		}
		if (Account.owns(item.id)) {
			Icons.check(g, x + 5, y + 5);
		}

		String tag = !item.badgeText().isBlank() ? item.badgeText() : item.isFree() ? "FREE" : "";
		if (!tag.isEmpty()) {
			int tw = this.font.width(tag) + 8;
			int color = tag.equalsIgnoreCase("NEW") ? 0xFF3BE08F : tag.equalsIgnoreCase("FREE") ? 0xFFC9C92F : 0xFF9D4EDD;
			g.fill(x + s - 3 - tw, y + 3, x + s - 3, y + 15, color);
			g.text(this.font, tag, x + s - 3 - tw + 4, y + 5, 0xFFFFFFFF, true);
		}
		if (!item.isFree()) {
			Icons.currency(g, item.usesAmetrine(), x + 6, y + s - 13);
			g.text(this.font, String.valueOf(item.price), x + 17, y + s - 13, 0xFFFFFFFF, true);
		}
		g.text(this.font, Ui.fit(this.font, item.name, s), x, y + s + 4, 0xFFFFFFFF, true);
	}

	// ---- the rest of the screen ----

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);

		int rx = centerX + centerW;
		String title = "Wardrobe";
		int titleX = rx + rightW - this.font.width(title) * 2 - 10;
		g.pose().pushMatrix();
		g.pose().scaleAround(2f, titleX, y0 + 6);
		g.text(this.font, title, titleX, y0 + 6, 0xFFFFFFFF, true);
		g.pose().popMatrix();

		if (!searching) {
			g.text(this.font, section.label, centerX + 8, y0 + 8, 0xFFFFFFFF, true);
		}
		chip(g, coinsX, COINS, false, Account.coins());
		chip(g, ametrineX, AMETRINE, true, Account.ametrine());

		drawPreview(g);
		keepPreviewGoing();
		updateBuyButton();
	}

	private void chip(GuiGraphicsExtractor g, int x, int color, boolean ametrine, int value) {
		g.fill(x, y0 + 4, x + CHIP_W, y0 + 20, color);
		Icons.currency(g, ametrine, x + 4, y0 + 8);
		String text = !Account.ready() ? "--" : value >= 100000 ? value / 1000 + "k" : String.valueOf(value);
		g.text(this.font, text, x + 16, y0 + 8, 0xFFFFFFFF, true);
	}

	private void drawPreview(GuiGraphicsExtractor g) {
		int textTop = y0 + h - 108;
		int boxTop = y0 + 24;
		int boxBottom = textTop - 2;
		int boxH = boxBottom - boxTop;
		var emote = selected == null ? null : EmoteLibrary.forItem(selected.id);

		// a cape you pick is shown on the player, otherwise the one you wear
		String cape = selected != null && Capes.exists(selected.id) ? selected.id : AmetrineConfig.get().equippedCape;
		g.text(this.font, "Drag to turn", x0 + previewW / 2 - this.font.width("Drag to turn") / 2, boxBottom - 8, 0xFFB98CE8, false);
		if (!PreviewAvatar.draw(g, x0 + 4, boxTop, x0 + previewW - 4, boxBottom, boxH * 0.47f, cape)) {
			int u = Math.max(2, Math.min(5, boxH / 38));
			Emote shown = emote != null && selected.isEmote() ? emote : IDLE;
			float t = shown == IDLE ? 0 : (System.currentTimeMillis() / 50f) % (shown.length + 15);
			Mannequin.draw(g, shown, Math.min(t, shown.length), x0 + previewW / 2, boxTop + 8 + 3 * u, u);
		}

		int tx = x0 + 6;
		drawStatus(g, tx, textTop + 60);
		if (selected == null) {
			g.text(this.font, "Pick something to look at.", tx, textTop + 4, 0xFFD9B8FF, true);
			return;
		}
		if (!selected.isEmote()) {
			String note = "Preview on your player is coming";
			g.text(this.font, note, x0 + previewW / 2 - this.font.width(note) / 2, boxTop + 4, 0xFFD9B8FF, true);
		}

		g.text(this.font, Ui.fit(this.font, selected.name, previewW - 12), tx, textTop, 0xFFFFFFFF, true);
		g.text(this.font, Rarity.label(selected.rarity) + " - " + selected.sectionName(), tx, textTop + 11, Rarity.border(selected.rarity), true);
		var lines = Ui.wrap(this.font, selected.description, previewW - 12);
		for (int i = 0; i < Math.min(2, lines.size()); i++) {
			g.text(this.font, lines.get(i), tx, textTop + 24 + i * 10, 0xFFE9D5FF, true);
		}

		if (selected.isFree()) {
			g.text(this.font, "Free", tx, textTop + 48, 0xFFFFFFFF, true);
		} else if (!selected.isUnobtainable()) {
			Icons.currency(g, selected.usesAmetrine(), tx, textTop + 48);
			g.text(this.font, String.valueOf(selected.price), tx + 11, textTop + 48, 0xFFFFFFFF, true);
		}

	}

	// what the account is doing, or why it can't sign in. Shown whether or not something is selected.
	private void drawStatus(GuiGraphicsExtractor g, int x, int y) {
		if (Account.busy()) {
			g.text(this.font, "Working...", x, y, 0xFFE9D5FF, true);
			return;
		}
		String text = Account.message();
		boolean error = Account.messageIsError();
		if (text.isEmpty() && Account.state() == Account.State.ERROR) {
			text = "Couldn't sign in.";
			error = true;
		}
		var lines = Ui.wrap(this.font, text, previewW - 12);
		for (int i = 0; i < Math.min(2, lines.size()); i++) {
			g.text(this.font, lines.get(i), x, y + i * 10, error ? 0xFFFF9A9A : 0xFF9DFFB8, true);
		}
		if (Account.state() == Account.State.ERROR) {
			g.text(this.font, "Settings > Check connection", x, y + 20, 0xFFD9B8FF, true);
		}
	}

	// non-looping emotes end, so start them again after a short pause
	private void keepPreviewGoing() {
		var emote = selected == null ? null : EmoteLibrary.forItem(selected.id);
		if (emote != null && selected.isEmote() && !EmotePlayer.previewing()) {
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

	private void updateBuyButton() {
		String label = "Buy";
		boolean active = false;
		if (selected != null) {
			int have = selected.usesAmetrine() ? Account.ametrine() : Account.coins();
			if (Account.owns(selected.id) && Capes.exists(selected.id)) {
				label = selected.id.equals(AmetrineConfig.get().equippedCape) ? "Take off" : "Wear";
				active = true;
			} else if (Account.owns(selected.id)) {
				label = "Owned";
			} else if (selected.isUnobtainable()) {
				label = "Unobtainable";
			} else if (!Account.ready()) {
				label = Account.busy() ? "Signing in..." : "Buy";
			} else if (have < selected.price) {
				label = "Not enough";
			} else {
				label = selected.isFree() ? "Get" : "Buy";
				active = !Account.busy();
			}
		}
		buyButton.setMessage(Component.literal(label));
		buyButton.active = active;
	}
}
