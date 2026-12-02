package de.qualityofmine.extraenchants.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.qualityofmine.extraenchants.feature.treefeller.Chopping;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
	@Shadow
	@Final
	protected ServerPlayer player;

	/** Beim Hacken spielt der Client Geräusche und Splitter passend zu den Schlägen, das gewohnte Klopfen entfällt. */
	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V"))
	private void extraenchants$silenceChopping(final ServerLevel level, final Entity source, final int event, final BlockPos pos, final int data,
		final Operation<Void> original) {
		if (!Chopping.isChopping(player, level.getBlockState(pos))) {
			original.call(level, source, event, pos, data);
		}
	}
}
