package com.avalon.client.gui;

import com.avalon.network.AvalonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProposeScreen extends Screen {
	private final int need;
	private final List<String> candidates;
	private final Set<String> selected = new HashSet<>();

	public ProposeScreen(int need, List<String> candidates) {
		super(Component.literal("提名队伍"));
		this.need = need;
		this.candidates = candidates;
	}

	@Override
	protected void init() {
		addRenderableWidget(new NameList(minecraft, width, height - 80, 40, 20));
		addRenderableWidget(Button.builder(Component.literal("提交提名"), b -> {
			if (selected.size() != need) {
				return;
			}
			ClientPlayNetworking.send(new AvalonNetworking.ProposePayload(new ArrayList<>(selected)));
			onClose();
		}).bounds(width / 2 - 60, height - 30, 120, 20).build());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, "点选 " + need + " 人（已选 " + selected.size() + "）", width / 2, 15, 0xFFFFFF);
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
				boolean on = selected.contains(name);
				graphics.drawString(font, (on ? "[✓] " : "[ ] ") + name, left + 4, top + 4, on ? 0x55FF55 : 0xFFFFFF);
			}

			@Override
			public boolean mouseClicked(double mouseX, double mouseY, int button) {
				if (selected.contains(name)) {
					selected.remove(name);
				} else if (selected.size() < need) {
					selected.add(name);
				}
				return true;
			}

			@Override
			public Component getNarration() {
				return Component.literal(name);
			}
		}
	}
}
