package de.qualityofmine.extraenchants.feature.elytraarmor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RocketBurnTest {
	private final RocketBurn burn = new RocketBurn();

	private int chargesUsedIn(final int ticks) {
		int used = 0;
		for (int tick = 0; tick < ticks; tick++) {
			RocketBurn.Step step = burn.tick(true);
			assertTrue(step.burning());
			if (step.chargeUsed()) {
				used++;
			}
		}
		return used;
	}

	@Test
	void doesNotBurnWithoutKey() {
		assertFalse(burn.tick(true).burning());
	}

	@Test
	void holdingUsesOneChargeEveryFiveSeconds() {
		burn.hold();
		assertEquals(0, chargesUsedIn(99));
		assertEquals(1, chargesUsedIn(1));
		assertEquals(2, chargesUsedIn(200));
	}

	@Test
	void releasingStopsImmediately() {
		burn.hold();
		burn.tick(true);
		burn.release();
		assertFalse(burn.tick(true).burning());
	}

	@Test
	void shortBoostsAddUpToOneCharge() {
		burn.hold();
		assertEquals(0, chargesUsedIn(60));
		burn.release();
		burn.tick(true);
		burn.hold();
		assertEquals(0, chargesUsedIn(39));
		assertEquals(1, chargesUsedIn(1));
	}

	@Test
	void withoutChargeTheBoostEndsUntilTheKeyIsPressedAgain() {
		burn.hold();
		assertFalse(burn.tick(false).burning());
		assertFalse(burn.tick(true).burning());
	}

	@Test
	void launchBurnsTwoAndAHalfSecondsWithoutFurtherCharge() {
		burn.launch();
		for (int tick = 0; tick < 50; tick++) {
			assertEquals(new RocketBurn.Step(true, false), burn.tick(false));
		}
		assertFalse(burn.tick(true).burning());
	}

	@Test
	void holdingContinuesAfterTheLaunch() {
		burn.launch();
		burn.hold();
		assertEquals(0, chargesUsedIn(50 + 99));
		assertEquals(1, chargesUsedIn(1));
	}

	@Test
	void landingEndsHoldAndLaunch() {
		burn.launch();
		burn.hold();
		burn.stop();
		assertFalse(burn.tick(true).burning());
	}
}
