package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TeamVoteScreen extends Screen {
	private final String teamSummary;

	public TeamVoteScreen(String teamSummary) {
		super(Component.literal("组队投票"));
		this.teamSummary = teamSummary;
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("赞成"), b -> {
			ClientPlayNetworking.send(new AvalonNetworking.TeamVotePayload(true));
			onClose();
		}).bounds(width / 2 - 110, height / 2, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("反对"), b -> {
			ClientPlayNetworking.send(new AvalonNetworking.TeamVotePayload(false));
			onClose();
		}).bounds(width / 2 + 10, height / 2, 100, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, "提名：" + teamSummary, width / 2, height / 2 - 40, 0xFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
