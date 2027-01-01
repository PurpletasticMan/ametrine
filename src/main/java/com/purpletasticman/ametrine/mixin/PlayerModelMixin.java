package com.purpletasticman.ametrine.mixin;

import com.purpletasticman.ametrine.Capes;
import com.purpletasticman.ametrine.EmotePlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Runs after the game has posed a player model, so an emote can take over the pose
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void ametrine$emote(AvatarRenderState state, CallbackInfo ci) {
		Capes.dressEquipped(state, state.id);
		EmotePlayer.apply((HumanoidModel<?>) (Object) this, state.id);
	}
}
