package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpeechScreen extends Screen {
	public SpeechScreen() {
		super(Component.literal("发言阶段"));
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("发言结束，去提名"), b -> {
			ClientPlayNetworking.send(new AvalonNetworking.SpeechDonePayload());
			onClose();
		}).bounds(width / 2 - 80, height / 2, 160, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, "你是队长。说完了点这里，或右键「发言结束」", width / 2, height / 2 - 30, 0xFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
