package com.dustclient.module.modules;

import com.dustclient.module.Module;
import org.lwjgl.glfw.GLFW;

public final class EntityEspModule extends Module {
	private static volatile EntityEspModule instance;

	public EntityEspModule() {
		super("Entity ESP", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
		instance = this;
	}

	public static boolean isActive() {
		EntityEspModule current = instance;
		return current != null && current.isEnabled();
	}
}
