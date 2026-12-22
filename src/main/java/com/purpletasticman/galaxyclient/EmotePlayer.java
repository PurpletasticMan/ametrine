package com.purpletasticman.galaxyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

// Plays an emote on the local player's model. Rotations are the same angles Blockbench shows.
public final class EmotePlayer {
	private static volatile Emote current;
	private static volatile long startedAt;
	private static volatile boolean preview;

	private EmotePlayer() {
	}

	public static void play(Emote emote) {
		startedAt = System.currentTimeMillis();
		preview = false;
		current = emote;
	}

	// same thing, but used by the preview screen so walking doesn't cancel it
	public static void startPreview(Emote emote) {
		startedAt = System.currentTimeMillis();
		preview = true;
		current = emote;
	}

	public static void stop() {
		current = null;
		preview = false;
	}

	public static void stopPreview() {
		if (preview) {
			stop();
		}
	}

	public static boolean previewing() {
		return current != null && preview;
	}

	public static boolean active() {
		return current != null && !preview;
	}

	private static float ticks() {
		return (System.currentTimeMillis() - startedAt) / 50f;
	}

	// every client tick: end the emote when it's over or the player starts moving
	public static void tick(Minecraft client) {
		var emote = current;
		if (emote == null) {
			return;
		}
		if (client.player == null) {
			stop();
			return;
		}
		if (!emote.loop && ticks() > emote.length + 2) {
			stop();
			return;
		}
		if (!preview) {
			var o = client.options;
			if (o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown() || o.keyJump.isDown()) {
				stop();
			}
		}
	}

	// called from the player model mixin after the game has posed the model
	public static void apply(HumanoidModel<?> model, int entityId) {
		var emote = current;
		if (emote == null) {
			return;
		}
		var player = Minecraft.getInstance().player;
		if (player == null || player.getId() != entityId) {
			return;
		}

		float t = ticks();
		t = emote.loop ? t % Math.max(1, emote.length) : Math.min(t, emote.length);

		pose(model.head, emote, "head", t, true);
		pose(model.body, emote, "body", t, false);
		pose(model.rightArm, emote, "right_arm", t, false);
		pose(model.leftArm, emote, "left_arm", t, false);
		pose(model.rightLeg, emote, "right_leg", t, false);
		pose(model.leftLeg, emote, "left_leg", t, false);
	}

	// additive keeps the game's own pose (the head still follows where you look)
	private static void pose(ModelPart part, Emote emote, String name, float t, boolean additive) {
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
