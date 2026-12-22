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
			int x = this.width / 2 - 160 + (i % 2) * 164;
			int y = 44 + (i / 2) * 24;
			addRenderableWidget(Button.builder(Component.literal(emote.name), b -> {
				EmotePlayer.play(emote);
				this.minecraft.gui.setScreen(null);
				GalaxyHud.toast(emote.name + " - press F5 to see yourself, move to stop");
			}).bounds(x, y, 100, 20).build());
			addRenderableWidget(Button.builder(Component.literal("Preview"), b -> this.minecraft.gui.setScreen(new EmotePreviewScreen(this, emote)))
					.bounds(x + 102, y, 56, 20).build());
			i++;
		}

		var stop = Button.builder(Component.literal("Stop emote"), b -> {
			EmotePlayer.stop();
			rebuildWidgets();
		}).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build();
		stop.active = EmotePlayer.active();
		addRenderableWidget(stop);

		addBackButton("Close");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, "EMOTES", 14, ACCENT);
		centered(g, "Click a name to play it on your character, or Preview to watch it first.", 28, DIM);
	}
}
