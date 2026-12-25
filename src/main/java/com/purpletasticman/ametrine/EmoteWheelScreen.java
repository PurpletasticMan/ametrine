package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// The emote wheel, opens with R. Eight slots around a circle, click one to play it.
// Edit wheel lets you change what is in each slot.
public class EmoteWheelScreen extends AmetrineScreen {
	private static final int SLOTS = 8;

	private boolean editing;
	private int seenAccount = -1;

	public EmoteWheelScreen(Screen parent) {
		super(Component.literal("Emotes"), parent);
	}

	@Override
	protected void init() {
		Catalog.refresh(false);
		if (Account.state() == Account.State.SIGNED_OUT) {
			Account.refresh();
		}
		seenAccount = Account.version();

		var wheel = AmetrineConfig.get().wheel();
		int cx = this.width / 2;
		int cy = this.height / 2;
		int radius = Math.max(50, Math.min(84, (this.height - 110) / 2));

		for (int i = 0; i < SLOTS; i++) {
			final int slot = i;
			double angle = Math.toRadians(i * 45);
			int x = cx + (int) Math.round(Math.sin(angle) * radius) - 48;
			int y = cy - (int) Math.round(Math.cos(angle) * radius) - 10;

			var emote = EmoteLibrary.all().get(wheel.get(i));
			boolean locked = emote != null && EmoteScreen.locked(emote);
			String label = emote == null ? "(empty)" : locked ? emote.name + " (locked)" : emote.name;
			var button = Button.builder(Component.literal(label), b -> pressed(slot)).bounds(x, y, 96, 20).build();
			button.active = editing || (emote != null && !locked);
			addRenderableWidget(button);
		}

		var stop = Button.builder(Component.literal("Stop"), b -> {
			EmotePlayer.stop();
			rebuildWidgets();
		}).bounds(cx - 30, cy - 10, 60, 20).build();
		stop.active = EmotePlayer.active();
		addRenderableWidget(stop);

		addRenderableWidget(Button.builder(Component.literal(editing ? "Done editing" : "Edit wheel"), b -> {
			editing = !editing;
			rebuildWidgets();
		}).bounds(8, this.height - 28, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("All emotes"), b -> this.minecraft.gui.setScreen(new EmoteScreen(this)))
				.bounds(this.width - 108, this.height - 28, 100, 20).build());
	}

	private void pressed(int slot) {
		if (editing) {
			this.minecraft.gui.setScreen(new EmoteScreen(this, emote -> AmetrineConfig.get().setWheelSlot(slot, emote.id)));
			return;
		}
		var emote = EmoteLibrary.all().get(AmetrineConfig.get().wheel().get(slot));
		if (emote != null) {
			EmotePlayer.play(emote);
			this.minecraft.gui.setScreen(null);
			AmetrineHud.toast(emote.name + " - press F5 to see yourself, move to stop");
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (seenAccount != Account.version()) {
			rebuildWidgets();
		}
		super.extractRenderState(g);
		centered(g, editing ? "Click a slot to change it" : "EMOTES", 10, ACCENT);
		if (!editing) {
			centered(g, "Move or jump to stop an emote", 22, DIM);
		}
	}
}
