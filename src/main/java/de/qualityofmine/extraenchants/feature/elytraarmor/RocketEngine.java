package de.qualityofmine.extraenchants.feature.elytraarmor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Der Raketenschub eines Spielers auf dem Server. Solange er brennt, hängt eine Rakete am Spieler, die ihn auf Server
 * und Client zieht. Der Client meldet nur Tastendrücke, Flug und Ladung prüft der Server.
 */
final class RocketEngine {
	private final RocketBurn burn = new RocketBurn();
	private FireworkRocketEntity rocket;

	void handle(final ServerPlayer player, final RocketBoostPayload.Action action) {
		switch (action) {
			case HOLD -> burn.hold();
			case RELEASE -> burn.release();
			case LAUNCH -> launch(player);
		}
	}

	private void launch(final ServerPlayer player) {
		if (player.isFallFlying() && charge(player) > 0) {
			useCharge(player);
			burn.launch();
			ignite(player);
		}
	}

	void tick(final ServerPlayer player) {
		if (!player.isFallFlying()) {
			burn.stop();
		}
		RocketBurn.Step step = burn.tick(charge(player) > 0);
		if (step.chargeUsed()) {
			useCharge(player);
		}
		if (!step.burning()) {
			extinguish();
		} else if (step.chargeUsed() || rocket == null || rocket.isRemoved() || rocket.level() != player.level()) {
			// Je Ladung eine frische Rakete, bevor die alte von selbst abbrennt
			ignite(player);
		}
	}

	/** Die neue Rakete kommt vor dem Entfernen der alten dazu, so reißt der Schub nicht ab. */
	private void ignite(final ServerPlayer player) {
		FireworkRocketEntity next = new FireworkRocketEntity(player.level(), ArmorRocket.createStack(), player);
		player.level().addFreshEntity(next);
		extinguish();
		rocket = next;
	}

	void extinguish() {
		if (rocket != null) {
			rocket.discard();
			rocket = null;
		}
	}

	private static int charge(final ServerPlayer player) {
		return ElytraArmors.chargeOf(player.getItemBySlot(EquipmentSlot.CHEST));
	}

	/** Im Kreativ-Modus bleibt die Ladung voll. */
	private static void useCharge(final ServerPlayer player) {
		if (!player.hasInfiniteMaterials()) {
			ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
			ElytraArmors.setCharge(chest, ElytraArmors.chargeOf(chest) - 1);
		}
	}
}
