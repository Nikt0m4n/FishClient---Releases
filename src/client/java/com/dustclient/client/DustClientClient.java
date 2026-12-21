package com.dustclient.client;

import com.dustclient.DustClient;
import com.dustclient.module.ModuleManager;
import com.dustclient.module.modules.AimAssistModule;
import com.dustclient.module.modules.AutoSprintModule;
import com.dustclient.module.modules.EntityEspModule;
import com.dustclient.module.modules.KillAuraModule;
import com.dustclient.module.modules.TriggerBotModule;
import com.dustclient.seed.SeedChat;
import com.dustclient.seed.SeedManager;
import com.dustclient.seed.SeedScanner;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class DustClientClient implements ClientModInitializer {
	private final ModuleManager moduleManager = new ModuleManager();
	private final SeedScanner seedScanner = new SeedScanner();

	@Override
	public void onInitializeClient() {
		moduleManager.addModule(new AutoSprintModule());
		moduleManager.addModule(new TriggerBotModule());
		moduleManager.addModule(new AimAssistModule());
		moduleManager.addModule(new KillAuraModule());
		moduleManager.addModule(new EntityEspModule());
		moduleManager.registerClientTickEvents();
		registerCommands();
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.MISC_OVERLAYS,
				DustClient.id("hud"),
				new HudOverlay(moduleManager, seedScanner)::render
		);
	}

	private void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommandManager.literal("seed")
					.then(ClientCommandManager.argument("seed", LongArgumentType.longArg())
							.executes(context -> {
								SeedManager.setSeed(LongArgumentType.getLong(context, "seed"));
								return 1;
							})));
			dispatcher.register(ClientCommandManager.literal("scan").executes(context -> {
				scanDiamonds();
				return 1;
			}));
		});
	}

	private void scanDiamonds() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			SeedChat.send("Join a world before scanning.");
			return;
		}

		seedScanner.scan(
				client.world,
				client.player.getBlockPos(),
				new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ())
		);
	}
}