package de.qualityofmine.extraenchants.feature.treefeller;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/** Ein Stamm, an dem ein Spieler gerade hackt, vom ersten Ausholen bis die Axt wieder in Ruhe ist. */
final class Chop {
	/** So lange dauert die Rückkehr in die Ruhehaltung. Überdeckt auch die letzte gewohnte Abbaubewegung. */
	private static final int RECOVER_TICKS = 6;

	private final BlockPos pos;
	private final BlockState state;
	private float progress;
	private float oldProgress;
	private int recovering;

	Chop(final BlockPos pos, final BlockState state) {
		this.pos = pos;
		this.state = state;
	}

	/** Neuer Fortschritt des Abbaus. Liefert true, wenn dabei ein Schlag getroffen hat. */
	boolean advance(final float newProgress) {
		oldProgress = progress;
		progress = newProgress;
		return ChopRhythm.strokesLanded(progress) > ChopRhythm.strokesLanded(oldProgress);
	}

	/** Ein Tick ohne Hacken. Liefert true, wenn die Axt wieder in Ruhe ist. */
	boolean recover() {
		oldProgress = progress;
		recovering++;
		return recovering > RECOVER_TICKS;
	}

	/** Ob dieser Fortschritt denselben Abbau fortsetzt. Sonst hat ein neuer begonnen. */
	boolean continuesAt(final BlockPos target, final float newProgress) {
		return recovering == 0 && pos.equals(target) && newProgress >= progress;
	}

	ChopPose pose(final float partialTicks) {
		float current = Mth.lerp(partialTicks, oldProgress, progress);
		float rest = recovering == 0 ? 0.0F : Math.min(1.0F, (recovering - 1 + partialTicks) / RECOVER_TICKS);
		return new ChopPose(ChopRhythm.blendIn(current) * (1.0F - rest), ChopRhythm.windUp(current));
	}

	BlockPos pos() {
		return pos;
	}

	BlockState state() {
		return state;
	}

	float progress() {
		return progress;
	}
}
