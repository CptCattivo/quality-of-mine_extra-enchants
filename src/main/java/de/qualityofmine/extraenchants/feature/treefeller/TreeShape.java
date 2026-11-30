package de.qualityofmine.extraenchants.feature.treefeller;

import de.qualityofmine.extraenchants.feature.harvest.BlockCluster;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

/**
 * Bestimmt, was von einem Baum fällt, wenn ein Stück Stamm herausgeschlagen wurde: alle Stämme, die keinen Halt mehr
 * am Boden haben, und das Laub, das an keinem stehenden Stamm mehr hängt. Kennt nur die Arten der Blöcke, nicht das Spiel.
 */
public final class TreeShape {
	/** Größer wird kein Baum im Spiel. Mehr Stämme am Stück sind eher ein Bauwerk, das stehen bleiben soll. */
	static final int MAX_LOGS = 256;
	/** So weit reicht Laub von einem Stamm, wie im Spiel: Weiter entfernt würde es verwelken. */
	static final int LEAF_REACH = 6;

	/** Die Arten von Blöcken, die für das Fällen zählen. */
	public enum Part {
		LOG,
		/** Natürlich gewachsenes Laub. Von Spielern gesetztes zählt als {@link #OPEN}. */
		LEAVES,
		/** Fester Untergrund, der einen Stamm trägt, etwa Erde. */
		GROUND,
		/** Luft, Pflanzen und alles andere, das keinen Stamm trägt. */
		OPEN
	}

	/** Was fällt: die Stämme und das Laub. */
	public record Fall(Set<BlockPos> logs, Set<BlockPos> leaves) {
	}

	private TreeShape() {
	}

	/** Was fällt, nachdem der Block {@code broken} abgebaut wurde. Leer, wenn alles stehen bleibt. */
	public static Optional<Fall> afterBreaking(final BlockPos broken, final Function<BlockPos, Part> world) {
		Set<BlockPos> falling = new LinkedHashSet<>();
		Set<BlockPos> seen = new HashSet<>();
		for (BlockPos offset : BlockCluster.TOUCHING) {
			BlockPos start = broken.offset(offset);
			if (seen.contains(start) || world.apply(start) != Part.LOG) {
				continue;
			}
			Set<BlockPos> trunk = BlockCluster.collect(start, pos -> !pos.equals(broken) && world.apply(pos) == Part.LOG, MAX_LOGS + 1);
			seen.addAll(trunk);
			// Ohne natürliches Laub ist es kein Baum, sondern zum Beispiel ein Pfeiler an einem Haus
			if (trunk.size() <= MAX_LOGS && !isGrounded(trunk, world) && hasLeaves(trunk, world)) {
				falling.addAll(trunk);
			}
		}
		if (falling.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new Fall(falling, looseLeaves(falling, world)));
	}

	private static boolean isGrounded(final Set<BlockPos> trunk, final Function<BlockPos, Part> world) {
		return trunk.stream().anyMatch(pos -> world.apply(pos.below()) == Part.GROUND);
	}

	private static boolean hasLeaves(final Set<BlockPos> trunk, final Function<BlockPos, Part> world) {
		return trunk.stream().anyMatch(pos -> BlockCluster.FACING.stream().anyMatch(offset -> world.apply(pos.offset(offset)) == Part.LEAVES));
	}

	/** Laub in Reichweite der fallenden Stämme, das keinen anderen Stamm in Reichweite hat. Das Laub eines Nachbarbaums bleibt. */
	private static Set<BlockPos> looseLeaves(final Set<BlockPos> falling, final Function<BlockPos, Part> world) {
		Set<BlockPos> loose = new LinkedHashSet<>();
		for (BlockPos leaf : leavesInReach(falling, world)) {
			if (!isHeldByOtherLog(leaf, falling, world)) {
				loose.add(leaf);
			}
		}
		return loose;
	}

	private static Set<BlockPos> leavesInReach(final Set<BlockPos> logs, final Function<BlockPos, Part> world) {
		Map<BlockPos, Integer> distance = new HashMap<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		for (BlockPos log : logs) {
			for (BlockPos offset : BlockCluster.FACING) {
				BlockPos leaf = log.offset(offset);
				if (!distance.containsKey(leaf) && world.apply(leaf) == Part.LEAVES) {
					distance.put(leaf, 1);
					queue.add(leaf);
				}
			}
		}
		spreadThroughLeaves(queue, distance, world, pos -> false);
		return distance.keySet();
	}

	/** Wie im Spiel: Laub hält sich, wenn ein Stamm höchstens {@link #LEAF_REACH} Schritte durch Laub entfernt ist. */
	private static boolean isHeldByOtherLog(final BlockPos leaf, final Set<BlockPos> falling, final Function<BlockPos, Part> world) {
		Map<BlockPos, Integer> distance = new HashMap<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		distance.put(leaf, 1);
		queue.add(leaf);
		return spreadThroughLeaves(queue, distance, world, pos -> world.apply(pos) == Part.LOG && !falling.contains(pos));
	}

	/**
	 * Breitet sich über die Flächen durch Laub aus, höchstens {@link #LEAF_REACH} Schritte weit, und trägt die Schritte in
	 * {@code distance} ein. Liefert true, sobald ein Nachbar {@code goal} erfüllt.
	 */
	private static boolean spreadThroughLeaves(final Deque<BlockPos> queue, final Map<BlockPos, Integer> distance,
		final Function<BlockPos, Part> world, final Predicate<BlockPos> goal) {
		while (!queue.isEmpty()) {
			BlockPos current = queue.poll();
			int steps = distance.get(current);
			for (BlockPos offset : BlockCluster.FACING) {
				BlockPos neighbor = current.offset(offset);
				if (goal.test(neighbor)) {
					return true;
				}
				if (steps < LEAF_REACH && !distance.containsKey(neighbor) && world.apply(neighbor) == Part.LEAVES) {
					distance.put(neighbor, steps + 1);
					queue.add(neighbor);
				}
			}
		}
		return false;
	}
}
