package de.qualityofmine.extraenchants.mixin;

import de.qualityofmine.extraenchants.feature.treefeller.ChopPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
	/** An jedem Ausgang, denn ohne gewohnten Schlag kehrt die Methode früh zurück. */
	@Inject(method = "setupAttackAnimation", at = @At("RETURN"))
	private void extraenchants$chop(final HumanoidRenderState state, final CallbackInfo ci) {
		ChopPose pose = state.getData(ChopPose.KEY);
		if (pose != null) {
			pose.apply((HumanoidModel<?>) (Object) this, state.mainArm, state.ageScale);
		}
	}
}
