package com.purpletasticman.ametrine;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public final class Tex {
	public static final Identifier WARDROBE = gui("wardrobe");
	public static final Identifier SETTINGS = gui("settings");
	public static final Identifier DISCORD = gui("discord");
	public static final Identifier SHARD = gui("shard");
	public static final Identifier SEARCH = gui("search");
	public static final Identifier SORT = gui("sort");
	public static final Identifier OUTFITS = gui("outfits");
	public static final Identifier SKINS = gui("skins");
	public static final Identifier EMOTES = gui("emotes");
	public static final Identifier COSMETICS = gui("cosmetics");

	private Tex() {
	}

	private static Identifier gui(String name) {
		return Identifier.fromNamespaceAndPath(AmetrineClient.MOD_ID, "textures/gui/" + name + ".png");
	}

	// all of these are 16x16 pngs, size is how big they get drawn
	public static void draw(GuiGraphicsExtractor g, Identifier texture, int x, int y, int size) {
		g.blit(GuiPipeline.TEXTURED, texture, x, y, 0f, 0f, size, size, 16, 16, 16, 16);
	}
}
