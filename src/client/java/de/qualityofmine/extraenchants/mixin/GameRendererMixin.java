package de.qualityofmine.extraenchants.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.qualityofmine.extraenchants.feature.nightvision.NightVision;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	/** Die Nachtsicht der Verzauberung lässt mit der Haltbarkeit des Helms nach. */
	@ModifyReturnValue(method = "nightVisionScale", at = @At("RETURN"))
	private static float extraenchants$wornNightVision(final float scale, final LivingEntity entity, final float partialTick) {
		return NightVision.displayStrength(entity, partialTick, scale);
	}
}
