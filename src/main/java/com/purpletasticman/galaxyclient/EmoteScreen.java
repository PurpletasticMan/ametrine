package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Opens with the emote key (R by default)
public class EmoteScreen extends GalaxyScreen {
	public EmoteScreen(Screen parent) {
		super(Component.literal("Emotes"), parent);
	}

	@Override
	protected void init() {
		int i = 0;
		for (var emote : EmoteLibrary.all().values()) {
			int x = this.width / 2 - 166 + (i % 3) * 112;
			int y = 44 + (i / 3) * 24;
			addRenderableWidget(Button.builder(Component.literal(emote.name), b -> this.minecraft.gui.setScreen(new EmotePreviewScreen(this, emote)))
					.bounds(x, y, 108, 20).build());
			i++;
		}
		addBackButton("Close");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, "EMOTES", 14, ACCENT);
		centered(g, "Pick one to preview it.", 28, DIM);
		centered(g, "Playing them on your character in the world comes in a later update.", this.height - 44, DIM);
	}
}
