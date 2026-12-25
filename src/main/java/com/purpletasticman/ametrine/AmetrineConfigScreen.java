package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class AmetrineConfigScreen extends AmetrineScreen {
	private FlatButton discordButton;
	private long lastPoll;

	public AmetrineConfigScreen(Screen parent) {
		super(Component.literal("Ametrine"), parent);
	}

	@Override
	protected void init() {
		if (Account.state() == Account.State.SIGNED_OUT) {
			Account.refresh();
		}
		var c = AmetrineConfig.get();
		int left = this.width / 2 - 154;
		int right = this.width / 2 + 4;

		toggle(left, 40, "Ametrine label", () -> c.showBranding, v -> c.showBranding = v);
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

		discordButton = new FlatButton(left, 146, 150, 20, "Link Discord", b -> {
			if (Account.discord() != null) {
				Account.unlink();
			} else {
				Account.linkStart();
			}
		}, FlatButton.Style.PANEL);
		addRenderableWidget(discordButton);
		addRenderableWidget(new FlatButton(right, 146, 150, 20, "Check connection",
				b -> this.minecraft.gui.setScreen(new DiagnosticsScreen(this)), FlatButton.Style.PANEL));

		addBackButton("Done");
	}

	private void toggle(int x, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
		var button = Button.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			AmetrineConfig.get().save();
			b.setMessage(label(name, get.getAsBoolean()));
		}).bounds(x, y, 150, 20).build();
		addRenderableWidget(button);
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		discordButton.setMessage(Component.literal(Account.discord() != null ? "Unlink Discord" : "Link Discord"));
		discordButton.active = !Account.busy() && Account.state() != Account.State.SIGNED_OUT;
		super.extractRenderState(g);
		Tex.draw(g, Tex.DISCORD, discordButton.getX() + 4, discordButton.getY() + 2, 16);

		centered(g, "AMETRINE", 16, ACCENT);
		drawDiscordStatus(g);
		centered(g, "Everything starts hidden. Blocked words: config/ametrine.json", this.height - 58, DIM);
		centered(g, "Made by " + AmetrineClient.AUTHOR, this.height - 46, DIM);
	}

	// after you press Link Discord the code is shown here and we check every few seconds
	private void drawDiscordStatus(GuiGraphicsExtractor g) {
		int y = 170;
		if (Account.busy()) {
			centered(g, "Working...", y, TEXT);
		} else if (Account.discord() != null) {
			centered(g, "Linked as " + Account.discord(), y, 0xFF8EA1FF);
		} else if (!Account.linkCode().isEmpty() && Account.linkSecondsLeft() > 0) {
			centered(g, "Type /link " + Account.linkCode() + " in our Discord (" + Account.linkSecondsLeft() + "s)", y, 0xFF8EA1FF);
			if (!Backend.DISCORD_INVITE.isBlank()) {
				centered(g, Backend.DISCORD_INVITE, y + 11, DIM);
			}
			long now = System.currentTimeMillis();
			if (now - lastPoll > 4000) {
				lastPoll = now;
				Account.refresh();
			}
		} else if (!Account.message().isEmpty()) {
			centered(g, Account.message(), y, Account.messageIsError() ? 0xFFFF9A9A : TEXT);
		}
	}
}
