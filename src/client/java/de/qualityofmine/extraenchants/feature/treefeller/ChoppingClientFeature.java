package de.qualityofmine.extraenchants.feature.treefeller;

import de.qualityofmine.extraenchants.Feature;
import de.qualityofmine.extraenchants.mixin.ClientLevelAccessor;
import de.qualityofmine.extraenchants.mixin.MultiPlayerGameModeAccessor;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Bewegung, Geräusch und Splitter beim Hacken mit Baumschubser, für den eigenen Spieler und alle sichtbaren Mitspieler.
 * Der Client kennt die Risse im Block, an dem jemand abbaut, und das Werkzeug in der Hand. Mehr braucht er dafür nicht.
 */
public final class ChoppingClientFeature implements Feature {
	private static final int SPLINTERS_PER_STROKE = 10;
	private static final float SOUND_VOLUME = 1.2F;
	/** Tiefer als beim Setzen des Blocks, so klingt es nach einem schweren Schlag gegen den Stamm. */
	private static final float SOUND_PITCH = 0.65F;
	/** Weiter kommt der geschätzte Fortschritt eines Mitspielers nicht. Den letzten Schlag zeigt erst der verschwundene Block. */
	private static final float MAX_ESTIMATE = 0.99F;
	/** Ab diesem Fortschritt gilt ein verschwundener Stamm als gefällt, wie beim Server. */
	private static final float FELLED_PROGRESS = 0.7F;

	/** Je Spieler der Stamm, an dem er hackt. Der Schlüssel ist die Entity-Nummer. */
	private static final Map<Integer, Chop> CHOPS = new HashMap<>();

	@Override
	public void initialize() {
		ClientTickEvents.END_LEVEL_TICK.register(ChoppingClientFeature::tick);
	}

	/** Die Hackbewegung des Spielers, null bei allen anderen und ohne Hacken. */
	public static ChopPose pose(final Entity entity, final float partialTicks) {
		Chop chop = entity instanceof Player ? CHOPS.get(entity.getId()) : null;
		return chop == null ? null : chop.pose(partialTicks);
	}

	private static void tick(final ClientLevel level) {
		CHOPS.keySet().removeIf(id -> !(level.getEntity(id) instanceof Player));
		for (Player player : level.players()) {
			BlockPos target = target(level, player);
			if (target != null && Chopping.isChopping(player, level.getBlockState(target))) {
				chop(level, player, target);
			} else {
				rest(level, player);
			}
		}
	}

	private static boolean isLocal(final Player player) {
		return player == Minecraft.getInstance().player;
	}

	/** Der Block, an dem der Spieler gerade abbaut, null ohne. */
	private static BlockPos target(final ClientLevel level, final Player player) {
		if (isLocal(player)) {
			MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
			return gameMode.isDestroying() ? ((MultiPlayerGameModeAccessor) gameMode).extraenchants$destroyBlockPos() : null;
		}
		BlockDestructionProgress progress = ((ClientLevelAccessor) level).extraenchants$destroyingBlocks().get(player.getId());
		return progress == null ? null : progress.getPos();
	}

	private static void chop(final ClientLevel level, final Player player, final BlockPos target) {
		BlockState state = level.getBlockState(target);
		Chop chop = CHOPS.get(player.getId());
		float progress = progress(level, player, target, state, chop);
		if (chop == null || !chop.continuesAt(target, progress)) {
			chop = new Chop(target, state);
			CHOPS.put(player.getId(), chop);
		}
		if (chop.advance(progress)) {
			hit(level, player, chop);
		}
	}

	/** Beim eigenen Spieler der echte Fortschritt, bei Mitspielern aus dem Abbautempo geschätzt, weil der Server nur grobe Stufen schickt. */
	private static float progress(final ClientLevel level, final Player player, final BlockPos target, final BlockState state, final Chop chop) {
		if (isLocal(player)) {
			return ((MultiPlayerGameModeAccessor) Minecraft.getInstance().gameMode).extraenchants$destroyProgress();
		}
		float before = chop != null && chop.continuesAt(target, MAX_ESTIMATE) ? chop.progress() : 0.0F;
		return Math.min(MAX_ESTIMATE, before + state.getDestroyProgress(player, level, target));
	}

	private static void rest(final ClientLevel level, final Player player) {
		Chop chop = CHOPS.get(player.getId());
		if (chop == null) {
			return;
		}
		boolean felled = chop.progress() >= FELLED_PROGRESS && !level.getBlockState(chop.pos()).is(BlockTags.LOGS);
		if (felled && chop.advance(1.0F)) {
			hit(level, player, chop);
		} else if (chop.recover()) {
			CHOPS.remove(player.getId());
		}
	}

	/** Ein Schlag trifft den Stamm. */
	private static void hit(final ClientLevel level, final Player player, final Chop chop) {
		Vec3 center = Vec3.atCenterOf(chop.pos());
		// Seit 26.4 sind Blockgeräusche datengetrieben und können fehlen
		chop.state().getSounds(level).placeSound()
			.ifPresent(sound -> level.playLocalSound(center.x, center.y, center.z, sound.value(), SoundSource.BLOCKS, SOUND_VOLUME, SOUND_PITCH, false));
		for (int i = 0; i < SPLINTERS_PER_STROKE; i++) {
			level.addBreakingBlockEffects(chop.pos(), player.getDirection().getOpposite(), false);
		}
	}
}
