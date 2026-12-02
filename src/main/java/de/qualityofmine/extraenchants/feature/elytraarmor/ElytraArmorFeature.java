package de.qualityofmine.extraenchants.feature.elytraarmor;

import de.qualityofmine.extraenchants.Feature;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Elytra-Rüstung: Diamantharnisch und Elytren in einem Teil, am Schmiedetisch zu Netherit aufwertbar. Mit geladenen
 * Feuerwerksraketen gibt die gehaltene Sprungtaste im Flug Schub, eine eigene Taste startet direkt in den Flug.
 */
public final class ElytraArmorFeature implements Feature {
	private final Map<UUID, RocketEngine> engines = new HashMap<>();

	@Override
	public void initialize() {
		ElytraArmors.load();
		PayloadTypeRegistry.serverboundPlay().register(RocketBoostPayload.TYPE, RocketBoostPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(RocketBoostPayload.TYPE, (payload, context) ->
			engines.computeIfAbsent(context.player().getUUID(), id -> new RocketEngine()).handle(context.player(), payload.action()));
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(this::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> remove(handler.getPlayer()));
		ResourceKey<CreativeModeTab> combat = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("combat"));
		CreativeModeTabEvents.modifyOutputEvent(combat).register(output -> {
			output.accept(ElytraArmors.ELYTRA_ARMOR);
			output.accept(ElytraArmors.NETHERITE_ELYTRA_ARMOR);
		});
	}

	private void tick(final ServerPlayer player) {
		RocketEngine engine = engines.get(player.getUUID());
		if (engine != null) {
			engine.tick(player);
		}
	}

	private void remove(final ServerPlayer player) {
		RocketEngine engine = engines.remove(player.getUUID());
		if (engine != null) {
			engine.extinguish();
		}
	}
}
