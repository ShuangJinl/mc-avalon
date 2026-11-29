package com.avalon.command;

import com.avalon.game.AvalonGame;
import com.avalon.game.AvalonGames;
import com.avalon.room.RoomRegistry;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.List;

public final class AvalonCommands {
	private AvalonCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> dispatcher.register(
			Commands.literal("avalon")
				.then(Commands.literal("create")
					.requires(s -> s.hasPermission(2))
					.then(Commands.argument("players", IntegerArgumentType.integer(8, 9))
						.executes(ctx -> {
							int n = IntegerArgumentType.getInteger(ctx, "players");
							AvalonGames.create(ctx.getSource().getServer(), n);
                            ctx.getSource().getServer().getPlayerList().broadcastSystemMessage(Component.literal("§a【点此加入游戏】").withStyle(style->style.withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND,"/avalon join"))),false);
							ctx.getSource().sendSuccess(() -> Component.literal("§6[阿瓦隆] §f已开 §e" + n + " §f人局，玩家输入 /avalon join"), true);
							return 1;
						})))
				.then(Commands.literal("join")
					.executes(ctx -> {
						ServerPlayer player = ctx.getSource().getPlayerOrException();
						AvalonGame game = AvalonGames.current();
						if (game == null) {
							ctx.getSource().sendFailure(Component.literal("§c现在没有对局"));
							return 0;
						}
						if (!game.join(player)) {
							ctx.getSource().sendFailure(Component.literal("§c加不进去（满了或不在大厅）"));
							return 0;
						}
						ctx.getSource().sendSuccess(() -> Component.literal("§a已入座"), false);
						return 1;
					}))
				.then(Commands.literal("start")
					.requires(s -> s.hasPermission(2))
					.executes(ctx -> {
						AvalonGame game = AvalonGames.current();
						if (game == null || !game.start()) {
							ctx.getSource().sendFailure(Component.literal("§c开不了（人数不够或阶段不对）"));
							return 0;
						}
						ctx.getSource().sendSuccess(() -> Component.literal("§a开局了"), true);
						return 1;
					}))
				.then(Commands.literal("ready")
					.executes(ctx -> {
						ServerPlayer player = ctx.getSource().getPlayerOrException();
						AvalonGame game = AvalonGames.current();
						if (game == null) {
							ctx.getSource().sendFailure(Component.literal("没有对局"));
							return 0;
						}
						game.ready(player);
						return 1;
					}))
				.then(Commands.literal("gui")
					.executes(ctx -> reopenGui(ctx.getSource())))
				.then(Commands.literal("vote")
					.executes(ctx -> reopenGui(ctx.getSource())))
				.then(Commands.literal("next")
					.requires(s -> s.hasPermission(2))
					.executes(ctx -> {
						AvalonGame game = AvalonGames.current();
						if (game == null) {
							ctx.getSource().sendFailure(Component.literal("没有对局"));
							return 0;
						}
						ServerPlayer feedback = ctx.getSource().getPlayer();
						game.forceNext(feedback);
						ctx.getSource().sendSuccess(() -> Component.literal("§6[阿瓦隆] §7已尝试推进（票不齐不会硬结）"), true);
						return 1;
					}))
				.then(Commands.literal("propose")
					.executes(ctx -> {
						ServerPlayer player = ctx.getSource().getPlayerOrException();
						AvalonGame game = AvalonGames.current();
						if (game == null) {
							return 0;
						}
						game.beginPropose(player);
						return 1;
					})
					.then(Commands.argument("names", StringArgumentType.greedyString())
						.executes(ctx -> {
							ServerPlayer player = ctx.getSource().getPlayerOrException();
							AvalonGame game = AvalonGames.current();
							if (game == null) {
								return 0;
							}
							String raw = StringArgumentType.getString(ctx, "names");
							List<String> names = Arrays.stream(raw.split("[,\\s]+"))
								.map(String::trim).filter(s -> !s.isEmpty()).toList();
							game.submitProposal(player, names);
							return 1;
						})))
				.then(Commands.literal("status")
					.executes(ctx -> {
						AvalonGame game = AvalonGames.current();
						if (game == null) {
							ctx.getSource().sendSuccess(() -> Component.literal("无对局"), false);
						} else {
							ctx.getSource().sendSuccess(() -> Component.literal(game.statusText()), false);
						}
						return 1;
					}))
				.then(Commands.literal("abort")
					.requires(s -> s.hasPermission(2))
					.executes(ctx -> forceEndGame(ctx.getSource(), false)))
				.then(Commands.literal("forceend")
					.requires(s -> s.hasPermission(2))
					.executes(ctx -> forceEndGame(ctx.getSource(), true)))
				.then(Commands.literal("room")
					.requires(s -> s.hasPermission(2))
					.then(Commands.literal("reload")
						.executes(ctx -> {
							RoomRegistry.load();
							ctx.getSource().sendSuccess(() -> Component.literal("rooms.json 已重载"), true);
							return 1;
						}))
					.then(Commands.literal("seat")
						.then(Commands.argument("num", IntegerArgumentType.integer(1, 9))
							.then(Commands.literal("set")
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									int num = IntegerArgumentType.getInteger(ctx, "num");
									RoomRegistry.get().setSeat(num, player.blockPosition());
									ctx.getSource().sendSuccess(() -> Component.literal("座位 " + num + " = " + player.blockPosition()), true);
									return 1;
								}))))
					.then(Commands.literal("meet")
						.then(Commands.literal("evil")
							.then(Commands.literal("set")
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									RoomRegistry.get().setEvilMeet(player.blockPosition());
									ctx.getSource().sendSuccess(() -> Component.literal("坏人互认点 = " + player.blockPosition()), true);
									return 1;
								})))))
		));
	}

	private static int reopenGui(net.minecraft.commands.CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		AvalonGame game = AvalonGames.current();
		if (game == null) {
			source.sendFailure(Component.literal("没有对局"));
			return 0;
		}
		game.reopenGui(player);
		source.sendSuccess(() -> Component.literal("§6[阿瓦隆] §7已帮你重开界面/补发物品"), false);
		return 1;
	}

	private static int forceEndGame(net.minecraft.commands.CommandSourceStack source, boolean announceStyle) {
		AvalonGame game = AvalonGames.current();
		if (game == null) {
			source.sendFailure(Component.literal("§c现在没有对局"));
			return 0;
		}
		if (announceStyle) {
			game.forceEnd();
		} else {
			// abort: still clean items/board, quieter wording
			game.forceEndQuiet();
		}
		AvalonGames.clear();
		source.sendSuccess(() -> Component.literal(
			announceStyle ? "§6[阿瓦隆] §c已强制结束对局" : "§6[阿瓦隆] §7对局已中止"), true);
		return 1;
	}
}
