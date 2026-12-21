package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EmotePreviewScreen extends GalaxyScreen {
	private final Emote emote;
	private long startedAt = System.currentTimeMillis();

	public EmotePreviewScreen(Screen parent, Emote emote) {
		super(Component.literal(emote.name), parent);
		this.emote = emote;
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("Replay"), b -> startedAt = System.currentTimeMillis())
				.bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
		addBackButton("Back");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, emote.name, 14, ACCENT);
		centered(g, "Preview", 28, DIM);

		// loops with a short pause between runs
		long cycle = emote.length + 15;
		float tick = ((System.currentTimeMillis() - startedAt) / 50f) % cycle;
		tick = Math.min(tick, emote.length);

		int u = Math.max(2, Math.min(6, (this.height - 110) / 46));
		int top = 44 + 14 * u; // room above for emotes that grow the head
		Mannequin.draw(g, emote, tick, this.width / 2, top, u);
	}
}
