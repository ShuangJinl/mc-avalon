package com.avalon.fx;

import com.avalon.game.AvalonGame;
import com.avalon.game.GamePhase;
import com.avalon.game.QuestMark;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Floating status board at evil-meet Y+2. */
public final class StatusBoard {
	public static final String TAG = "avalon_status_board";

	private static final int BG = 0xC00A1220;
	private static final int LINE_WIDTH = 240;
	private static final byte FLAG_SHADOW = 0x01;

	private UUID textId;

	public void spawn(ServerLevel level, BlockPos meet) {
		remove(level);
		if (meet == null) {
			return;
		}
		Vec3 pos = Vec3.atCenterOf(meet).add(0, 2.0, 0);

		Display.TextDisplay text = EntityType.TEXT_DISPLAY.create(level);
		if (text == null) {
			return;
		}
		text.moveTo(pos.x, pos.y, pos.z, 0, 0);
		text.setBillboardConstraints(Display.BillboardConstraints.CENTER);
		text.setShadowRadius(0.35f);
		text.setShadowStrength(0.8f);
		text.setViewRange(64.0f);
		text.setLineWidth(LINE_WIDTH);
		text.setBackgroundColor(BG);
		text.setTextOpacity((byte) -1);
		text.setFlags(FLAG_SHADOW);
		text.setText(Component.literal("§6§l阿瓦隆看板"));
		text.addTag(TAG);
		level.addFreshEntity(text);
		textId = text.getUUID();
	}

	public void refresh(ServerLevel level, AvalonGame game) {
		if (level == null || textId == null) {
			return;
		}
		Entity e = level.getEntity(textId);
		if (e instanceof Display.TextDisplay text) {
			text.setText(build(game));
			text.setLineWidth(LINE_WIDTH);
			text.setBackgroundColor(BG);
			text.setFlags(FLAG_SHADOW);
		}
	}

	public void remove(ServerLevel level) {
		if (level == null) {
			textId = null;
			return;
		}
		if (textId != null) {
			Entity e = level.getEntity(textId);
			if (e != null) {
				e.discard();
			}
		}
		List<Entity> kill = new ArrayList<>();
		for (Entity e : level.getAllEntities()) {
			if (e.getTags().contains(TAG)) {
				kill.add(e);
			}
		}
		for (Entity e : kill) {
			e.discard();
		}
		textId = null;
	}

	public static MutableComponent build(AvalonGame game) {
		MutableComponent root = Component.literal("");
		root.append(Component.literal("§6§l⚔ 阿瓦隆看板\n"));
		root.append(Component.literal("§8────────────────\n"));

		GamePhase phase = game.phase();
		root.append(Component.literal("§7阶段  §e" + phase.zh() + "\n"));

		ServerPlayer actor = game.currentActor();
		root.append(Component.literal("§7当前  "));
		if (actor != null) {
			root.append(Component.literal("§b§l" + actor.getGameProfile().getName()));
			if (game.isLeader(actor.getUUID())) {
				root.append(Component.literal(" §6·队长"));
			}
		} else {
			root.append(Component.literal("§8" + idleLabel(phase)));
		}
		root.append(Component.literal("\n"));
		root.append(Component.literal("§8────────────────\n"));

		QuestMark[] marks = game.questMarks();
		int qi = game.questIndex();
		for (int i = 0; i < 5; i++) {
			root.append(Component.literal("§f任务" + (i + 1) + "  "));
			QuestMark m = marks[i];
			if (m == QuestMark.SUCCESS) {
				root.append(Component.literal("§a§l成功"));
			} else if (m == QuestMark.FAIL) {
				root.append(Component.literal("§c§l失败"));
			} else if (i == qi && phase.countsTowardQuestBoard()) {
				root.append(Component.literal("§e§l进行中"));
			} else {
				root.append(Component.literal("§8—"));
			}
			root.append(Component.literal("\n"));
		}

		root.append(Component.literal("§8────────────────\n"));
		root.append(Component.literal("§7否决 §6" + game.rejectCount() + "§8/4"));
		root.append(Component.literal("  §8·  §7比分 §a" + game.successCount() + "§8-§c" + game.failCount()));
		return root;
	}

	private static String idleLabel(GamePhase phase) {
		return switch (phase) {
			case WAITING_READY -> "全员就绪中";
			case EVIL_MEET -> "互认中";
			case MERLIN_VIEW, PERCIVAL_VIEW -> "情报确认中";
			case TEAM_VOTE -> "全员投票中";
			case QUEST_VOTE -> "队员出牌中";
			case ASSASSINATE -> "刺杀中";
			case GOOD_WIN, EVIL_WIN -> "对局结束";
			default -> "—";
		};
	}
}
