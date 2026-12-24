package com.purpletasticman.ametrine;

import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// What's for sale. Read from the store_items table when the backend is set up,
// otherwise a small preview list so the screen has something to show.
public final class Catalog {
	private static final Gson GSON = new Gson();
	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final AtomicInteger version = new AtomicInteger();

	private static volatile List<StoreItem> items = List.of();
	private static volatile String status = "idle"; // idle, loading, ok, preview, failed
	private static volatile long loadedAt;
	private static volatile String error = "";

	private Catalog() {
	}

	public static List<StoreItem> items() {
		return items;
	}

	public static StoreItem find(String id) {
		for (var item : items) {
			if (item.id.equals(id)) {
				return item;
			}
		}
		return null;
	}

	public static String status() {
		return status;
	}

	public static int version() {
		return version.get();
	}

	public static String error() {
		return error;
	}

	public static void refresh(boolean force) {
		long now = System.currentTimeMillis();
		if (status.equals("loading")) {
			return;
		}
		if (!force && (status.equals("ok") || status.equals("preview")) && now - loadedAt < 60_000) {
			return;
		}
		// after a failure wait a bit, otherwise the screen would ask again every time it redraws
		if (!force && status.equals("failed") && now - loadedAt < 15_000) {
			return;
		}

		if (!Backend.configured()) {
			items = preview();
			status = "preview";
			loadedAt = now;
			version.incrementAndGet();
			return;
		}

		status = "loading";
		var uri = URI.create(Backend.URL + "/rest/v1/store_items"
				+ "?select=*&active=eq.true&order=sort.asc");
		var request = HttpRequest.newBuilder(uri)
				.timeout(Duration.ofSeconds(10))
				.header("apikey", Backend.ANON_KEY)
				.GET().build();

		CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			if (response.statusCode() != 200) {
				fail("HTTP " + response.statusCode() + " " + response.body());
				return;
			}
			try {
				var parsed = GSON.fromJson(response.body(), StoreItem[].class);
				List<StoreItem> clean = new ArrayList<>();
				if (parsed != null) {
					for (var item : parsed) {
						if (item != null && item.id != null && item.name != null && item.price >= 0) {
							clean.add(item);
						}
						if (clean.size() >= 200) {
							break;
						}
					}
				}
				items = clean;
				loadedAt = System.currentTimeMillis();
				status = "ok";
				version.incrementAndGet();
				error = "";
			} catch (Exception e) {
				fail("bad data: " + e.getMessage());
			}
		}).exceptionally(problem -> {
			var cause = problem.getCause() != null ? problem.getCause() : problem;
			fail(cause.getClass().getSimpleName() + " " + cause.getMessage());
			return null;
		});
	}

	private static void fail(String why) {
		AmetrineClient.LOGGER.warn("Wardrobe request failed: {}", why);
		error = why == null ? "unknown" : why;
		loadedAt = System.currentTimeMillis();
		status = "failed";
		version.incrementAndGet();
	}

	private static List<StoreItem> preview() {
		return List.of(
				new StoreItem("preview_halo", "Purple Halo", "cosmetic", "Hats", "A soft glowing ring above your head.", 100, "purple_coins", "common"),
				new StoreItem("preview_cape", "Ametrine Cape", "cosmetic", "Capes", "A cape with a slow moving star field.", 300, "purple_coins", "rare"),
				new StoreItem("preview_wings", "Star Wings", "cosmetic", "Wings", "Crystal wings that sparkle when you move.", 25, "ametrine", "mystical"),
				new StoreItem("preview_thumbs", "Thumbs Up", "emote", "Gestures", "A quick thumbs up.", 0, "purple_coins", "common"),
				new StoreItem("preview_spin", "Galaxy Spin", "emote", "Dances", "Spin with a trail of stars.", 150, "purple_coins", "rare"),
				new StoreItem("preview_pose", "Star Pose", "emote", "Dances", "Strike a pose in a burst of light.", 10, "ametrine", "legendary")
		);
	}
}
