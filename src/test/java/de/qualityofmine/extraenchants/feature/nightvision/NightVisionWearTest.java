package de.qualityofmine.extraenchants.feature.nightvision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NightVisionWearTest {
	private static final int DIAMOND_HELMET = 363;
	private static final float TOLERANCE = 0.0001F;

	@Test
	void diamondHelmetLastsAboutOneHour() {
		// Der letzte Punkt bleibt, ohne Haltbarkeit kostet jedes Intervall genau 1 Punkt
		int ticks = (DIAMOND_HELMET - 1) * NightVisionWear.WEAR_INTERVAL;
		assertEquals(60.0, ticks / 20.0 / 60.0, 0.5);
	}

	@Test
	void wearsOncePerInterval() {
		assertTrue(NightVisionWear.wearsNow(0));
		assertTrue(NightVisionWear.wearsNow(NightVisionWear.WEAR_INTERVAL * 7L));
		assertFalse(NightVisionWear.wearsNow(NightVisionWear.WEAR_INTERVAL * 7L + 1));
	}

	@Test
	void exhaustedWithOnlyTheLastPointLeft() {
		assertFalse(NightVisionWear.exhausted(DIAMOND_HELMET - 2, DIAMOND_HELMET));
		assertTrue(NightVisionWear.exhausted(DIAMOND_HELMET - 1, DIAMOND_HELMET));
		assertFalse(NightVisionWear.exhausted(0, 0), "Unzerstörbares nutzt sich nicht ab");
	}

	@Test
	void fullStrengthDownToHalfDurability() {
		assertEquals(1.0F, NightVisionWear.strength(0, 100, 0), TOLERANCE);
		assertEquals(1.0F, NightVisionWear.strength(50, 100, 0), TOLERANCE);
	}

	@Test
	void weakensSteadilyBetweenHalfAndTenPercent() {
		assertEquals(0.75F, NightVisionWear.strength(70, 100, 0), TOLERANCE);
		assertEquals(NightVisionWear.WEAK_STRENGTH, NightVisionWear.strength(90, 100, 0), TOLERANCE);
		assertTrue(NightVisionWear.strength(60, 100, 0) > NightVisionWear.strength(80, 100, 0));
	}

	@Test
	void flickersBelowTenPercent() {
		float min = 1.0F;
		float max = 0.0F;
		for (int tick = 0; tick < 20; tick++) {
			float strength = NightVisionWear.strength(95, 100, tick + 0.5F);
			min = Math.min(min, strength);
			max = Math.max(max, strength);
		}
		assertTrue(min < 0.25F && min >= 0.2F - TOLERANCE, "Tiefpunkt bei rund 0,2: " + min);
		assertTrue(max > 0.45F && max <= 0.5F + TOLERANCE, "Höhepunkt bei rund 0,5: " + max);
	}

	@Test
	void unbreakableHelmetsKeepFullStrength() {
		assertEquals(1.0F, NightVisionWear.strength(0, 0, 0), TOLERANCE);
	}
}
