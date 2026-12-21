package com.purpletasticman.galaxyclient;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// Emotes that ship inside the mod. The list is assets/galaxyclient/emotes/index.json:
//   id    - same id as the row in the store_items table
//   file  - the json next to it (either our own format or a Blockbench export)
//   name  - shown in the menus (optional)
//   speed - playback speed in percent, 100 is normal (optional)
//   loop  - true or false, overrides what the file says (optional)
public final class EmoteLibrary {
	private static final String FOLDER = "/assets/galaxyclient/emotes/";
	private static Map<String, Emote> loaded;

	private EmoteLibrary() {
	}

	public static Map<String, Emote> all() {
		if (loaded == null) {
			loaded = load();
		}
		return loaded;
	}

	// store items use the same id, preview items have a "preview_" in front
	public static Emote forItem(String itemId) {
		if (itemId == null) {
			return null;
		}
		return all().get(itemId.startsWith("preview_") ? itemId.substring(8) : itemId);
	}

	private static Map<String, Emote> load() {
		var map = new LinkedHashMap<String, Emote>();
		var index = read("index.json");
		if (index == null || !index.has("emotes")) {
			GalaxyClient.LOGGER.warn("emotes/index.json is missing");
			return map;
		}

		for (var element : index.getAsJsonArray("emotes")) {
			try {
				var entry = element.getAsJsonObject();
				String id = entry.get("id").getAsString();
				var json = read(entry.get("file").getAsString());
				if (json == null) {
					GalaxyClient.LOGGER.warn("Emote file for {} not found", id);
					continue;
				}

				String name = entry.has("name") ? entry.get("name").getAsString() : title(id);
				Emote emote;
				if (json.has("animations")) {
					emote = BlockbenchImport.convert(json, id, name);
				} else {
					emote = new Gson().fromJson(json, Emote.class);
				}
				if (emote == null) {
					GalaxyClient.LOGGER.warn("Couldn't read emote {}", id);
					continue;
				}

				emote.id = id;
				emote.name = name;
				if (entry.has("loop")) {
					emote.loop = entry.get("loop").getAsBoolean();
				}
				if (entry.has("speed")) {
					emote.applySpeed(entry.get("speed").getAsFloat());
				}
				map.put(id, emote);
			} catch (Exception e) {
				GalaxyClient.LOGGER.warn("Bad entry in emotes/index.json", e);
			}
		}
		return map;
	}

	private static JsonObject read(String file) {
		try (var in = EmoteLibrary.class.getResourceAsStream(FOLDER + file)) {
			if (in == null) {
				return null;
			}
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (Exception e) {
			GalaxyClient.LOGGER.warn("Couldn't read {}", file, e);
			return null;
		}
	}

	private static String title(String id) {
		var out = new StringBuilder();
		for (var word : id.split("_")) {
			if (!word.isEmpty()) {
				out.append(out.length() > 0 ? " " : "")
						.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
			}
		}
		return out.toString();
	}
}
