package de.qualityofmine.extraenchants.feature.veinminer;

import de.qualityofmine.extraenchants.Feature;
import de.qualityofmine.extraenchants.ModEnchantments;
import de.qualityofmine.extraenchants.feature.harvest.BlockCluster;
import de.qualityofmine.extraenchants.feature.harvest.Harvest;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Verzauberung Bergmann für Spitzhacken: Wer ein Erz abbaut, baut das ganze Vorkommen mit ab, auch über Kanten und Ecken.
 * Die Beute landet dort, wo der erste Block war.
 */
public final class VeinMinerFeature implements Feature {
	/** Obergrenze, damit die großen Erzadern tief unten nicht auf einen Schlag verschwinden. */
	static final int MAX_BLOCKS = 64;

	/** Je Erzsorte die Blöcke, die zusammen ein Vorkommen bilden, etwa Eisenerz und Tiefenschiefer-Eisenerz. */
	private static final List<Predicate<BlockState>> ORE_KINDS = List.of(
		inTag("coal_ores"),
		inTag("iron_ores"),
		inTag("copper_ores"),
		inTag("gold_ores"),
		inTag("redstone_ores"),
		inTag("lapis_ores"),
		inTag("emerald_ores"),
		inTag("diamond_ores"),
		state -> state.is(Blocks.NETHER_QUARTZ_ORE),
		state -> state.is(Blocks.ANCIENT_DEBRIS)
	);

	@Override
	public void initialize() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				mineVein(serverLevel, serverPlayer, pos, state);
			}
		});
	}

	private static Optional<Predicate<BlockState>> oreKind(final BlockState state) {
		return ORE_KINDS.stream().filter(kind -> kind.test(state)).findFirst();
	}

	private static void mineVein(final ServerLevel level, final ServerPlayer player, final BlockPos origin, final BlockState mined) {
		Optional<Predicate<BlockState>> kind = oreKind(mined);
		// Mit falschem Werkzeug gäbe es keine Beute, dann bleibt das Vorkommen stehen
		if (kind.isEmpty() || !Harvest.isActive(player, ModEnchantments.VEIN_MINER) || !player.hasCorrectToolForDrops(mined)) {
			return;
		}
		int limit = Math.min(MAX_BLOCKS, Harvest.remainingUses(player.getMainHandItem()));
		// Der erste Block ist schon abgebaut und zählt als Start mit
		Set<BlockPos> vein = BlockCluster.collect(origin, pos -> kind.get().test(level.getBlockState(pos)), limit + 1);
		vein.remove(origin);

		ItemStack tool = player.getMainHandItem().copy();
		for (BlockPos pos : vein) {
			BlockState state = level.getBlockState(pos);
			List<ItemStack> drops = Harvest.breakBlock(level, player, pos, state);
			level.destroyBlock(pos, false, player);
			drops.forEach(drop -> Block.popResource(level, origin, drop));
			// Erfahrung wie beim Abbau von Hand, Behutsamkeit verhindert sie
			if (!player.preventsBlockDrops()) {
				state.spawnAfterBreak(level, origin, tool, true, player);
			}
		}
		Harvest.wearTool(player, vein.size());
	}

	private static Predicate<BlockState> inTag(final String name) {
		TagKey<Block> tag = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name));
		return state -> state.is(tag);
	}
}
