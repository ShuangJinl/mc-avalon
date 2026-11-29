package com.avalon.role;

/** Quest team sizes and fail thresholds by player count. */
public final class QuestRules {
	private QuestRules() {
	}

	/** Team size for quest index 0..4. */
	public static int teamSize(int players, int questIndex) {
		int[][] table = {
			{}, {}, {}, {}, {},
			{2, 3, 2, 3, 3}, // 5 unused
			{2, 3, 4, 3, 4}, // 6
			{2, 3, 3, 4, 4}, // 7
			{3, 4, 4, 5, 5}, // 8
			{3, 4, 4, 5, 5}  // 9
		};
		if (players < 8 || players > 9 || questIndex < 0 || questIndex > 4) {
			throw new IllegalArgumentException("players=" + players + " quest=" + questIndex);
		}
		return table[players][questIndex];
	}

	/** Fail cards required to fail the quest (quest 4 / index 3 needs 2 for 7+). */
	public static int failsNeeded(int players, int questIndex) {
		if (players >= 7 && questIndex == 3) {
			return 2;
		}
		return 1;
	}
}
