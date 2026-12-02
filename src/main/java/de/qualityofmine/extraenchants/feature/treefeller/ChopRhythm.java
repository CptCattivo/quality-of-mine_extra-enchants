package de.qualityofmine.extraenchants.feature.treefeller;

import net.minecraft.util.Mth;

/**
 * Teilt den Abbau eines Stamms in Schläge ein. Alles hängt nur am Fortschritt des Abbaus (0 bis 1), deshalb trifft der
 * letzte Schlag immer genau dann, wenn der Stamm bricht, egal wie schnell die Axt ist.
 */
public final class ChopRhythm {
	/** Schläge je Stamm. */
	public static final int STROKES = 4;
	/** Anteil eines Schlags, den die Axt nach dem Treffer im Holz steckt. */
	static final float STUCK = 0.15F;
	/** Ab diesem Anteil eines Schlags ist ganz ausgeholt, danach saust die Axt auf den Stamm. */
	static final float WOUND_UP = 0.65F;
	/** Der Fortschritt ist eine Summe von Kommazahlen und trifft die Schwellen nicht immer genau. */
	private static final float TOLERANCE = 1.0E-4F;

	private ChopRhythm() {
	}

	/** Wie viele Schläge bei diesem Fortschritt schon getroffen haben. */
	public static int strokesLanded(final float progress) {
		return Mth.clamp((int) (progress * STROKES + TOLERANCE), 0, STROKES);
	}

	/** Wie weit die Axt ausgeholt ist: 0 am Stamm, 1 ganz ausgeholt. */
	public static float windUp(final float progress) {
		float stroke = Math.max(0.0F, progress * STROKES - strokesLanded(progress));
		if (stroke < STUCK) {
			return 0.0F;
		}
		if (stroke < WOUND_UP) {
			return smooth((stroke - STUCK) / (WOUND_UP - STUCK));
		}
		// Wird zum Treffer hin immer schneller
		float strike = Math.min(1.0F, (stroke - WOUND_UP) / (1.0F - WOUND_UP));
		return 1.0F - strike * strike;
	}

	/** Übergang aus der Ruhehaltung in die Hackbewegung, während des ersten Ausholens. */
	public static float blendIn(final float progress) {
		return smooth(Mth.clamp(progress * STROKES / WOUND_UP, 0.0F, 1.0F));
	}

	private static float smooth(final float value) {
		return value * value * (3.0F - 2.0F * value);
	}
}
