package de.qualityofmine.extraenchants.feature.treefeller;

import de.qualityofmine.extraenchants.Feature;
import de.qualityofmine.extraenchants.ModEnchantments;
import de.qualityofmine.extraenchants.feature.harvest.Harvest;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Verzauberung Baumschubser für Äxte: Wer ein Stück Stamm abbaut, bringt alles darüber zu Fall, was keinen Halt mehr am
 * Boden hat, samt dem Laub daran. Der Baum kippt vom Spieler weg und zerfällt am Boden in seine Beute.
 */
public final class TreeFellerFeature implements Feature {
	private final List<FallingTree> falling = new ArrayList<>();
	/** Reste abgebrochener Fälle. Sie werden erst im nächsten Tick entfernt, nicht mitten im Laden. */
	private final List<Entity> leftovers = new ArrayList<>();

	@Override
	public void initialize() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				fell(serverLevel, serverPlayer, pos, state);
			}
		});
		ServerTickEvents.END_LEVEL_TICK.register(this::tick);
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (FallingTree.isLeftover(entity)) {
				leftovers.add(entity);
			}
		});
		// Beim Beenden landen alle Bäume sofort, sonst ginge ihre Beute verloren
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			falling.forEach(FallingTree::land);
			falling.clear();
		});
	}

	private void fell(final ServerLevel level, final ServerPlayer player, final BlockPos cut, final BlockState state) {
		if (!state.is(BlockTags.LOGS) || !Harvest.isActive(player, ModEnchantments.TREE_FELLER)) {
			return;
		}
		TreeShape.afterBreaking(cut, pos -> part(level.getBlockState(pos))).ifPresent(fall -> {
			falling.add(FallingTree.start(level, player, cut, fall));
			Harvest.wearTool(player, fall.logs().size());
		});
	}

	private void tick(final ServerLevel level) {
		leftovers.removeIf(entity -> {
			if (entity.level() == level) {
				entity.discard();
				return true;
			}
			return false;
		});
		falling.removeIf(tree -> tree.level() == level && tree.tick());
	}

	static TreeShape.Part part(final BlockState state) {
		if (state.is(BlockTags.LOGS)) {
			return TreeShape.Part.LOG;
		}
		if (state.hasProperty(LeavesBlock.PERSISTENT)) {
			return state.getValue(LeavesBlock.PERSISTENT) ? TreeShape.Part.OPEN : TreeShape.Part.LEAVES;
		}
		if (state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES)) {
			return TreeShape.Part.OPEN;
		}
		return TreeShape.Part.GROUND;
	}
}
