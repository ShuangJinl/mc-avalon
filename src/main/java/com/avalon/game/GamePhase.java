package com.avalon.game;

public enum GamePhase {
	LOBBY,
	WAITING_READY,
	EVIL_MEET,
	MERLIN_VIEW,
	PERCIVAL_VIEW,
	SPEECH,
	TEAM_PROPOSE,
	TEAM_VOTE,
	QUEST_VOTE,
	ASSASSINATE,
	GOOD_WIN,
	EVIL_WIN;

	public boolean isActive() {
		return this != LOBBY && this != GOOD_WIN && this != EVIL_WIN;
	}

	/** Whether the current questIndex should show as "进行中" on the board. */
	public boolean countsTowardQuestBoard() {
		return switch (this) {
			case SPEECH, TEAM_PROPOSE, TEAM_VOTE, QUEST_VOTE -> true;
			default -> false;
		};
	}

	public String zh() {
		return switch (this) {
			case LOBBY -> "大厅";
			case WAITING_READY -> "等待就绪";
			case EVIL_MEET -> "夜间互认";
			case MERLIN_VIEW -> "夜间情报";
			case PERCIVAL_VIEW -> "夜间情报";
			case SPEECH -> "队长发言";
			case TEAM_PROPOSE -> "提名队伍";
			case TEAM_VOTE -> "队伍表决";
			case QUEST_VOTE -> "任务出牌";
			case ASSASSINATE -> "刺杀";
			case GOOD_WIN -> "好人胜";
			case EVIL_WIN -> "坏人胜";
		};
	}
}
