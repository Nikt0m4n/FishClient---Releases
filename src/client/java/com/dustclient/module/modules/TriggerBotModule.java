package com.dustclient.module.modules;

import com.dustclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotModule extends Module {
	public TriggerBotModule() {
		super("Trigger Bot", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null
				|| client.interactionManager == null
				|| !(client.crosshairTarget instanceof EntityHitResult hitResult)) {
			return;
		}

		Entity target = hitResult.getEntity();
		if (!(target instanceof PlayerEntity) && !(target instanceof MobEntity)) {
			return;
		}
		if (client.player.getAttackCooldownProgress(0.5f) < 1.0f) {
			return;
		}

		client.interactionManager.attackEntity(client.player, target);
		client.player.swingHand(Hand.MAIN_HAND);
	}
}
