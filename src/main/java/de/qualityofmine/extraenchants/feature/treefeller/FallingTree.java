package de.qualityofmine.extraenchants.feature.treefeller;

import com.mojang.math.Transformation;
import de.qualityofmine.extraenchants.feature.harvest.Harvest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Brightness;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Ein fallender Baum. Seine Blöcke verschwinden sofort und werden durch Block-Displays ersetzt, die um die Schnittkante
 * zu Boden kippen. Am Ende verschwinden auch die Displays, und die Beute liegt dort, wo der Baum aufgeschlagen ist.
 * Die Displays sind Entities des Originalspiels, die Animation braucht also nichts auf dem Client.
 */
final class FallingTree {
	/** Dauer des Falls in Ticks. */
	static final int FALL_TICKS = 30;
	/** Alle so viele Ticks bekommen die Displays eine neue Lage, dazwischen gleitet der Client sie weich hinüber. */
	static final int STEP_TICKS = 3;
	/** Kurze Pause am Boden, bevor der Baum zerfällt. */
	private static final int REST_TICKS = 2;
	private static final String DISPLAY_TAG = "qualityofmine.falling_tree";
	/** Die Displays aller laufenden Fälle. Andere Displays mit dem Tag sind Reste eines abgebrochenen Spiels. */
	private static final Set<UUID> LIVE_DISPLAYS = Collections.synchronizedSet(new HashSet<>());

	/** Ein Block des Baums: Display, Lage relativ zur Kippkante und Beute. */
	private record Piece(Display.BlockDisplay display, Vector3fc corner, BlockState state, List<ItemStack> drops) {
	}

	private final ServerLevel level;
	private final Vec3 hinge;
	private final Vector3f axis;
	private final List<Piece> pieces = new ArrayList<>();
	private int age;

	private FallingTree(final ServerLevel level, final Vec3 hinge, final Direction direction) {
		this.level = level;
		this.hinge = hinge;
		// Kippachse quer zur Fallrichtung, so dass oben in Fallrichtung wandert
		this.axis = new Vector3f(0, 1, 0).cross(direction.getStepX(), 0, direction.getStepZ());
	}

	/**
	 * Lässt den Baum vom Spieler weg fallen. Die Beute wird jetzt mit dem Werkzeug des Spielers bestimmt,
	 * die Blöcke verschwinden sofort.
	 */
	static FallingTree start(final ServerLevel level, final ServerPlayer player, final BlockPos cut, final TreeShape.Fall fall) {
		Direction direction = player.getDirection();
		// Kippkante: die Unterkante des abgebauten Blocks auf der Seite, zu der der Baum fällt
		Vec3 hinge = Vec3.atBottomCenterOf(cut).add(direction.getStepX() * 0.5, 0, direction.getStepZ() * 0.5);
		FallingTree tree = new FallingTree(level, hinge, direction);
		BlockPos eyes = BlockPos.containing(player.getEyePosition());
		Brightness light = new Brightness(level.getBrightness(LightLayer.BLOCK, eyes), level.getBrightness(LightLayer.SKY, eyes));

		List<BlockPos> blocks = new ArrayList<>(fall.leaves());
		blocks.addAll(fall.logs());
		for (BlockPos pos : blocks) {
			BlockState state = level.getBlockState(pos);
			List<ItemStack> drops = Harvest.breakBlock(level, player, pos, state);
			Vector3f corner = new Vector3f((float) (pos.getX() - hinge.x), (float) (pos.getY() - hinge.y), (float) (pos.getZ() - hinge.z));
			tree.pieces.add(new Piece(tree.spawnDisplay(state, corner, light), corner, state, drops));
		}
		for (BlockPos pos : blocks) {
			level.removeBlock(pos, false);
		}
		return tree;
	}

	/** Kippwinkel nach so vielen Ticks: Der Baum fällt erst langsam und wird dann schneller, bis er nach {@link #FALL_TICKS} liegt. */
	static float angle(final int ticks) {
		float progress = Math.min(1.0F, Math.max(0.0F, (float) ticks / FALL_TICKS));
		return Mth.HALF_PI * progress * progress;
	}

