package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class RevealScreen extends Screen {
	private final String role;
	private final String hint;
	private final List<String> names;

	public RevealScreen(String role, String hint, List<String> names) {
		super(Component.literal("夜间情报"));
		this.role = role;
		this.hint = hint;
		this.names = names;
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("看完了"), b -> {
			ClientPlayNetworking.send(new AvalonNetworking.RevealDonePayload());
			onClose();
		}).bounds(width / 2 - 60, height - 40, 120, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, role, width / 2, 28, 0x55FFFF);
		graphics.drawCenteredString(font, hint, width / 2, 50, 0xCCCCCC);
		graphics.drawCenteredString(font, "也可右键「阅毕确认」", width / 2, 68, 0x888888);
		int y = 92;
		for (String name : names) {
			graphics.drawCenteredString(font, name, width / 2, y, 0xAAFFAA);
			y += 16;
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
