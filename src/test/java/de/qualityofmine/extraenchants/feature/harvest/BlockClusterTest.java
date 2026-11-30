package de.qualityofmine.extraenchants.feature.harvest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class BlockClusterTest {
	@Test
	void findsDiagonalNeighbours() {
		Set<BlockPos> ore = Set.of(new BlockPos(1, 1, 1), new BlockPos(2, 0, 2), new BlockPos(5, 0, 0));
		Set<BlockPos> found = BlockCluster.collect(BlockPos.ZERO, ore::contains, 100);
		// Der weit entfernte Block bei x = 5 gehört nicht dazu
		assertEquals(Set.of(BlockPos.ZERO, new BlockPos(1, 1, 1), new BlockPos(2, 0, 2)), found);
	}

	@Test
	void stopsAtTheLimitWithTheNearestBlocks() {
		List<BlockPos> line = List.of(new BlockPos(1, 0, 0), new BlockPos(2, 0, 0), new BlockPos(3, 0, 0));
		Set<BlockPos> found = BlockCluster.collect(BlockPos.ZERO, line::contains, 3);
		assertEquals(Set.of(BlockPos.ZERO, new BlockPos(1, 0, 0), new BlockPos(2, 0, 0)), found);
	}

	@Test
	void neighbourListsAreComplete() {
		assertEquals(26, BlockCluster.TOUCHING.size());
		assertEquals(6, BlockCluster.FACING.size());
	}
}
