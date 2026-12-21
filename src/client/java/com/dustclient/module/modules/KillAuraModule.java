package com.dustclient.module.modules;

import com.dustclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public final class KillAuraModule extends Module {
	private static final double RANGE = 4.2;
	private static final double RANGE_SQUARED = RANGE * RANGE;

	public KillAuraModule() {
		super("Kill Aura", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null
				|| client.world == null
				|| client.interactionManager == null
				|| client.player.getAttackCooldownProgress(0.5f) < 1.0f) {
			return;
		}

		LivingEntity closestTarget = null;
		double closestDistanceSquared = Double.POSITIVE_INFINITY;
		for (LivingEntity entity : client.world.getEntitiesByClass(
				LivingEntity.class,
				client.player.getBoundingBox().expand(RANGE),
				target -> target != client.player
						&& !(target instanceof ArmorStandEntity)
						&& target.isAlive()
						&& client.player.squaredDistanceTo(target) <= RANGE_SQUARED
		)) {
			double distanceSquared = client.player.squaredDistanceTo(entity);
			if (distanceSquared < closestDistanceSquared) {
				closestTarget = entity;
				closestDistanceSquared = distanceSquared;
			}
		}

		if (closestTarget != null) {
			client.interactionManager.attackEntity(client.player, closestTarget);
			client.player.swingHand(Hand.MAIN_HAND);
		}
	}
}
