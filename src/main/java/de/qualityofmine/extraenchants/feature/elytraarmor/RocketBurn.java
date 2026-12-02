package de.qualityofmine.extraenchants.feature.elytraarmor;

/**
 * Wie lange die Raketen der Elytra-Rüstung eines Spielers brennen: solange er die Sprungtaste hält, oder nach dem
 * Raketenstart für eine feste Zeit. Kennt nur Ticks, nicht das Spiel.
 */
final class RocketBurn {
	/** Gehalten reicht eine Ladung 5 Sekunden. */
	static final int TICKS_PER_CHARGE = 100;
	/** Der Raketenstart per Taste gibt 2,5 Sekunden Schub. */
	static final int LAUNCH_TICKS = 50;

	/** Was in diesem Tick geschieht: ob die Raketen brennen und ob dabei eine Ladung aufgebraucht wurde. */
	record Step(boolean burning, boolean chargeUsed) {
	}

	private static final Step OFF = new Step(false, false);
	private static final Step BURNING = new Step(true, false);
	private static final Step CHARGE_USED = new Step(true, true);

	private boolean held;
	private int launchTicks;
	/** Brennzeit, die seit der letzten verbrauchten Ladung zusammenkam. Bleibt beim Loslassen stehen, so zählen auch kurze Schübe. */
	private int burnedTicks;

	void hold() {
		held = true;
	}

	void release() {
		held = false;
	}

	void launch() {
		launchTicks = LAUNCH_TICKS;
	}

	/** Der Flug ist vorbei. */
	void stop() {
		held = false;
		launchTicks = 0;
	}

	/** Einmal pro Tick im Flug. Der Raketenstart ist schon bezahlt, erst danach zehrt das Halten an der Ladung. */
	Step tick(final boolean charged) {
		if (launchTicks > 0) {
			launchTicks--;
			return BURNING;
		}
		if (!held || !charged) {
			held = false;
			return OFF;
		}
		burnedTicks++;
		if (burnedTicks < TICKS_PER_CHARGE) {
			return BURNING;
		}
		burnedTicks = 0;
		return CHARGE_USED;
	}
}
