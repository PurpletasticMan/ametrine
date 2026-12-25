package com.purpletasticman.ametrine;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Ametrine - made by PurpletasticMan
public class AmetrineClient implements ClientModInitializer {
	public static final String MOD_ID = "ametrine";
	public static final String AUTHOR = "PurpletasticMan";
	public static final Logger LOGGER = LoggerFactory.getLogger("Ametrine");

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	@Override
	public void onInitializeClient() {
		var version = FabricLoader.getInstance().getModContainer(MOD_ID)
				.map(c -> c.getMetadata().getVersion().getFriendlyString())
				.orElse("dev");
		LOGGER.info("Ametrine {} by {}", version, AUTHOR);

		var config = AmetrineConfig.get();

		var hudKey = bind("toggle_hud", InputConstants.KEY_H);
		var streamerKey = bind("toggle_streamer", InputConstants.KEY_K);
		var markerKey = bind("clip_marker", InputConstants.KEY_J);
		var resetKey = bind("reset_timer", -1); // not bound until the player picks a key
		var emoteKey = bind("emote_menu", InputConstants.KEY_R);

		AmetrineHud.register();
		AmetrineMenus.register();

		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || !StreamSafe.shouldHide(message));
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> !StreamSafe.shouldHide(message));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			EmotePlayer.tick(client);
			while (hudKey.consumeClick()) {
				boolean anyOn = config.showFps || config.showRecordingTimer || config.showKeystrokes || config.showBranding;
				config.showFps = !anyOn;
				config.showRecordingTimer = !anyOn;
				config.showKeystrokes = !anyOn;
				config.showBranding = false;
				config.save();
				AmetrineHud.toast("HUD " + (anyOn ? "off" : "on"));
			}
			while (streamerKey.consumeClick()) {
				config.streamerMode = !config.streamerMode;
				config.save();
				StreamSafe.resetHiddenCount();
				AmetrineHud.toast("Streamer mode " + (config.streamerMode ? "on" : "off"));
			}
			while (markerKey.consumeClick()) {
				AmetrineHud.toast("Marker saved at " + ClipMarkers.addMarker());
			}
			while (emoteKey.consumeClick()) {
				client.gui.setScreen(new EmoteWheelScreen(null));
			}
			while (resetKey.consumeClick()) {
				ClipMarkers.resetTimer();
				AmetrineHud.toast("Timer reset");
			}
		});
	}

	private static KeyMapping bind(String name, int key) {
		return KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.ametrine." + name, InputConstants.Type.KEYBOARD, key, CATEGORY));
	}
}
