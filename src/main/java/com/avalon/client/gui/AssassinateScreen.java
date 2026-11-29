package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class AssassinateScreen extends Screen {
	private final List<String> candidates;
	private String selected = "";

	public AssassinateScreen(List<String> candidates) {
		super(Component.literal("刺杀梅林"));
		this.candidates = candidates;
	}

	@Override
	protected void init() {
		addRenderableWidget(new NameList(minecraft, width, height - 80, 40, 20));
		addRenderableWidget(Button.builder(Component.literal("确认刺杀"), b -> {
			if (selected.isEmpty()) {
				return;
			}
			ClientPlayNetworking.send(new AvalonNetworking.AssassinatePayload(selected));
			onClose();
		}).bounds(width / 2 - 60, height - 30, 120, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, "刺谁？刺中梅林才算坏人翻盘", width / 2, 15, 0xFF5555);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private class NameList extends ObjectSelectionList<NameList.Entry> {
		NameList(net.minecraft.client.Minecraft mc, int width, int height, int y, int itemHeight) {
			super(mc, width, height, y, itemHeight);
			for (String name : candidates) {
				addEntry(new Entry(name));
			}
		}

		@Override
		public int getRowWidth() {
			return 200;
		}

		class Entry extends ObjectSelectionList.Entry<Entry> {
			final String name;

			Entry(String name) {
				this.name = name;
			}

			@Override
			public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
							  int mouseX, int mouseY, boolean hovering, float partialTick) {
				boolean on = selected.equals(name);
				graphics.drawString(font, name, left + 8, top + 4, on ? 0xFF5555 : 0xFFFFFF);
			}

			@Override
			public boolean mouseClicked(double mouseX, double mouseY, int button) {
				selected = name;
				NameList.this.setSelected(this);
				return true;
			}

			@Override
			public Component getNarration() {
				return Component.literal(name);
			}
		}
	}
}
