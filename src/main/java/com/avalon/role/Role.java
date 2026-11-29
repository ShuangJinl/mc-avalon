package com.avalon.role;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public enum Role {
	MERLIN(true, false, "梅林", "merlin", ChatFormatting.AQUA,
		"你是好人阵营的先知。",
		"夜晚能看见除莫德雷德以外的坏人。",
		"千万别暴露自己，刺客盯的就是你。"),
	PERCIVAL(true, false, "派西维尔", "percival", ChatFormatting.BLUE,
		"你是好人阵营的护卫。",
		"夜晚会看到梅林与莫甘娜两人，但分不清谁是谁。",
		"靠发言帮好人认出真正的梅林。"),
	SERVANT(true, false, "忠臣", "servant", ChatFormatting.GREEN,
		"你是好人阵营的普通人。",
		"没有夜视能力，全凭发言与投票。",
		"保护梅林，别让坏人混进任务。"),
	MORGANA(false, true, "莫甘娜", "morgana", ChatFormatting.LIGHT_PURPLE,
		"你是坏人，会伪装成梅林。",
		"派西维尔夜里会把你和真梅林一起看见。",
		"互认时会见到其他坏人。"),
	ASSASSIN(false, true, "刺客", "assassin", ChatFormatting.RED,
		"你是坏人阵营的刀。",
		"好人若先拿下三局，由你刺杀梅林。",
		"刺中则坏人翻盘；刺空则好人获胜。"),
	MINION(false, true, "爪牙", "minion", ChatFormatting.DARK_RED,
		"你是坏人阵营的爪牙。",
		"互认时会见到其他坏人。",
		"任务里可以暗中出失败卡。"),
	MORDRED(false, true, "莫德雷德", "mordred", ChatFormatting.DARK_PURPLE,
		"你是隐藏最深的坏人。",
		"梅林夜里看不见你。",
		"互认时仍会见到其他坏人。");

	private final boolean good;
	private final boolean evil;
	private final String displayZh;
	private final String path;
	private final ChatFormatting color;
	private final String lore1;
	private final String lore2;
	private final String lore3;

	Role(boolean good, boolean evil, String displayZh, String path, ChatFormatting color,
		 String lore1, String lore2, String lore3) {
		this.good = good;
		this.evil = evil;
		this.displayZh = displayZh;
		this.path = path;
		this.color = color;
		this.lore1 = lore1;
		this.lore2 = lore2;
		this.lore3 = lore3;
	}

	public boolean isGood() {
		return good;
	}

	public boolean isEvil() {
		return evil;
	}

	public String displayZh() {
		return displayZh;
	}

	public String path() {
		return path;
	}

	public ChatFormatting color() {
		return color;
	}

	public String lore1() {
		return lore1;
	}

	public String lore2() {
		return lore2;
	}

	public String lore3() {
		return lore3;
	}

	public MutableComponent coloredName() {
		return Component.literal(displayZh).withStyle(color, ChatFormatting.BOLD);
	}

	public boolean participatesInEvilMeet() {
		return evil;
	}

	public boolean visibleToMerlin() {
		return evil && this != MORDRED;
	}

	public static List<Role> deckForPlayerCount(int players) {
		List<Role> roles = new ArrayList<>();
		if (players == 8) {
			roles.add(MERLIN);
			roles.add(PERCIVAL);
			roles.add(SERVANT);
			roles.add(SERVANT);
			roles.add(SERVANT);
			roles.add(MORGANA);
			roles.add(ASSASSIN);
			roles.add(MINION);
		} else if (players == 9) {
			roles.add(MERLIN);
			roles.add(PERCIVAL);
			roles.add(SERVANT);
			roles.add(SERVANT);
			roles.add(SERVANT);
			roles.add(SERVANT);
			roles.add(MORDRED);
			roles.add(MORGANA);
			roles.add(ASSASSIN);
		} else {
			throw new IllegalArgumentException("Only 8 or 9 players supported, got " + players);
		}
		Collections.shuffle(roles);
		return roles;
	}

	public static Role fromId(String id) {
		return Role.valueOf(id.toUpperCase(Locale.ROOT));
	}
}
