package com.purpletasticman.ametrine;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AmetrineConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final int CURRENT_VERSION = 2;
	private static AmetrineConfig instance;

	public int configVersion = CURRENT_VERSION;

	// everything on screen starts hidden, the player turns on what they want
	public boolean showBranding = false;
	public boolean showFps = false;
	public boolean showRecordingTimer = false;
	public boolean showKeystrokes = false;
	public boolean showStreamBadge = false;
	public boolean showToasts = true; // only appear after you press a Ametrine key

	public boolean streamerMode = false;
	public boolean hideWhispers = true;
	public boolean hideIpAddresses = true;
	public List<String> blockedWords = new ArrayList<>();

	// the cape you wear (an item id), empty for none
	public String equippedCape = "";

	// the 8 slots of the emote wheel, an empty string is an empty slot
	public List<String> emoteWheel = new ArrayList<>();

	private AmetrineConfig() {
	}

	public static AmetrineConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("ametrine.json");
	}

	private static AmetrineConfig load() {
		var file = file();
		if (Files.exists(file)) {
			try {
				var loaded = GSON.fromJson(Files.readString(file), AmetrineConfig.class);
				if (loaded != null) {
					if (loaded.blockedWords == null) {
						loaded.blockedWords = new ArrayList<>();
					}
					if (loaded.configVersion < CURRENT_VERSION) {
						// older files had the HUD switched on, start clean
						loaded.showBranding = false;
						loaded.showFps = false;
						loaded.showRecordingTimer = false;
						loaded.showKeystrokes = false;
						loaded.showStreamBadge = false;
						loaded.configVersion = CURRENT_VERSION;
						loaded.save();
					}
					return loaded;
				}
			} catch (Exception e) {
				AmetrineClient.LOGGER.warn("Couldn't read {}, using defaults", file, e);
			}
		}
		var fresh = new AmetrineConfig();
		fresh.save();
		return fresh;
	}

	// until you change a slot the wheel holds the first eight emotes
	public List<String> wheel() {
		List<String> ids = new ArrayList<>();
		if (emoteWheel == null || emoteWheel.isEmpty()) {
			ids.addAll(EmoteLibrary.all().keySet());
		} else {
			ids.addAll(emoteWheel);
		}
		while (ids.size() < 8) {
			ids.add("");
		}
		return ids.subList(0, 8);
	}

	public void setWheelSlot(int slot, String emoteId) {
		var ids = new ArrayList<>(wheel());
		ids.set(slot, emoteId);
		emoteWheel = ids;
		save();
	}

	public void save() {
		try {
			var file = file();
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(this));
		} catch (IOException e) {
			AmetrineClient.LOGGER.warn("Couldn't save config", e);
		}
	}
}
