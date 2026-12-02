package de.qualityofmine.extraenchants.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.qualityofmine.extraenchants.feature.treefeller.Chopping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	/** Beim Hacken klingt es erst, wenn die Axt trifft, nicht schon beim Ausholen. */
	@WrapOperation(method = "lambda$startDestroyBlock$1", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/ClientLevel;addBreakingBlockEffects(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)V"))
	private void extraenchants$silenceWindUp(final ClientLevel level, final BlockPos pos, final Direction direction, final boolean playSound,
		final Operation<Void> original) {
		if (!Chopping.isChopping(minecraft.player, level.getBlockState(pos))) {
			original.call(level, pos, direction, playSound);
		}
	}
}
