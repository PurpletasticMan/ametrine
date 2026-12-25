package com.purpletasticman.ametrine;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

// Walks through everything the Wardrobe needs, one step at a time, and writes down
// the first thing that doesn't work. Run it from Settings > Check connection.
public final class Diagnostics {
	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final List<String> lines = new CopyOnWriteArrayList<>();
	private static volatile boolean running;

	private Diagnostics() {
	}

	public static List<String> lines() {
		return lines;
	}

	public static boolean running() {
		return running;
	}

	public static void run() {
		if (running) {
			return;
		}
		running = true;
		lines.clear();
		CompletableFuture.runAsync(() -> {
			try {
				steps();
			} catch (Throwable t) {
				lines.add("FAIL  stopped by an error: " + shorten(t));
			} finally {
				running = false;
			}
		});
	}

	private static void steps() throws Exception {
		var mod = FabricLoader.getInstance().getModContainer(AmetrineClient.MOD_ID);
		lines.add("Ametrine " + mod.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?"));
		if (!Backend.configured()) {
			lines.add("FAIL  Backend.java has no project URL or key");
			return;
		}
		lines.add("OK    server: " + Backend.URL);

		var items = send("GET", "/rest/v1/store_items?select=id&limit=1", null, true);
		lines.add(items.status == 200 ? "OK    Wardrobe items can be read"
				: "FAIL  reading items: HTTP " + items.status + " " + shorten(items.body)
				+ (items.status == 401 || items.status == 403 ? "  (run fix_access.sql)" : ""));

		var function = send("GET", "/functions/v1/account", null, false);
		if (function.status == 405) {
			lines.add("OK    account function is deployed");
		} else if (function.status == 404) {
			lines.add("FAIL  no function called 'account' (deploy it, see backend/README.md)");
			return;
		} else if (function.status == 401) {
			lines.add("FAIL  account function needs Verify JWT switched off");
			return;
		} else {
			lines.add("FAIL  account function answered HTTP " + function.status + " " + shorten(function.body));
			return;
		}

		Identity.Who who;
		try {
			who = Identity.current();
			lines.add("OK    found your account: " + who.name() + " " + who.id());
		} catch (Exception e) {
			lines.add("FAIL  can't read your Minecraft account: " + shorten(e));
			return;
		}

		String serverId = Account.nonce();
		try {
			Identity.join(who, serverId);
			lines.add("OK    Mojang accepted your login");
		} catch (Exception e) {
			lines.add("FAIL  Mojang login check: " + shorten(e));
			lines.add("      (offline or cracked accounts can't do this)");
			return;
		}

		String body = "{\"action\":\"account\",\"username\":\"" + who.name() + "\",\"serverId\":\"" + serverId + "\"}";
		var answer = send("POST", "/functions/v1/account", body, true);
		lines.add("      server said HTTP " + answer.status + " " + shorten(answer.body));
		try {
			var json = JsonParser.parseString(answer.body).getAsJsonObject();
			if (json.has("account")) {
				lines.add("OK    your account loads, everything works");
			} else if (json.has("error")) {
				lines.add("FAIL  " + json.get("error").getAsString());
			}
		} catch (Exception e) {
			lines.add("FAIL  the answer wasn't what the game expects");
		}
		Account.refresh();
	}

	private record Answer(int status, String body) {
	}

	private static Answer send(String method, String path, String body, boolean withKey) throws Exception {
		var builder = HttpRequest.newBuilder(URI.create(Backend.URL + path)).timeout(Duration.ofSeconds(15));
		if (withKey) {
			builder.header("apikey", Backend.ANON_KEY);
		}
		if (body != null) {
			builder.header("Content-Type", "application/json");
			builder.method(method, HttpRequest.BodyPublishers.ofString(body));
		} else {
			builder.method(method, HttpRequest.BodyPublishers.noBody());
		}
		var response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
		return new Answer(response.statusCode(), response.body());
	}

	private static String shorten(Object what) {
		String text = what instanceof Throwable t ? (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName()) : String.valueOf(what);
		text = text.replace('\n', ' ');
		return text.length() > 110 ? text.substring(0, 110) + "..." : text;
	}
}
