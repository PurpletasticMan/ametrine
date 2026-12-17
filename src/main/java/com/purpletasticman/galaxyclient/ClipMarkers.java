package com.purpletasticman.galaxyclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Recording timer and the marker log (galaxyclient/clip-markers.txt in the game folder)
public final class ClipMarkers {
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static long start = System.currentTimeMillis();
	private static int count;

	private ClipMarkers() {
	}

	public static String formatElapsed() {
		long secs = Math.max(0, (System.currentTimeMillis() - start) / 1000);
		return String.format("%02d:%02d:%02d", secs / 3600, (secs / 60) % 60, secs % 60);
	}

	public static void resetTimer() {
		start = System.currentTimeMillis();
		count = 0;
		log("--- timer reset at " + LocalTime.now().format(CLOCK) + " ---");
	}

	public static String addMarker() {
		count++;
		var stamp = formatElapsed();
		log("#" + count + "  " + stamp + "  (clock " + LocalTime.now().format(CLOCK) + ")");
		return stamp;
	}

	private static void log(String line) {
		try {
			var dir = FabricLoader.getInstance().getGameDir().resolve("galaxyclient");
			Files.createDirectories(dir);
			Files.writeString(dir.resolve("clip-markers.txt"), line + System.lineSeparator(),
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			GalaxyClient.LOGGER.warn("Couldn't write marker", e);
		}
	}
}
