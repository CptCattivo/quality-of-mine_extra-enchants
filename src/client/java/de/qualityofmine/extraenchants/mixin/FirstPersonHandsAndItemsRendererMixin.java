package de.qualityofmine.extraenchants.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.qualityofmine.extraenchants.feature.treefeller.ChopPose;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class FirstPersonHandsAndItemsRendererMixin {
	/** Genau dort, wo das Spiel die gewohnte Schlagbewegung anwendet. */
	@Inject(method = "submitArmWithItem", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
		target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;currentSwing:Lnet/minecraft/world/entity/LivingEntity$SwingDescription;"))
	private void extraenchants$chop(final PlayerRenderState playerState, final FirstPersonHandsAndItemsRenderState state, final float partialTicks,
		final float xRot, final InteractionHand hand, final float attack, final ItemStack itemStack, final float inverseArmHeight,
		final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final CallbackInfo ci) {
		ChopPose pose = playerState.avatarRenderState.getData(ChopPose.KEY);
		if (pose != null && hand == InteractionHand.MAIN_HAND) {
			pose.apply(poseStack, playerState.avatarRenderState.mainArm);
		}
	}
}
