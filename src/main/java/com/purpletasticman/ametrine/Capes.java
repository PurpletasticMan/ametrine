package com.purpletasticman.ametrine;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

// Puts one of the capes in assets/ametrine/textures/cape/<item id>.png on a player.
// A player's skin is a record that holds the cape texture, so a copy of it is made with ours in it.
// The game's classes for this change a lot, so they're handled by name and any problem is only logged.
public final class Capes {
	private static final Map<String, Boolean> EXISTS = new HashMap<>();
	private static boolean warned;

	private static Object lastSkin;
	private static String lastCape;
	private static Object lastResult;

	private Capes() {
	}

	public static boolean exists(String itemId) {
		String id = base(itemId);
		return EXISTS.computeIfAbsent(id, k -> Minecraft.getInstance().getResourceManager().getResource(texture(k)).isPresent());
	}

	// the cape you chose to wear, on your own player in the world
	public static void dressEquipped(Object state, int entityId) {
		var player = Minecraft.getInstance().player;
		if (player == null || player.getId() != entityId) {
			return;
		}
		String cape = AmetrineConfig.get().equippedCape;
		if (cape != null && !cape.isEmpty() && Account.owns(cape)) {
			dress(state, cape);
		}
	}

	public static void dress(Object state, String itemId) {
		try {
			if (!exists(itemId)) {
				return;
			}
			Field skinField = state.getClass().getField("skin");
			Object skin = skinField.get(state);
			if (skin == null) {
				return;
			}
			skinField.set(state, withCape(skin, base(itemId)));
			state.getClass().getField("showCape").setBoolean(state, true);
		} catch (Throwable t) {
			if (!warned) {
				warned = true;
				AmetrineClient.LOGGER.warn("Couldn't put the cape on", t);
			}
		}
	}

	private static synchronized Object withCape(Object skin, String cape) throws Exception {
		if (skin == lastSkin && cape.equals(lastCape)) {
			return lastResult;
		}
		var components = skin.getClass().getRecordComponents();
		Class<?>[] types = new Class<?>[components.length];
		Object[] values = new Object[components.length];
		for (int i = 0; i < components.length; i++) {
			types[i] = components[i].getType();
			var accessor = components[i].getAccessor();
			accessor.setAccessible(true);
			values[i] = accessor.invoke(skin);
			if (components[i].getName().equals("cape")) {
				values[i] = capeAsset(types[i], cape);
			}
		}
		var constructor = skin.getClass().getDeclaredConstructor(types);
		constructor.setAccessible(true);
		Object result = constructor.newInstance(values);
		lastSkin = skin;
		lastCape = cape;
		lastResult = result;
		return result;
	}

	// a texture that lives in a resource pack, the same kind the game uses for its own capes
	private static Object capeAsset(Class<?> assetType, String cape) throws Exception {
		Identifier id = Identifier.fromNamespaceAndPath(AmetrineClient.MOD_ID, "cape/" + cape);
		Identifier path = texture(cape);

		Class<?> holder = assetType.getEnclosingClass();
		if (holder == null) {
			throw new ClassNotFoundException("the class around " + assetType.getName());
		}
		for (Class<?> inner : holder.getDeclaredClasses()) {
			if (!inner.getSimpleName().equals("ResourceTexture")) {
				continue;
			}
			for (var constructor : inner.getDeclaredConstructors()) {
				var parameters = constructor.getParameterTypes();
				constructor.setAccessible(true);
				if (parameters.length == 2 && parameters[0] == Identifier.class && parameters[1] == Identifier.class) {
					return constructor.newInstance(id, path);
				}
				if (parameters.length == 1 && parameters[0] == Identifier.class) {
					return constructor.newInstance(id);
				}
			}
		}
		throw new NoSuchMethodException("ResourceTexture in " + holder.getName());
	}

	private static Identifier texture(String cape) {
		return Identifier.fromNamespaceAndPath(AmetrineClient.MOD_ID, "textures/cape/" + cape + ".png");
	}

	private static String base(String itemId) {
		return itemId.startsWith("preview_") ? itemId.substring(8) : itemId;
	}
}