	/** Lage eines Blocks, dessen untere Ecke bei {@code corner} relativ zur Kippkante liegt, nach dem Kippen um {@code rotation}. */
	static Transformation transformation(final Vector3fc corner, final Quaternionf rotation) {
		return new Transformation(rotation.transform(corner, new Vector3f()), rotation, new Vector3f(1.0F), new Quaternionf());
	}

	private Quaternionf rotation(final float angle) {
		return new Quaternionf().rotateAxis(angle, axis);
	}

	private Display.BlockDisplay spawnDisplay(final BlockState state, final Vector3fc corner, final Brightness light) {
		Display.BlockDisplay display = EntityTypes.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		display.setBlockState(state);
		display.setPos(hinge.x, hinge.y, hinge.z);
		display.setTransformation(transformation(corner, rotation(0.0F)));
		// Sonst nähme das Display das Licht an der Kippkante, die oft im Boden liegt
		display.setBrightnessOverride(light);
		display.addTag(DISPLAY_TAG);
		LIVE_DISPLAYS.add(display.getUUID());
		level.addFreshEntity(display);
		return display;
	}

	/** Ein Tick der Animation. Liefert true, wenn der Baum am Boden zerfallen ist. */
	boolean tick() {
		age++;
		if (age >= FALL_TICKS + STEP_TICKS + REST_TICKS) {
			land();
			return true;
		}
		// Erst ab dem zweiten Tick, sonst käme die neue Lage schon mit dem Erscheinen und ohne Übergang beim Client an
		if ((age - 1) % STEP_TICKS == 0 && age - 1 < FALL_TICKS) {
			Quaternionf rotation = rotation(angle(age - 1 + STEP_TICKS));
			for (Piece piece : pieces) {
				piece.display().setTransformation(transformation(piece.corner(), rotation));
				piece.display().setTransformationInterpolationDelay(0);
				piece.display().setTransformationInterpolationDuration(STEP_TICKS);
			}
		}
		return false;
	}

	/** Lässt den Baum zerfallen: Displays weg, Beute an die Stelle, an der der Block liegt. */
	void land() {
		Quaternionf lying = rotation(angle(FALL_TICKS));
		Vec3 middle = Vec3.ZERO;
		for (Piece piece : pieces) {
			Vector3f center = lying.transform(new Vector3f(piece.corner()).add(0.5F, 0.5F, 0.5F));
			Vec3 pos = hinge.add(center.x, center.y, center.z);
			for (ItemStack drop : piece.drops()) {
				ItemEntity item = new ItemEntity(level, pos.x, pos.y, pos.z, drop);
				item.setDefaultPickUpDelay();
				level.addFreshEntity(item);
			}
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, piece.state()), pos.x, pos.y, pos.z, 6, 0.3, 0.3, 0.3, 0.05);
			middle = middle.add(pos.scale(1.0 / pieces.size()));
			LIVE_DISPLAYS.remove(piece.display().getUUID());
			piece.display().discard();
		}
		if (!pieces.isEmpty()) {
			// Die Stämme kommen zuletzt in die Liste, der letzte Block klingt also nach Holz
			BlockState log = pieces.getLast().state();
			Vec3 center = middle;
			// Seit 26.4 sind Blockgeräusche datengetrieben und können fehlen
			log.getSounds(level).breakSound()
				.ifPresent(sound -> level.playSound(null, center.x, center.y, center.z, sound, SoundSource.BLOCKS, 1.5F, 0.6F));
		}
		pieces.clear();
	}

	/** Ein Display eines Baums, der nicht mehr fällt, etwa weil das Spiel mitten im Fall beendet wurde. */
	static boolean isLeftover(final Entity entity) {
		return entity.entityTags().contains(DISPLAY_TAG) && !LIVE_DISPLAYS.contains(entity.getUUID());
	}

	ServerLevel level() {
		return level;
	}
}
