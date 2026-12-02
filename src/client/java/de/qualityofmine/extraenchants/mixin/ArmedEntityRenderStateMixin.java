package de.qualityofmine.extraenchants.mixin;

import de.qualityofmine.extraenchants.feature.treefeller.ChopPose;
import de.qualityofmine.extraenchants.feature.treefeller.ChoppingClientFeature;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmedEntityRenderState.class)
abstract class ArmedEntityRenderStateMixin {
	/** Die Hackbewegung ersetzt die gewohnte Abbaubewegung, in erster und dritter Person. */
	@Inject(method = "extractArmedEntityRenderState", at = @At("TAIL"))
	private static void extraenchants$extractChopPose(final LivingEntity entity, final ArmedEntityRenderState state,
		final ItemModelResolver itemModelResolver, final float partialTicks, final CallbackInfo ci) {
		ChopPose pose = ChoppingClientFeature.pose(entity, partialTicks);
		state.setData(ChopPose.KEY, pose);
		if (pose != null) {
			state.currentSwing = null;
			state.swingAnimation = 0.0F;
		}
	}
}
