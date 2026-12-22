package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;

// Shows your own player doing the emote. On the title screen there is no player yet,
// so a plain figure is used instead.
public class EmotePreviewScreen extends GalaxyScreen {
	private final Emote emote;
	private long startedAt = System.currentTimeMillis();

	public EmotePreviewScreen(Screen parent, Emote emote) {
		super(Component.literal(emote.name), parent);
		this.emote = emote;
	}

	@Override
	protected void init() {
		EmotePlayer.startPreview(emote);
		startedAt = System.currentTimeMillis();
		addRenderableWidget(Button.builder(Component.literal("Replay"), b -> {
			EmotePlayer.startPreview(emote);
			startedAt = System.currentTimeMillis();
		}).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
		addBackButton("Back");
	}

	@Override
	public void onClose() {
		EmotePlayer.stopPreview();
		super.onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, emote.name, 14, ACCENT);
		centered(g, "Preview", 28, DIM);

		if (this.minecraft.player != null) {
			// the emote itself is applied to the player model by PlayerModelMixin
			int box = Math.max(80, this.height - 130);
			int left = this.width / 2 - box / 2;
			EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
					g, left, 40, left + box, 40 + box, (int) (box * 0.43f), 0.0625F, this.minecraft.player);
		} else {
			long cycle = emote.length + 15;
			float tick = ((System.currentTimeMillis() - startedAt) / 50f) % cycle;
			int u = Math.max(2, Math.min(6, (this.height - 110) / 46));
			Mannequin.draw(g, emote, Math.min(tick, emote.length), this.width / 2, 44 + 14 * u, u);
		}
	}
}
