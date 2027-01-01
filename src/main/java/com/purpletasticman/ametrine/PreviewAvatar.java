package com.purpletasticman.ametrine;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

// Your player model for menus. It is drawn from its own render state with its own id,
// so an emote shown here never touches your character in the world.
// Without a world (title screen) the state is built by hand from your skin.
//
// The game keeps changing which of these methods are public (the one that makes a render
// state for a player was made private in 26.4), so they're looked up by name when this runs.
public final class PreviewAvatar {
	public static final int ID = Integer.MIN_VALUE + 4242;

	// Drawn from a render state the feet sit at the middle of the box. The game adds half the
	// entity height when it is given an entity, here we have to do that ourselves (a player is 1.8 tall).
	private static final float LIFT = 0.0625F + 0.9F;

	private static float yaw;
	private static volatile Object titleSkin;
	private static boolean skinRequested;
	private static boolean warned;

	private PreviewAvatar() {
	}

	// dragging in the Wardrobe turns the player
	public static void rotate(float degrees) {
		yaw += degrees;
	}

	public static void resetRotation() {
		yaw = 0;
	}

	public static boolean draw(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, float scale) {
		return draw(g, x0, y0, x1, y1, scale, AmetrineConfig.get().equippedCape);
	}

	// false means nothing was drawn and the caller should show the flat figure
	public static boolean draw(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, float scale, String cape) {
		var mc = Minecraft.getInstance();
		try {
			Object state = mc.player != null ? stateOf(mc.player) : titleState();
			if (state == null) {
				return false;
			}
			set(state, "id", ID);
			// 180 is facing the screen
			set(state, "bodyRot", 180F + yaw);
			set(state, "yRot", 0F);
			set(state, "xRot", 0F);
			if (cape != null && !cape.isEmpty()) {
				Capes.dress(state, cape);
			}
			drawState(g, x0, y0, x1, y1, scale, state);
			return true;
		} catch (Throwable t) {
			if (!warned) {
				warned = true;
				AmetrineClient.LOGGER.warn("Couldn't draw the preview player", t);
			}
			return false;
		}
	}

	// the render state of a player, the same thing the game builds to draw them
	private static Object stateOf(Object player) throws Exception {
		for (Method m : EntityPortraitWidget.class.getDeclaredMethods()) {
			if (m.getName().equals("extractRenderState") && m.getParameterCount() == 1
					&& Modifier.isStatic(m.getModifiers()) && m.getParameterTypes()[0].isInstance(player)) {
				m.setAccessible(true);
				return m.invoke(null, player);
			}
		}

		// otherwise ask the player's own renderer
		Object dispatcher = Identity.call(Minecraft.getInstance(), "getEntityRenderDispatcher", "entityRenderDispatcher");
		for (Method m : dispatcher.getClass().getMethods()) {
			if (m.getName().equals("getRenderer") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(player)) {
				Object renderer = m.invoke(dispatcher, player);
				for (Method create : renderer.getClass().getMethods()) {
					if (create.getName().equals("createRenderState") && create.getParameterCount() == 2) {
						return create.invoke(renderer, player, 1.0F);
					}
				}
			}
		}
		throw new NoSuchMethodException("a way to make a render state for the player");
	}

	private static void drawState(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, float scale, Object state) throws Exception {
		for (Method m : EntityPortraitWidget.class.getDeclaredMethods()) {
			if (!m.getName().equals("extractEntityInInventoryFollowsMouse") || m.getParameterCount() != 9
					|| !Modifier.isStatic(m.getModifiers())) {
				continue;
			}
			if (!m.getParameterTypes()[8].isInstance(state)) {
				continue;
			}
			m.setAccessible(true);
			m.invoke(null, g, x0, y0, x1, y1, scale, LIFT, 0.0F, state);
			return;
		}
		throw new NoSuchMethodException("extractEntityInInventoryFollowsMouse that takes a render state");
	}

	private static Object titleState() throws Exception {
		Object skin = titleSkin;
		if (!skinRequested) {
			skinRequested = true;
			lookUpSkin();
			skin = titleSkin;
		}
		if (skin == null) {
			return null;
		}

		var type = Class.forName("net.minecraft.client.renderer.entity.state.AvatarRenderState");
		var constructor = type.getDeclaredConstructor();
		constructor.setAccessible(true);
		Object state = constructor.newInstance();
		set(state, "skin", skin);
		for (String flag : new String[]{"showHat", "showJacket", "showLeftSleeve", "showRightSleeve", "showLeftPants", "showRightPants"}) {
			set(state, flag, Boolean.TRUE);
		}
		return state;
	}

	// start with the default skin so something shows, swap in the real one when it arrives
	private static void lookUpSkin() {
		UUID id;
		String name;
		try {
			var who = Identity.current();
			id = who.id();
			name = who.name();
		} catch (Exception e) {
			AmetrineClient.LOGGER.warn("Couldn't read the logged in account for the preview", e);
			return;
		}

		try {
			Class<?> defaults = Class.forName("net.minecraft.client.resources.DefaultPlayerSkin");
			Method get = defaults.getMethod("get", UUID.class);
			titleSkin = get.invoke(null, id);
		} catch (Throwable t) {
			AmetrineClient.LOGGER.warn("No default skin available", t);
		}

		try {
			var manager = Minecraft.getInstance().getSkinManager();
			var profile = new GameProfile(id, name);
			for (Method m : manager.getClass().getMethods()) {
				if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == GameProfile.class
						&& CompletableFuture.class.isAssignableFrom(m.getReturnType())) {
					var future = (CompletableFuture<?>) m.invoke(manager, profile);
					future.thenAccept(result -> {
						Object skin = result instanceof Optional<?> opt ? opt.orElse(null) : result;
						if (skin != null) {
							titleSkin = skin;
						}
					});
					return;
				}
			}
		} catch (Throwable t) {
			AmetrineClient.LOGGER.warn("Couldn't look up your skin", t);
		}
	}

	private static void set(Object target, String field, Object value) {
		try {
			Field f = target.getClass().getField(field);
			f.set(target, value);
		} catch (ReflectiveOperationException | RuntimeException ignored) {
		}
	}
}
