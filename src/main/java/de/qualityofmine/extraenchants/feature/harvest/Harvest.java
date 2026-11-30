package de.qualityofmine.extraenchants.feature.harvest;

import de.qualityofmine.extraenchants.ModEnchantments;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gemeinsame Regeln für Verzauberungen, die mit einem Schlag weitere Blöcke abbauen (Baumschubser und Bergmann).
 * Jeder weitere Block zählt wie ein von Hand abgebauter: Er kostet Haltbarkeit, Erschöpfung und landet in der Statistik.
 */
public final class Harvest {
	/** Erschöpfung je abgebautem Block, wie im Spiel. */
	private static final float EXHAUSTION_PER_BLOCK = 0.005F;

	private Harvest() {
	}

	/** Die Verzauberung wirkt mit dem Werkzeug in der Haupthand. Schleichen schaltet sie ab, dann baut es nur den einen Block ab. */
	public static boolean isActive(final Player player, final ResourceKey<Enchantment> enchantment) {
		return !player.isShiftKeyDown() && ModEnchantments.level(player, enchantment) > 0;
	}

	/** Wie viele Blöcke das Werkzeug noch abbauen kann, bevor es zerbricht. Ohne Haltbarkeit unbegrenzt. */
	public static int remainingUses(final ItemStack tool) {
		return tool.isDamageableItem() ? tool.getMaxDamage() - tool.getDamageValue() : Integer.MAX_VALUE;
	}

	/** Die Beute eines weiteren Blocks mit dem Werkzeug in der Hand, also auch mit Glück oder Behutsamkeit. Im Kreativ-Modus nichts. */
	public static List<ItemStack> breakBlock(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state) {
		player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
		player.causeFoodExhaustion(EXHAUSTION_PER_BLOCK);
		if (player.preventsBlockDrops()) {
			return List.of();
		}
		return Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, player.getMainHandItem());
	}

	/** Zieht dem Werkzeug je weiterem Block einen Punkt Haltbarkeit ab. Haltbarkeit wirkt dabei wie gewohnt. */
	public static void wearTool(final ServerPlayer player, final int blocks) {
		if (blocks > 0) {
			player.getMainHandItem().hurtAndBreak(blocks, player, EquipmentSlot.MAINHAND);
		}
	}
}
