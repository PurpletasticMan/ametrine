package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Full screen look at one emote, on your own player
public class EmotePreviewScreen extends AmetrineScreen {
	private final Emote emote;
	private long startedAt = System.currentTimeMillis();

	public EmotePreviewScreen(Screen parent, Emote emote) {
		super(Component.literal(emote.name), parent);
		this.emote = emote;
	}

	@Override
	protected void init() {
		restart();
		addRenderableWidget(Button.builder(Component.literal("Replay"), b -> restart())
				.bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
		addBackButton("Back");
	}

	private void restart() {
		EmotePlayer.startPreview(emote);
		startedAt = System.currentTimeMillis();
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

		// play it again after a short pause when it isn't a looping one
		if (!EmotePlayer.previewing() && System.currentTimeMillis() - startedAt > (emote.length + 16) * 50L) {
			restart();
		}

		int box = Math.max(80, this.height - 130);
		int left = this.width / 2 - box / 2;
		if (!PreviewAvatar.draw(g, left, 40, left + box, 40 + box, box * 0.47f)) {
			long cycle = emote.length + 15;
			float tick = ((System.currentTimeMillis() - startedAt) / 50f) % cycle;
			int u = Math.max(2, Math.min(6, (this.height - 110) / 46));
			Mannequin.draw(g, emote, Math.min(tick, emote.length), this.width / 2, 44 + 14 * u, u);
		}
	}
}
