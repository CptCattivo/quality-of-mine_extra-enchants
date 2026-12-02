package de.qualityofmine.extraenchants.feature.treefeller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChopRhythmTest {
	private static final float TOLERANCE = 1.0E-3F;

	@ParameterizedTest
	@CsvSource({"0.0, 0", "0.24, 0", "0.25, 1", "0.49, 1", "0.5, 2", "0.75, 3", "0.99, 3", "1.0, 4", "1.3, 4"})
	void everyQuarterOfTheProgressIsOneStroke(final float progress, final int expected) {
		assertEquals(expected, ChopRhythm.strokesLanded(progress));
	}

	@ParameterizedTest
	@ValueSource(ints = {7, 8, 30, 60})
	void fourStrokesLandHoweverFastTheAxeIs(final int ticks) {
		int strokes = 0;
		float progress = 0.0F;
		for (int tick = 0; tick < ticks; tick++) {
			float next = progress + 1.0F / ticks;
			if (ChopRhythm.strokesLanded(next) > ChopRhythm.strokesLanded(progress)) {
				strokes++;
			}
			progress = next;
		}
		assertEquals(ChopRhythm.STROKES, strokes);
	}

	@ParameterizedTest
	@ValueSource(floats = {0.0F, 0.25F, 0.5F, 0.75F, 1.0F})
	void axeIsAtTheTrunkWhenAStrokeLands(final float progress) {
		assertEquals(0.0F, ChopRhythm.windUp(progress), TOLERANCE);
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 1, 2, 3})
	void axeIsFullyWoundUpBeforeEachStrike(final int stroke) {
		assertEquals(1.0F, ChopRhythm.windUp((stroke + ChopRhythm.WOUND_UP) / ChopRhythm.STROKES), TOLERANCE);
	}

	@Test
	void strikeGetsFasterTowardsTheTrunk() {
		float early = ChopRhythm.windUp(0.70F / ChopRhythm.STROKES) - ChopRhythm.windUp(0.75F / ChopRhythm.STROKES);
		float late = ChopRhythm.windUp(0.90F / ChopRhythm.STROKES) - ChopRhythm.windUp(0.95F / ChopRhythm.STROKES);
		assertTrue(late > early);
	}

	@Test
	void blendsFromRestIntoTheFirstWindUp() {
		assertEquals(0.0F, ChopRhythm.blendIn(0.0F), TOLERANCE);
		assertEquals(1.0F, ChopRhythm.blendIn(ChopRhythm.WOUND_UP / ChopRhythm.STROKES), TOLERANCE);
		assertEquals(1.0F, ChopRhythm.blendIn(1.0F), TOLERANCE);
	}
}
