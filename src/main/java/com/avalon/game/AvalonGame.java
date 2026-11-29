package com.avalon.game;

import com.avalon.AvalonMod;
import com.avalon.fx.AvalonFx;
import com.avalon.fx.StatusBoard;
import com.avalon.item.ModItems;
import com.avalon.network.AvalonNetworking;
import com.avalon.role.QuestRules;
import com.avalon.role.Role;
import com.avalon.room.RoomRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AvalonGame {
	private final MinecraftServer server;
	private final int playerCount;
	private final List<UUID> seats = new ArrayList<>();
	private final Map<UUID, Integer> seatNumbers = new HashMap<>();
	private final Map<UUID, Role> roles = new HashMap<>();
	private final Set<UUID> ready = new HashSet<>();
	private final Set<UUID> evilConfirmed = new HashSet<>();
 private final Map<UUID,Integer> disconnected = new HashMap<>();
 private boolean canAct() { return disconnected.isEmpty(); }

	private GamePhase phase = GamePhase.LOBBY;
	private int questIndex = 0;
	private int successCount = 0;
	private int failCount = 0;
	private int rejectStreak = 0;
	private int leaderSeat = 0;
	private final QuestMark[] questMarks = new QuestMark[5];

	private final List<UUID> proposedTeam = new ArrayList<>();
	private final Map<UUID, Boolean> teamVotes = new LinkedHashMap<>();
	private final Map<UUID, Boolean> questVotes = new LinkedHashMap<>();
	private boolean merlinDone;
	private boolean percivalDone;

	private final StatusBoard statusBoard = new StatusBoard();

	private final ServerBossEvent bossBar = new ServerBossEvent(
		Component.literal("阿瓦隆").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
		BossEvent.BossBarColor.BLUE,
		BossEvent.BossBarOverlay.PROGRESS
	);

	public AvalonGame(MinecraftServer server, int playerCount) {
		if (playerCount != 8 && playerCount != 9) {
			throw new IllegalArgumentException("Only 8 or 9");
		}
		this.server = server;
		this.playerCount = playerCount;
		Arrays.fill(questMarks, QuestMark.NONE);
		bossBar.setVisible(true);
	}

	public GamePhase phase() {
		return phase;
	}

	public int playerCount() {
		return playerCount;
	}

	public int questIndex() {
		return questIndex;
	}

	public int successCount() {
		return successCount;
	}

	public int failCount() {
		return failCount;
	}

	public int rejectCount() {
		return rejectStreak;
	}

	public QuestMark[] questMarks() {
		return questMarks;
	}

	public UUID leaderId() {
		if (seats.isEmpty()) {
			return null;
		}
		return seats.get(Math.floorMod(leaderSeat, seats.size()));
	}

	public boolean isLeader(ServerPlayer player) {
		return isLeader(player.getUUID());
	}

	public boolean isLeader(UUID id) {
		UUID leader = leaderId();
		return leader != null && leader.equals(id);
	}

	public Role roleOf(UUID id) {
		return roles.get(id);
	}

	public Integer seatNumberOf(UUID id) {
		return seatNumbers.get(id);
	}

	/**
	 * Public board "current actor". Only returns players whose role is already public
	 * (e.g. captain). Identity-sensitive phases return null so the board never names them.
	 */
	public ServerPlayer currentActor() {
		return switch (phase) {
			case SPEECH, TEAM_PROPOSE -> player(leaderId());
			default -> null;
		};
	}

	public boolean join(ServerPlayer player) {
		if (phase != GamePhase.LOBBY) {
			return false;
		}
		if (seats.contains(player.getUUID())) {
			return true;
		}
		if (seats.size() >= playerCount) {
			return false;
		}
		seats.add(player.getUUID());
		seatNumbers.put(player.getUUID(), seats.size());
		bossBar.addPlayer(player);
		AvalonFx.join(server.overworld(), player);
		broadcast(Component.literal("§6[阿瓦隆] §f")
			.append(Component.literal(player.getGameProfile().getName()).withStyle(ChatFormatting.AQUA))
			.append(Component.literal(" 入座 §e" + seats.size() + "§7/§e" + playerCount)));
		updateBossBar();
		return true;
	}

	public boolean start() {
		if (phase != GamePhase.LOBBY || seats.size() != playerCount) {
			return false;
		}

  for(UUID id:seats) {ServerPlayer p=player(id);if(p==null || !p.isAlive() || p.isSpectator() || p.getTags().contains("minigame_busy")) return false;}
  for(UUID id:seats) com.avalon.session.PlayerBackup.restore(player(id));
  for(UUID id:seats) com.avalon.session.PlayerBackup.capture(player(id));
  for(UUID id:seats) {ServerPlayer p=player(id);p.getInventory().clearContent();p.setGameMode(net.minecraft.world.level.GameType.ADVENTURE);}
  disconnected.clear();
		List<Role> deck = Role.deckForPlayerCount(playerCount);
		for (int i = 0; i < seats.size(); i++) {
			roles.put(seats.get(i), deck.get(i));
		}
		leaderSeat = server.overworld().getRandom().nextInt(seats.size());
		ServerLevel level = server.overworld();
		BlockPos meet = RoomRegistry.get().evilMeet();
		if (meet != null) {
			statusBoard.spawn(level, meet);
			AvalonFx.gameStart(level, Vec3.atCenterOf(meet));
		} else {
			AvalonFx.gameStart(level, Vec3.atCenterOf(level.getSharedSpawnPos()));
		}

		for (int i = 0; i < seats.size(); i++) {
			ServerPlayer p = player(seats.get(i));
			if (p != null) {
				int seatNo = i + 1;
				seatNumbers.put(p.getUUID(), seatNo);
				giveIdentityCard(p);
				teleportToSeat(p, seatNo);
				p.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你的座位 §e#" + seatNo
					+ "§7。身份牌仅自己看，别亮给别人。"));
			}
		}
		phase = GamePhase.WAITING_READY;
        com.avalon.session.MatchHooks.run(server,"start");
		ready.clear();
		giveReadyTokens();
		broadcast(Component.literal("§6[阿瓦隆] §f身份已发。确认座位后右键 §a就绪确认§f。"));
		broadcast(Component.literal("§6[阿瓦隆] §f首任队长 §e" + leaderName()
			+ " §7(座位 #" + seatNumbers.get(leaderId()) + ")"));
		refreshBoard();
		updateBossBar();
		return true;
	}

	public void ready(ServerPlayer player) {
        if(!canAct()) return;
		if (phase != GamePhase.WAITING_READY || !seats.contains(player.getUUID())) {
			return;
		}
		if (ready.contains(player.getUUID())) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你已经就绪了。"));
			return;
		}
		ready.add(player.getUUID());
		clearItems(player, ModItems.READY_TOKEN);
		AvalonFx.ready(server.overworld(), player);
		broadcast(Component.literal("§6[阿瓦隆] §a")
			.append(Component.literal(player.getGameProfile().getName()))
			.append(Component.literal(" §7就绪 §e" + ready.size() + "§8/§e" + onlineCount())));
		refreshBoard();
		if (allOnlineReady()) {
			clearAllItems(ModItems.READY_TOKEN);
			beginEvilMeet();
		}
	}

	private boolean allOnlineReady() {
		for (UUID id : seats) {
			if (player(id) != null && !ready.contains(id)) {
				return false;
			}
		}
		return onlineCount() > 0;
	}

	private void beginEvilMeet() {
		phase = GamePhase.EVIL_MEET;
		evilConfirmed.clear();
		BlockPos meet = RoomRegistry.get().evilMeet();
		if (meet == null) {
			broadcast(Component.literal("§6[阿瓦隆] §c未设置互认点。用 /avalon room meet evil set"));
		} else {
			AvalonFx.evilMeet(server.overworld(), Vec3.atCenterOf(meet));
		}
		for (UUID id : seats) {
			Role role = roles.get(id);
			if (role != null && role.participatesInEvilMeet()) {
				ServerPlayer p = player(id);
				if (p != null) {
					if (meet != null) {
						// Private information only; no role-revealing teleport.
					}

     List<String> allies=new ArrayList<>();
     for(UUID ally:seats) if(roles.get(ally).isEvil()) allies.add(player(ally).getName().getString());
     AvalonNetworking.openReveal(p,"夜间互认","你的同伴",allies);
					clearItems(p, ModItems.EVIL_DONE);
					p.getInventory().add(new ItemStack(ModItems.EVIL_DONE));
					p.sendSystemMessage(Component.literal("§6[阿瓦隆] §c互认结束右键 §4互认完毕§c。同伴都确认后才会继续。"));
				}
			}
		}
		// Public: phase only — never say who was pulled or how many must confirm.
		broadcast(Component.literal("§6[阿瓦隆] §7夜间互认中…"));
		refreshBoard();
		updateBossBar();
	}

	public void evilDone(ServerPlayer player) {
        if(!canAct()) return;
		if (phase != GamePhase.EVIL_MEET) {
			return;
		}
		Role role = roles.get(player.getUUID());
		if (role == null || !role.participatesInEvilMeet()) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7这不是给你用的。"));
			return;
		}
		if (evilConfirmed.contains(player.getUUID())) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你已经确认过了。"));
			return;
		}
		evilConfirmed.add(player.getUUID());
		clearItems(player, ModItems.EVIL_DONE);
		AvalonFx.privateConfirm(player);
		int need = onlineEvilCount();
		int have = evilConfirmed.size();
		// Only the confirming player + other evil see progress — never public chat.
		player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7已确认 §e" + have + "§8/§e" + need));
		whisperEvilExcept(player.getUUID(), Component.literal("§6[阿瓦隆] §7同伴确认进度 §e" + have + "§8/§e" + need));
		refreshBoard();
		if (allOnlineEvilConfirmed()) {
			clearAllItems(ModItems.EVIL_DONE);
			whisperEvil(Component.literal("§6[阿瓦隆] §c互认结束，回座位。"));
			endEvilMeet();
		}
	}

	private int onlineEvilCount() {
		int n = 0;
		for (UUID id : seats) {
			Role r = roles.get(id);
			if (r != null && r.participatesInEvilMeet() && player(id) != null) {
				n++;
			}
		}
		return n;
	}

	private boolean allOnlineEvilConfirmed() {
		for (UUID id : seats) {
			Role r = roles.get(id);
			if (r != null && r.participatesInEvilMeet() && player(id) != null && !evilConfirmed.contains(id)) {
				return false;
			}
		}
		return onlineEvilCount() > 0;
	}

	public void forceNext(ServerPlayer feedback) {
        if(!canAct()) return;
		switch (phase) {
			case WAITING_READY -> beginEvilMeet();
			case EVIL_MEET -> {
				clearAllItems(ModItems.EVIL_DONE);
				endEvilMeet();
			}
			case MERLIN_VIEW -> {
				merlinDone = true;
				clearAllItems(ModItems.REVEAL_DONE);
				tryAdvanceNight();
			}
			case PERCIVAL_VIEW -> {
				percivalDone = true;
				clearAllItems(ModItems.REVEAL_DONE);
				tryAdvanceNight();
			}
			case SPEECH -> beginPropose(null);
			case TEAM_PROPOSE -> msg(feedback, "等队长提交提名（右键队长徽章或发言结束）");
			case TEAM_VOTE -> {
				if (teamVotes.size() < onlineCount()) {
					msg(feedback, "票还没齐（" + teamVotes.size() + "/" + onlineCount() + "），不能硬结。");
					return;
				}
				resolveTeamVote();
			}
			case QUEST_VOTE -> {
				int need = onlineOnTeam();
				if (questVotes.size() < need) {
					msg(feedback, "任务卡还没齐（" + questVotes.size() + "/" + need + "），不能硬结。");
					return;
				}
				resolveQuestVote();
			}
			case ASSASSINATE -> {
				UUID assassin = findRole(Role.ASSASSIN);
				if (assassin != null && player(assassin) == null) {
					msg(feedback, "刺客离线，等他回来右键刺客之刃。");
				} else {
					msg(feedback, "让刺客右键刺客之刃选目标。");
				}
			}
			default -> msg(feedback, "这阶段推不动：" + phase.zh());
		}
	}

	private void msg(ServerPlayer feedback, String text) {
		Component c = Component.literal("§6[阿瓦隆] §f" + text);
		if (feedback != null) {
			feedback.sendSystemMessage(c);
		} else {
			AvalonMod.LOGGER.info("[阿瓦隆] {}", text);
			broadcast(c);
		}
	}

	private void endEvilMeet() {
		for (int i = 0; i < seats.size(); i++) {
			ServerPlayer p = player(seats.get(i));
			if (p != null) {
				teleportToSeat(p, i + 1);
			}
		}
		beginMerlinView();
	}

	private void beginMerlinView() {
		phase = GamePhase.MERLIN_VIEW;
		merlinDone = false;
		UUID merlin = findRole(Role.MERLIN);
		if (merlin == null || player(merlin) == null) {
			merlinDone = true;
			beginPercivalView();
			return;
		}
		ServerPlayer mp = player(merlin);
		AvalonFx.privateReveal(mp);
		openMerlinReveal(mp);
		giveRevealDone(mp);
		broadcast(Component.literal("§6[阿瓦隆] §7夜间情报确认中…"));
		refreshBoard();
		updateBossBar();
	}

	private void openMerlinReveal(ServerPlayer mp) {
		List<String> visible = new ArrayList<>();
		for (UUID id : seats) {
			Role r = roles.get(id);
			if (r != null && r.visibleToMerlin()) {
				ServerPlayer p = player(id);
				if (p != null) {
					visible.add(p.getGameProfile().getName());
				}
			}
		}
		Collections.shuffle(visible);
		AvalonNetworking.openReveal(mp, Role.MERLIN.displayZh(), "你看见的坏人（不含莫德雷德）", visible);
	}

	private void beginPercivalView() {
		phase = GamePhase.PERCIVAL_VIEW;
		percivalDone = false;
		UUID percival = findRole(Role.PERCIVAL);
		if (percival == null || player(percival) == null) {
			percivalDone = true;
			beginSpeech();
			return;
		}
		ServerPlayer pp = player(percival);
		AvalonFx.privateReveal(pp);
		openPercivalReveal(pp);
		giveRevealDone(pp);
		// Still the same public night phase — do not name Percival.
		broadcast(Component.literal("§6[阿瓦隆] §7夜间情报确认中…"));
		refreshBoard();
		updateBossBar();
	}

	private void openPercivalReveal(ServerPlayer pp) {
		List<String> candidates = new ArrayList<>();
		for (UUID id : seats) {
			Role r = roles.get(id);
			if (r == Role.MERLIN || r == Role.MORGANA) {
				ServerPlayer p = player(id);
				if (p != null) {
					candidates.add(p.getGameProfile().getName());
				}
			}
		}
		Collections.shuffle(candidates);
		AvalonNetworking.openReveal(pp, Role.PERCIVAL.displayZh(), "这两人里有梅林和莫甘娜（顺序随机）", candidates);
	}

	private void giveRevealDone(ServerPlayer p) {
		clearItems(p, ModItems.REVEAL_DONE);
		p.getInventory().add(new ItemStack(ModItems.REVEAL_DONE));
		p.sendSystemMessage(Component.literal("§6[阿瓦隆] §7看完后右键 §b阅毕确认§7。"));
	}

	public void onRevealDone(ServerPlayer player) {
        if(!canAct()) return;
		Role role = roles.get(player.getUUID());
		if (role == Role.MERLIN && phase == GamePhase.MERLIN_VIEW) {
			merlinDone = true;
			clearItems(player, ModItems.REVEAL_DONE);
			AvalonFx.privateRevealDone(player);
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7阅毕。"));
			tryAdvanceNight();
		} else if (role == Role.PERCIVAL && phase == GamePhase.PERCIVAL_VIEW) {
			percivalDone = true;
			clearItems(player, ModItems.REVEAL_DONE);
			AvalonFx.privateRevealDone(player);
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7阅毕。"));
			tryAdvanceNight();
		}
	}

	private void tryAdvanceNight() {
		if (phase == GamePhase.MERLIN_VIEW && merlinDone) {
			beginPercivalView();
		} else if (phase == GamePhase.PERCIVAL_VIEW && percivalDone) {
			beginSpeech();
		}
	}

	private void beginSpeech() {
		phase = GamePhase.SPEECH;
		giveLeaderBadge();
		giveSpeechDone();
		int need = QuestRules.teamSize(playerCount, questIndex);
		ServerPlayer leader = player(leaderId());
		if (leader != null) {
			AvalonFx.leader(server.overworld(), leader);
			AvalonNetworking.openSpeech(leader);
		}
		broadcast(Component.literal("§6[阿瓦隆] §f第 §e" + (questIndex + 1)
			+ " §f轮 · 需 §e" + need + " §f人 · 队长 §6" + leaderName()
			+ " §7(#" + seatNumbers.get(leaderId()) + ")"));
		broadcast(Component.literal("§6[阿瓦隆] §7队长发完言右键 §6发言结束§7。"));
		refreshBoard();
		updateBossBar();
	}

	private void giveSpeechDone() {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p == null) {
				continue;
			}
			clearItems(p, ModItems.SPEECH_DONE);
			if (id.equals(leaderId())) {
				p.getInventory().add(new ItemStack(ModItems.SPEECH_DONE));
			}
		}
	}

	public void beginPropose(ServerPlayer requester) {
        if(!canAct()) return;
		if (phase != GamePhase.SPEECH && phase != GamePhase.TEAM_PROPOSE) {
			return;
		}
		if (requester != null && !isLeader(requester)) {
			requester.sendSystemMessage(Component.literal("§6[阿瓦隆] §7只有队长能开提名。"));
			return;
		}
		phase = GamePhase.TEAM_PROPOSE;
		proposedTeam.clear();
		clearAllItems(ModItems.SPEECH_DONE);
		ServerPlayer leader = player(leaderId());
		if (leader != null) {
			AvalonNetworking.openPropose(leader, QuestRules.teamSize(playerCount, questIndex), seatNames());
		}
		String extra = rejectStreak >= 4 ? " §c（已否决4次，本次直接发车）" : "";
		broadcast(Component.literal("§6[阿瓦隆] §f队长提名 §e"
			+ QuestRules.teamSize(playerCount, questIndex) + " §f人" + extra));
		refreshBoard();
		updateBossBar();
	}

	public void submitProposal(ServerPlayer leader, List<String> names) {
        if(!canAct()) return;
		if (phase != GamePhase.TEAM_PROPOSE || !leader.getUUID().equals(leaderId())) {
			leader.sendSystemMessage(Component.literal("§6[阿瓦隆] §7只有队长能交提名。"));
			return;
		}
		int need = QuestRules.teamSize(playerCount, questIndex);
		if (names.size() != need) {
			leader.sendSystemMessage(Component.literal("§6[阿瓦隆] §7要正好 §e" + need + " §7人。"));
			return;
		}
		proposedTeam.clear();
		for (String name : names) {
			UUID id = findByName(name);
			if (id == null || !seats.contains(id)) {
				leader.sendSystemMessage(Component.literal("§6[阿瓦隆] §c找不到玩家：" + name));
				proposedTeam.clear();
				return;
			}
			if (proposedTeam.contains(id)) {
				leader.sendSystemMessage(Component.literal("§6[阿瓦隆] §c重复提名了。"));
				proposedTeam.clear();
				return;
			}
			proposedTeam.add(id);
		}
		if (rejectStreak >= 4) {
			broadcast(Component.literal("§6[阿瓦隆] §c强制发车！§f队伍：§e" + String.join("§7, §e", proposedNames())));
			rejectStreak = 0;
			beginQuestVote();
		} else {
			beginTeamVote();
		}
	}

	private void beginTeamVote() {
		phase = GamePhase.TEAM_VOTE;
		teamVotes.clear();
		String team = String.join("§7, §e", proposedNames());
		broadcast(Component.literal("§6[阿瓦隆] §f提名：§e" + team + "§f。右键 §a赞成§f / §c反对§f。"));
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p != null) {
				clearItems(p, ModItems.VOTE_APPROVE, ModItems.VOTE_REJECT);
				p.getInventory().add(styledVote(true));
				p.getInventory().add(styledVote(false));
				AvalonNetworking.openTeamVote(p, String.join(", ", proposedNames()));
			}
		}
		refreshBoard();
		updateBossBar();
	}

	private ItemStack styledVote(boolean approve) {
		return new ItemStack(approve ? ModItems.VOTE_APPROVE : ModItems.VOTE_REJECT);
	}

	public void castTeamVote(ServerPlayer player, boolean approve) {
        if(!canAct()) return;
		if (phase != GamePhase.TEAM_VOTE || !seats.contains(player.getUUID())) {
			return;
		}

  if(teamVotes.containsKey(player.getUUID())) return;
		boolean first = true;
		teamVotes.put(player.getUUID(), approve);
        clearItems(player,ModItems.VOTE_APPROVE,ModItems.VOTE_REJECT);
        player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7已投："+(approve?"赞成":"反对")));
        broadcast(Component.literal("§6[阿瓦隆] §7表决进度 "+teamVotes.size()+"/"+playerCount));
		refreshBoard();
		if (teamVotes.size() >= onlineCount() && allOnlineHaveTeamVoted()) {
			resolveTeamVote();
		}
	}

	private boolean allOnlineHaveTeamVoted() {
		for (UUID id : seats) {
			if (player(id) != null && !teamVotes.containsKey(id)) {
				return false;
			}
		}
		return true;
	}

	private void resolveTeamVote() {
  if(!canAct() || teamVotes.size()!=playerCount) return;
  for(UUID id:seats) broadcast(Component.literal("§6[阿瓦隆] §f"+player(id).getName().getString()+"："+(Boolean.TRUE.equals(teamVotes.get(id))?"§a赞成":"§c反对")));
		int yes = 0;
		int no = 0;
		for (UUID id : seats) {
			if (player(id) == null) {
				continue;
			}
			Boolean v = teamVotes.get(id);
			if (Boolean.TRUE.equals(v)) {
				yes++;
			} else if (Boolean.FALSE.equals(v)) {
				no++;
			}
		}
		broadcast(Component.literal("§6[阿瓦隆] §f表决 §a赞成 " + yes + " §7· §c反对 " + no));
		clearAllVoteItems();
		if (yes > no) {
			rejectStreak = 0;
			beginQuestVote();
		} else {
			rejectStreak++;
			if (rejectStreak >= 4) {
				broadcast(Component.literal("§6[阿瓦隆] §c否决！§7连续 §e" + rejectStreak
					+ "§7/4 · §c下次提名直接发车"));
			} else {
				broadcast(Component.literal("§6[阿瓦隆] §c否决！§7连续 §e" + rejectStreak + "§7/4"));
			}
			advanceLeader();
			beginSpeech();
		}
	}

	private void beginQuestVote() {
		phase = GamePhase.QUEST_VOTE;
		questVotes.clear();
		broadcast(Component.literal("§6[阿瓦隆] §f任务开始。队员右键出牌。"));
		for (UUID id : proposedTeam) {
			ServerPlayer p = player(id);
			if (p != null) {
				boolean canFail = roles.get(id) != null && roles.get(id).isEvil();
				clearItems(p, ModItems.QUEST_SUCCESS, ModItems.QUEST_FAIL);
				p.getInventory().add(new ItemStack(ModItems.QUEST_SUCCESS));
				if (canFail) {
					p.getInventory().add(new ItemStack(ModItems.QUEST_FAIL));
				}
				AvalonNetworking.openQuestVote(p, canFail);
			}
		}
		refreshBoard();
		updateBossBar();
	}

	public void castQuestVote(ServerPlayer player, boolean success) {
        if(!canAct()) return;
		if (phase != GamePhase.QUEST_VOTE || !proposedTeam.contains(player.getUUID())) {
			return;
		}
		Role role = roles.get(player.getUUID());
		if (role != null && role.isGood() && !success) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7好人只能出成功卡。"));
			success = true;
		}
		if(questVotes.containsKey(player.getUUID())) return;
		questVotes.put(player.getUUID(), success);
		clearItems(player, ModItems.QUEST_SUCCESS, ModItems.QUEST_FAIL);
		player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7已出：")
			.append(Component.literal(success ? "成功" : "失败")
				.withStyle(success ? ChatFormatting.AQUA : ChatFormatting.RED)));
		refreshBoard();
		if (questVotes.size() >= onlineOnTeam() && allOnlineTeamVoted()) {
			resolveQuestVote();
		}
	}

	private boolean allOnlineTeamVoted() {
		for (UUID id : proposedTeam) {
			if (player(id) != null && !questVotes.containsKey(id)) {
				return false;
			}
		}
		return true;
	}

	private int onlineOnTeam() {
		int n = 0;
		for (UUID id : proposedTeam) {
			if (player(id) != null) {
				n++;
			}
		}
		return n;
	}

	private void resolveQuestVote() {
  if(!canAct() || questVotes.size()!=proposedTeam.size()) return;
		int fails = 0;
		for (Boolean v : questVotes.values()) {
			if (Boolean.FALSE.equals(v)) {
				fails++;
			}
		}
		int need = QuestRules.failsNeeded(playerCount, questIndex);
		boolean questFailed = fails >= need;
		clearAllQuestItems();
		ServerLevel level = server.overworld();
		BlockPos meet = RoomRegistry.get().evilMeet();
		Vec3 fxAt = meet != null ? Vec3.atCenterOf(meet) : Vec3.atCenterOf(level.getSharedSpawnPos());

		if (questFailed) {
			failCount++;
			questMarks[questIndex] = QuestMark.FAIL;
			AvalonFx.questFail(level, fxAt);
			broadcast(Component.literal("§6[阿瓦隆] §f第 §e" + (questIndex + 1)
				+ " §f轮 §c§l失败§r §7(失败卡 " + fails + "，需 " + need + ")"));
		} else {
			successCount++;
			questMarks[questIndex] = QuestMark.SUCCESS;
			AvalonFx.questSuccess(level, fxAt);
			broadcast(Component.literal("§6[阿瓦隆] §f第 §e" + (questIndex + 1)
				+ " §f轮 §a§l成功§r §7(失败卡 " + fails + ")"));
		}
		rejectStreak = 0;
		refreshBoard();
		updateBossBar();
		if (failCount >= 3) {
			endEvilWin("三项任务失败");
			return;
		}
		if (successCount >= 3) {
			beginAssassinate();
			return;
		}
		questIndex++;
		advanceLeader();
		beginSpeech();
	}

	private void beginAssassinate() {
		phase = GamePhase.ASSASSINATE;
		UUID assassin = findRole(Role.ASSASSIN);
		BlockPos meet = RoomRegistry.get().evilMeet();
		Vec3 fxAt = meet != null
			? Vec3.atCenterOf(meet)
			: Vec3.atCenterOf(server.overworld().getSharedSpawnPos());
		AvalonFx.assassinatePublic(server.overworld(), fxAt);
		broadcast(Component.literal("§6[阿瓦隆] §a三项任务成功！§f进入刺杀阶段。"));
		ServerPlayer ap = assassin == null ? null : player(assassin);
		if (ap != null) {
			AvalonFx.privateAssassinCue(ap);
			clearItems(ap, ModItems.ASSASSIN_BLADE);
			ap.getInventory().add(new ItemStack(ModItems.ASSASSIN_BLADE));
			ap.sendSystemMessage(Component.literal("§6[阿瓦隆] §c右键刺客之刃，选你要刺的人。"));
			AvalonNetworking.openAssassinate(ap, seatNames());
		}
		refreshBoard();
		updateBossBar();
	}

	public void openAssassinateGui(ServerPlayer player) {
		if (phase != GamePhase.ASSASSINATE || roles.get(player.getUUID()) != Role.ASSASSIN) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7现在用不了刺客之刃。"));
			return;
		}
		AvalonNetworking.openAssassinate(player, seatNames());
	}

	public void assassinate(ServerPlayer assassin, String targetName) {
        if(!canAct()) return;
		if (phase != GamePhase.ASSASSINATE || roles.get(assassin.getUUID()) != Role.ASSASSIN) {
			return;
		}
		UUID target = findByName(targetName);
		if (target == null || !seats.contains(target) || roles.get(target).isEvil()) {
			assassin.sendSystemMessage(Component.literal("§6[阿瓦隆] §c无效目标。"));
			return;
		}
		AvalonFx.assassinatePublic(server.overworld(),
			RoomRegistry.get().evilMeet() != null
				? Vec3.atCenterOf(RoomRegistry.get().evilMeet())
				: assassin.position());
		if (roles.get(target) == Role.MERLIN) {
			endEvilWin("刺中梅林：" + targetName);
		} else {
			endGoodWin("刺空（目标 " + targetName + "）");
		}
	}

	public void onIdentityCardUse(ServerPlayer player) {
		Role role = roles.get(player.getUUID());
		if (role == null) {
			return;
		}
		player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你是 ")
			.append(role.coloredName())
			.append(Component.literal(role.isGood() ? " §a(好人)" : " §c(坏人)"))
			.append(Component.literal(" §7· 座位 §e#" + seatNumbers.getOrDefault(player.getUUID(), 0))));
		if (phase == GamePhase.MERLIN_VIEW && role == Role.MERLIN) {
			openMerlinReveal(player);
		} else if (phase == GamePhase.PERCIVAL_VIEW && role == Role.PERCIVAL) {
			openPercivalReveal(player);
		}
	}

	public void onLeaderBadgeUse(ServerPlayer player) {
		if (!isLeader(player)) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你不是当前队长。"));
			return;
		}
		if (phase == GamePhase.SPEECH) {
			AvalonNetworking.openSpeech(player);
		} else if (phase == GamePhase.TEAM_PROPOSE) {
			AvalonNetworking.openPropose(player, QuestRules.teamSize(playerCount, questIndex), seatNames());
		} else {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7这阶段队长没什么好操作的。"));
		}
	}

	public void reopenGui(ServerPlayer player) {
		if (!seats.contains(player.getUUID())) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你不在这局。"));
			return;
		}
		switch (phase) {
			case MERLIN_VIEW -> {
				if (roles.get(player.getUUID()) == Role.MERLIN) {
					openMerlinReveal(player);
					giveRevealDone(player);
				} else {
					player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7夜间情报中，请稍候。"));
				}
			}
			case PERCIVAL_VIEW -> {
				if (roles.get(player.getUUID()) == Role.PERCIVAL) {
					openPercivalReveal(player);
					giveRevealDone(player);
				} else {
					player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7夜间情报中，请稍候。"));
				}
			}
			case SPEECH, TEAM_PROPOSE -> onLeaderBadgeUse(player);
			case TEAM_VOTE -> {
                if(teamVotes.containsKey(player.getUUID())) return;
				ensureVoteItems(player);
				AvalonNetworking.openTeamVote(player, String.join(", ", proposedNames()));
			}
			case QUEST_VOTE -> {
				if (proposedTeam.contains(player.getUUID()) && !questVotes.containsKey(player.getUUID())) {
					boolean canFail = roles.get(player.getUUID()) != null && roles.get(player.getUUID()).isEvil();
					ensureQuestItems(player, canFail);
					AvalonNetworking.openQuestVote(player, canFail);
				} else {
					player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你不在本轮队伍里。"));
				}
			}
			case ASSASSINATE -> openAssassinateGui(player);
			case WAITING_READY -> {
				if (!ready.contains(player.getUUID())) {
					clearItems(player, ModItems.READY_TOKEN);
					player.getInventory().add(new ItemStack(ModItems.READY_TOKEN));
				}
				player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7右键 §a就绪确认§7。"));
			}
			case EVIL_MEET -> {
				Role r = roles.get(player.getUUID());
				if (r != null && r.participatesInEvilMeet() && !evilConfirmed.contains(player.getUUID())) {
					clearItems(player, ModItems.EVIL_DONE);
					player.getInventory().add(new ItemStack(ModItems.EVIL_DONE));
					player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7右键 §c互认完毕§7。"));
				}
			}
			default -> player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7这阶段没有界面。"));
		}
	}

	public void onPlayerJoin(ServerPlayer player) {
  disconnected.remove(player.getUUID());
  if(!phase.isActive() || !seats.contains(player.getUUID())) {com.avalon.session.PlayerBackup.restore(player);return;}
		if (!seats.contains(player.getUUID())) {
			return;
		}
		bossBar.addPlayer(player);
		player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7重连成功 · 座位 §e#"
			+ seatNumbers.getOrDefault(player.getUUID(), 0)
			+ " §7· " + phase.zh()));
		updateBossBar();
		giveIdentityCard(player);
		reopenGui(player);
		refreshBoard();
	}

 public void onPlayerQuit(ServerPlayer p) {
  if(!seats.contains(p.getUUID())) return;
  bossBar.removePlayer(p);
  if(phase==GamePhase.LOBBY) {
   seats.remove(p.getUUID());seatNumbers.clear();
   for(int i=0;i<seats.size();i++) seatNumbers.put(seats.get(i),i+1);
  } else if(phase.isActive()) {
   disconnected.put(p.getUUID(),server.getTickCount());
   broadcast(Component.literal("§6[阿瓦隆] §e"+p.getName().getString()+" 离线，对局暂停两分钟，等待重连。"));
  }
 }

	/** Admin: announce and tear down a live game (items, board, bar). */
	public void forceEnd() {
		forceEnd(true, "管理员强制结束了对局");
	}

	/** Admin abort with quieter wording. */
	public void forceEndQuiet() {
		forceEnd(true, "对局已中止");
	}

	private void forceEnd(boolean announce, String reason) {
        if(phase.isActive()) com.avalon.session.MatchHooks.run(server,"abort");
		if (announce && !reason.isEmpty()) {
			broadcast(Component.literal("§6[阿瓦隆] §c" + reason));
		}
		clearAllGameItems();
  for(UUID id:seats) {ServerPlayer p=player(id);if(p!=null) com.avalon.session.PlayerBackup.restore(p);}
  disconnected.clear();
		bossBar.removeAllPlayers();
		bossBar.setVisible(false);
		statusBoard.remove(server.overworld());
		phase = GamePhase.LOBBY;
	}

	public void destroy() {
		forceEnd(false, "");
	}

	private void clearAllGameItems() {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p == null) {
				continue;
			}
			clearAllRoleCards(p);
			clearItems(p,
				ModItems.READY_TOKEN, ModItems.EVIL_DONE, ModItems.REVEAL_DONE, ModItems.SPEECH_DONE,
				ModItems.LEADER_BADGE, ModItems.VOTE_APPROVE, ModItems.VOTE_REJECT,
				ModItems.QUEST_SUCCESS, ModItems.QUEST_FAIL, ModItems.ASSASSIN_BLADE,
				ModItems.IDENTITY_CARD);
		}
	}

	public void tick(int serverTick) {
		if (!phase.isActive()) {
			return;
		}

  for(var e:new ArrayList<>(disconnected.entrySet())) if(serverTick-e.getValue()>=2400) {forceEndQuiet();return;}
  if(!canAct()) return;
		if (serverTick % 40 != 0) {
			return;
		}
		refreshBoard();
		String leader = leaderName();
		Integer leaderSeatNo = leaderId() == null ? null : seatNumbers.get(leaderId());
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p == null) {
				continue;
			}
			int mySeat = seatNumbers.getOrDefault(id, 0);
			boolean meLeader = id.equals(leaderId());
			String hint = "§e#" + mySeat
				+ " §8│ §6队长 " + leader
				+ (leaderSeatNo == null ? "" : (" #" + leaderSeatNo))
				+ (meLeader ? " §a你" : "")
				+ " §8│ §f" + phase.zh();
			p.displayClientMessage(Component.literal(hint), true);
		}
	}

	private void endGoodWin(String reason) {
		phase = GamePhase.GOOD_WIN;
        com.avalon.session.MatchHooks.run(server,"good_win");
		clearAllVoteItems();
		clearAllQuestItems();
		clearAllItems(ModItems.ASSASSIN_BLADE, ModItems.SPEECH_DONE, ModItems.REVEAL_DONE,
			ModItems.READY_TOKEN, ModItems.EVIL_DONE);
		BlockPos meet = RoomRegistry.get().evilMeet();
		Vec3 at = meet != null ? Vec3.atCenterOf(meet) : Vec3.atCenterOf(server.overworld().getSharedSpawnPos());
		AvalonFx.winGood(server.overworld(), at);
		broadcast(Component.literal("§6[阿瓦隆] §a§l好人胜利！§r §7" + reason));
		revealAll();
  clearAllGameItems();
  for(UUID id:seats) {ServerPlayer p=player(id);if(p!=null) com.avalon.session.PlayerBackup.restore(p);}
  statusBoard.remove(server.overworld());bossBar.removeAllPlayers();bossBar.setVisible(false);
	}

	private void endEvilWin(String reason) {
		phase = GamePhase.EVIL_WIN;
        com.avalon.session.MatchHooks.run(server,"evil_win");
		clearAllVoteItems();
		clearAllQuestItems();
		clearAllItems(ModItems.ASSASSIN_BLADE, ModItems.SPEECH_DONE, ModItems.REVEAL_DONE,
			ModItems.READY_TOKEN, ModItems.EVIL_DONE);
		BlockPos meet = RoomRegistry.get().evilMeet();
		Vec3 at = meet != null ? Vec3.atCenterOf(meet) : Vec3.atCenterOf(server.overworld().getSharedSpawnPos());
		AvalonFx.winEvil(server.overworld(), at);
		broadcast(Component.literal("§6[阿瓦隆] §c§l坏人胜利！§r §7" + reason));
		revealAll();
  clearAllGameItems();
  for(UUID id:seats) {ServerPlayer p=player(id);if(p!=null) com.avalon.session.PlayerBackup.restore(p);}
  statusBoard.remove(server.overworld());bossBar.removeAllPlayers();bossBar.setVisible(false);
	}

	private void revealAll() {
		MutableReveal reveal = new MutableReveal();
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			Role r = roles.get(id);
			String name = p != null ? p.getGameProfile().getName() : ("离线#" + seatNumbers.get(id));
			if (r != null) {
				reveal.append(name, r);
			}
		}
		broadcast(reveal.build());
	}

	private static final class MutableReveal {
		private final List<String> parts = new ArrayList<>();

		void append(String name, Role r) {
			String c = switch (r.color()) {
				case AQUA -> "§b";
				case BLUE -> "§9";
				case GREEN -> "§a";
				case LIGHT_PURPLE -> "§d";
				case RED -> "§c";
				case DARK_RED -> "§4";
				case DARK_PURPLE -> "§5";
				default -> "§f";
			};
			parts.add("§f" + name + "§7=" + c + r.displayZh());
		}

		Component build() {
			return Component.literal("§6[阿瓦隆] §f身份公开： " + String.join(" §8· ", parts));
		}
	}

	private void advanceLeader() {
		leaderSeat = Math.floorMod(leaderSeat + 1, seats.size());
		giveLeaderBadge();
		broadcast(Component.literal("§6[阿瓦隆] §f队长交给 §e" + leaderName()
			+ " §7(#" + seatNumbers.get(leaderId()) + ")"));
	}

	private void giveLeaderBadge() {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p == null) {
				continue;
			}
			clearItems(p, ModItems.LEADER_BADGE);
			if (id.equals(leaderId())) {
				p.getInventory().add(new ItemStack(ModItems.LEADER_BADGE));
			}
		}
	}

	private void giveReadyTokens() {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p == null) {
				continue;
			}
			clearItems(p, ModItems.READY_TOKEN);
			p.getInventory().add(new ItemStack(ModItems.READY_TOKEN));
		}
	}

	private void giveIdentityCard(ServerPlayer player) {
		Role role = roles.get(player.getUUID());
		clearAllRoleCards(player);
		if (role == null) {
			return;
		}
		player.getInventory().add(ModItems.roleStack(role));
		player.sendSystemMessage(Component.literal("§6[阿瓦隆] §7你抽到了 ")
			.append(role.coloredName())
			.append(Component.literal(role.isGood() ? " §a· 好人" : " §c· 坏人"))
			.append(Component.literal("§7，仅你可见。")));
	}

	private void clearAllRoleCards(ServerPlayer player) {
		for (Role role : Role.values()) {
			Item item = ModItems.roleItem(role);
			if (item != null) {
				clearItems(player, item);
			}
		}
		clearItems(player, ModItems.IDENTITY_CARD);
	}

	private void ensureVoteItems(ServerPlayer p) {
		if (!hasItem(p, ModItems.VOTE_APPROVE)) {
			p.getInventory().add(new ItemStack(ModItems.VOTE_APPROVE));
		}
		if (!hasItem(p, ModItems.VOTE_REJECT)) {
			p.getInventory().add(new ItemStack(ModItems.VOTE_REJECT));
		}
	}

	private void ensureQuestItems(ServerPlayer p, boolean canFail) {
		if (!hasItem(p, ModItems.QUEST_SUCCESS)) {
			p.getInventory().add(new ItemStack(ModItems.QUEST_SUCCESS));
		}
		if (canFail && !hasItem(p, ModItems.QUEST_FAIL)) {
			p.getInventory().add(new ItemStack(ModItems.QUEST_FAIL));
		}
	}

	private boolean hasItem(ServerPlayer p, Item item) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			if (p.getInventory().getItem(i).is(item)) {
				return true;
			}
		}
		return false;
	}

	private void clearItems(ServerPlayer p, Item... items) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			ItemStack stack = p.getInventory().getItem(i);
			for (Item item : items) {
				if (stack.is(item)) {
					p.getInventory().setItem(i, ItemStack.EMPTY);
					break;
				}
			}
		}
	}

	private void clearAllItems(Item... items) {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p != null) {
				clearItems(p, items);
			}
		}
	}

	private void clearAllVoteItems() {
		clearAllItems(ModItems.VOTE_APPROVE, ModItems.VOTE_REJECT);
	}

	private void clearAllQuestItems() {
		clearAllItems(ModItems.QUEST_SUCCESS, ModItems.QUEST_FAIL);
	}

	private void refreshBoard() {
		statusBoard.refresh(server.overworld(), this);
	}

	private UUID findRole(Role role) {
		for (Map.Entry<UUID, Role> e : roles.entrySet()) {
			if (e.getValue() == role) {
				return e.getKey();
			}
		}
		return null;
	}

	private UUID findByName(String name) {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p != null && p.getGameProfile().getName().equalsIgnoreCase(name)) {
				return id;
			}
		}
		return null;
	}

	private List<String> seatNames() {
		List<String> names = new ArrayList<>();
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			names.add(p == null ? ("离线#" + seatNumbers.get(id)) : p.getGameProfile().getName());
		}
		return names;
	}

	private List<String> proposedNames() {
		List<String> names = new ArrayList<>();
		for (UUID id : proposedTeam) {
			ServerPlayer p = player(id);
			names.add(p == null ? "?" : p.getGameProfile().getName());
		}
		return names;
	}

	private String leaderName() {
		ServerPlayer p = player(leaderId());
		return p == null ? "?" : p.getGameProfile().getName();
	}

	private int onlineCount() {
		int n = 0;
		for (UUID id : seats) {
			if (player(id) != null) {
				n++;
			}
		}
		return n;
	}

	private ServerPlayer player(UUID id) {
		return id == null ? null : server.getPlayerList().getPlayer(id);
	}

	private void teleportToSeat(ServerPlayer player, int seatNumber) {
		BlockPos pos = RoomRegistry.get().seat(seatNumber);
		if (pos == null) {
			player.sendSystemMessage(Component.literal("§6[阿瓦隆] §c座位 " + seatNumber + " 还没设。"));
			return;
		}
		teleport(player, pos);
	}

	private void teleport(ServerPlayer player, BlockPos pos) {
		ServerLevel level = server.overworld();
		player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), player.getXRot());
	}

	private void broadcast(Component msg) {
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p != null) {
				p.sendSystemMessage(msg);
			}
		}
		AvalonMod.LOGGER.info(msg.getString());
	}

	private void whisperEvil(Component msg) {
		for (UUID id : seats) {
			Role r = roles.get(id);
			if (r != null && r.participatesInEvilMeet()) {
				ServerPlayer p = player(id);
				if (p != null) {
					p.sendSystemMessage(msg);
				}
			}
		}
	}

	private void whisperEvilExcept(UUID except, Component msg) {
		for (UUID id : seats) {
			if (id.equals(except)) {
				continue;
			}
			Role r = roles.get(id);
			if (r != null && r.participatesInEvilMeet()) {
				ServerPlayer p = player(id);
				if (p != null) {
					p.sendSystemMessage(msg);
				}
			}
		}
	}

	private void updateBossBar() {
		String text = "§6阿瓦隆 §8│ §e" + phase.zh()
			+ " §8│ §f任务" + (questIndex + 1)
			+ " §8│ §a" + successCount + "§8-§c" + failCount
			+ " §8│ §7否决§e" + rejectStreak + "§7/4"
			+ " §8│ §6" + leaderName();
		bossBar.setName(Component.literal(text));
		float progress = (successCount + failCount) / 5.0F;
		bossBar.setProgress(Math.min(1.0F, Math.max(0.05F, progress <= 0 ? 0.05F : progress)));
		bossBar.setColor(failCount > successCount ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.BLUE);
		for (UUID id : seats) {
			ServerPlayer p = player(id);
			if (p != null) {
				bossBar.addPlayer(p);
			}
		}
	}

	public String statusText() {
		return phase.zh() + " · " + seats.size() + "/" + playerCount
			+ " 在线" + onlineCount()
			+ " · 任务" + (questIndex + 1)
			+ " · " + successCount + "-" + failCount
			+ " · 否决" + rejectStreak
			+ " · 队长" + leaderName();
	}
}
