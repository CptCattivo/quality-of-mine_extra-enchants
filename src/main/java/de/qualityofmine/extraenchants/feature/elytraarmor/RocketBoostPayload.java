package de.qualityofmine.extraenchants.feature.elytraarmor;

import de.qualityofmine.extraenchants.ExtraEnchants;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;

/** Client an Server: Was der Spieler mit den Raketen der Elytra-Rüstung vorhat. */
public record RocketBoostPayload(Action action) implements CustomPacketPayload {
	public enum Action {
		/** Die Sprungtaste wird im Flug gehalten, bis {@link #RELEASE} folgt. */
		HOLD,
		RELEASE,
		/** Einmaliger Schub per Taste für den Raketenstart. */
		LAUNCH
	}

	private static final IntFunction<Action> BY_ID = ByIdMap.continuous(Action::ordinal, Action.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
	public static final Type<RocketBoostPayload> TYPE = new Type<>(ExtraEnchants.id("rocket_boost"));
	public static final StreamCodec<ByteBuf, RocketBoostPayload> STREAM_CODEC =
		ByteBufCodecs.idMapper(BY_ID, Action::ordinal).map(RocketBoostPayload::new, RocketBoostPayload::action);

	@Override
	public Type<RocketBoostPayload> type() {
		return TYPE;
	}
}
