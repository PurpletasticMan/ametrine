package com.purpletasticman.ametrine;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class AmetrineHud {
	private static final int BG = 0xC0140A24;
	private static final int BORDER = 0xFF9D4EDD;
	private static final int ACCENT = 0xFFC77DFF;
	private static final int TEXT = 0xFFE0AAFF;
	private static final int DIM = 0xFF9D7BC9;
	private static final int KEY_DOWN = 0xFFC77DFF;
	private static final int KEY_DOWN_TEXT = 0xFF240046;
	private static final int REC = 0xFFFF4D6D;

	private static final long TOAST_MS = 2500;
	private static final List<String> toastText = new ArrayList<>();
	private static final List<Long> toastEnd = new ArrayList<>();

	private static long fpsStart = System.nanoTime();
	private static int frames;
	private static int fps;

	private AmetrineHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(AmetrineClient.MOD_ID, "hud"), AmetrineHud::draw);
	}

	public static void toast(String text) {
		if (!AmetrineConfig.get().showToasts) {
			return;
		}
		toastText.add(text);
		toastEnd.add(System.currentTimeMillis() + TOAST_MS);
		if (toastText.size() > 4) {
			toastText.remove(0);
			toastEnd.remove(0);
		}
	}

	private static void draw(GuiGraphicsExtractor g) {
		var mc = Minecraft.getInstance();
		var config = AmetrineConfig.get();

		frames++;
		long now = System.nanoTime();
		if (now - fpsStart >= 1_000_000_000L) {
			fps = frames;
			frames = 0;
			fpsStart = now;
		}

		infoPanel(g, mc.font, config);
		if (config.showKeystrokes) {
			keystrokes(g, mc);
		}
		toasts(g, mc);
	}

	private static void infoPanel(GuiGraphicsExtractor g, Font font, AmetrineConfig config) {
		List<String> lines = new ArrayList<>();
		List<Integer> colors = new ArrayList<>();

		if (config.showBranding) {
			lines.add("AMETRINE");
			colors.add(ACCENT);
		}
		if (config.showFps) {
			lines.add("FPS  " + fps);
			colors.add(TEXT);
		}
		if (config.showRecordingTimer) {
			lines.add("REC  " + ClipMarkers.formatElapsed());
			colors.add(REC);
		}
		if (config.streamerMode && config.showStreamBadge) {
			lines.add("STREAM SAFE  (" + StreamSafe.hiddenCount() + " hidden)");
			colors.add(ACCENT);
		}
		if (config.showBranding) {
			lines.add("by " + AmetrineClient.AUTHOR);
			colors.add(DIM);
		}
		if (lines.isEmpty()) {
			return;
		}

		int widest = 0;
		for (var line : lines) {
			widest = Math.max(widest, font.width(line));
		}
		int w = widest + 12;
		int h = lines.size() * 11 + 8;
		int x = 4;
		int y = 4;

		g.fill(x, y, x + w, y + h, BG);
		g.outline(x, y, w, h, BORDER);
		g.fill(x, y, x + 2, y + h, ACCENT);

		for (int i = 0; i < lines.size(); i++) {
			g.text(font, lines.get(i), x + 7, y + 5 + i * 11, colors.get(i), true);
		}
	}

	private static void keystrokes(GuiGraphicsExtractor g, Minecraft mc) {
		int s = 20;
		int gap = 2;
		int x = 4;
		int y = mc.getWindow().getGuiScaledHeight() - 4 - (s * 2 + gap + 12);
		var o = mc.options;

		key(g, mc.font, "W", x + s + gap, y, s, s, o.keyUp.isDown());
		key(g, mc.font, "A", x, y + s + gap, s, s, o.keyLeft.isDown());
		key(g, mc.font, "S", x + s + gap, y + s + gap, s, s, o.keyDown.isDown());
		key(g, mc.font, "D", x + (s + gap) * 2, y + s + gap, s, s, o.keyRight.isDown());
		key(g, mc.font, "SPACE", x, y + (s + gap) * 2, s * 3 + gap * 2, 10, o.keyJump.isDown());
	}

	private static void key(GuiGraphicsExtractor g, Font font, String label, int x, int y, int w, int h, boolean down) {
		g.fill(x, y, x + w, y + h, down ? KEY_DOWN : BG);
		g.outline(x, y, w, h, BORDER);
		g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, down ? KEY_DOWN_TEXT : TEXT, false);
	}

	private static void toasts(GuiGraphicsExtractor g, Minecraft mc) {
		long now = System.currentTimeMillis();
		for (int i = toastEnd.size() - 1; i >= 0; i--) {
			if (toastEnd.get(i) < now) {
				toastEnd.remove(i);
				toastText.remove(i);
			}
		}

		var font = mc.font;
		int mid = mc.getWindow().getGuiScaledWidth() / 2;
		int y = 12;
		for (var text : toastText) {
			int w = font.width(text) + 16;
			int x = mid - w / 2;
			g.fill(x, y, x + w, y + 16, BG);
			g.outline(x, y, w, 16, BORDER);
			g.fill(x, y, x + w, y + 1, ACCENT);
			g.text(font, text, x + 8, y + 4, TEXT, true);
			y += 19;
		}
	}
}
