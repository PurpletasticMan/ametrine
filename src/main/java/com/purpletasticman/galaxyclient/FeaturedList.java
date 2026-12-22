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

// The featured server list. It is the featured_servers table in Supabase,
// so only whoever can edit that table (the owner) can change it.
public final class FeaturedList {
	public static class Entry {
		public String name;
		public String address;
		public String description = "";
		public boolean promoted;
	}

	private static final Gson GSON = new Gson();
	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final AtomicInteger version = new AtomicInteger();

	private static volatile List<Entry> entries = List.of();
	private static volatile String status = "idle"; // idle, loading, ok, failed
	private static volatile long loadedAt;
	private static volatile String error = "";

	private FeaturedList() {
	}

	public static List<Entry> entries() {
		return entries;
	}

	public static String status() {
		return status;
	}

	public static String error() {
		return error;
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
		if (!force && status.equals("failed") && now - loadedAt < 15_000) {
			return;
		}

		if (!Backend.configured()) {
			entries = List.of();
			status = "ok";
			loadedAt = now;
			version.incrementAndGet();
			return;
		}

		status = "loading";
		var uri = URI.create(Backend.URL + "/rest/v1/featured_servers?select=name,address,description,promoted&order=sort.asc");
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
				var parsed = GSON.fromJson(response.body(), Entry[].class);
				List<Entry> clean = new ArrayList<>();
				if (parsed != null) {
					for (var e : parsed) {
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
				error = "";
				status = "ok";
				version.incrementAndGet();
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
		GalaxyClient.LOGGER.warn("Featured request failed: {}", why);
		error = why == null ? "unknown" : why;
		loadedAt = System.currentTimeMillis();
		status = "failed";
		version.incrementAndGet();
	}
}
