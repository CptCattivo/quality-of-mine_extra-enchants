package de.qualityofmine.extraenchants.feature.treefeller;

import de.qualityofmine.extraenchants.ModEnchantments;
import de.qualityofmine.extraenchants.feature.harvest.Harvest;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Das Hacken mit Baumschubser: Ein Stamm braucht immer {@link ChopRhythm#STROKES} Schläge und achtmal so lange wie mit
 * demselben Werkzeug ohne die Verzauberung. Effizienz und Eile machen die einzelnen Schläge schneller.
 */
public final class Chopping {
	/** So viel länger dauert ein Stamm, als er mit demselben Werkzeug ohne Baumschubser dauern würde. */
	private static final float SLOWDOWN = 8.0F;

	private Chopping() {
	}

	/** Ob der Spieler diesen Block mit Baumschubser hackt. Schleichen schaltet auch die Verlangsamung ab. */
	public static boolean isChopping(final Player player, final BlockState state) {
		return state.is(BlockTags.LOGS) && Harvest.isActive(player, ModEnchantments.TREE_FELLER);
	}

	/** Das Abbautempo mit der Verzauberung. Gilt auf Client und Server. */
	public static float destroySpeed(final Player player, final BlockState state, final float speed) {
		return isChopping(player, state) ? speed / SLOWDOWN : speed;
	}
}
