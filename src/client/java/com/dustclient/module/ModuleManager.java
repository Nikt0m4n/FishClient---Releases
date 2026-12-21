package com.dustclient.module;

import com.dustclient.client.ClickGuiScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ModuleManager {
	private final List<Module> modules = new ArrayList<>();
	private KeyBinding clickGuiKey;

	public void addModule(Module module) {
		modules.add(Objects.requireNonNull(module, "module"));
	}

	public List<Module> getModules() {
		return Collections.unmodifiableList(modules);
	}

	public List<Module> getEnabledModules() {
		return modules.stream().filter(Module::isEnabled).toList();
	}

	public void registerClientTickEvents() {
		clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.dustclient.clickgui",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				KeyBinding.Category.MISC
		));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (clickGuiKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new ClickGuiScreen(this));
				}
			}

			tick(client);
		});
	}

	public void tick(MinecraftClient client) {
		for (Module module : modules) {
			while (module.getKeybind().wasPressed()) {
				if (client.currentScreen == null) {
					module.toggle();
				}
			}

			if (module.isEnabled()) {
				module.onTick();
			}
		}
	}
}
