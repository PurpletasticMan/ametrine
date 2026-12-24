package com.purpletasticman.ametrine;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

// Who is logged in, and the check that proves it to our server.
// The game's account classes get renamed a lot between versions, so they are looked up
// by name when this runs. If one is missing the error says which.
public final class Identity {
	public record Who(String name, UUID id, String token) {
	}

	private Identity() {
	}

	public static Who current() throws Exception {
		Object user = call(Minecraft.getInstance(), "getUser", "user");
		String name = String.valueOf(call(user, "getName", "name"));
		UUID id = toUuid(call(user, "getProfileId", "profileId", "getUuid", "uuid"));
		String token = String.valueOf(call(user, "getAccessToken", "accessToken"));
		return new Who(name, id, token);
	}

	// Tells Mojang "I'm joining this serverId". Our server then asks Mojang who did.
	public static void join(Who who, String serverId) throws Exception {
		Object session = sessionService(Minecraft.getInstance());
		for (Method m : session.getClass().getMethods()) {
			if (!m.getName().equals("joinServer") || m.getParameterCount() != 3) {
				continue;
			}
			Object first = m.getParameterTypes()[0] == UUID.class ? who.id() : new GameProfile(who.id(), who.name());
			try {
				m.setAccessible(true);
			} catch (RuntimeException ignored) {
			}
			try {
				m.invoke(session, first, who.token(), serverId);
			} catch (InvocationTargetException e) {
				Throwable cause = e.getCause() != null ? e.getCause() : e;
				throw new Exception(cause.getMessage() != null ? cause.getMessage() : cause.toString(), cause);
			}
			return;
		}
		throw new NoSuchMethodException("joinServer on " + session.getClass().getName());
	}

	private static Object sessionService(Minecraft mc) throws Exception {
		Object services = tryCall(mc, "services", "getServices");
		if (services != null) {
			Object session = tryCall(services, "sessionService", "getSessionService");
			if (session != null) {
				return session;
			}
		}
		return call(mc, "getMinecraftSessionService", "minecraftSessionService");
	}

	private static Object tryCall(Object target, String... names) {
		try {
			return call(target, names);
		} catch (Exception e) {
			return null;
		}
	}

	private static Object call(Object target, String... names) throws Exception {
		for (String name : names) {
			for (Method m : target.getClass().getMethods()) {
				if (m.getName().equals(name) && m.getParameterCount() == 0) {
					try {
						m.setAccessible(true);
					} catch (RuntimeException ignored) {
					}
					Object result = m.invoke(target);
					return result instanceof Optional<?> opt ? opt.orElse(null) : result;
				}
			}
		}
		throw new NoSuchMethodException(String.join("/", names) + " on " + target.getClass().getName());
	}

	private static UUID toUuid(Object value) {
		if (value instanceof UUID id) {
			return id;
		}
		String text = String.valueOf(value);
		if (text.length() == 32) {
			text = text.replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})", "$1-$2-$3-$4-$5");
		}
		return UUID.fromString(text);
	}
}
