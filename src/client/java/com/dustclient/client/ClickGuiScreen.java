package com.dustclient.client;

import com.dustclient.module.Module;
import com.dustclient.module.Module.Category;
import com.dustclient.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
	private static final int PANEL_WIDTH = 140;
	private static final int HEADER_HEIGHT = 18;
	private static final int ROW_HEIGHT = 22;
	private static final int PANEL_GAP = 10;

	private final ModuleManager moduleManager;
	private final List<Panel> panels = new ArrayList<>();
	private Panel draggedPanel;
	private double dragOffsetX;
	private double dragOffsetY;

	public ClickGuiScreen(ModuleManager moduleManager) {
		super(Text.literal("DustClient ClickGUI"));
		this.moduleManager = moduleManager;
	}

	@Override
	protected void init() {
		Map<Category, PanelPosition> previousPositions = new EnumMap<>(Category.class);
		for (Panel panel : panels) {
			previousPositions.put(panel.category, new PanelPosition(panel.x, panel.y));
		}

		clearChildren();
		panels.clear();
		createPanels();
		for (Panel panel : panels) {
			PanelPosition previousPosition = previousPositions.get(panel.category);
			if (previousPosition != null) {
				panel.x = previousPosition.x();
				panel.y = previousPosition.y();
			}
			clampPanel(panel);
			for (int i = 0; i < panel.modules.size(); i++) {
				Module module = panel.modules.get(i);
				int buttonY = panel.y + HEADER_HEIGHT + i * ROW_HEIGHT + 1;
				ButtonWidget button = addDrawableChild(ButtonWidget.builder(
						moduleLabel(module),
						pressedButton -> {
							module.toggle();
							pressedButton.setMessage(moduleLabel(module));
						}
				).dimensions(panel.x + 2, buttonY, PANEL_WIDTH - 4, ROW_HEIGHT - 2).build());
				panel.buttons.add(button);
			}
		}
	}

	private void createPanels() {
		Map<Category, List<Module>> modulesByCategory = new EnumMap<>(Category.class);
		for (Module module : moduleManager.getModules()) {
			modulesByCategory.computeIfAbsent(module.getCategory(), category -> new ArrayList<>()).add(module);
		}

		int x = 20;
		int y = 30;
		int rowHeight = 0;
		for (Map.Entry<Category, List<Module>> entry : modulesByCategory.entrySet()) {
			int panelHeight = HEADER_HEIGHT + entry.getValue().size() * ROW_HEIGHT;
			if (x + PANEL_WIDTH > width - 12 && x > 20) {
				x = 20;
				y += rowHeight + PANEL_GAP;
				rowHeight = 0;
			}

			panels.add(new Panel(entry.getKey(), entry.getValue(), x, y, panelHeight));
			x += PANEL_WIDTH + PANEL_GAP;
			rowHeight = Math.max(rowHeight, panelHeight);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0x99000000);
		for (Panel panel : panels) {
			context.fill(panel.x, panel.y, panel.x + PANEL_WIDTH, panel.y + panel.height, 0xD0151820);
			context.fill(panel.x, panel.y, panel.x + PANEL_WIDTH, panel.y + HEADER_HEIGHT, 0xFF34495E);
			context.drawTextWithShadow(
					textRenderer,
					panel.category.name(),
					panel.x + 6,
					panel.y + 5,
					0xFFFFFFFF
			);
		}
		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			for (int i = panels.size() - 1; i >= 0; i--) {
				Panel panel = panels.get(i);
				if (!panel.containsHeader(click.x(), click.y())) {
					continue;
				}

				draggedPanel = panel;
				dragOffsetX = click.x() - panel.x;
				dragOffsetY = click.y() - panel.y;
				return true;
			}
		}

		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double deltaX, double deltaY) {
		if (draggedPanel != null && click.button() == 0) {
			draggedPanel.x = (int) (click.x() - dragOffsetX);
			draggedPanel.y = (int) (click.y() - dragOffsetY);
			clampPanel(draggedPanel);
			positionButtons(draggedPanel);
			return true;
		}
		return super.mouseDragged(click, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (click.button() == 0 && draggedPanel != null) {
			draggedPanel = null;
			return true;
		}
		return super.mouseReleased(click);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	private void clampPanel(Panel panel) {
		panel.x = Math.max(0, Math.min(panel.x, Math.max(0, width - PANEL_WIDTH)));
		panel.y = Math.max(0, Math.min(panel.y, Math.max(0, height - HEADER_HEIGHT)));
	}

	private static Text moduleLabel(Module module) {
		return Text.literal(module.getName() + (module.isEnabled() ? " [ON]" : " [OFF]"));
	}

	private static void positionButtons(Panel panel) {
		for (int i = 0; i < panel.buttons.size(); i++) {
			ButtonWidget button = panel.buttons.get(i);
			button.setX(panel.x + 2);
			button.setY(panel.y + HEADER_HEIGHT + i * ROW_HEIGHT + 1);
		}
	}

	private static final class Panel {
		private final Category category;
		private final List<Module> modules;
		private final List<ButtonWidget> buttons = new ArrayList<>();
		private final int height;
		private int x;
		private int y;

		private Panel(Category category, List<Module> modules, int x, int y, int height) {
			this.category = category;
			this.modules = modules;
			this.x = x;
			this.y = y;
			this.height = height;
		}

		private boolean containsHeader(double mouseX, double mouseY) {
			return mouseX >= x && mouseX <= x + PANEL_WIDTH
					&& mouseY >= y && mouseY <= y + HEADER_HEIGHT;
		}
	}

	private record PanelPosition(int x, int y) {
	}
}
