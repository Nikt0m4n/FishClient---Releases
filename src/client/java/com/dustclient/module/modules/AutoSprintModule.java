package com.dustclient.module.modules;

import com.dustclient.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AutoSprintModule extends Module {
	public AutoSprintModule() {
		super("Auto Sprint", Category.MOVEMENT, GLFW.GLFW_KEY_R);
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null && client.options.forwardKey.isPressed()) {
			client.player.setSprinting(true);
		}
	}
}
