package de.qualityofmine.extraenchants.feature.treefeller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.qualityofmine.extraenchants.feature.treefeller.TreeShape.Part;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class TreeShapeTest {
	/** Eine kleine Testwelt: Unterhalb von y = 0 liegt Erde, alles Ungesetzte darüber ist Luft. */
	private final Map<BlockPos, Part> world = new HashMap<>();

	private Part at(final BlockPos pos) {
		return world.getOrDefault(pos, pos.getY() < 0 ? Part.GROUND : Part.OPEN);
	}

	/** Ein Stamm von y = 0 bis {@code height - 1} mit einer Laubkrone um die obersten beiden Stämme. */
	private void tree(final int x, final int z, final int height) {
		for (int y = 0; y < height; y++) {
			world.put(new BlockPos(x, y, z), Part.LOG);
		}
		for (int y = height - 2; y <= height; y++) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					world.putIfAbsent(new BlockPos(x + dx, y, z + dz), Part.LEAVES);
				}
			}
		}
	}

	/** Baut den Block ab, wie es der Spieler tut: Danach ist dort Luft. */
	private TreeShape.Fall breakAt(final BlockPos pos) {
		world.put(pos, Part.OPEN);
		return TreeShape.afterBreaking(pos, this::at).orElse(null);
	}

	@Test
	void cuttingTheLowestLogFellsTheWholeTree() {
		tree(0, 0, 6);
		TreeShape.Fall fall = breakAt(BlockPos.ZERO);
		assertEquals(5, fall.logs().size());
		// Alle 3 Lagen der Krone mit je 25 Blöcken, ohne die beiden Stämme darin
		assertEquals(3 * 25 - 2, fall.leaves().size());
	}

	@Test
	void cuttingHigherLeavesTheStump() {
		tree(0, 0, 6);
		TreeShape.Fall fall = breakAt(new BlockPos(0, 2, 0));
		assertEquals(Set.of(new BlockPos(0, 3, 0), new BlockPos(0, 4, 0), new BlockPos(0, 5, 0)), fall.logs());
	}

	@Test
	void aTrunkWithAnotherFootStaysStanding() {
		tree(0, 0, 6);
		// Zweiter Fuß, diagonal am Stamm wie bei einer Akazie
		world.put(new BlockPos(1, 0, 1), Part.LOG);
		world.put(new BlockPos(1, 1, 1), Part.LOG);
		assertEquals(null, breakAt(BlockPos.ZERO));
	}

	@Test
	void logsWithoutNaturalLeavesAreNoTree() {
		for (int y = 0; y < 4; y++) {
			world.put(new BlockPos(0, y, 0), Part.LOG);
		}
		assertEquals(null, breakAt(BlockPos.ZERO));
	}

	@Test
	void diagonalBranchesFallWithTheTrunk() {
		tree(0, 0, 6);
		world.put(new BlockPos(1, 4, 1), Part.LOG);
		world.put(new BlockPos(2, 5, 2), Part.LOG);
		TreeShape.Fall fall = breakAt(BlockPos.ZERO);
		assertTrue(fall.logs().contains(new BlockPos(2, 5, 2)));
	}

	@Test
	void leavesOfANeighbourTreeStay() {
		tree(0, 0, 6);
		tree(4, 0, 6);
		TreeShape.Fall fall = breakAt(BlockPos.ZERO);
		// Die Kronen berühren sich bei x = 2. Dieses Laub hängt auch am Nachbarstamm.
		assertFalse(fall.leaves().contains(new BlockPos(2, 5, 0)));
		assertTrue(fall.leaves().contains(new BlockPos(-2, 5, 0)));
		assertFalse(fall.logs().contains(new BlockPos(4, 3, 0)));
	}

	@Test
	void hugeLogStructuresAreLeftAlone() {
		for (int y = 0; y <= TreeShape.MAX_LOGS + 1; y++) {
			world.put(new BlockPos(0, y, 0), Part.LOG);
			world.put(new BlockPos(1, y, 0), Part.LEAVES);
		}
		assertEquals(null, breakAt(BlockPos.ZERO));
	}
}
