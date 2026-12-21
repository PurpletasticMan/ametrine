package com.purpletasticman.galaxyclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class GalaxyConfigScreen extends GalaxyScreen {
	public GalaxyConfigScreen(Screen parent) {
		super(Component.literal("Galaxy Client"), parent);
	}

	@Override
	protected void init() {
		var c = GalaxyConfig.get();
		int left = this.width / 2 - 154;
		int right = this.width / 2 + 4;

		toggle(left, 40, "Galaxy label", () -> c.showBranding, v -> c.showBranding = v);
		toggle(left, 64, "FPS", () -> c.showFps, v -> c.showFps = v);
		toggle(left, 88, "Recording timer", () -> c.showRecordingTimer, v -> c.showRecordingTimer = v);
		toggle(left, 112, "Keystrokes", () -> c.showKeystrokes, v -> c.showKeystrokes = v);
		toggle(left, 136, "Messages on screen", () -> c.showToasts, v -> c.showToasts = v);

		toggle(right, 40, "Streamer Mode", () -> c.streamerMode, v -> {
			c.streamerMode = v;
			StreamSafe.resetHiddenCount();
		});
		toggle(right, 64, "Streamer badge", () -> c.showStreamBadge, v -> c.showStreamBadge = v);
		toggle(right, 88, "Hide private chat", () -> c.hideWhispers, v -> c.hideWhispers = v);
		toggle(right, 112, "Hide IP addresses", () -> c.hideIpAddresses, v -> c.hideIpAddresses = v);

		addBackButton("Done");
	}

	private void toggle(int x, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
		var button = Button.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			GalaxyConfig.get().save();
			b.setMessage(label(name, get.getAsBoolean()));
		}).bounds(x, y, 150, 20).build();
		addRenderableWidget(button);
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, "GALAXY CLIENT", 16, ACCENT);
		centered(g, "Everything starts hidden. Blocked words: config/galaxyclient.json", 164, DIM);
		centered(g, "Made by " + GalaxyClient.AUTHOR, 178, DIM);
	}
}
