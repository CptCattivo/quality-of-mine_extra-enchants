package de.qualityofmine.extraenchants.feature.nightvision;

import de.qualityofmine.extraenchants.ModEnchantments;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Verzauberung Nachtsicht für den Helm. Sie gibt denselben Effekt wie der Trank, nur ohne Partikel und Symbol.
 * Daran erkennt der Code auch, welcher Effekt von der Verzauberung stammt und welcher von einem Trank.
 * Solange der eigene Effekt wirkt, nutzt sich der Helm ab (siehe {@link NightVisionWear}).
 */
public final class NightVision {
	/** Unter 200 Ticks Restzeit beginnt die Nachtsicht zu flackern. Der Effekt wird deshalb vorher aufgefrischt. */
	static final int DURATION = 400;
	static final int REFRESH_BELOW = 300;

	private NightVision() {
	}

	/**
	 * Auffrischen, wenn kein Effekt da ist oder der vorhandene bald endet. Ein länger laufender Trank bleibt unberührt.
	 * Endet ein Trank bald, übernimmt die Verzauberung nahtlos.
	 */
	static boolean shouldApply(final boolean active, final boolean hasEffect, final boolean infinite, final int duration) {
		return active && (!hasEffect || !infinite && duration < REFRESH_BELOW);
	}

	/** Entfernt wird nur der eigene Effekt, ein Trank läuft weiter. */
	static boolean shouldRemove(final boolean active, final boolean hasEffect, final boolean fromEnchantment) {
		return !active && hasEffect && fromEnchantment;
	}

	public static void tick(final Player player) {
		if (player.level().isClientSide()) {
			return;
		}
		ItemStack helmet = NightVisionWear.helmet(player);
		boolean active = player.isAlive()
			&& NightVisionFeature.isEnabled(player)
			&& ModEnchantments.level(player, ModEnchantments.NIGHT_VISION) > 0
			&& !NightVisionWear.exhausted(helmet);
		MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
		boolean hasEffect = current != null;
		if (shouldApply(active, hasEffect, hasEffect && current.isInfiniteDuration(), hasEffect ? current.getDuration() : 0)) {
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, true, false, false));
		} else if (shouldRemove(active, hasEffect, hasEffect && fromEnchantment(current))) {
			player.removeEffect(MobEffects.NIGHT_VISION);
		}
		if (active && NightVisionWear.wearsNow(player.level().getGameTime())) {
			wear(player, helmet);
		}
	}

	/** Kosten entstehen nur, solange die Verzauberung wirkt. Ein länger laufender Trank ist umsonst. */
	private static void wear(final Player player, final ItemStack helmet) {
		MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
		if (current == null || !fromEnchantment(current)) {
			return;
		}
		// Haltbarkeit und Reparatur wirken dabei wie bei jeder anderen Abnutzung
		helmet.hurtAndBreak(1, player, EquipmentSlot.HEAD);
		if (NightVisionWear.exhausted(helmet) && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendOverlayMessage(Component.translatable("message.qualityofmine.night_vision.exhausted"));
		}
	}

	/**
	 * Helligkeit auf dem Client: Die Verzauberung wird mit dem Helm schwächer, ein Trank wirkt unverändert.
	 * @param scale Stärke, die das Spiel selbst berechnet hat
	 */
	public static float displayStrength(final LivingEntity entity, final float partialTick, final float scale) {
		MobEffectInstance current = entity.getEffect(MobEffects.NIGHT_VISION);
		if (current == null || !fromEnchantment(current)) {
			return scale;
		}
		return Math.min(scale, NightVisionWear.strength(NightVisionWear.helmet(entity), entity.tickCount + partialTick));
	}

	private static boolean fromEnchantment(final MobEffectInstance effect) {
		return !effect.isVisible() && !effect.showIcon();
	}
}
