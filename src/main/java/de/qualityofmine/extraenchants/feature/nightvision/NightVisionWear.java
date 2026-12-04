package de.qualityofmine.extraenchants.feature.nightvision;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Abnutzung des Helms durch die Nachtsicht und die Stärke, die daraus folgt.
 * Ein Diamanthelm hält ohne Haltbarkeit rund eine Stunde, der letzte Punkt bleibt immer übrig.
 */
public final class NightVisionWear {
	/** Alle 10 Sekunden 1 Punkt: 362 nutzbare Punkte eines Diamanthelms reichen so für eine Stunde. */
	static final int WEAR_INTERVAL = 200;
	/** Bis zur Hälfte der Haltbarkeit wirkt die Nachtsicht voll. */
	static final float WEAKENS_BELOW = 0.5F;
	/** Darunter flimmert sie dauerhaft. */
	static final float FLICKERS_BELOW = 0.1F;
	/** Stärke kurz vor dem Flimmern. */
	static final float WEAK_STRENGTH = 0.5F;
	/** Das Flimmern pendelt zwischen 0,2 und 0,5, im selben Takt wie ein auslaufender Trank. */
	static final float FLICKER_CENTER = 0.35F;
	static final float FLICKER_AMPLITUDE = 0.15F;

	private NightVisionWear() {
	}

	public static ItemStack helmet(final LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.HEAD);
	}

	/** Erschöpft ist ein Helm mit nur noch 1 Punkt. Unzerstörbare Helme nutzen sich nicht ab. */
	static boolean exhausted(final int damage, final int maxDamage) {
		return maxDamage > 0 && maxDamage - damage <= 1;
	}

	public static boolean exhausted(final ItemStack helmet) {
		return helmet.isDamageableItem() && exhausted(helmet.getDamageValue(), helmet.getMaxDamage());
	}

	/** Abgerechnet wird zur vollen Spielzeit, so braucht es keinen eigenen Zähler je Spieler. */
	static boolean wearsNow(final long gameTime) {
		return gameTime % WEAR_INTERVAL == 0;
	}

	/**
	 * Stärke der Nachtsicht von 0 bis 1 nach verbleibender Haltbarkeit.
	 * @param time fortlaufende Zeit in Ticks, nur für den Takt des Flimmerns
	 */
	static float strength(final int damage, final int maxDamage, final float time) {
		if (maxDamage <= 0) {
			return 1.0F;
		}
		float remaining = (float) (maxDamage - damage) / maxDamage;
		if (remaining >= WEAKENS_BELOW) {
			return 1.0F;
		}
		if (remaining >= FLICKERS_BELOW) {
			float progress = (remaining - FLICKERS_BELOW) / (WEAKENS_BELOW - FLICKERS_BELOW);
			return Mth.lerp(progress, WEAK_STRENGTH, 1.0F);
		}
		// Dieselbe Schwingung wie bei einem Trank in seinen letzten 10 Sekunden
		return FLICKER_CENTER + Mth.sin(time * Mth.PI * 0.2F) * FLICKER_AMPLITUDE;
	}

	public static float strength(final ItemStack helmet, final float time) {
		return helmet.isDamageableItem() ? strength(helmet.getDamageValue(), helmet.getMaxDamage(), time) : 1.0F;
	}
}
