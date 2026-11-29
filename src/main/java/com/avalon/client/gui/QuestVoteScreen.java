package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuestVoteScreen extends Screen {
	private final boolean canFail;

	public QuestVoteScreen(boolean canFail) {
		super(Component.literal("任务卡"));
		this.canFail = canFail;
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("成功"), b -> {
			ClientPlayNetworking.send(new AvalonNetworking.QuestVotePayload(true));
			onClose();
		}).bounds(width / 2 - 110, height / 2, 100, 20).build());
		if (canFail) {
			addRenderableWidget(Button.builder(Component.literal("失败"), b -> {
				ClientPlayNetworking.send(new AvalonNetworking.QuestVotePayload(false));
				onClose();
			}).bounds(width / 2 + 10, height / 2, 100, 20).build());
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, canFail ? "出成功还是失败？" : "你只能出成功", width / 2, height / 2 - 40, 0xFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
