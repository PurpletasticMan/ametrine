package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

// The picture on a store card. Priority: your own 32x32 png
// (assets/galaxyclient/textures/store/<id>.png), then a tiny figure doing the emote, then a gem.
public final class ItemArt {
	private static final Map<String, Boolean> HAS_PNG = new HashMap<>();

	private ItemArt() {
	}

	public static void draw(GuiGraphicsExtractor g, StoreItem item, int x, int y) {
		var png = Identifier.fromNamespaceAndPath(GalaxyClient.MOD_ID, "textures/store/" + baseId(item.id) + ".png");
		if (hasPng(png)) {
			g.blit(GuiPipeline.TEXTURED, png, x, y, 0, 0, 32, 32, 32, 32);
			return;
		}
		var emote = EmoteLibrary.forItem(item.id);
		if (emote != null) {
			Mannequin.draw(g, emote, emote.length * 0.45f, x + 16, y, 1);
			return;
		}
		Icons.draw(g, Icons.GEM, x, y, 2);
	}

	private static String baseId(String id) {
		return id.startsWith("preview_") ? id.substring(8) : id;
	}

	private static boolean hasPng(Identifier id) {
		return HAS_PNG.computeIfAbsent(id.toString(),
				k -> Minecraft.getInstance().getResourceManager().getResource(id).isPresent());
	}
}
