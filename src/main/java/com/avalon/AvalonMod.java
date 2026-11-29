package com.avalon;

import com.avalon.command.AvalonCommands;
import com.avalon.game.AvalonGame;
import com.avalon.game.AvalonGames;
import com.avalon.item.ModItems;
import com.avalon.network.AvalonNetworking;
import com.avalon.room.RoomRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AvalonMod implements ModInitializer {
	public static final String MOD_ID = "avalon";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.register();
  net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity,source,amount)->!entity.getTags().contains("minigame_avalon"));
  net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((p,l,h,hit)->p.getTags().contains("minigame_avalon")?net.minecraft.world.InteractionResult.FAIL:net.minecraft.world.InteractionResult.PASS);
  net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register((old,p,alive)->com.avalon.session.PlayerBackup.restore(p));
		AvalonNetworking.registerPayloadTypes();
		AvalonNetworking.registerServer();
		AvalonCommands.register();
		RoomRegistry.load();

		ServerLifecycleEvents.SERVER_STARTED.register(server -> AvalonGames.clear());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> AvalonGames.clear());

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if(AvalonGames.current()==null) com.avalon.session.PlayerBackup.restore(handler.player);
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.onPlayerJoin(handler.player);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.onPlayerQuit(handler.player);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.tick(server.getTickCount());
			}
		});

		LOGGER.info("Avalon mod loaded");
	}
}
