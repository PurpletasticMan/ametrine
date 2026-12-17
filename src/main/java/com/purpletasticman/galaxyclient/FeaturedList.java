package com.purpletasticman.galaxyclient;

import com.google.gson.Gson;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// The featured server list. It comes from featured.json in the GitHub repo,
// so only whoever can edit that file (PurpletasticMan) can change it.
public final class FeaturedList {
	public static final String URL =
			"https://raw.githubusercontent.com/PurpletasticMan/galaxy-client/main/featured.json";

	public static class Entry {
		public String name;
		public String address;
		public String description = "";
		public boolean promoted;
	}

	private static class Feed {
		List<Entry> servers;
	}

	private static final Gson GSON = new Gson();
	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final AtomicInteger version = new AtomicInteger();

	private static volatile List<Entry> entries = List.of();
	private static volatile String status = "idle";
	private static volatile long loadedAt;

	private FeaturedList() {
	}

	public static List<Entry> entries() {
		return entries;
	}

	public static String status() {
		return status;
	}

	public static int version() {
		return version.get();
	}

	public static void refresh(boolean force) {
		long now = System.currentTimeMillis();
		if (status.equals("loading")) {
			return;
		}
		if (!force && status.equals("ok") && now - loadedAt < 60_000) {
			return;
		}
		status = "loading";

		var request = HttpRequest.newBuilder(URI.create(URL))
				.timeout(Duration.ofSeconds(10))
				.header("User-Agent", "GalaxyClient")
				.GET().build();

		CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			if (response.statusCode() != 200) {
				fail();
				return;
			}
			try {
				var feed = GSON.fromJson(response.body(), Feed.class);
				List<Entry> clean = new ArrayList<>();
				if (feed != null && feed.servers != null) {
					for (var e : feed.servers) {
						if (e != null && e.name != null && !e.name.isBlank() && e.address != null && !e.address.isBlank()) {
							if (e.description == null) {
								e.description = "";
							}
							clean.add(e);
						}
						if (clean.size() >= 50) {
							break;
						}
					}
				}
				entries = clean;
				loadedAt = System.currentTimeMillis();
				status = "ok";
				version.incrementAndGet();
			} catch (Exception e) {
				fail();
			}
		}).exceptionally(error -> {
			fail();
			return null;
		});
	}

	private static void fail() {
		status = "failed";
		version.incrementAndGet();
	}
}
