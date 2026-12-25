package com.purpletasticman.ametrine;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

// Your player model for menus. It is drawn from its own render state with its own id,
// so an emote shown here never touches your character in the world.
// Without a world (title screen) the state is built by hand from your skin.
public final class PreviewAvatar {
	public static final int ID = Integer.MIN_VALUE + 4242;

	// Drawn from a render state the feet sit at the middle of the box. The game adds half the
	// entity height when it is given an entity, here we have to do that ourselves (a player is 1.8 tall).
	private static final float LIFT = 0.0625F + 0.9F;

	private static volatile Object titleSkin;
	private static boolean skinRequested;
	private static boolean warned;

	private PreviewAvatar() {
	}

	// false means nothing was drawn and the caller should show the flat figure
	public static boolean draw(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, float scale) {
		var mc = Minecraft.getInstance();
		try {
			if (mc.player != null) {
				var state = createRenderState(mc.player);
				if (state instanceof AvatarRenderState avatar) {
					avatar.id = ID;
				}
				EntityPortraitWidget.extractEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, scale, LIFT, 0.0F, state);
				return true;
			}

			var state = titleState();
			if (state == null) {
				return false;
			}
			EntityPortraitWidget.extractEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, scale, LIFT, 0.0F, state);
			return true;
		} catch (Throwable t) {
			if (!warned) {
				warned = true;
				AmetrineClient.LOGGER.warn("Couldn't draw the preview player", t);
			}
			return false;
		}
	}

	private static AvatarRenderState titleState() {
		Object skin = titleSkin;
		if (!skinRequested) {
			skinRequested = true;
			lookUpSkin();
			skin = titleSkin;
		}
		if (skin == null) {
			return null;
		}

		var state = new AvatarRenderState();
		state.id = ID;
		set(state, "skin", skin);
		for (String flag : new String[]{"showHat", "showJacket", "showLeftSleeve", "showRightSleeve", "showLeftPants", "showRightPants"}) {
			set(state, flag, Boolean.TRUE);
		}
		return state;
	}

	private static EntityRenderState createRenderState(Entity entity) {
		EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		EntityRenderer<? super Entity, ?> renderer = dispatcher.getRenderer(entity);
		EntityRenderState state = renderer.createRenderState(entity, 1.0F);
		state.shadowPieces.clear();
		state.outlineColor = 0;
		if (state instanceof LivingEntityRenderState living) {
			living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
			living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
			living.eyeHeight = living.eyeHeight / living.scale;
			living.scale = 1.0F;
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
