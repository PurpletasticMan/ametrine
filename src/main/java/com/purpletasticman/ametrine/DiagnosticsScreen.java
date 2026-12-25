package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Shows what Diagnostics found. A screenshot of this screen is all that's needed to see what's wrong.
public class DiagnosticsScreen extends AmetrineScreen {
	public DiagnosticsScreen(Screen parent) {
		super(Component.literal("Check connection"), parent);
	}

	@Override
	protected void init() {
		Diagnostics.run();
		addRenderableWidget(Button.builder(Component.literal("Run again"), b -> Diagnostics.run())
				.bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
		addBackButton("Back");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		centered(g, "CHECK CONNECTION", 12, ACCENT);
		if (Diagnostics.running() && Diagnostics.lines().isEmpty()) {
			centered(g, "Checking...", 34, TEXT);
		}
		int y = 30;
		for (var line : Diagnostics.lines()) {
			int color = line.startsWith("OK") ? 0xFF9DFFB8 : line.startsWith("FAIL") ? 0xFFFF9A9A : TEXT;
			String shown = Ui.fit(this.font, line, this.width - 24);
			g.text(this.font, shown, 12, y, color, true);
			y += 11;
		}
		if (Diagnostics.running() && !Diagnostics.lines().isEmpty()) {
			g.text(this.font, "...", 12, y, DIM, true);
		}
	}
}
