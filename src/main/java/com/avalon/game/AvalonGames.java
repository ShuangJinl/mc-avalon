package com.avalon.game;

import net.minecraft.server.MinecraftServer;

public final class AvalonGames {
	private static AvalonGame CURRENT;

	private AvalonGames() {
	}

	public static AvalonGame current() {
		return CURRENT;
	}

	public static AvalonGame create(MinecraftServer server, int players) {
		if (CURRENT != null) {
			CURRENT.destroy();
		}
		CURRENT = new AvalonGame(server, players);
		return CURRENT;
	}

	public static void clear() {
		if (CURRENT != null) {
			CURRENT.destroy();
		}
		CURRENT = null;
	}
}
