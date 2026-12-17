package com.purpletasticman.galaxyclient;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.Locale;
import java.util.regex.Pattern;

public final class StreamSafe {
	private static final Pattern IPV4 = Pattern.compile("\\b\\d{1,3}(\\.\\d{1,3}){3}\\b");
	private static int hidden;

	private StreamSafe() {
	}

	public static int hiddenCount() {
		return hidden;
	}

	public static void resetHiddenCount() {
		hidden = 0;
	}

	public static boolean shouldHide(Component message) {
		var config = GalaxyConfig.get();
		if (!config.streamerMode) {
			return false;
		}

		boolean hide = config.hideWhispers && isWhisper(message);

		if (!hide) {
			var text = message.getString();
			hide = config.hideIpAddresses && IPV4.matcher(text).find();
			if (!hide) {
				var lower = text.toLowerCase(Locale.ROOT);
				for (var word : config.blockedWords) {
					if (word != null && !word.isBlank() && lower.contains(word.toLowerCase(Locale.ROOT))) {
						hide = true;
						break;
					}
				}
			}
		}

		if (hide) {
			hidden++;
		}
		return hide;
	}

	private static boolean isWhisper(Component message) {
		if (message.getContents() instanceof TranslatableContents t) {
			var key = t.getKey();
			return key.equals("commands.message.display.incoming") || key.equals("commands.message.display.outgoing");
		}
		return false;
	}
}
