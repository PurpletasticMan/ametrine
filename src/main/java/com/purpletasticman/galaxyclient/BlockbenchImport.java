package com.purpletasticman.galaxyclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Reads an animation exported from Blockbench (the "animations" / "bones" json)
public final class BlockbenchImport {
	private BlockbenchImport() {
	}

	public static Emote convert(JsonObject root, String id, String name) {
		var animations = root.getAsJsonObject("animations");
		if (animations == null || animations.size() == 0) {
			return null;
		}
		var first = animations.entrySet().iterator().next().getValue();
		if (!first.isJsonObject()) {
			return null;
		}
		var animation = first.getAsJsonObject();

		var tracks = new LinkedHashMap<String, List<Emote.Key>>();
		float latest = 0;
		if (animation.has("bones") && animation.get("bones").isJsonObject()) {
			for (var bone : animation.getAsJsonObject("bones").entrySet()) {
				var part = part(bone.getKey());
				if (part == null || !bone.getValue().isJsonObject()) {
					continue;
				}
				var channels = bone.getValue().getAsJsonObject();
				latest = Math.max(latest, channel(channels, "rotation", part, tracks));
				latest = Math.max(latest, channel(channels, "position", part + ":pos", tracks));
				latest = Math.max(latest, channel(channels, "scale", part + ":scale", tracks));
			}
		}

		float seconds = animation.has("animation_length") ? animation.get("animation_length").getAsFloat() : latest;
		var emote = new Emote();
		emote.id = id;
		emote.name = name;
		emote.length = Math.max(1, Math.round(seconds * 20));
		emote.loop = animation.has("loop") && animation.get("loop").isJsonPrimitive()
				&& animation.get("loop").getAsJsonPrimitive().isBoolean() && animation.get("loop").getAsBoolean();
		emote.tracks = tracks;
		return emote;
	}

	private static float channel(JsonObject channels, String name, String track, Map<String, List<Emote.Key>> out) {
		if (!channels.has(name)) {
			return 0;
		}
		var data = channels.get(name);
		List<Emote.Key> keys = new ArrayList<>();
		float latest = 0;

		if (data.isJsonObject()) {
			for (var frame : data.getAsJsonObject().entrySet()) {
				float seconds;
				try {
					seconds = Float.parseFloat(frame.getKey());
				} catch (NumberFormatException e) {
					continue;
				}
				var v = vector(frame.getValue());
				if (v != null) {
					keys.add(key(seconds * 20, v));
					latest = Math.max(latest, seconds);
				}
			}
		} else {
			// a single fixed value
			var v = vector(data);
			if (v != null) {
				keys.add(key(0, v));
			}
		}

		if (!keys.isEmpty()) {
			keys.sort(Comparator.comparingDouble(k -> k.t));
			out.put(track, keys);
		}
		return latest;
	}

	private static Emote.Key key(float ticks, float[] v) {
		var key = new Emote.Key();
		key.t = ticks;
		key.x = v[0];
		key.y = v[1];
		key.z = v[2];
		return key;
	}

	private static float[] vector(JsonElement e) {
		if (e.isJsonArray()) {
			return numbers(e.getAsJsonArray());
		}
		if (e.isJsonObject()) {
			var o = e.getAsJsonObject();
			for (var name : new String[]{"vector", "post", "pre"}) {
				if (o.has(name)) {
					var v = vector(o.get(name));
					if (v != null) {
						return v;
					}
				}
			}
			return null;
		}
		if (e.isJsonPrimitive()) {
			try {
				float v = e.getAsFloat();
				return new float[]{v, v, v};
			} catch (Exception ex) {
				return null;
			}
		}
		return null;
	}

	private static float[] numbers(JsonArray array) {
		if (array.size() < 3) {
			return null;
		}
		float[] out = new float[3];
		for (int i = 0; i < 3; i++) {
			try {
				out[i] = array.get(i).getAsFloat();
			} catch (Exception e) {
				return null; // expressions like "math.sin(...)" aren't supported
			}
		}
		return out;
	}

	private static String part(String bone) {
		return switch (bone.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "")) {
			case "head" -> "head";
			case "body" -> "body";
			case "rightarm" -> "right_arm";
			case "leftarm" -> "left_arm";
			case "rightleg" -> "right_leg";
			case "leftleg" -> "left_leg";
			default -> null;
		};
	}
}
