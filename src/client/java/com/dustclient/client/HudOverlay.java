package com.dustclient.client;

import com.dustclient.module.Module;
import com.dustclient.module.ModuleManager;
import com.dustclient.seed.SeedScanner;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class HudOverlay {
	private static final int PADDING = 4;
	private static final int LINE_SPACING = 2;
	private static final int TITLE_COLOR = 0xFFFFFFFF;
	private static final int COORDINATE_COLOR = 0xFFBBBBBB;
	private static final int SCAN_COLOR = 0xFF55FFFF;
	private static final int MODULE_COLOR = 0xFF55FF55;
	private static final int BACKGROUND_COLOR = 0x90000000;

	private final ModuleManager moduleManager;
	private final SeedScanner seedScanner;

	public HudOverlay(ModuleManager moduleManager, SeedScanner seedScanner) {
		this.moduleManager = moduleManager;
		this.seedScanner = seedScanner;
	}

	public void render(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		TextRenderer textRenderer = client.textRenderer;
		List<Module> enabledModules = moduleManager.getEnabledModules();
		BlockPos playerPos = client.player == null ? null : client.player.getBlockPos();
		BlockPos closestDiamond = seedScanner.getClosestDiamond();
		String coordinates = client.player == null
				? "XYZ: unavailable"
				: "XYZ: " + playerPos.getX() + ", " + playerPos.getY() + ", " + playerPos.getZ();
		String nearestDiamond = closestDiamond == null
				? "Nearest diamond: not scanned"
				: "Nearest diamond: " + closestDiamond.getX() + ", "
						+ closestDiamond.getY() + ", " + closestDiamond.getZ();
		int lineHeight = textRenderer.fontHeight + LINE_SPACING;
		int width = Math.max(
				Math.max(textRenderer.getWidth("DustClient"), textRenderer.getWidth(coordinates)),
				textRenderer.getWidth(nearestDiamond)
		);

		for (Module module : enabledModules) {
			width = Math.max(width, textRenderer.getWidth(module.getName()));
		}

		int left = 6;
		int top = 6;
		int lineCount = enabledModules.size() + 3;
		int bottom = top + textRenderer.fontHeight + lineHeight * (lineCount - 1);
		context.fill(left - PADDING, top - PADDING, left + width + PADDING, bottom + PADDING, BACKGROUND_COLOR);
		context.drawText(textRenderer, "DustClient", left, top, TITLE_COLOR, true);
		context.drawText(textRenderer, coordinates, left, top + lineHeight, COORDINATE_COLOR, true);
		context.drawText(textRenderer, nearestDiamond, left, top + lineHeight * 2, SCAN_COLOR, true);

		for (int i = 0; i < enabledModules.size(); i++) {
			context.drawText(
					textRenderer,
					enabledModules.get(i).getName(),
					left,
					top + lineHeight * (i + 3),
					MODULE_COLOR,
					true
			);
		}
	}
}
