package com.dustclient.module;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.util.Locale;
import java.util.Objects;

public abstract class Module {
	private final String name;
	private final Category category;
	private final KeyBinding keybind;
	private boolean enabled;

	protected Module(String name, Category category, int keybind) {
		this.name = Objects.requireNonNull(name, "name");
		this.category = Objects.requireNonNull(category, "category");
		this.keybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.dustclient.module." + name.toLowerCase(Locale.ROOT).replace(' ', '_'),
				InputUtil.Type.KEYSYM,
				keybind,
				KeyBinding.Category.MISC
		));
	}

	public final String getName() {
		return name;
	}

	public final Category getCategory() {
		return category;
	}

	public final KeyBinding getKeybind() {
		return keybind;
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}

		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public void onEnable() {
	}

	public void onDisable() {
	}

	public void onTick() {
	}

	public enum Category {
		COMBAT,
		MOVEMENT,
		PLAYER,
		RENDER,
		MISC
	}
}
