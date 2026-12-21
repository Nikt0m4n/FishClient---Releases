package com.dustclient.seed;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class SeedChat {
	private SeedChat() {
	}

	public static void send(String message) {
		MinecraftClient client = MinecraftClient.getInstance();
		Runnable addMessage = () -> {
			if (client.inGameHud != null) {
				client.inGameHud.getChatHud().addMessage(Text.literal("[DustClient] " + message));
			}
		};

		if (client.isOnThread()) {
			addMessage.run();
		} else {
			client.execute(addMessage);
		}
	}
}
