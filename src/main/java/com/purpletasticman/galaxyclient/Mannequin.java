package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;

// A flat, blocky player figure that acts out an emote. Used for previews.
public final class Mannequin {
	private static final int HEAD = 0xFFE0AAFF;
	private static final int BODY = 0xFF9D4EDD;
	private static final int ARM = 0xFFC77DFF;
	private static final int LEG = 0xFF5A189A;
	private static final int FACE = 0xFF240046;

	private Mannequin() {
	}

	// u = size of one model pixel on screen, the figure is 8u wide and 32u tall
	public static void draw(GuiGraphicsExtractor g, Emote emote, float tick, int centerX, int top, int u) {
		int y0 = top - Math.round(emote.sample("root", tick)[1] * u);

		limb(g, emote, "right_leg", tick, centerX - 2 * u, y0 + 20 * u, 12 * u, 4 * u, LEG);
		limb(g, emote, "left_leg", tick, centerX + 2 * u, y0 + 20 * u, 12 * u, 4 * u, LEG);

		g.fill(centerX - 4 * u, y0 + 8 * u, centerX + 4 * u, y0 + 20 * u, BODY);

		limb(g, emote, "right_arm", tick, centerX - 6 * u, y0 + 10 * u, 12 * u, 4 * u, ARM);
		limb(g, emote, "left_arm", tick, centerX + 6 * u, y0 + 10 * u, 12 * u, 4 * u, ARM);

		head(g, emote, tick, centerX, y0, u);
	}

	private static void head(GuiGraphicsExtractor g, Emote emote, float tick, int centerX, int y0, int u) {
		float[] rotation = emote.sample("head", tick);
		float[] scale = emote.sample("head:scale", tick, 1f);

		// the head grows from the neck, so the bottom edge stays put
		int w = Math.round(8 * u * scale[0] * (0.8f + 0.2f * (float) Math.cos(Math.toRadians(rotation[1]))));
		int h = Math.round(8 * u * scale[1]);
		int shift = Math.round((float) Math.sin(Math.toRadians(rotation[2])) * 2 * u);
		int left = centerX - w / 2 + shift;
		int bottom = y0 + 8 * u;

		g.fill(left, bottom - h, left + w, bottom, HEAD);
		int eye = Math.max(1, Math.round(u * scale[0]));
		int eyeY = bottom - h + Math.round(h * 0.4f);
		g.fill(left + Math.round(w * 0.25f), eyeY, left + Math.round(w * 0.25f) + eye, eyeY + eye, FACE);
		g.fill(left + Math.round(w * 0.75f) - eye, eyeY, left + Math.round(w * 0.75f), eyeY + eye, FACE);
	}

	// Rotations use the same angles as Blockbench: rotate around x, then y, then z.
	// Right arm out = positive z, left arm out = negative z.
	private static void limb(GuiGraphicsExtractor g, Emote emote, String part, float tick, int px, int py, int length, int thick, int color) {
		float[] a = emote.sample(part, tick);
		float[] pos = emote.sample(part + ":pos", tick);

		double ax = Math.toRadians(a[0]);
		double ay = Math.toRadians(-a[1]);
		double az = Math.toRadians(-a[2]);

		// a limb hanging straight down, turned by x, then y, then z
		double y1 = -Math.cos(ax);
		double z1 = -Math.sin(ax);
		double x2 = z1 * Math.sin(ay);
		double x3 = x2 * Math.cos(az) - y1 * Math.sin(az);
		double y3 = x2 * Math.sin(az) + y1 * Math.cos(az);

		float dx = (float) x3;
		float dy = (float) -y3;
		float shown = (float) Math.hypot(dx, dy) * length;

		float startX = px - pos[0] * thick / 4f;
		float startY = py - pos[1] * thick / 4f;
		float norm = Math.max(0.0001f, (float) Math.hypot(dx, dy));

		for (float d = 0; d <= shown; d += 0.5f) {
			int x = Math.round(startX + dx / norm * d - thick / 2f);
			int y = Math.round(startY + dy / norm * d - thick / 2f);
			g.fill(x, y, x + thick, y + thick, color);
		}
		// pointing straight at the viewer: show the end of the arm as a block
		if (shown < thick) {
			int x = Math.round(startX - thick / 2f);
			int y = Math.round(startY - thick / 2f);
			g.fill(x, y, x + thick, y + thick, color);
		}
	}
}
