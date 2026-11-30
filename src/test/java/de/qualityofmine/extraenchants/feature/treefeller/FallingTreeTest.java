package de.qualityofmine.extraenchants.feature.treefeller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.math.Transformation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

class FallingTreeTest {
	private static final float EPSILON = 1.0E-4F;

	@Test
	void treeStartsUprightAndEndsLying() {
		assertEquals(0.0F, FallingTree.angle(0));
		assertEquals(Mth.HALF_PI, FallingTree.angle(FallingTree.FALL_TICKS), EPSILON);
		assertEquals(Mth.HALF_PI, FallingTree.angle(FallingTree.FALL_TICKS + 10), EPSILON);
	}

	@Test
	void fallSpeedsUp() {
		float firstHalf = FallingTree.angle(FallingTree.FALL_TICKS / 2);
		assertTrue(firstHalf < Mth.HALF_PI / 2, "In der ersten Hälfte kippt der Baum weniger als zur Hälfte");
	}

	@Test
	void blockTurnsAroundTheHinge() {
		// Kippen nach +x: Die Achse ist oben × +x = -z
		Quaternionf lying = new Quaternionf().rotateAxis(Mth.HALF_PI, 0, 0, -1);
		Transformation transformation = FallingTree.transformation(new Vector3f(0, 3, 0), lying);
		// Der Block 3 über der Kippkante liegt danach 3 vor ihr am Boden
		Vector3f corner = transformation.getMatrix().transformPosition(new Vector3f(0, 0, 0));
		assertEquals(3.0F, corner.x, EPSILON);
		assertEquals(0.0F, corner.y, EPSILON);
	}
}
