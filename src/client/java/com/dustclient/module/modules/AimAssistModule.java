package com.dustclient.module.modules;

import com.dustclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class AimAssistModule extends Module {
	private static final double RANGE = 4.5;
	private static final double RANGE_SQUARED = RANGE * RANGE;
	private static final float SMOOTHING = 0.2f;

	public AimAssistModule() {
		super("Aim Assist", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}

		LivingEntity closestTarget = null;
		double closestDistanceSquared = RANGE_SQUARED;
		for (LivingEntity entity : client.world.getEntitiesByClass(
				LivingEntity.class,
				client.player.getBoundingBox().expand(RANGE),
				target -> target != client.player
						&& target.isAlive()
						&& !target.isSpectator()
						&& client.player.squaredDistanceTo(target) <= RANGE_SQUARED
		)) {
			double distanceSquared = client.player.squaredDistanceTo(entity);
			if (distanceSquared < closestDistanceSquared) {
				closestTarget = entity;
				closestDistanceSquared = distanceSquared;
			}
		}

		if (closestTarget == null) {
			return;
		}

		Vec3d eyePosition = client.player.getEyePos();
		Vec3d targetCenter = closestTarget.getBoundingBox().getCenter();
		double deltaX = targetCenter.x - eyePosition.x;
		double deltaY = targetCenter.y - eyePosition.y;
		double deltaZ = targetCenter.z - eyePosition.z;
		double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

		float targetYaw = (float) (Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
		float targetPitch = (float) -Math.toDegrees(Math.atan2(deltaY, horizontalDistance));
		float yawDifference = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());
		float pitchDifference = targetPitch - client.player.getPitch();

		client.player.setYaw(client.player.getYaw() + yawDifference * SMOOTHING);
		client.player.setPitch(client.player.getPitch() + pitchDifference * SMOOTHING);
	}
}
