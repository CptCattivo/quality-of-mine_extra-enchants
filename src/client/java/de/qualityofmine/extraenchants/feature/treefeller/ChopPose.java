package de.qualityofmine.extraenchants.feature.treefeller;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Die Hackbewegung in einem Moment: Die Axt holt zur Seite aus und schlägt waagerecht in den Stamm.
 *
 * @param blend Übergang zwischen Ruhehaltung (0) und Hackbewegung (1)
 * @param windUp wie weit die Axt ausgeholt ist, 0 am Stamm, 1 ganz ausgeholt
 */
public record ChopPose(float blend, float windUp) {
	public static final RenderStateDataKey<ChopPose> KEY = RenderStateDataKey.create(() -> "qualityofmine:chop_pose");

	/** Dritte Person: beide Hände am Stiel, der Oberkörper dreht sich mit. */
	public void apply(final HumanoidModel<?> model, final HumanoidArm mainArm, final float ageScale) {
		float side = side(mainArm);
		model.body.yRot = side * blend * Mth.lerp(windUp, -0.35F, 0.6F);
		// Die Schultern wandern mit dem Oberkörper, wie im Spiel beim Schlagen
		float shoulderZ = Mth.sin(model.body.yRot) * 5.0F * ageScale;
		float shoulderX = Mth.cos(model.body.yRot) * 5.0F * ageScale;
		model.rightArm.z = shoulderZ;
		model.rightArm.x = -shoulderX;
		model.leftArm.z = -shoulderZ;
		model.leftArm.x = shoulderX;

		turn(model.getArm(mainArm), Mth.lerp(windUp, -1.5F, -0.9F), side * Mth.lerp(windUp, -0.45F, 1.0F), side * Mth.lerp(windUp, -1.2F, -0.6F));
		turn(model.getArm(mainArm.getOpposite()), Mth.lerp(windUp, -1.35F, -0.95F), side * Mth.lerp(windUp, 0.2F, 1.2F), 0.0F);
	}

	private void turn(final ModelPart part, final float xRot, final float yRot, final float zRot) {
		part.xRot = Mth.lerp(blend, part.xRot, xRot);
		part.yRot = Mth.lerp(blend, part.yRot, yRot);
		part.zRot = Mth.lerp(blend, part.zRot, zRot);
	}

	/**
	 * Erste Person: Die Axt liegt flach auf der Seite, die Schneide nach vorn. Sie holt unten rechts aus und schwingt nach
	 * oben links in den Stamm.
	 */
	public void apply(final PoseStack poseStack, final HumanoidArm mainArm) {
		float side = side(mainArm);
		poseStack.translate(side * blend * Mth.lerp(windUp, -0.5F, -0.05F), blend * Mth.lerp(windUp, 0.45F, 0.15F), blend * Mth.lerp(windUp, -0.4F, -0.2F));
		poseStack.rotateDegrees(Axis.YP, side * blend * Mth.lerp(windUp, 85.0F, 20.0F));
		poseStack.rotateDegrees(Axis.ZP, side * blend * Mth.lerp(windUp, -80.0F, -90.0F));
	}

	/** Spiegelt die Bewegung für Linkshänder. */
	private static float side(final HumanoidArm mainArm) {
		return mainArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
	}
}
