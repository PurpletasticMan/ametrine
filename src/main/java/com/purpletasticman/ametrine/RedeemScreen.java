package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Type a code, get whatever it gives: currency, cosmetics, emotes
public class RedeemScreen extends AmetrineScreen {
	private EditBox box;
	private Button redeemButton;

	public RedeemScreen(Screen parent) {
		super(Component.literal("Redeem a code"), parent);
	}

	@Override
	protected void init() {
		if (Account.state() == Account.State.SIGNED_OUT) {
			Account.refresh();
		}

		box = new EditBox(this.font, this.width / 2 - 100, this.height / 2 - 24, 200, 20, Component.literal("Code"));
		box.setMaxLength(40);
		box.setHint(Component.literal("Enter your code"));
		addRenderableWidget(box);
		setFocused(box);

		redeemButton = Button.builder(Component.literal("Redeem"), b -> redeem())
				.bounds(this.width / 2 - 100, this.height / 2 + 2, 200, 20).build();
		addRenderableWidget(redeemButton);
		addBackButton("Back");
	}

	private void redeem() {
		String code = box.getValue().strip();
		if (!code.isEmpty()) {
			Account.redeem(code);
			box.setValue("");
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		redeemButton.active = !Account.busy() && !box.getValue().isBlank();
		super.extractRenderState(g);

		centered(g, "REDEEM A CODE", this.height / 2 - 56, ACCENT);
		centered(g, "Codes can give Purple Coins, Ametrine, cosmetics and emotes.", this.height / 2 - 42, DIM);

		int y = this.height / 2 + 32;
		if (Account.busy()) {
			centered(g, "Checking...", y, TEXT);
		} else {
			int color = Account.messageIsError() ? 0xFFFF6B6B : 0xFF7CFC9A;
			for (var line : Ui.wrap(this.font, Account.message(), 260)) {
				centered(g, line, y, color);
				y += 11;
			}
		}
	}
}
