package com.purpletasticman.ametrine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

// The player's balances and the things they own. All of it lives on the server,
// keyed by the Minecraft account's uuid, and every request proves who is asking
// through Mojang's login check (see Identity).
public final class Account {
	public enum State { SIGNED_OUT, READY, ERROR }

	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final AtomicInteger version = new AtomicInteger();

	private static volatile State state = State.SIGNED_OUT;
	private static volatile boolean busy;
	private static volatile int coins;
	private static volatile int ametrine;
	private static volatile Set<String> owned = Set.of();
	private static volatile String message = "";
	private static volatile boolean messageIsError;
	private static volatile String discord;
	private static volatile String linkCode = "";
	private static volatile long linkExpires;

	private Account() {
	}

	public static State state() {
		return state;
	}

	public static boolean ready() {
		return state == State.READY;
	}

	public static boolean busy() {
		return busy;
	}

	public static int coins() {
		return coins;
	}

	public static int ametrine() {
		return ametrine;
	}

	public static boolean owns(String itemId) {
		return owned.contains(itemId);
	}

	public static String message() {
		return message;
	}

	public static boolean messageIsError() {
		return messageIsError;
	}

	// the Discord account linked to this Minecraft account, or null
	public static String discord() {
		return discord;
	}

	public static String linkCode() {
		return linkCode;
	}

	public static int linkSecondsLeft() {
		return (int) Math.max(0, (linkExpires - System.currentTimeMillis()) / 1000);
	}

	public static int version() {
		return version.get();
	}

	public static void refresh() {
		run("account", null);
	}

	public static void redeem(String code) {
		run("redeem", code);
	}

	public static void buy(String itemId) {
		run("buy", itemId);
	}

	public static void linkStart() {
		run("link_start", null);
	}

	public static void unlink() {
		run("unlink", null);
	}

	private static void run(String action, String argument) {
		if (busy) {
			return;
		}
		if (!Backend.configured()) {
			say("The Wardrobe isn't connected to a server.", true);
			return;
		}
		busy = true;
		message = "";
		version.incrementAndGet();

		CompletableFuture.runAsync(() -> {
			try {
				var who = Identity.current();
				String serverId = nonce();
				Identity.join(who, serverId);

				var body = new JsonObject();
				body.addProperty("action", action);
				body.addProperty("username", who.name());
				body.addProperty("serverId", serverId);
				if (argument != null) {
					body.addProperty(action.equals("redeem") ? "code" : "item", argument);
				}

				var request = HttpRequest.newBuilder(URI.create(Backend.URL + "/functions/v1/account"))
						.timeout(Duration.ofSeconds(15))
						.header("Content-Type", "application/json")
						.header("apikey", Backend.ANON_KEY)
						.POST(HttpRequest.BodyPublishers.ofString(body.toString()))
						.build();
				var response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
				handle(response.statusCode(), response.body());
			} catch (Throwable t) {
				AmetrineClient.LOGGER.warn("Account request failed", t);
				if (state != State.READY) {
					state = State.ERROR;
				}
				say(describe(t), true);
			} finally {
				busy = false;
				version.incrementAndGet();
			}
		});
	}

	private static void handle(int status, String text) {
		JsonObject json = null;
		try {
			json = JsonParser.parseString(text).getAsJsonObject();
		} catch (Exception ignored) {
		}

		boolean ours = json != null && (json.has("ok") || json.has("error"));
		if (status == 404 && !ours) {
			fail("The account service isn't deployed yet (no function called 'account').");
			return;
		}
		if (status == 401 && !ours) {
			fail("Supabase turned the request away. Switch Verify JWT off for the account function.");
			return;
		}
		if (json == null) {
			fail("Unexpected answer from the server (HTTP " + status + ").");
			return;
		}
		if (!ours) {
			fail(json.has("message") ? json.get("message").getAsString() : "Unexpected answer (HTTP " + status + ").");
			return;
		}

		if (json.has("account") && json.get("account").isJsonObject()) {
			apply(json.getAsJsonObject("account"));
		}
		if (json.has("code") && !json.get("code").isJsonNull()) {
			linkCode = json.get("code").getAsString();
			int seconds = json.has("seconds") ? json.get("seconds").getAsInt() : 300;
			linkExpires = System.currentTimeMillis() + seconds * 1000L;
		}
		boolean ok = json.has("ok") && json.get("ok").getAsBoolean();
		if (ok) {
			say(json.has("message") ? json.get("message").getAsString() : "", false);
		} else {
			fail(json.has("error") ? json.get("error").getAsString() : "Request failed (HTTP " + status + ").");
		}
	}

	private static void apply(JsonObject account) {
		coins = account.has("purple_coins") ? account.get("purple_coins").getAsInt() : 0;
		ametrine = account.has("ametrine") ? account.get("ametrine").getAsInt() : 0;
		Set<String> items = new HashSet<>();
		if (account.has("owned") && account.get("owned").isJsonArray()) {
			for (var e : account.getAsJsonArray("owned")) {
				items.add(e.getAsString());
			}
		}
		owned = items;
		discord = account.has("discord") && !account.get("discord").isJsonNull() ? account.get("discord").getAsString() : null;
		if (discord != null) {
			linkCode = "";
		}
		state = State.READY;
	}

	private static void fail(String why) {
		if (state != State.READY) {
			state = State.ERROR;
		}
		say(why, true);
	}

	private static void say(String text, boolean error) {
		message = text;
		messageIsError = error;
	}

	private static String describe(Throwable t) {
		Throwable cause = t;
		while (cause.getCause() != null && cause.getCause() != cause) {
			cause = cause.getCause();
		}
		String text = cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
		return text.length() > 90 ? text.substring(0, 90) + "..." : text;
	}

	// 12 hex digits of the time, 20 random ones. The server rejects old or reused ones.
	private static String nonce() {
		byte[] random = new byte[10];
		RANDOM.nextBytes(random);
		return String.format("%012x", System.currentTimeMillis()) + HexFormat.of().formatHex(random);
	}
}
