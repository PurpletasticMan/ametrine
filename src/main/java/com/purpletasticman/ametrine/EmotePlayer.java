package com.purpletasticman.ametrine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

// Plays emotes on player models. Your own character and the menu preview are separate:
// the preview has its own id (PreviewAvatar.ID), so it never moves your player in the world.
public final class EmotePlayer {
	private static volatile Emote current;
	private static volatile long startedAt;

	private static volatile Emote previewEmote;
	private static volatile long previewStartedAt;

	private EmotePlayer() {
	}

	public static void play(Emote emote) {
		startedAt = System.currentTimeMillis();
		current = emote;
	}

	public static void stop() {
		current = null;
	}

	public static boolean active() {
		return current != null;
	}

	public static void startPreview(Emote emote) {
		previewStartedAt = System.currentTimeMillis();
		previewEmote = emote;
	}

	public static void stopPreview() {
		previewEmote = null;
	}

	// false once a non-looping emote has finished, so the screen can start it again
	public static boolean previewing() {
		var emote = previewEmote;
		return emote != null && (emote.loop || ticks(previewStartedAt) <= emote.length + 2);
	}

	private static float ticks(long since) {
		return (System.currentTimeMillis() - since) / 50f;
	}

	// every client tick: end your emote when it's over or you start moving
	public static void tick(Minecraft client) {
		var emote = current;
		if (emote == null) {
			return;
		}
		if (client.player == null) {
			stop();
			return;
		}
		if (!emote.loop && ticks(startedAt) > emote.length + 2) {
			stop();
			return;
		}
		var o = client.options;
		if (o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown() || o.keyJump.isDown()) {
			stop();
		}
	}

	// called from the player model mixin after the game has posed a model
	public static void apply(HumanoidModel<?> model, int entityId) {
		if (entityId == PreviewAvatar.ID) {
			var emote = previewEmote;
			if (emote != null) {
				pose(model, emote, ticks(previewStartedAt));
			}
			return;
		}

		var emote = current;
		var player = Minecraft.getInstance().player;
		if (emote == null || player == null || player.getId() != entityId) {
			return;
		}
		pose(model, emote, ticks(startedAt));
	}

	private static void pose(HumanoidModel<?> model, Emote emote, float t) {
		t = emote.loop ? t % Math.max(1, emote.length) : Math.min(t, emote.length);
		part(model.head, emote, "head", t, true);
		part(model.body, emote, "body", t, false);
		part(model.rightArm, emote, "right_arm", t, false);
		part(model.leftArm, emote, "left_arm", t, false);
		part(model.rightLeg, emote, "right_leg", t, false);
		part(model.leftLeg, emote, "left_leg", t, false);
	}

	// additive keeps the game's own pose (the head still follows where you look)
	private static void part(ModelPart part, Emote emote, String name, float t, boolean additive) {
		float[] rot = emote.sample(name, t);
		float[] pos = emote.sample(name + ":pos", t);
		float[] scale = emote.sample(name + ":scale", t, 1f);

		float x = (float) Math.toRadians(rot[0]);
		float y = (float) Math.toRadians(rot[1]);
		float z = (float) Math.toRadians(rot[2]);

		if (additive) {
			part.xRot += x;
			part.yRot += y;
			part.zRot += z;
		} else {
			part.xRot = x;
			part.yRot = y;
			part.zRot = z;
		}
		// Blockbench positions are y up, the model is y down
		part.x += pos[0];
		part.y -= pos[1];
		part.z += pos[2];
		part.xScale = scale[0];
		part.yScale = scale[1];
		part.zScale = scale[2];
	}
}
