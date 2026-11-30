package de.qualityofmine.extraenchants.feature.harvest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Sucht zusammenhängende Blöcke, zum Beispiel ein Erzvorkommen oder den Stamm eines Baums. */
public final class BlockCluster {
	/** Alle 26 Nachbarn eines Blocks: über Flächen, Kanten und Ecken, also auch diagonal. */
	public static final List<BlockPos> TOUCHING = touching();
	/** Die 6 Nachbarn, die eine Fläche mit dem Block teilen. */
	public static final List<BlockPos> FACING = facing();

	private BlockCluster() {
	}

	/**
	 * Alle Blöcke, die über {@link #TOUCHING} mit dem Start verbunden sind und zur Gruppe gehören, der Start eingeschlossen.
	 * Die Suche geht in die Breite, nahe Blöcke kommen also zuerst. Bei {@code limit} Blöcken hört sie auf.
	 */
	public static Set<BlockPos> collect(final BlockPos start, final Predicate<BlockPos> member, final int limit) {
		Set<BlockPos> found = new LinkedHashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		found.add(start);
		queue.add(start);
		while (!queue.isEmpty() && found.size() < limit) {
			BlockPos current = queue.poll();
			for (BlockPos offset : TOUCHING) {
				BlockPos neighbor = current.offset(offset);
				if (found.size() < limit && !found.contains(neighbor) && member.test(neighbor)) {
					found.add(neighbor);
					queue.add(neighbor);
				}
			}
		}
		return found;
	}

	private static List<BlockPos> touching() {
		List<BlockPos> offsets = new ArrayList<>();
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					if (x != 0 || y != 0 || z != 0) {
						offsets.add(new BlockPos(x, y, z));
					}
				}
			}
		}
		return List.copyOf(offsets);
	}

	private static List<BlockPos> facing() {
		List<BlockPos> offsets = new ArrayList<>();
		for (Direction direction : Direction.values()) {
			offsets.add(BlockPos.ZERO.relative(direction));
		}
		return List.copyOf(offsets);
	}
}
