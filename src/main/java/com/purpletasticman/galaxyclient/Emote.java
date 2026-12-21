package com.purpletasticman.galaxyclient;

import java.util.List;
import java.util.Map;

// One emote: keyframes per body part, time in ticks (20 per second), angles in degrees.
// Track names: "head", "right_arm" ... for rotation, "right_arm:pos" for position (pixels),
// "head:scale" for scale. "root" with y is a hop in pixels.
public class Emote {
	public static class Key {
		public float t;
		public float x;
		public float y;
		public float z;
	}

	public String id;
	public String name;
	public int length = 40;
	public boolean loop = true;
	public Map<String, List<Key>> tracks = Map.of();

	public float[] sample(String part, float tick) {
		return sample(part, tick, 0f);
	}

	public float[] sample(String part, float tick, float rest) {
		var keys = tracks == null ? null : tracks.get(part);
		if (keys == null || keys.isEmpty()) {
			return new float[]{rest, rest, rest};
		}
		if (tick <= keys.get(0).t) {
			return of(keys.get(0));
		}
		for (int i = 1; i < keys.size(); i++) {
			var a = keys.get(i - 1);
			var b = keys.get(i);
			if (tick <= b.t) {
				float f = (tick - a.t) / Math.max(0.0001f, b.t - a.t);
				f = f * f * (3 - 2 * f); // ease in and out
				return new float[]{lerp(a.x, b.x, f), lerp(a.y, b.y, f), lerp(a.z, b.z, f)};
			}
		}
		return of(keys.get(keys.size() - 1));
	}

	// change the playback speed, 50 = half speed
	public void applySpeed(float percent) {
		if (percent <= 0 || percent == 100f) {
			return;
		}
		float factor = 100f / percent;
		length = Math.max(1, Math.round(length * factor));
		if (tracks != null) {
			for (var keys : tracks.values()) {
				for (var key : keys) {
					key.t *= factor;
				}
			}
		}
	}

	private static float[] of(Key k) {
		return new float[]{k.x, k.y, k.z};
	}

	private static float lerp(float a, float b, float f) {
		return a + (b - a) * f;
	}
}
