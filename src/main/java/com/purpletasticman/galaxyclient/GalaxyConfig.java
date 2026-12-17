package com.purpletasticman.galaxyclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class GalaxyConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static GalaxyConfig instance;

	public boolean hudEnabled = false;
	public boolean showFps = true;
	public boolean showRecordingTimer = true;
	public boolean showKeystrokes = true;
	public boolean showToasts = true;

	public boolean streamerMode = false;
	public boolean hideWhispers = true;
	public boolean hideIpAddresses = true;
	public List<String> blockedWords = new ArrayList<>();

	private GalaxyConfig() {
	}

	public static GalaxyConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("galaxyclient.json");
	}

	private static GalaxyConfig load() {
		var file = file();
		if (Files.exists(file)) {
			try {
				var loaded = GSON.fromJson(Files.readString(file), GalaxyConfig.class);
				if (loaded != null) {
					if (loaded.blockedWords == null) {
						loaded.blockedWords = new ArrayList<>();
					}
					return loaded;
				}
			} catch (Exception e) {
				GalaxyClient.LOGGER.warn("Couldn't read {}, using defaults", file, e);
			}
		}
		var fresh = new GalaxyConfig();
		fresh.save();
		return fresh;
	}

	public void save() {
		try {
			var file = file();
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(this));
		} catch (IOException e) {
			GalaxyClient.LOGGER.warn("Couldn't save config", e);
		}
	}
}
